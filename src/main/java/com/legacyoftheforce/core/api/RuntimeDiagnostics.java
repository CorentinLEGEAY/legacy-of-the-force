package com.legacyoftheforce.core.api;

import com.legacyoftheforce.LegacyOfTheForce;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.MinecraftServer;

/** Modules supply aggregate read-only counters; core never reads their implementation classes. */
public final class RuntimeDiagnostics {
    @FunctionalInterface public interface Source { Map<String, Long> sample(MinecraftServer server); }
    public record Snapshot(Map<String, Long> values, Set<String> unavailable) {
        public Snapshot {
            values = Collections.unmodifiableMap(new TreeMap<>(values));
            unavailable = Collections.unmodifiableSet(new TreeSet<>(unavailable));
        }
    }
    private static final Map<String, Source> SOURCES = new ConcurrentHashMap<>();
    private RuntimeDiagnostics() {}

    public static synchronized void register(String id, Source source) {
        if (id == null || !id.matches("[a-z0-9_]{1,32}") || source == null || SOURCES.containsKey(id) || SOURCES.size() >= 16)
            throw new IllegalArgumentException("Invalid or duplicate diagnostic source");
        SOURCES.put(id, source);
    }

    public static Snapshot snapshot(MinecraftServer server) {
        if (!server.isSameThread()) throw new IllegalStateException("Runtime diagnostics require the server thread");
        long start = System.nanoTime();
        var values = new TreeMap<String, Long>(); var unavailable = new TreeSet<String>();
        values.put("server.players", (long)server.getPlayerCount());
        values.put("server.tick_average_ns", Math.max(0, server.getAverageTickTimeNanos()));
        long[] ticks = server.getTickTimesNanos().clone();
        values.put("server.tick_maximum_ns", Arrays.stream(ticks).filter(value -> value > 0).max().orElse(0));
        for (var entry : List.copyOf(SOURCES.entrySet())) {
            try {
                var sample = entry.getValue().sample(server);
                if (sample == null || sample.size() > 16) throw new IllegalArgumentException("Diagnostic source exceeds its budget");
                var accepted = new TreeMap<String, Long>();
                for (var metric : sample.entrySet()) {
                    if (metric.getKey() == null || !metric.getKey().matches("[a-z0-9_]{1,48}") || metric.getValue() == null || metric.getValue() < 0)
                        throw new IllegalArgumentException("Invalid diagnostic metric");
                    accepted.put(entry.getKey() + "." + metric.getKey(), metric.getValue());
                }
                values.putAll(accepted);
            } catch (RuntimeException failure) {
                unavailable.add(entry.getKey());
                LegacyOfTheForce.LOGGER.warn("Runtime diagnostic source '{}' unavailable ({})", entry.getKey(), failure.getClass().getSimpleName());
            }
        }
        values.put("server.query_ns", Math.max(0, System.nanoTime() - start));
        return new Snapshot(values, unavailable);
    }
}
