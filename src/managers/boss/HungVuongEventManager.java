package managers.boss;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */


public class HungVuongEventManager extends SeasonalBossManager {

    private static final HungVuongEventManager instance = new HungVuongEventManager();

    public static HungVuongEventManager gI() {
        return instance;
    }

}
