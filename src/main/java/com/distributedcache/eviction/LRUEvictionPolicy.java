package com.distributedcache.eviction;

import java.util.HashMap;
import java.util.Map;

/**
 * LRU (Least Recently Used) Eviction Policy implementation.
 * 
 * Uses a doubly-linked list to track access order.
 * Most recently used items are moved to the front.
 * When eviction is needed, the least recently used item (at the back) is removed.
 * 
 * Time Complexity: O(1) for all operations
 * Space Complexity: O(n) where n is number of keys
 */
public class LRUEvictionPolicy implements EvictionPolicy {
    
    private static class Node {
        String key;
        Node prev;
        Node next;

        Node(String key) {
            this.key = key;
        }
    }

    private final Node head;  // Dummy head node
    private final Node tail;  // Dummy tail node
    private final Map<String, Node> keyNodeMap;  // For O(1) access to nodes

    public LRUEvictionPolicy() {
        this.head = new Node(null);
        this.tail = new Node(null);
        this.head.next = this.tail;
        this.tail.prev = this.head;
        this.keyNodeMap = new HashMap<>();
    }

    @Override
    public void recordAccess(String key) {
        if (keyNodeMap.containsKey(key)) {
            // Remove existing node
            removeNode(keyNodeMap.get(key));
        }
        // Create new node and add to front (most recently used)
        Node newNode = new Node(key);
        addToFront(newNode);
        keyNodeMap.put(key, newNode);
    }

    @Override
    public String getKeyToEvict() {
        if (keyNodeMap.isEmpty()) {
            return null;
        }
        // Return the least recently used (at the back, before tail)
        return tail.prev.key;
    }

    @Override
    public void remove(String key) {
        if (keyNodeMap.containsKey(key)) {
            Node node = keyNodeMap.get(key);
            removeNode(node);
            keyNodeMap.remove(key);
        }
    }

    @Override
    public void clear() {
        keyNodeMap.clear();
        head.next = tail;
        tail.prev = head;
    }

    private void addToFront(Node node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    private void removeNode(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }
}
