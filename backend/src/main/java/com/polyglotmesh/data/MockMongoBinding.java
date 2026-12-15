package com.polyglotmesh.data;

import java.util.List;
import java.util.Map;
import org.graalvm.polyglot.HostAccess;

/**
 * The "db" object injected into every script. Because the sandbox uses
 * HostAccess.EXPLICIT, only the methods marked @HostAccess.Export are callable.
 */
public class MockMongoBinding {

    private final MockMongoRepository repository;

    public MockMongoBinding(MockMongoRepository repository) {
        this.repository = repository;
    }

    @HostAccess.Export
    public List<String> collections() {
        return List.copyOf(repository.collectionNames());
    }

    @HostAccess.Export
    public List<Map<String, Object>> find(String collection) {
        return repository.find(collection);
    }

    @HostAccess.Export
    public List<Map<String, Object>> find(String collection, String field, Object value) {
        return repository.find(collection, field, value);
    }
}
