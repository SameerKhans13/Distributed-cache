package com.distributedcache.strategy;

/**
 * Interface for pluggable distribution strategies.
 * Determines which cache node will store a given key.
 */
public interface DistributionStrategy {
    /**
     * Get the node index for the given key
     * @param key the key to route
     * @param numberOfNodes total number of cache nodes
     * @return the index of the node (0-based)
     */
    int getNodeIndex(String key, int numberOfNodes);
}
