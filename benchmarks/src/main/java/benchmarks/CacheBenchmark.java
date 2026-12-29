package benchmarks;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Сколько стоит чтение из кеша справочника четырьмя потоками одновременно.
 * Кеш в directory построен на ConcurrentHashMap; здесь он сравнивается с обычной HashMap
 * и с потокобезопасной обёрткой synchronizedMap.
 */
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 3, time = 2)
@Measurement(iterations = 5, time = 2)
@Fork(1)
@Threads(4)
public class CacheBenchmark {

    private Map<Long, String> hashMap;
    private Map<Long, String> synchronizedMap;
    private Map<Long, String> concurrentHashMap;

    @Setup
    public void setUp() {
        hashMap = new HashMap<>();
        for (long id = 1; id <= 100; id++) {
            hashMap.put(id, "value" + id);
        }
        synchronizedMap = Collections.synchronizedMap(new HashMap<>(hashMap));
        concurrentHashMap = new ConcurrentHashMap<>(hashMap);
    }

    @Benchmark
    public String hashMapGet() {
        return hashMap.get(42L);
    }

    @Benchmark
    public String synchronizedMapGet() {
        return synchronizedMap.get(42L);
    }

    @Benchmark
    public String concurrentHashMapGet() {
        return concurrentHashMap.get(42L);
    }
}
