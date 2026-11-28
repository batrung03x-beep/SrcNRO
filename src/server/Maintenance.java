/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */
package server;

import managers.boss.BossManager;
import services.Service;
import utils.Logger;

public class Maintenance extends Thread {

    public static boolean isRunning = false;
    public static boolean justFinishedMaintenance = false;
    private static Maintenance i;
    private int time;

    private Maintenance() {}

    public static Maintenance gI() {
        if (i == null) {
            i = new Maintenance();
        }
        return i;
    }

    public void start(int min) {
        if (!isRunning) {
            isRunning = true;
            this.time = Math.max(min, 1) * 60;
            new Thread(this, "Thread Bảo Trì").start();
        }
    }

    public void startImmediately() {
        if (!isRunning) {
            isRunning = true;
            Logger.log(Logger.YELLOW, "BEGIN MAINTENANCE\n");
            ServerManager.gI().close();
        }
    }

    @Override
    public void run() {
        while (this.time > 0) {
            if (this.time == 60) {
                Service.gI().sendThongBaoAllPlayer("Hệ thống sẽ bảo trì sau 1 phút nữa hãy thoát game ngay để tránh mất mát vật phẩm.");
                sleepMillis(1000);
                this.time--;
            } else if (this.time < 60) {
                Service.gI().sendThongBaoAllPlayer("Hệ thống sẽ bảo trì sau " + time + " giây nữa.");
                sleepMillis(1000);
                this.time--;
            } else if (this.time % 60 == 0 && (this.time / 60) <= 5) {
                Service.gI().sendThongBaoAllPlayer("Hệ thống sẽ bảo trì sau " + (this.time / 60) + " phút nữa.");
                sleepMillis(60 * 1000);
                this.time -= 60;
            } else if (this.time % 300 == 0 && this.time > 300) {
                Service.gI().sendThongBaoAllPlayer("Hệ thống sẽ bảo trì sau " + (this.time / 60) + " phút nữa.");
                sleepMillis(60 * 1000);
                this.time -= 60;
            } else {
                sleepMillis(1000);
                this.time--;
            }
        }
        Logger.log(Logger.YELLOW, "BEGIN MAINTENANCE\n");
        ServerManager.gI().close();
    }

    public static boolean isRun() {
        return isRunning;
    }
    
    public void stopMaintenance() {
        if (isRunning) {
            isRunning = false;
            justFinishedMaintenance = true;
            Logger.log(Logger.GREEN, "MAINTENANCE ENDED\n");
        }
    }
    

    private void sleepMillis(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
