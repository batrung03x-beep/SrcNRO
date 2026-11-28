package managers.boss;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */


public class TrungThuEventManager extends SeasonalBossManager {

    private static final TrungThuEventManager instance = new TrungThuEventManager();

    public static TrungThuEventManager gI() {
        return instance;
    }

}
