package com.polyglotmesh.model;

/**
 * Average cost of one call to the same pricing function.
 *
 * @param polyglotMs  in-process call through the Polyglot engine
 * @param mockRestMs  simulated call to a separate service (network + JSON round trip)
 * @param speedup     mockRestMs divided by polyglotMs
 */
public record BenchmarkResult(int iterations, double polyglotMs, double mockRestMs, double speedup) {
}
