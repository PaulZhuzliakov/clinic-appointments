# benchmarks

## сборка и запуск

```
cd benchmarks
mvn clean package
java -jar target/benchmarks.jar
```

## график

```
java -jar target/benchmarks.jar -rf json -rff target/results.json
```

файл `target/results.json` перетащить в [JMH Visualizer](https://jmh.morethan.io/)
