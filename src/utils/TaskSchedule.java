/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utils;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 *
 * @author Nông Tiến Nghị
 * Zalo: 0818982246
 */
public class TaskSchedule {
    private static final ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);
    private static final TaskSchedule instance = new TaskSchedule();

    public static TaskSchedule gI() { return instance; }

    public void schedule(Runnable task, long delayMillis) {
        executor.schedule(task, delayMillis, TimeUnit.MILLISECONDS);
    }

    public void scheduleAtFixedRate(Runnable task, long initialDelayMillis, long periodMillis) {
        executor.scheduleAtFixedRate(task, initialDelayMillis, periodMillis, TimeUnit.MILLISECONDS);
    }
}
