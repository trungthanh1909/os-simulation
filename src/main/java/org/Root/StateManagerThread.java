package org.Root;

import java.util.Iterator;
import java.util.List;

public class StateManagerThread implements Runnable {

    private final Scheduler scheduler;
    private final List<Process> waitingList;
    private final List<Process> allProcesses;

    public StateManagerThread(Scheduler s, List<Process> w, List<Process> allProcesses) {
        this.scheduler = s;
        this.waitingList = w;
        this.allProcesses = allProcesses;
    }

    @Override
    public void run() {
        while (true) {
            // Stop if all processes terminated AND nothing waiting
            if (allTerminated()) {
                synchronized (waitingList) {
                    if (waitingList.isEmpty()) {
                        System.out.println("[StateManagerThread] No waiting processes. Stopping.");
                        break;
                    }
                }
            }

            synchronized (waitingList) {
                Iterator<Process> iterator = waitingList.iterator();
                while (iterator.hasNext()) {
                    Process p = iterator.next();
                    if (p.ioCompleted()) {
                        p.setState(ProcessState.READY);
                        scheduler.addProcess(p);

                        System.out.println("[StateManagerThread] Process "
                                + p.getPid() + " WAITING → READY");

                        // IMPORTANT: remove from waiting list once handled
                        iterator.remove();
                    }
                }
            }

            try { Thread.sleep(400); } catch (InterruptedException ignored) {}
        }
    }

    private boolean allTerminated() {
        for (Process p : allProcesses) {
            if (p.getState() != ProcessState.TERMINATED) return false;
        }
        return true;
    }
}
