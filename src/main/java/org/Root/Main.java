package org.Root;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        System.out.println("=== OS Kernel Scheduling Simulation (RR → PRIORITY + MULTI-THREADING) ===");

        // Start with Round Robin first
        Scheduler scheduler = new Scheduler(
                2,
                Scheduler.Policy.ROUND_ROBIN
        );

        // Aging policy (only applied in PRIORITY mode)
        scheduler.setAgingPolicy(new ThresholdAgingPolicy(3, 2));

        CPU cpu = new CPU();
        Dispatcher dispatcher = new Dispatcher();

        // Create processes (pid, priority, burstTime)
        Process p1 = new Process(1, 1, 4);
        Process p2 = new Process(2, 4, 6);
        Process p3 = new Process(3, 8, 5);
        Process p4 = new Process(4, 6, 7);
        Process p5 = new Process(5, 2, 3);

        List<Process> allProcesses = Arrays.asList(p1, p2, p3, p4, p5);

        // Add all to scheduler
        for (Process p : allProcesses) scheduler.addProcess(p);

        // Thread-safe waiting list
        List<Process> waitingList = Collections.synchronizedList(new ArrayList<>());

        Thread schedulerThread = new Thread(
                new SchedulerThread(scheduler, dispatcher, cpu, waitingList, allProcesses),
                "SchedulerThread"
        );

        Thread stateManagerThread = new Thread(
                new StateManagerThread(scheduler, waitingList, allProcesses),
                "StateManagerThread"
        );

        schedulerThread.start();
        stateManagerThread.start();

        // Switch policy after a short time to demonstrate BOTH RR and PRIORITY
        new Thread(() -> {
            try {
                Thread.sleep(2500);
                System.out.println("\n[Main] Switching Policy: ROUND_ROBIN → PRIORITY\n");
                scheduler.setPolicy(Scheduler.Policy.PRIORITY);
            } catch (InterruptedException ignored) {}
        }, "PolicySwitcher").start();
    }
}
