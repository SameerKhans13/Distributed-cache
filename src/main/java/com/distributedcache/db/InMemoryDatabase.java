package com.distributedcache.db;

import java.util.HashMap;
import java.util.Map;

/**
 * Mock in-memory database implementation for testing purposes
 */
public class InMemoryDatabase implements Database {
    private final Map<String, String> store = new HashMap<>();

    @Override
    public String getValue(String key) {
        return store.get(key);
    }

    @Override
    public void setValue(String key, String value) {
        store.put(key, value);
    }
}
