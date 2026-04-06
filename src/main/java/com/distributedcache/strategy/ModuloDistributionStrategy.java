package com.distributedcache.strategy;

/**
 * Modulo-based distribution strategy.
 * 
 * Uses hash(key) % numberOfNodes to determine which node stores the key.
 * 
 * Pros:
 * - Simple to implement
 * - Deterministic routing
 * 
 * Cons:
 * - Poor cache distribution when nodes are added/removed (cache miss ratio increases)
 * - Not optimal for dynamic cache clusters
 */
public class ModuloDistributionStrategy implements DistributionStrategy {

    @Override
    public int getNodeIndex(String key, int numberOfNodes) {
        if (numberOfNodes <= 0) {
            throw new IllegalArgumentException("Number of nodes must be positive");
        }
        int hash = key.hashCode();
        return Math.abs(hash) % numberOfNodes;
    }
}
