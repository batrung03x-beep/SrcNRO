package managers;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */


import utils.Functions;
import utils.Util;

import java.util.ArrayList;
import java.util.List;
import server.Maintenance;
import system.Shenron;

public class ShenronManager implements Runnable {

    private static ShenronManager instance;
    private long lastUpdate;
    private static final List<Shenron> list = new ArrayList<>();

    ;

    public static ShenronManager gI() {
        if (instance == null) {
            instance = new ShenronManager();
        }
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
            List<Shenron> listCopy = new ArrayList<>(list);

            for (Shenron se : listCopy) {
                try {
                    se.update();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            listCopy.clear();
        }
    }

    public void add(Shenron se) {
        list.add(se);
    }

    public void remove(Shenron se) {
        list.remove(se);
    }

}
