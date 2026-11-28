package managers.boss;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */


public class LunarNewYearEventManager extends SeasonalBossManager {

    private static final LunarNewYearEventManager instance = new LunarNewYearEventManager();

    public static LunarNewYearEventManager gI() {
        return instance;
    }

}
