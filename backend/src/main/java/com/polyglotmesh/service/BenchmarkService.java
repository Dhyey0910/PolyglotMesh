package com.polyglotmesh.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.polyglotmesh.model.BenchmarkResult;
import com.polyglotmesh.model.Language;
import com.polyglotmesh.sandbox.SandboxContextFactory;
import java.io.OutputStream;
import java.util.Map;
import org.graalvm.polyglot.Context;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Compares calling a pricing function inside the JVM against a mocked REST
 * call to a separate microservice (fixed latency plus JSON encode/decode).
 */
@Service
public class BenchmarkService {

    private static final int MAX_REST_SAMPLES = 25;

    private final SandboxContextFactory contextFactory;
    private final ObjectMapper mapper;
    private final long mockRestLatencyMs;

    public BenchmarkService(SandboxContextFactory contextFactory,
                            ObjectMapper mapper,
                            @Value("${benchmark.mock-rest-latency-ms:8}")
                            long mockRestLatencyMs) {
        this.contextFactory = contextFactory;
        this.mapper = mapper;
        this.mockRestLatencyMs = mockRestLatencyMs;
    }

    public BenchmarkResult run(int iterations) {
        int count = Math.max(1, Math.min(iterations, 1000));
        double polyglot = measurePolyglot(count);
        double rest = measureMockRest(Math.min(count, MAX_REST_SAMPLES));
        double speedup = polyglot > 0 ? rest / polyglot : 0;
        return new BenchmarkResult(count, round(polyglot), round(rest), round(speedup));
    }

    private double measurePolyglot(int count) {
        OutputStream sink = OutputStream.nullOutputStream();
        try (Context ctx = contextFactory.create(Language.JAVASCRIPT, sink, sink)) {
            org.graalvm.polyglot.Value price = ctx.eval("js", "(base, qty) => base * qty * 0.9");
            price.execute(100, 1); // warm-up, so we measure the call and not the first parse

            long start = System.nanoTime();
            for (int i = 0; i < count; i++) {
                price.execute(100, i);
            }
            return (System.nanoTime() - start) / 1_000_000.0 / count;
        }
    }

    private double measureMockRest(int samples) {
        long start = System.nanoTime();
        for (int i = 0; i < samples; i++) {
            try {
                String request = mapper.writeValueAsString(Map.of("base", 100, "qty", i));
                Thread.sleep(mockRestLatencyMs); // network hop + container scheduling
                mapper.readTree(request);
            } catch (JsonProcessingException e) {
                throw new IllegalStateException(e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        return (System.nanoTime() - start) / 1_000_000.0 / samples;
    }

    private static double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
