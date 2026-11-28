package managers.boss;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */


public class LunarNewYearEventManager extends BossManager {

    private static LunarNewYearEventManager instance;

    public static LunarNewYearEventManager gI() {
        if (instance == null) {
            instance = new LunarNewYearEventManager();
        }
        return instance;
    }

}
