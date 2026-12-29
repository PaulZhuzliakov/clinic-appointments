package directory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Кеш справочника: данные лежат в памяти, из базы они читаются один раз при старте.
 * Карта потокобезопасная, поэтому читать её могут все потоки сразу и без блокировок.
 */
public class ReferenceCache<K, V> {

    private final Map<K, V> values = new ConcurrentHashMap<>();
    private final Function<V, K> key;
    private final Supplier<List<V>> loader;

    public ReferenceCache(Function<V, K> key, Supplier<List<V>> loader) {
        this.key = key;
        this.loader = loader;
        for (V value : loader.get()) {
            values.put(key.apply(value), value);
        }
    }

    public V get(K id) {
        return values.get(id);
    }
}
