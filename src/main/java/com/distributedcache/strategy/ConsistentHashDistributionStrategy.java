package com.distributedcache.strategy;

import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Consistent Hashing distribution strategy.
 * 
 * Distributes keys across nodes using consistent hashing.
 * When new nodes are added or removed, only a fraction of keys need to be remapped.
 * 
 * Pros:
 * - When nodes are added/removed, only ~(1/n) of keys need remapping
 * - Better for dynamic cache clusters
 * 
 * Cons:
 * - More complex implementation
 * - Potential for uneven distribution without virtual nodes
 */
public class ConsistentHashDistributionStrategy implements DistributionStrategy {
    
    private static final int VIRTUAL_NODES = 150;  // Virtual nodes per physical node
    private final SortedMap<Integer, Integer> ring = new TreeMap<>();  // Hash -> Node Index

    public void addNode(int nodeIndex, int numberOfNodes) {
        for (int i = 0; i < VIRTUAL_NODES; i++) {
            int hash = hash("node:" + nodeIndex + ":vnode:" + i);
            ring.put(hash, nodeIndex);
        }
    }

    public void removeNode(int nodeIndex) {
        for (int i = 0; i < VIRTUAL_NODES; i++) {
            int hash = hash("node:" + nodeIndex + ":vnode:" + i);
            ring.remove(hash);
        }
    }

    @Override
    public int getNodeIndex(String key, int numberOfNodes) {
        if (ring.isEmpty()) {
            throw new IllegalStateException("No nodes available in the ring");
        }
        int hash = hash(key);
        if (!ring.containsKey(hash)) {
            SortedMap<Integer, Integer> tailMap = ring.tailMap(hash);
            hash = tailMap.isEmpty() ? ring.firstKey() : tailMap.firstKey();
        }
        return ring.get(hash);
    }

    private int hash(String key) {
        return Math.abs(key.hashCode());
    }
}
