package kz.smartcity.metrics;

import java.util.HashMap;
import java.util.Map;

public class SimpleMetrics implements Metrics {
    private final Map<String, Long> counters = new HashMap<>();
    private final Map<String, Long> timers = new HashMap<>();
    private final Map<String, Long> elapsed = new HashMap<>();

    @Override
    public void inc(String key) {
        counters.merge(key, 1L, Long::sum);
    }

    @Override
    public long get(String key) {
        return counters.getOrDefault(key, 0L);
    }

    @Override
    public void startTimer(String key) {
        timers.put(key, System.nanoTime());
    }

    @Override
    public void stopTimer(String key) {
        Long start = timers.get(key);
        if (start != null) {
            long time = System.nanoTime() - start;
            elapsed.merge(key, time, Long::sum);
        }
    }

    @Override
    public long getTimeNanos(String key) {
        return elapsed.getOrDefault(key, 0L);
    }
}
