# Темы курса и место применения

20 тем из 33 лекций курса, четыре блока в порядке рассказа. В каждой строке - одно место
применения: по ссылке код или результат.

Про JMH отдельно: тема 14 - бенчмарк [CacheBenchmark.java](benchmarks/src/main/java/benchmarks/CacheBenchmark.java),
результат в [docs/jmh.txt](docs/jmh.txt). Запуск: `cd benchmarks && mvn package && java -jar target/benchmarks.jar`.

### 1. Как устроено и как запущено

| № | Лекция | Где применяется |
|---|---|---|
| 32 | Архитектура микросервисов | [README.md](README.md) раздел «Как устроено и как запущено»: схема, три сервиса с данными, три схемы, две модели данных |
| 25 | Docker | [Dockerfile](directory/Dockerfile) у каждого сервиса такой же |
| 26 | Kubernetes | [deployment.yaml](deploy/helm/chart/templates/deployment.yaml) Deployment, пробы liveness и readiness, ресурсы, аннотация для prometheus |
| 27 | Helm | [values.yaml](deploy/helm/appointments/values.yaml) один chart на все сервисы, настройки каждого - в своей подпапке |
| 37 | Балансировка нагрузки | [values.yaml](deploy/helm/appointments/values.yaml) два пода appointments за одним Service |

### 2. Код сервисов

| № | Лекция | Где применяется |
|---|---|---|
| 34 | REST: Swagger, OpenAPI | [AppointmentController.java](appointments/src/main/java/appointments/AppointmentController.java) аннотации `@Tag` и `@Operation`; примеры полей `@Schema` - в BookRequest.java |
| 16 | j.u.c: Atomics, ConcurrentHashMap | [ReferenceCache.java](directory/src/main/java/directory/ReferenceCache.java) кеш справочников на `ConcurrentHashMap` |
| 14 | JMH | [CacheBenchmark.java](benchmarks/src/main/java/benchmarks/CacheBenchmark.java) бенчмарк чтения из кеша |
| 5 | Виртуальные потоки | [application.properties](appointments/src/main/resources/application.properties) appointments: `spring.threads.virtual.enabled=true`, каждый http-запрос идёт в виртуальном потоке tomcat |
| 38 | Отказоустойчивый сервис | [AppointmentController.java](appointments/src/main/java/appointments/AppointmentController.java) `RateLimiter` на создании записи: лишние запросы получают 429 |
| 18 | j.u.c: CountDownLatch, Semaphore | [PaymentService.java](billing/src/main/java/billing/PaymentService.java) `Semaphore(20)`: не больше 20 одновременных оплат, остальные сразу получают 429 |

### 3. Метрики и наблюдаемость

| № | Лекция | Где применяется |
|---|---|---|
| 29 | Метрики | [AppointmentService.java](appointments/src/main/java/appointments/AppointmentService.java) своя метрика: `Counter appointment.booked` |
| 28 | Actuator | [application.properties](appointments/src/main/resources/application.properties) `management.endpoints.web.exposure.include=health,prometheus`, группы health liveness и readiness |
| 30 | Prometheus и Grafana | [clinic.json](deploy/helm/infra/files/clinic.json) дашборд на 2 панели |
| 31 | Сквозное логирование | [pom.xml](appointments/pom.xml) зависимость `micrometer-tracing-bridge-brave`: trace id в каждой строке лога и в вызовах соседей |

### 4. Нагрузка и измерения

| № | Лекция | Где применяется |
|---|---|---|
| 15 | JMeter | [load.jmx](load-tests/load.jmx) один план: потоки создают запись; 5 потоков - нагрузка, 50 - перегрузка |
| 19 | Thread dump, JFR | [docs/profiling/README.md](docs/profiling/README.md) раздел «Дамп потоков и JFR»: дамп потоков и запись JFR appointments под нагрузкой |
| 7 | GC: G1, ZGC | [docs/profiling/README.md](docs/profiling/README.md) раздел «Сравнение сборщиков»: два одинаковых прогона с G1 и с ZGC, паузы по записям JFR |
| 20 | VisualVM, async-profiler | [cpu.html](docs/profiling/cpu.html) flame graph процессора appointments от async-profiler |
| 8 | Memory dump | [docs/profiling/README.md](docs/profiling/README.md) раздел «Дамп кучи»: снимок кучи appointments под нагрузкой, отчёт Memory Analyzer |
