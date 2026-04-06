package com.distributedcache.eviction;

/**
 * Interface for pluggable eviction policies.
 * Allows different strategies for removing items from cache when capacity is exceeded.
 */
public interface EvictionPolicy {
    /**
     * Record a key access (read or write operation)
     * @param key the key being accessed
     */
    void recordAccess(String key);

    /**
     * Get the key to be evicted
     * @return the key to evict, or null if cache is empty
     */
    String getKeyToEvict();

    /**
     * Remove a specific key from eviction tracking
     * @param key the key to remove
     */
    void remove(String key);

    /**
     * Clear all eviction policy records
     */
    void clear();
}
