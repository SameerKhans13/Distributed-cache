package com.distributedcache;

import com.distributedcache.cache.DistributedCache;
import com.distributedcache.db.InMemoryDatabase;
import com.distributedcache.eviction.LRUEvictionPolicy;
import com.distributedcache.strategy.ModuloDistributionStrategy;

/**
 * Demo application showing how to use the DistributedCache
 */
public class DistributedCacheDemo {

    public static void main(String[] args) {
        System.out.println("========== Distributed Cache Demo ==========\n");

        // Initialize components
        int numberOfNodes = 3;
        int nodeCapacity = 4;
        
        DistributedCache cache = new DistributedCache(
                numberOfNodes,
                nodeCapacity,
                new ModuloDistributionStrategy(),
                LRUEvictionPolicy::new,
                new InMemoryDatabase()
        );

        System.out.println("\n--- Test 1: Basic Put and Get ----------");
        cache.put("user:1", "Alice");
        cache.put("user:2", "Bob");
        cache.put("user:3", "Charlie");
        
        System.out.println("\nGetting values:");
        System.out.println("user:1 = " + cache.get("user:1"));
        System.out.println("user:2 = " + cache.get("user:2"));
        System.out.println("user:3 = " + cache.get("user:3"));

        cache.printStatistics();

        System.out.println("--- Test 2: Cache Miss Handling -------");
        // Getting a key that hasn't been put yet (cache miss)
        String result = cache.get("user:10");
        System.out.println("user:10 = " + result + " (not in cache or DB)");

        System.out.println("\n--- Test 3: LRU Eviction Policy -------");
        System.out.println("Filling cache beyond capacity to trigger eviction...");
        
        // Fill up node 0 (keys that hash to node 0)
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");
        cache.put("key4", "value4");
        cache.put("key5", "value5");  // This might trigger eviction
        
        cache.printStatistics();

        System.out.println("--- Test 4: Cache Hits vs Misses -------");
        System.out.println("Accessing key1 (should be in cache):");
        System.out.println("key1 = " + cache.get("key1"));
        
        System.out.println("\nAccessing recently accessed key:");
        System.out.println("key1 = " + cache.get("key1"));  // Recent access updates LRU

        cache.printStatistics();

        System.out.println("--- Test 5: Data Distribution -------");
        System.out.println("Verifying data is distributed across nodes:");
        for (int i = 0; i < numberOfNodes; i++) {
            System.out.println("Node " + i + ": " + cache.getNode(i).getAllEntries().keySet());
        }

        System.out.println("\n========== Demo Complete ==========");
    }
}
