package managers.boss;

import boss.Boss;
import map.Zone;
import utils.Logger;

/** Serializes roster changes with this event's update thread. */
public abstract class SeasonalBossManager extends BossManager {

    private boolean active;

    public synchronized void startSeason(Runnable spawn) {
        if (active) {
            return;
        }
        active = true;
        try {
            spawn.run();
        } catch (RuntimeException e) {
            stopSeason();
            throw e;
        }
    }

    @Override
    public synchronized void addBoss(Boss boss) {
        if (!active) {
            throw new IllegalStateException("Sự kiện của boss chưa được kích hoạt");
        }
        super.addBoss(boss);
    }

    @Override
    protected synchronized void updateBosses() {
        if (active) {
            super.updateBosses();
        }
    }

    public synchronized void stopSeason() {
        active = false;
        for (Boss boss : bosses) {
            synchronized (boss) {
                Zone zone = boss.zone;
                if (zone == null) {
                    continue;
                }
                try {
                    boss.leaveMapNew();
                    boss.leaveMap();
                } catch (RuntimeException e) {
                    Logger.logException(SeasonalBossManager.class, e);
                } finally {
                    if (boss.zone != null) {
                        zone.removePlayer(boss);
                        boss.zone = null;
                    }
                }
            }
        }
        bosses.clear();
    }
}
