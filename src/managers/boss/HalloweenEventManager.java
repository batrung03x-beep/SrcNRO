package managers.boss;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */


public class HalloweenEventManager extends SeasonalBossManager {

    private static final HalloweenEventManager instance = new HalloweenEventManager();

    public static HalloweenEventManager gI() {
        return instance;
    }
}
