package graph.common;

import java.util.HashMap;
import java.util.Map;

public class SimpleMetrics implements Metrics {
    private final Map<String, Long> m = new HashMap<>();
    public void reset(){ m.clear(); }
    public void inc(String k, long d){ m.put(k, m.getOrDefault(k, 0L) + d); }
    public long get(String k){ return m.getOrDefault(k, 0L); }
}
