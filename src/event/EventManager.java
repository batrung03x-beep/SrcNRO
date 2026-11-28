package event;

import boss.BossID;
import consts.ConstEvent;
import managers.boss.BossManager;
import managers.boss.ChristmasEventManager;
import managers.boss.HalloweenEventManager;
import managers.boss.HungVuongEventManager;
import managers.boss.LunarNewYearEventManager;
import managers.boss.SeasonalBossManager;
import managers.boss.TrungThuEventManager;
import server.Manager;
import utils.Logger;

public class EventManager {
    private static final EventManager instance = new EventManager();
    private boolean initialized;
    private SeasonalBossManager activeBosses;

    public enum Mode {
        OFF(ConstEvent.KHONG_CO_SU_KIEN, "Tắt"),
        HALLOWEEN(ConstEvent.SU_KIEN_HALLOWEEN, "Halloween"),
        CHRISTMAS(ConstEvent.SU_KIEN_NOEL, "Noel"),
        TET(ConstEvent.SU_KIEN_TET, "Tết"),
        HUNG_VUONG(ConstEvent.SU_KIEN_HUNG_VUONG, "Giỗ Tổ Hùng Vương"),
        TRUNG_THU(ConstEvent.SU_KIEN_TRUNG_THU, "Trung Thu"),
        WOMENS_DAY(ConstEvent.SU_KIEN_8_3, "Quốc tế Phụ nữ 8/3");

        public final int id;
        private final String name;

        Mode(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public static Mode fromId(int id) {
            for (Mode mode : values()) {
                if (mode.id == id) {
                    return mode;
                }
            }
            throw new IllegalArgumentException("ID sự kiện chưa được triển khai: " + id);
        }

        @Override
        public String toString() {
            return id + " - " + name;
        }
    }

    public static EventManager gI() {
        return instance;
    }

    public synchronized void init() {
        if (initialized) {
            return;
        }
        Mode mode;
        try {
            mode = Mode.fromId(Manager.EVENT_SEVER);
        } catch (IllegalArgumentException e) {
            Logger.error(e.getMessage() + "\n");
            mode = Mode.OFF;
        }
        activate(mode);
        Manager.EVENT_SEVER = mode.id;
        initialized = true;
    }

    public synchronized void setEvent(int id) {
        Mode mode = Mode.fromId(id);
        int previous = Manager.EVENT_SEVER;
        if (initialized && id != previous) {
            activate(mode);
        }
        Manager.EVENT_SEVER = id;
        if (initialized && id != previous &&
                (id == ConstEvent.SU_KIEN_HUNG_VUONG || previous == ConstEvent.SU_KIEN_HUNG_VUONG)) {
            services.map.NpcManager.refreshHungVuongVisibility();
        }
    }

    private void activate(Mode mode) {
        SeasonalBossManager next = switch (mode) {
            case HALLOWEEN -> start(HalloweenEventManager.gI(), new Halloween()::init);
            case CHRISTMAS -> start(ChristmasEventManager.gI(), () -> spawn(BossID.ONG_GIA_NOEL));
            case TET -> start(LunarNewYearEventManager.gI(), () -> spawn(BossID.LAN_CON));
            // Both partners are registered by the parent boss constructor.
            case HUNG_VUONG -> start(HungVuongEventManager.gI(), () -> spawn(BossID.THUY_TINH));
            case TRUNG_THU -> start(TrungThuEventManager.gI(), () -> {
                spawn(BossID.NGUYETTHAN);
                spawn(BossID.KHIDOT);
            });
            case OFF, WOMENS_DAY -> null;
        };
        if (activeBosses != null && activeBosses != next) {
            activeBosses.stopSeason();
        }
        activeBosses = next;
    }

    private SeasonalBossManager start(SeasonalBossManager manager, Runnable spawn) {
        manager.startSeason(spawn);
        return manager;
    }

    private void spawn(int id) {
        if (BossManager.gI().createBoss(id) == null) {
            throw new IllegalStateException("Không tạo được boss sự kiện " + id);
        }
    }
}
