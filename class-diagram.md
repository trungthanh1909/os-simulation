# Class Diagram

```mermaid
classDiagram
    class Main { +main(args) }
    class Process {
        -int pid
        -int priority
        -int remainingTime
        -ProcessState state
        +execute(int quantum)
        +executeToCompletion()
    }
    class ProcessState {
        <<enumeration>>
        NEW
        READY
        RUNNING
        WAITING
        TERMINATED
    }
    class CPU {
        -Process current
        +assignProcess(Process p)
        +execute(policy, quantum, waitingList) Process
        +isIdle() boolean
    }
    class Scheduler {
        -ReadyQueue readyQueue
        -Policy policy
        +addProcess(Process p)
        +getNextProcess() Process
        +applyAging(int tick)
        +setPolicy(Policy p)
    }
    class ReadyQueue {
        -Queue rrQueue
        -PriorityQueue priorityQueue
        +addRR(Process p)
        +addPriority(Process p)
    }
    class Dispatcher { +dispatch(Process p, CPU cpu) }
    class SchedulerThread { +run() }
    class StateManagerThread { +run() }
    class AgingPolicy {
        <<interface>>
        +apply(ReadyQueue q, int tick)
    }
    class ThresholdAgingPolicy { +apply(ReadyQueue q, int tick) }

    AgingPolicy <|.. ThresholdAgingPolicy
    Main --> Scheduler : creates
    Main --> CPU : creates
    Main --> Dispatcher : creates
    Main ..> SchedulerThread : starts
    Main ..> StateManagerThread : starts
    SchedulerThread --> Scheduler : uses
    SchedulerThread --> Dispatcher : uses
    SchedulerThread --> CPU : uses
    StateManagerThread --> Scheduler : adds back
    Scheduler *-- ReadyQueue
    ReadyQueue o-- Process
    CPU --> Process : executes
    Process *-- ProcessState
