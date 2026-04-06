package com.distributedcache.cache;

import com.distributedcache.eviction.EvictionPolicy;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a single cache node in the distributed cache.
 * 
 * Each node:
 * - Has limited capacity
 * - Uses a pluggable eviction policy when capacity is exceeded
 * - Stores key-value pairs locally
 */
public class CacheNode {
    private final int nodeId;
    private final int capacity;
    private final EvictionPolicy evictionPolicy;
    private final Map<String, CacheEntry> store;
    private int currentSize;

    public CacheNode(int nodeId, int capacity, EvictionPolicy evictionPolicy) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.nodeId = nodeId;
        this.capacity = capacity;
        this.evictionPolicy = evictionPolicy;
        this.store = new HashMap<>();
        this.currentSize = 0;
    }

    /**
     * Get value from this cache node
     * @param key the key
     * @return the value if present, null otherwise
     */
    public String get(String key) {
        // Check if key exists in this node
        if (store.containsKey(key)) {
            // Record access in eviction policy
            evictionPolicy.recordAccess(key);
            return store.get(key).getValue();
        }
        return null;
    }

    /**
     * Put key-value pair in this cache node
     * Evicts LRU item if capacity is exceeded
     * @param key the key
     * @param value the value
     */
    public void put(String key, String value) {
        // If key already exists, remove it first
        if (store.containsKey(key)) {
            store.remove(key);
            currentSize--;
            evictionPolicy.remove(key);
        }

        // If at capacity, evict least recently used item
        if (currentSize >= capacity) {
            evictOne();
        }

        // Add new entry
        store.put(key, new CacheEntry(key, value));
        currentSize++;
        evictionPolicy.recordAccess(key);
    }

    /**
     * Check if key exists in this node
     * @param key the key
     * @return true if key exists, false otherwise
     */
    public boolean containsKey(String key) {
        return store.containsKey(key);
    }

    /**
     * Get current size of this node
     * @return current number of entries
     */
    public int getCurrentSize() {
        return currentSize;
    }

    /**
     * Get capacity of this node
     * @return capacity
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Get node ID
     * @return node ID
     */
    public int getNodeId() {
        return nodeId;
    }

    /**
     * Get all entries in this node
     * @return copy of the store entries
     */
    public Map<String, CacheEntry> getAllEntries() {
        return new HashMap<>(store);
    }

    /**
     * Evict one least recently used entry
     */
    private void evictOne() {
        String keyToEvict = evictionPolicy.getKeyToEvict();
        if (keyToEvict != null) {
            store.remove(keyToEvict);
            evictionPolicy.remove(keyToEvict);
            currentSize--;
            System.out.println("Evicted key: " + keyToEvict + " from node: " + nodeId);
        }
    }

    @Override
    public String toString() {
        return "CacheNode{" +
                "nodeId=" + nodeId +
                ", capacity=" + capacity +
                ", currentSize=" + currentSize +
                ", entries=" + store.size() +
                '}';
    }
}
