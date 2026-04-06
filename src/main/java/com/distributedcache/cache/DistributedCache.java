package com.distributedcache.cache;

import com.distributedcache.db.Database;
import com.distributedcache.eviction.EvictionPolicy;
import com.distributedcache.strategy.DistributionStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * Main Distributed Cache implementation.
 * 
 * Key Features:
 * - Distributes cache across multiple nodes
 * - Pluggable distribution strategy (how to route keys to nodes)
 * - Pluggable eviction policy (how to handle capacity overflow in each node)
 * - Database integration for cache misses
 * 
 * Architecture:
 * - Multiple CacheNode instances in parallel
 * - DistributionStrategy determines which node stores each key
 * - Each node uses EvictionPolicy to manage capacity
 * - Database is consulted on cache misses
 */
public class DistributedCache {
    private final List<CacheNode> nodes;
    private final DistributionStrategy distributionStrategy;
    private final Database database;
    private final int nodeCount;

    /**
     * Constructor
     * @param nodeCount number of cache nodes
     * @param nodeCapacity capacity of each node
     * @param distributionStrategy strategy for routing keys to nodes
     * @param evictionPolicyFactory factory to create eviction policy for each node
     * @param database database instance for cache misses
     */
    public DistributedCache(
            int nodeCount,
            int nodeCapacity,
            DistributionStrategy distributionStrategy,
            EvictionPolicyFactory evictionPolicyFactory,
            Database database) {
        
        if (nodeCount <= 0) {
            throw new IllegalArgumentException("Number of nodes must be positive");
        }

        this.nodeCount = nodeCount;
        this.distributionStrategy = distributionStrategy;
        this.database = database;
        this.nodes = new ArrayList<>();

        // Create cache nodes
        for (int i = 0; i < nodeCount; i++) {
            EvictionPolicy evictionPolicy = evictionPolicyFactory.create();
            nodes.add(new CacheNode(i, nodeCapacity, evictionPolicy));
        }

        System.out.println("DistributedCache initialized with " + nodeCount + " nodes, " +
                "each with capacity " + nodeCapacity);
    }

    /**
     * Get value from distributed cache.
     * 
     * Algorithm:
     * 1. Determine which node should have this key (using DistributionStrategy)
     * 2. Check if the key exists in that node
     * 3. If found, return the value
     * 4. If not found (cache miss):
     *    a. Fetch from database
     *    b. Store in appropriate cache node
     *    c. Return value
     * 
     * @param key the key
     * @return the value, or null if not found anywhere
     */
    public String get(String key) {
        int nodeIndex = distributionStrategy.getNodeIndex(key, nodeCount);
        CacheNode node = nodes.get(nodeIndex);

        // Cache hit
        String value = node.get(key);
        if (value != null) {
            System.out.println("Cache HIT for key: " + key + " at node: " + nodeIndex);
            return value;
        }

        // Cache miss - fetch from database
        System.out.println("Cache MISS for key: " + key + " at node: " + nodeIndex);
        value = database.getValue(key);
        
        if (value != null) {
            // Store in cache for future access
            node.put(key, value);
            System.out.println("Fetched from DB and cached key: " + key);
        }
        
        return value;
    }

    /**
     * Put key-value pair in distributed cache.
     * 
     * Algorithm:
     * 1. Determine which node should store this key (using DistributionStrategy)
     * 2. Store in that node
     * 3. Update database (assumption: database is updated synchronously)
     * 
     * @param key the key
     * @param value the value
     */
    public void put(String key, String value) {
        int nodeIndex = distributionStrategy.getNodeIndex(key, nodeCount);
        CacheNode node = nodes.get(nodeIndex);
        
        node.put(key, value);
        database.setValue(key, value);
        System.out.println("Put key: " + key + " in node: " + nodeIndex);
    }

    /**
     * Get statistics about the entire distributed cache
     */
    public void printStatistics() {
        System.out.println("\n========== Cache Statistics ==========");
        int totalSize = 0;
        int totalCapacity = 0;
        
        for (CacheNode node : nodes) {
            System.out.println(node);
            totalSize += node.getCurrentSize();
            totalCapacity += node.getCapacity();
        }
        
        System.out.println("Total entries stored: " + totalSize);
        System.out.println("Total capacity: " + totalCapacity);
        System.out.println("Utilization: " + String.format("%.2f%%", 
                (totalSize * 100.0) / totalCapacity));
        System.out.println("======================================\n");
    }

    /**
     * Get a specific cache node (for testing/debugging)
     */
    public CacheNode getNode(int nodeIndex) {
        return nodes.get(nodeIndex);
    }

    /**
     * Factory interface for creating eviction policies
     */
    @FunctionalInterface
    public interface EvictionPolicyFactory {
        EvictionPolicy create();
    }
}
