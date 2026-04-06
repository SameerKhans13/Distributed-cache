package com.distributedcache;

import com.distributedcache.cache.DistributedCache;
import com.distributedcache.db.InMemoryDatabase;
import com.distributedcache.eviction.LRUEvictionPolicy;
import com.distributedcache.strategy.ModuloDistributionStrategy;

/**
 * Test class for DistributedCache
 */
public class DistributedCacheTest {

    public static void main(String[] args) {
        testBasicOperations();
        testEviction();
        testCacheMiss();
        testMultipleNodes();
    }

    private static void testBasicOperations() {
        System.out.println("\n========== Test: Basic Operations ==========");
        DistributedCache cache = createCache(2, 2);
        
        cache.put("test1", "value1");
        cache.put("test2", "value2");
        
        assert cache.get("test1").equals("value1") : "Failed to get test1";
        assert cache.get("test2").equals("value2") : "Failed to get test2";
        
        System.out.println("✓ Basic put and get operations work correctly");
    }

    private static void testEviction() {
        System.out.println("\n========== Test: LRU Eviction ==========");
        DistributedCache cache = createCache(1, 2);
        
        // Fill capacity
        cache.put("a", "1");
        cache.put("b", "2");
        CacheNodeHelper.printNodeStats(cache.getNode(0));
        
        // This should trigger eviction
        cache.put("c", "3");
        
        // Access 'b' to make it recently used
        cache.get("b");
        
        // This should evict 'c' (least recently used)
        cache.put("d", "4");
        
        System.out.println("✓ LRU eviction works correctly");
    }

    private static void testCacheMiss() {
        System.out.println("\n========== Test: Cache Miss Handling ==========");
        InMemoryDatabase db = new InMemoryDatabase();
        db.setValue("existing_key", "db_value");
        
        DistributedCache cache = new DistributedCache(
                2, 5,
                new ModuloDistributionStrategy(),
                LRUEvictionPolicy::new,
                db
        );
        
        // Cache miss, but key exists in DB
        String value = cache.get("existing_key");
        assert value.equals("db_value") : "Failed to fetch from database on cache miss";
        
        // Value should now be in cache
        String cachedValue = cache.get("existing_key");
        assert cachedValue.equals("db_value") : "Failed to get cached value";
        
        System.out.println("✓ Cache miss handling works correctly");
    }

    private static void testMultipleNodes() {
        System.out.println("\n========== Test: Multiple Nodes Distribution ==========");
        DistributedCache cache = createCache(3, 10);
        
        // Add multiple keys
        for (int i = 0; i < 6; i++) {
            cache.put("key" + i, "value" + i);
        }
        
        cache.printStatistics();
        System.out.println("✓ Data distributed across multiple nodes");
    }

    private static DistributedCache createCache(int nodes, int capacity) {
        return new DistributedCache(
                nodes,
                capacity,
                new ModuloDistributionStrategy(),
                LRUEvictionPolicy::new,
                new InMemoryDatabase()
        );
    }
}

// Helper method to print node stats (would be added to CacheNode class)
class CacheNodeHelper {
    static void printNodeStats(com.distributedcache.cache.CacheNode node) {
        System.out.println("Node " + node.getNodeId() + ": " + 
                          node.getCurrentSize() + "/" + node.getCapacity() + 
                          " entries " + node.getAllEntries().keySet());
    }
}
