package com.polyglotmesh.api;

import com.polyglotmesh.data.MockMongoRepository;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
public class DatasetController {

    public record DatasetInfo(String name, int count, Map<String, Object> sample) {
    }

    private final MockMongoRepository repository;

    public DatasetController(MockMongoRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/datasets")
    public Flux<DatasetInfo> datasets() {
        return Flux.fromIterable(repository.collectionNames()).map(name -> {
            var documents = repository.find(name);
            return new DatasetInfo(name, documents.size(), documents.get(0));
        });
    }
}
