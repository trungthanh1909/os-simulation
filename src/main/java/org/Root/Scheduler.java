package org.Root;

public class Scheduler {
    private final ReadyQueue readyQueue = new ReadyQueue();
    private final int timeQuantum;

    public enum Policy { ROUND_ROBIN, PRIORITY }

    private Policy policy;
    private AgingPolicy agingPolicy;

    public void setAgingPolicy(AgingPolicy policy) {
        this.agingPolicy = policy;
    }

    public synchronized void applyAging(int currentTick) {
        if (policy == Policy.PRIORITY && agingPolicy != null) {
            agingPolicy.apply(readyQueue, currentTick);
        }
    }

    public Scheduler(int quantum) {
        this(quantum, Policy.ROUND_ROBIN);
    }

    public Scheduler(int quantum, Policy initialPolicy) {
        this.timeQuantum = quantum;
        this.policy = initialPolicy;
    }

    public synchronized void setPolicy(Policy newPolicy) {
        if (newPolicy == null || newPolicy == this.policy) return;

        if (newPolicy == Policy.PRIORITY) {
            while (!readyQueue.isRREmpty()) {
                Process p = readyQueue.getNextRR();
                readyQueue.addPriority(p);
            }
        } else {
            while (!readyQueue.isPriorityEmpty()) {
                Process p = readyQueue.getNextPriority();
                readyQueue.addRR(p);
            }
        }
        this.policy = newPolicy;
    }

    public synchronized Policy getPolicy() {
        return this.policy;
    }

    public synchronized void addProcess(Process p) {
        if (p == null) return;

        // Safety guards
        if (p.getState() == ProcessState.TERMINATED || p.getState() == ProcessState.WAITING) return;

        if (policy == Policy.PRIORITY) readyQueue.addPriority(p);
        else readyQueue.addRR(p);
    }

    public synchronized Process getNextProcess() {
        if (policy == Policy.PRIORITY) return readyQueue.getNextPriority();
        else return readyQueue.getNextRR();
    }

    public int getTimeQuantum() {
        return timeQuantum;
    }

    public synchronized boolean isEmpty() {
        if (policy == Policy.PRIORITY) return readyQueue.isPriorityEmpty();
        else return readyQueue.isRREmpty();
    }
}
