package org.Root;

import java.util.List;

public class SchedulerThread implements Runnable {

    private final Scheduler scheduler;
    private final Dispatcher dispatcher;
    private final CPU cpu;
    private final List<Process> waitingList;
    private final List<Process> allProcesses;

    private int tick = 0;

    public SchedulerThread(Scheduler s, Dispatcher d, CPU c,
                           List<Process> waitingList, List<Process> allProcesses) {
        this.scheduler = s;
        this.dispatcher = d;
        this.cpu = c;
        this.waitingList = waitingList;
        this.allProcesses = allProcesses;
    }

    @Override
    public void run() {
        while (true) {
            tick++;

            // Aging only meaningful in PRIORITY mode
            scheduler.applyAging(tick);

            // Stop condition: all terminated AND nothing waiting AND scheduler empty AND CPU idle
            if (allTerminated() && isWaitingEmpty() && scheduler.isEmpty() && cpu.isIdle()) {
                System.out.println("[SchedulerThread] All processes finished. Stopping simulation.");
                break;
            }

            Process p = scheduler.getNextProcess();
            if (p == null) {
                sleep(200);
                continue;
            }

            // If somehow a non-ready process is returned, skip safely
            if (p.getState() == ProcessState.WAITING || p.getState() == ProcessState.TERMINATED) {
                sleep(100);
                continue;
            }

            dispatcher.dispatch(p, cpu);

            Process result = cpu.execute(scheduler.getPolicy(), scheduler.getTimeQuantum(), waitingList);

            // Re-queue only if it ended up READY
            if (result != null && result.getState() == ProcessState.READY) {
                scheduler.addProcess(result);
            }

            sleep(250);
        }
    }

    private boolean allTerminated() {
        for (Process p : allProcesses) {
            if (p.getState() != ProcessState.TERMINATED) return false;
        }
        return true;
    }

    private boolean isWaitingEmpty() {
        synchronized (waitingList) {
            return waitingList.isEmpty();
        }
    }

    private void sleep(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
