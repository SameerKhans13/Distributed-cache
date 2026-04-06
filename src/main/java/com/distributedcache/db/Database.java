package com.distributedcache.db;

/**
 * Interface representing the database layer.
 * In a real scenario, this would interface with an actual database.
 */
public interface Database {
    /**
     * Fetch value from database by key
     * @param key the key to fetch
     * @return the value associated with the key, or null if not found
     */
    String getValue(String key);

    /**
     * Store value in database
     * @param key the key
     * @param value the value to store
     */
    void setValue(String key, String value);
}
