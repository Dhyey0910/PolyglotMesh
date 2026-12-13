package com.polyglotmesh.api;

import com.polyglotmesh.model.BenchmarkResult;
import com.polyglotmesh.service.BenchmarkService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/api")
public class BenchmarkController {

    private final BenchmarkService benchmarkService;

    public BenchmarkController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    @GetMapping("/benchmark")
    public Mono<BenchmarkResult> benchmark(@RequestParam(defaultValue = "200") int iterations) {
        return Mono.fromCallable(() -> benchmarkService.run(iterations))
                .subscribeOn(Schedulers.boundedElastic());
    }
}
