# Distributed Cache - UML Diagram

## Class Diagram

```mermaid
classDiagram
    class DistributedCache {
        -nodes: List~CacheNode~
        -distributionStrategy: DistributionStrategy
        -database: Database
        -nodeCount: int
        +get(key: String): String
        +put(key: String, value: String): void
        +printStatistics(): void
        +getNode(nodeIndex: int): CacheNode
        +EvictionPolicyFactory: interface
    }

    class CacheNode {
        -nodeId: int
        -capacity: int
        -currentSize: int
        -store: Map~String, CacheEntry~
        -evictionPolicy: EvictionPolicy
        +get(key: String): String
        +put(key: String, value: String): void
        +containsKey(key: String): boolean
        +getCurrentSize(): int
        +getCapacity(): int
        +getNodeId(): int
        +getAllEntries(): Map
        -evictOne(): void
    }

    class CacheEntry {
        -key: String
        -value: String
        -timestamp: long
        +getKey(): String
        +getValue(): String
        +getTimestamp(): long
    }

    class EvictionPolicy {
        <<interface>>
        +recordAccess(key: String): void
        +getKeyToEvict(): String
        +remove(key: String): void
        +clear(): void
    }

    class LRUEvictionPolicy {
        -head: Node
        -tail: Node
        -keyNodeMap: Map~String, Node~
        +recordAccess(key: String): void
        +getKeyToEvict(): String
        +remove(key: String): void
        +clear(): void
        -addToFront(node: Node): void
        -removeNode(node: Node): void
    }

    class DistributionStrategy {
        <<interface>>
        +getNodeIndex(key: String, numberOfNodes: int): int
    }

    class ModuloDistributionStrategy {
        +getNodeIndex(key: String, numberOfNodes: int): int
    }

    class ConsistentHashDistributionStrategy {
        -ring: SortedMap~Integer, Integer~
        -VIRTUAL_NODES: int
        +getNodeIndex(key: String, numberOfNodes: int): int
        +addNode(nodeIndex: int, numberOfNodes: int): void
        +removeNode(nodeIndex: int): void
        -hash(key: String): int
    }

    class Database {
        <<interface>>
        +getValue(key: String): String
        +setValue(key: String, value: String): void
    }

    class InMemoryDatabase {
        -store: Map~String, String~
        +getValue(key: String): String
        +setValue(key: String, value: String): void
    }

    %% Relationships
    DistributedCache --> CacheNode : has many
    DistributedCache --> DistributionStrategy : uses
    DistributedCache --> Database : uses
    
    CacheNode --> CacheEntry : stores
    CacheNode --> EvictionPolicy : uses
    
    LRUEvictionPolicy --|> EvictionPolicy : implements
    
    ModuloDistributionStrategy --|> DistributionStrategy : implements
    ConsistentHashDistributionStrategy --|> DistributionStrategy : implements
    
    InMemoryDatabase --|> Database : implements
```

## Sequence Diagrams

### GET Operation (Cache Hit)

```mermaid
sequenceDiagram
    actor Client
    participant DC as DistributedCache
    participant DS as DistributionStrategy
    participant CN as CacheNode
    participant EP as EvictionPolicy

    Client->>DC: get(key)
    DC->>DS: getNodeIndex(key, nodeCount)
    DS-->>DC: nodeIndex
    DC->>CN: get(key)
    CN->>CN: store.containsKey(key)
    alt Cache Hit
        CN->>EP: recordAccess(key)
        EP-->>CN: void
        CN-->>DC: value
        DC-->>Client: value
    end
```

### GET Operation (Cache Miss)

```mermaid
sequenceDiagram
    actor Client
    participant DC as DistributedCache
    participant DS as DistributionStrategy
    participant CN as CacheNode
    participant DB as Database
    participant EP as EvictionPolicy

    Client->>DC: get(key)
    DC->>DS: getNodeIndex(key, nodeCount)
    DS-->>DC: nodeIndex
    DC->>CN: get(key)
    CN->>CN: store.containsKey(key)
    alt Cache Miss
        CN-->>DC: null
        DC->>DB: getValue(key)
        DB-->>DC: value
        DC->>CN: put(key, value)
        CN->>CN: Check capacity
        alt At Capacity
            CN->>EP: getKeyToEvict()
            EP-->>CN: lruKey
            CN->>CN: Remove lruKey
            CN->>EP: remove(lruKey)
        end
        CN->>EP: recordAccess(key)
        CN->>CN: store.put(key, value)
        CN-->>DC: void
        DC-->>Client: value
    end
```

### PUT Operation

```mermaid
sequenceDiagram
    actor Client
    participant DC as DistributedCache
    participant DS as DistributionStrategy
    participant CN as CacheNode
    participant DB as Database
    participant EP as EvictionPolicy

    Client->>DC: put(key, value)
    DC->>DS: getNodeIndex(key, nodeCount)
    DS-->>DC: nodeIndex
    DC->>CN: put(key, value)
    alt Key Exists
        CN->>CN: Remove existing
        CN->>EP: remove(key)
    end
    alt At Capacity
        CN->>EP: getKeyToEvict()
        EP-->>CN: lruKey
        CN->>CN: Remove lruKey
        CN->>EP: remove(lruKey)
    end
    CN->>EP: recordAccess(key)
    CN->>CN: store.put(key, value)
    CN-->>DC: void
    DC->>DB: setValue(key, value)
    DB-->>DC: void
    DC-->>Client: void
```

