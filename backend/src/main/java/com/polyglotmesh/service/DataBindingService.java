package com.polyglotmesh.service;

import com.polyglotmesh.data.MockMongoBinding;
import com.polyglotmesh.data.MockMongoRepository;
import com.polyglotmesh.model.ExecutionRequest;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Value;
import org.springframework.stereotype.Service;

/** Makes the mock MongoDB data visible inside a script's global scope. */
@Service
public class DataBindingService {

    private final MockMongoRepository repository;

    public DataBindingService(MockMongoRepository repository) {
        this.repository = repository;
    }

    public void bind(Context context, ExecutionRequest request) {
        Value globals = context.getBindings(request.language().id());
        globals.putMember("db", new MockMongoBinding(repository));

        String dataset = request.dataset();
        if (dataset != null && !dataset.isBlank()) {
            globals.putMember("dataset", repository.find(dataset));
        }
    }
}
