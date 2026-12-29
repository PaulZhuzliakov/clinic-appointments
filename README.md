# clinic-appointments

запись пациентов на приём в клинике: три сервиса на spring boot, всё в kubernetes.
стек: java 21, spring boot 3.5.16, maven, postgresql 16, flyway, resilience4j 2.2.0, springdoc 2.8.17, micrometer, prometheus, grafana.
разделы идут в порядке тем из [TOPICS.md](TOPICS.md); всё разворачивается в шаге 1, шаги 2 и 3 - проверки.

## 1. Как устроено и как запущено

```
                             +----------------------+
                             | пациент / jmeter     |
                             +----------------------+
                                        | rest
                                        v
+----------------------+     +----------------------+     +----------------------+
| directory            |<----| appointments         |---->| billing              |
| врачи и услуги       |     | записи на приём      |     | платежи              |
+----------------------+     +----------------------+     +----------------------+
           |                            |                            |
           v                            v                            v
+--------------------------------------------------------------------------------+
| postgres, база clinic: три схемы, у каждой свой пользователь                   |
+--------------------------------------------------------------------------------+

метрики трёх сервисов ---> +--------------+      +-------------+
                           | prometheus   |----->| grafana     |
                           +--------------+      +-------------+
```

| Сервис | Порт в кластере / nodeport | Подов | Что делает | Схема в базе |
|---|---|---|---|---|
| directory | 8081 / 30081 | 1 | справочники врачей и услуг, кеш | `directory` |
| appointments | 8082 / 30082 | 2 | записи на приём; вызывает directory и billing | `appointments` |
| billing | 8083 / 30083 | 1 | цены и платежи | `billing` |

две модели данных: «клиника» (directory и appointments) и «деньги» (billing).
одна база `clinic` с тремя схемами.

### Шаг 1. поставить проект в minikube

нужны jdk 21, maven, docker, minikube, kubectl, helm. все команды - из корня проекта,
по одной строке. каждая строка повторяется: прервал где угодно - начни с первой.

```
minikube start          # один раз, если minikube ещё не запущен

mvn package -DskipTests

minikube image build -t clinic/directory:1.0 directory
minikube image build -t clinic/appointments:1.0 appointments
minikube image build -t clinic/billing:1.0 billing

helm --kube-context minikube upgrade --install infra deploy/helm/infra   # база, prometheus и grafana
kubectl --context minikube rollout restart deployment/postgres   # база чистая при каждом запуске
kubectl --context minikube rollout status deployment/postgres

helm --kube-context minikube upgrade --install directory deploy/helm/chart -f deploy/helm/directory/values.yaml
helm --kube-context minikube upgrade --install appointments deploy/helm/chart -f deploy/helm/appointments/values.yaml
helm --kube-context minikube upgrade --install billing deploy/helm/chart -f deploy/helm/billing/values.yaml

kubectl --context minikube rollout restart deployment/directory deployment/appointments deployment/billing
kubectl --context minikube rollout status deployment/directory deployment/appointments deployment/billing
kubectl --context minikube get pods
```

## 2. Код сервисов

### Шаг 2. проверить руками

swagger ui: `http://$(minikube ip):30082/swagger-ui/index.html`, оттуда уходит любой запрос.
описание openapi: `http://$(minikube ip):30082/v3/api-docs`.

| Сервис | Эндпоинты |
|---|---|
| directory | `GET /doctors/{id}`, `GET /services/{id}` |
| appointments | `POST /appointments`, `POST /appointments/{id}/pay`, `POST /appointments/{id}/cancel`, `GET /appointments/{id}` |
| billing | `POST /billing/payments` |

сценарий пациента: записаться, оплатить, посмотреть, отменить.

| Ситуация | Ответ |
|---|---|
| всё прошло | 201 создана; 200 оплатить, посмотреть, отменить |
| пациент ошибся | 404 нет врача, услуги или записи; 409 слот занят |
| защита | 429: лимит на создании записи или слишком много одновременных оплат; 502 сосед не ответил |

### Защита от перегрузки и отказов

- **RateLimiter** на создании записи: 1000 запросов в секунду на под, без очереди.
  нет места - сразу 429 с `Retry-After: 1`.
- **Semaphore(20)** в billing: не больше 20 одновременных оплат, остальные сразу
  получают 429.
- **идемпотентность:** платёж по приёму один; проверяется тестом.

## 3. Метрики и наблюдаемость

### Шаг 3. открыть grafana

grafana ставится в шаге 1. адрес: `http://$(minikube ip):30300`,
логин и пароль `admin`; при первом входе предлагает сменить пароль - skip. дашборд
«клиника: запись на приём»: `http://$(minikube ip):30300/d/clinic`.

### Дашборд

![дашборд grafana: обычная нагрузка и шквал](docs/img/dashboard.png)

две панели: запросы в секунду по коду ответа и своя метрика `appointment.booked`.
во время шквала на первой растёт линия `429` - лимитер отсекает лишнее.

### Логи

формат строки: дата, время, уровень, `[trace id-span id]`, сообщение и время выполнения
операции. trace id один на весь запрос: appointments передаёт его в вызове billing.
одна оплата записи в двух сервисах:

```
appointments  INFO [6b32b7156466204a77a90e7ddb618328-77a90e7ddb618328] оплата приёма 52: PAID за 17 мс
billing       INFO [6b32b7156466204a77a90e7ddb618328-5b1603814fa9229d] платёж за приём 52: PAID за 3 мс
```

## 4. Нагрузка и измерения

### Нагрузка и перегрузка

один план [load.jmx](load-tests/load.jmx): потоки создают запись на случайное время.

```
cd load-tests; mkdir -p results; rm -f results/*.jtl

~/tools/apache-jmeter-5.6.3/bin/jmeter -n -t load.jmx -Jhost=$(minikube ip) -l results/load.jtl
```

### Профилирование

команды и числа - в [docs/profiling/README.md](docs/profiling/README.md), профиль
процессора - [flame graph](docs/profiling/cpu.html). узкого места в коде приложения
нет; ZGC держит паузы в 87 раз короче G1, но по ответам jmeter разницы нет; утечки нет.
