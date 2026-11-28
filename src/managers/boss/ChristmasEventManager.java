package managers.boss;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */


public class ChristmasEventManager extends SeasonalBossManager {

    private static final ChristmasEventManager instance = new ChristmasEventManager();

    public static ChristmasEventManager gI() {
        return instance;
    }

}
