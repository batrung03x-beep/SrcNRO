package event;

import boss.BossID;
import interfaces.Event;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */
public class Halloween extends Event {
    @Override
    public void init() {
        npc();
        boss();
        itemMap();
        itemBoss();
    }
    @Override
    public void npc() {
    }

    @Override
    public void boss() {
        createBoss(BossID.BIMA, 10);
        createBoss(BossID.MATROI, 10);
        createBoss(BossID.DOI, 10);
    }
}
