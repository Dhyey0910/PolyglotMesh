package com.polyglotmesh.data;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Repository;

/** In-memory stand-in for MongoDB collections, used for the data-binding demo. */
@Repository
public class MockMongoRepository {

    private final Map<String, List<Map<String, Object>>> collections = new LinkedHashMap<>();

    public MockMongoRepository() {
        collections.put("products", List.of(
                doc("id", 1, "name", "Laptop", "category", "electronics", "price", 72000.0, "stock", 14),
                doc("id", 2, "name", "Phone", "category", "electronics", "price", 38000.0, "stock", 30),
                doc("id", 3, "name", "Headphones", "category", "electronics", "price", 4500.0, "stock", 55),
                doc("id", 4, "name", "Desk", "category", "furniture", "price", 9500.0, "stock", 12),
                doc("id", 5, "name", "Chair", "category", "furniture", "price", 7200.0, "stock", 20),
                doc("id", 6, "name", "Notebook", "category", "stationery", "price", 120.0, "stock", 400),
                doc("id", 7, "name", "Pen Pack", "category", "stationery", "price", 80.0, "stock", 600),
                doc("id", 8, "name", "Backpack", "category", "accessories", "price", 2400.0, "stock", 45)));

        collections.put("orders", List.of(
                doc("id", 101, "productId", 1, "qty", 2, "city", "Mumbai"),
                doc("id", 102, "productId", 3, "qty", 5, "city", "Pune"),
                doc("id", 103, "productId", 6, "qty", 40, "city", "Bengaluru"),
                doc("id", 104, "productId", 2, "qty", 1, "city", "Delhi"),
                doc("id", 105, "productId", 5, "qty", 4, "city", "Chennai")));
    }

    public Set<String> collectionNames() {
        return collections.keySet();
    }

    /** Returns copies, so a script cannot change the stored documents. */
    public List<Map<String, Object>> find(String collection) {
        List<Map<String, Object>> documents = collections.get(collection);
        if (documents == null) {
            throw new IllegalArgumentException("Unknown collection: " + collection);
        }
        return documents.stream().<Map<String, Object>>map(LinkedHashMap::new).toList();
    }

    public List<Map<String, Object>> find(String collection, String field, Object value) {
        return find(collection).stream()
                .filter(document -> matches(document.get(field), value))
                .toList();
    }

    private static boolean matches(Object actual, Object expected) {
        if (actual instanceof Number a && expected instanceof Number b) {
            return Double.compare(a.doubleValue(), b.doubleValue()) == 0;
        }
        return actual != null && actual.equals(expected);
    }

    private static Map<String, Object> doc(Object... keyValues) {
        Map<String, Object> document = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            document.put((String) keyValues[i], keyValues[i + 1]);
        }
        return document;
    }
}
