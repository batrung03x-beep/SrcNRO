package managers;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */


import utils.Functions;
import utils.Util;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;
import server.Maintenance;
import system.Shenron;

public class ShenronManager implements Runnable {

    private static final ShenronManager instance = new ShenronManager();
    private long lastUpdate;
    private final List<Shenron> list = new CopyOnWriteArrayList<>();

    public static ShenronManager gI() {
        return instance;
    }

    @Override
    public void run() {
        while (!Maintenance.isRunning) {
            try {
                long start = System.currentTimeMillis();
                update();
                long timeUpdate = System.currentTimeMillis() - start;
                Functions.sleep(Math.max(1000 - timeUpdate, 10));
            } catch (Exception ex) {
            }
        }
    }

    public void update() {
        if (Util.canDoWithTime(lastUpdate, 1000)) {
            lastUpdate = System.currentTimeMillis();
            for (Shenron se : list) {
                try {
                    se.update();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public boolean hasDragon(long playerId) {
        for (Shenron dragon : list) {
            if (dragon.playerId == playerId) {
                return true;
            }
        }
        return false;
    }

    public void add(Shenron se) {
        list.add(se);
    }

    public void remove(Shenron se) {
        list.remove(se);
    }

}
