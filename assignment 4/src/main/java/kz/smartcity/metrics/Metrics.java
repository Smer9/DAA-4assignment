package kz.smartcity.metrics;

public interface Metrics {

    void inc(String key);

    long get(String key);

    void startTimer(String key);

    void stopTimer(String key);

    long getTimeNanos(String key);
}
