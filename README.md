# CS4448 - OPERATING SYSTEM KERNEL SIMULATION

**Instructor:** Assoc. Prof. Dr. Alberto Arteta  
**Course:** CS4448 - Operating System  
**Group:** 1  
**Semester:** Spring 2026

---

## 👥 Group Members

| Student Name | Student ID |
| :--- | :--- |
| **Nguyen Tran Trung Thanh** | 1684148 |
| **Nguyen Manh Phuc** | 1684142 |

---

## 📘 1. Project Overview

This project implements a simulation of an Operating System Kernel's basic operations using Java. The simulation focuses on process execution, state transitions, and scheduling algorithms within a multithreaded environment.

### Key Features
1. **Process Life Cycle:** Simulates states `NEW`, `READY`, `RUNNING`, `WAITING` (I/O), and `TERMINATED`.
2. **Scheduling Algorithms:**
    - **Round Robin (RR):** Time-sliced preemption (default quantum = 2 ticks).
    - **Priority Scheduling:** Non-preemptive scheduling based on priority values (smaller number = higher priority).
    - **Aging Policy:** Boosts priority for long-waiting processes to reduce starvation.
3. **Multithreading Architecture:**
    - **Thread 1 (`SchedulerThread`):** Selects processes from the Ready Queue, dispatches to CPU, and executes them.
    - **Thread 2 (`StateManagerThread`):** Runs concurrently to simulate I/O completion and returns processes from `WAITING` to `READY`.
4. **Solaris Execution Model:** A theoretical description of Solaris process/thread execution on multicore systems is included in the PDF report.

---

## 📂 2. Folder Structure

Please ensure the submission folder is organized as follows:

```text
Group1_OS_Project/
│
├── README.md
│
├── Report/
│   └── Group1_OS_Project_Report.pdf
│
└── SourceCode/
    └── org/
        └── Root/
            ├── Main.java
            ├── CPU.java
            ├── Scheduler.java
            ├── Dispatcher.java
            ├── Process.java
            ├── ProcessState.java
            ├── ReadyQueue.java
            ├── SchedulerThread.java
            ├── StateManagerThread.java
            ├── AgingPolicy.java
            └── ThresholdAgingPolicy.java
```
## ⚙️ 3. Prerequisites

* **Java Development Kit (JDK):** Version 8 or higher.
* **Terminal** or **Command Prompt**.

---

## 🚀 4. How to Compile and Run

> **IMPORTANT:** The source code uses package `org.Root`. You must run these commands from the `SourceCode` directory (the parent folder of `org/`) to avoid "Class Not Found" errors.

### Step 1: Open Terminal
Open your terminal or command prompt.

### Step 2: Navigate to the Source Folder
```bash
cd path/to/Group1_OS_Project/SourceCode
```

### Step 3: Compile
```bash
javac org/Root/*.java
```

### Step 4: Run
```bash
java org.Root.Main
```

## 📊 5. Expected Output
When the program runs, you will see console logs demonstrating:
- **Round Robin scheduling** (`RUNNING` -> `READY`)
- **I/O blocking and recovery** (`RUNNING` -> `WAITING` and `WAITING` -> `READY`).
- **Concurrent execution of** `SchedulerThread` and `StateManagerThread`
- **Policy switching** from Round Robin to Priority scheduling.
- **Clean termination** when all processes finish.

```plantuml
=== OS Kernel Scheduling Simulation (RR -> PRIORITY + MULTI-THREADING) ===
[Dispatcher] Process 1 READY -> RUNNING
[SchedulerThread] Process 1 RUNNING -> READY
...
[SchedulerThread] Process 3 RUNNING -> WAITING (I/O)
[StateManagerThread] Process 3 WAITING -> READY
...
[Main] Switching Policy: ROUND_ROBIN -> PRIORITY
...
[SchedulerThread] All processes finished. Stopping simulation.
```

## ✅ 6. Implementation Checklist (Requirement Mapping)
- [x] Dispatching, scheduling, transitioning (`Scheduler`, `Dispatcher`, `CPU`)
- [x] Round Robin and Priority scheduling (both implemented and demonstrated).
- [x] Process status changes logged (`ProcessState` + console trace).
- [x] Two concurrent threads (`SchedulerThread` and `StateManagerThread`).
- [x] Solaris description included in the PDF report.
- [x] Class diagram included in the PDF report.
- [x] High-level programming language (Java).

## 📝 7. Notes for the Grader
- **Dynamic Policy Switching:** The simulation starts with Round Robin. After ~2.5 seconds, the program switches to Priority scheduling to demonstrate both policies in a single run.
- **Starvation Prevention:** An aging mechanism (`ThresholdAgingPolicy`) boosts the priority of long-waiting processes in the Priority Queue.