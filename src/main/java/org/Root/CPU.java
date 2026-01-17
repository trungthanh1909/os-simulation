package org.Root;

import java.util.List;

public class CPU {
    private Process current;

    public synchronized void assignProcess(Process p) {
        current = p;
        p.setState(ProcessState.RUNNING);
    }

    public synchronized Process execute(Scheduler.Policy policy, int quantum, List<Process> waitingList) {
        if (current == null) return null;

        // Run CPU burst depending on policy
        if (policy == Scheduler.Policy.PRIORITY) {
            // Non-preemptive priority: run to completion
            current.executeToCompletion();
        } else {
            // Round robin: run time slice
            current.execute(quantum);
        }

        Process result = current;

        if (result.isFinished()) {
            System.out.println("[" + Thread.currentThread().getName() + "] Process "
                    + result.getPid() + " RUNNING → TERMINATED");
            result.setState(ProcessState.TERMINATED);
        } else {
            // Only RR should frequently block / yield; but we can allow I/O in both (optional).
            // IMPORTANT: block only while RUNNING, and put into waitingList.
            boolean requestIO = Math.random() < 0.25; // 25% chance to block for I/O
            if (requestIO) {
                System.out.println("[" + Thread.currentThread().getName() + "] Process "
                        + result.getPid() + " RUNNING → WAITING (I/O)");
                result.setState(ProcessState.WAITING);
                synchronized (waitingList) {
                    waitingList.add(result);
                }
            } else {
                System.out.println("[" + Thread.currentThread().getName() + "] Process "
                        + result.getPid() + " RUNNING → READY");
                result.setState(ProcessState.READY);
            }
        }

        current = null;
        return result;
    }

    public synchronized boolean isIdle() {
        return current == null;
    }
}
