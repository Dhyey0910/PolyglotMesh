package com.polyglotmesh.script;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/** Save and load polyglot scripts. JPA is blocking, so every call runs on boundedElastic. */
@RestController
@RequestMapping("/api/scripts")
public class ScriptController {

    private final ScriptRepository repository;

    public ScriptController(ScriptRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public Flux<Script> list() {
        return Mono.fromCallable(repository::findAllByOrderByUpdatedAtDesc)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Script> create(@Valid @RequestBody ScriptRequest request) {
        return Mono.fromCallable(() ->
                        repository.save(new Script(request.name(), request.language(), request.code())))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<Script>> update(@PathVariable Long id,
                                               @Valid @RequestBody ScriptRequest request) {
        return Mono.fromCallable(() -> repository.findById(id).map(script -> {
                    script.update(request.name(), request.language(), request.code());
                    return ResponseEntity.ok(repository.save(script));
                }).orElseGet(() -> ResponseEntity.notFound().build()))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> delete(@PathVariable Long id) {
        return Mono.fromCallable(() -> {
                    if (!repository.existsById(id)) {
                        return ResponseEntity.<Void>notFound().build();
                    }
                    repository.deleteById(id);
                    return ResponseEntity.<Void>noContent().build();
                })
                .subscribeOn(Schedulers.boundedElastic());
    }
}