### LRU Eviction Process

```mermaid
sequenceDiagram
    participant CN as CacheNode
    participant EP as LRUEvictionPolicy
    participant LL as DoublyLinkedList

    Note over CN,LL: New Put with Capacity Check
    
    CN->>EP: recordAccess(newKey)
    EP->>LL: Create Node
    LL->>LL: moveToFront()
    
    alt Size > Capacity
        CN->>EP: getKeyToEvict()
        EP->>LL: return tail.prev.key
        LL-->>EP: lruKey
        EP-->>CN: lruKey
        CN->>CN: store.remove(lruKey)
        CN->>EP: remove(lruKey)
        EP->>LL: unlinkNode()
    end
    
    CN->>CN: store.put(key, value)
```

## State Diagram - Cache Node Lifecycle

```mermaid
stateDiagram-v2
    [*] --> Empty: Create CacheNode
    
    Empty --> Partial: put(key, value)
    Partial --> Partial: put/get operations
    Partial --> Full: reach capacity
    
    Full --> Full: get/put with eviction
    Full --> Partial: manual remove
    
    Partial --> Empty: clear all
    Full --> Empty: clear all
    
    Empty --> [*]: Destroy
```

## Component Architecture Diagram

```mermaid
graph TB
    subgraph Client["Client Layer"]
        APP["Application"]
    end
    
    subgraph Cache["Cache Layer"]
        DC["DistributedCache<br/>(Coordinator)"]
        DST["DistributionStrategy<br/>(Router)"]
        CN1["CacheNode 1"]
        CN2["CacheNode 2"]
        CN3["CacheNode N"]
    end
    
    subgraph Eviction["Eviction Policy Layer"]
        LRU1["LRU Policy 1"]
        LRU2["LRU Policy 2"]
        LRUN["LRU Policy N"]
    end
    
    subgraph Persistence["Persistence Layer"]
        DB["Database"]
    end
    
    APP -->|get/put| DC
    DC -->|route key| DST
    DST -->|node index| CN1
    DST -->|node index| CN2
    DST -->|node index| CN3
    
    CN1 -.->|track access| LRU1
    CN2 -.->|track access| LRU2
    CN3 -.->|track access| LRUN
    
    DC -->|cache miss| DB
    DC -->|write| DB
    
    style DC fill:#4A90E2
    style DST fill:#7ED321
    style CN1 fill:#F5A623
    style CN2 fill:#F5A623
    style CN3 fill:#F5A623
    style LRU1 fill:#BD10E0
    style LRU2 fill:#BD10E0
    style LRUN fill:#BD10E0
    style DB fill:#50E3C2
```

## Data Flow Diagram

```mermaid
graph LR
    A["User Request<br/>get/put"] -->|1. Route| B["Select Node<br/>via Strategy"]
    B -->|2. Check| C{"Key in<br/>Node?"}
    C -->|YES| D["Cache Hit<br/>Return Value"]
    D -->|Record Access| E["Update<br/>LRU Tracking"]
    C -->|NO| F{"At<br/>Capacity?"}
    F -->|YES| G["Evict LRU<br/>Item"]
    F -->|NO| H["Store Value<br/>in Node"]
    G --> H
    H --> I["Cache Miss<br/>Fetch from DB"]
    I -->|Store| J["Cache Entry<br/>for Future"]
    E --> K["Response<br/>to User"]
    J --> K
```

---

## Architecture Key Points

### 1. **Separation of Concerns**
- **DistributedCache**: Orchestration and routing
- **CacheNode**: Local storage and capacity management
- **EvictionPolicy**: Removal strategy logic
- **DistributionStrategy**: Key-to-node mapping logic
- **Database**: Persistence layer

### 2. **Data Distribution**
```
Input Key → Hash Function → DistributionStrategy → Node Index
```

### 3. **Eviction Workflow**
```
Node Capacity Exceeded → getKeyToEvict() → remove() → evict
```

### 4. **Scalability Path**
```
Add Node → Update numberOfNodes → Strategy recalculates routing
(With Consistent Hashing: ~N^-1 keys remapped)
```

---

## Design Metrics

| Metric | Value | Notes |
|--------|-------|-------|
| **Classes** | 9 | Core + implementations |
| **Interfaces** | 3 | EvictionPolicy, DistributionStrategy, Database |
| **Time Complexity (get)** | O(1) | Hash + LRU access |
| **Time Complexity (put)** | O(1) | Hash + eviction |
| **Space per Node** | O(capacity) | Linear with node capacity |
| **Cyclomatic Complexity** | Low | Clear separation of concerns |
