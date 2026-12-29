# Профилирование

## Дамп потоков и JFR

под нагрузкой снял дамп потоков - в нём видны виртуальные `tomcat-handler`, по одному
на запрос в обработке: запросы обслуживают виртуальные потоки.
записал 60 секунд событий jvm: паузы сборщика мусора - единицы миллисекунд,
застреваний виртуальных потоков ноль. куча в поде 512 МБ - четверть лимита 2 ГБ.

```
kubectl --context minikube exec deploy/appointments -- jcmd 1 Thread.dump_to_file -format=plain /tmp/threads.txt
kubectl --context minikube exec deploy/appointments -- grep -c 'tomcat-handler' /tmp/threads.txt
kubectl --context minikube exec deploy/appointments -- jcmd 1 JFR.start duration=60s filename=/tmp/run.jfr settings=profile
# через минуту:
kubectl --context minikube exec deploy/appointments -- jfr summary /tmp/run.jfr | grep -E 'GarbageCollection|VirtualThreadPinned'
```

## Профиль процессора

```
kubectl --context minikube cp ~/tools/async-profiler-4.5-linux-x64 deploy/appointments:/tmp/ap
kubectl --context minikube exec deploy/appointments -- /tmp/ap/bin/asprof -d 30 -e cpu -f /tmp/cpu.html 1
```

flame graph - [cpu.html](cpu.html). 3271 образец - ни одного в коде приложения:
время уходит в tomcat, сеть и базу. узкого места в коде нет.

## Дамп кучи

```
kubectl --context minikube exec deploy/appointments -- jcmd 1 GC.heap_dump /tmp/heap.hprof
```

занято 25 МБ из 512; классов приложения вверху гистограммы нет. утечки нет.

## Сравнение сборщиков: G1 и ZGC

G1 - сборщик по умолчанию, работает без флагов. для сравнения ZGC включался флагом jvm
через helm: флаг попадает в под переменной JDK_JAVA_OPTIONS, её читает только запуск java.

```
# переключение на ZGC; вернуть G1 - просто убрать флаг из команды
helm --kube-context minikube upgrade appointments deploy/helm/chart \
    -f deploy/helm/appointments/values.yaml --set env.JDK_JAVA_OPTIONS=-XX:+UseZGC
```

два одинаковых прогона: суммарные паузы за минуту 117 мс у G1 против 1,35 мс у ZGC -
в 87 раз.
