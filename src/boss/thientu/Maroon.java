package boss.thientu;

import boss.BossID;
import boss.*;
import consts.ConstPlayer;
import item.Item.ItemOption;
import map.ItemMap;
import player.Player;
import services.EffectSkillService;
import services.Service;
import utils.Util;
import services.SkillService;

public class Maroon extends Boss {

    private long st;
    private int timeLeaveMap;

    public Maroon() throws Exception {
        super(BossID.MAROON, false, true, BossesData.MAROON);
    }

    @Override
    public void reward(Player plKill) {
        if (Util.isTrue(Util.nextInt(20, 100), 100)) {
            Service.gI().dropItemMap(this.zone, new ItemMap(zone, (short)1979, 99, this.location.x + Util.nextInt(-30, 30), zone.map.yPhysicInTop(this.location.x, this.location.y - 24), plKill.id));
        }

        if (Util.isTrue(Util.nextInt(20, 100), 100)) {
            Service.gI().dropItemMap(this.zone, new ItemMap(zone, (short)1978, 99, this.location.x + Util.nextInt(-30, 30), zone.map.yPhysicInTop(this.location.x, this.location.y - 24), plKill.id));
        }

        if (Util.isTrue(Util.nextInt(10, 50), 100)) {
            ItemMap caiTrangMaroon = new ItemMap(zone, (short)1103, 1, this.location.x + Util.nextInt(-20, 20), zone.map.yPhysicInTop(this.location.x, this.location.y - 24), plKill.id);
            if (caiTrangMaroon.itemTemplate != null) {
                caiTrangMaroon.options.add(new ItemOption(50, 22));  // Sức đánh +22%
                caiTrangMaroon.options.add(new ItemOption(77, 22));  // HP +22%
                caiTrangMaroon.options.add(new ItemOption(103, 22)); // KI +22%
                caiTrangMaroon.options.add(new ItemOption(94, 18));  // Giảm 18% sát thương
                caiTrangMaroon.options.add(new ItemOption(108, 14)); // 14% Né đòn
                caiTrangMaroon.options.add(new ItemOption(16, 20));  // +20% tốc độ chạy
                caiTrangMaroon.options.add(new ItemOption(8, 4));    // Hút 4% HP, KI xung quanh mỗi 5 giây
                caiTrangMaroon.options.add(new ItemOption(154, 1));  // Không thể bán lại
                caiTrangMaroon.options.add(new ItemOption(93, 30));  // HSD 30 ngày
            }
            Service.gI().dropItemMap(this.zone, caiTrangMaroon);
        }
         Service.gI().sendThongBao(plKill, "Bạn đã tiêu diệt " + this.name + "!");
    }

    @Override
    public synchronized int injured(Player plAtt, long damage, boolean piercing, boolean isMobAttack) {
        if (this.isDie() || this.nPoint == null) return 0;

        if (!piercing && Util.isTrue(this.nPoint.tlNeDon, 1000)) {
            this.chat("Xí hụt");
            return 0;
        }
        if (this.currentLevel != 0) damage /= 2;

        damage = Math.max(0, damage - Util.nextInt(1, 100000));
        damage = this.nPoint.subDameInjureWithDeff(damage);

        if (!piercing && effectSkill != null && effectSkill.isShielding) {
            if (damage > nPoint.hpMax) EffectSkillService.gI().breakShield(this);
            damage = 1;
        }

        this.nPoint.subHP(damage);
        if (isDie()) {
            this.setDie(plAtt);
            die(plAtt);
        }
        return (int) damage;
    }

    @Override
    public void autoLeaveMap() {
        if (Util.canDoWithTime(st, timeLeaveMap)) {
            if (Util.isTrue(1, 2)) this.leaveMap();
            else this.leaveMapNew();
        }
        if (this.zone != null && this.zone.getNumOfPlayers() > 0) {
            st = System.currentTimeMillis();
            timeLeaveMap = Util.nextInt(300000, 900000);
        } else if (this.zone == null) {
            this.changeToTypeNonPK();
        }
    }

    @Override
    public void joinMap() {
        if (this.data == null || this.currentLevel < 0 || this.currentLevel >= this.data.length || this.data[this.currentLevel] == null) {
            System.err.println("Error: BossData not initialized for " + this.getClass().getSimpleName() + " level " + this.currentLevel);
            this.leaveMap();
            return;
        }
        this.name = this.data[this.currentLevel].getName() + " " + Util.nextInt(1, 100);
        super.joinMap();
        st = System.currentTimeMillis();
        timeLeaveMap = Util.nextInt(600000, 900000);
    }

    @Override
    public void attack() {
        if (Util.canDoWithTime(this.lastTimeAttack, 100) && this.typePk == ConstPlayer.PK_ALL) {
            this.lastTimeAttack = System.currentTimeMillis();
            try {
                Player pl = getPlayerAttack();
                if (pl == null || pl.isDie()) {
                    return;
                }
                this.playerSkill.skillSelect = this.playerSkill.skills.get(Util.nextInt(0, this.playerSkill.skills.size() - 1));
                int dis = Util.getDistance(this, pl);
                if (dis > 450) {
                    move(pl.location.x - 24, pl.location.y);
                } else if (dis > 100) {
                    int dir = (this.location.x - pl.location.x < 0 ? 1 : -1);
                    int move = Util.nextInt(50, 100);
                    move(this.location.x + (dir == 1 ? move : -move), pl.location.y);
                } else {
                    if (Util.isTrue(30, 100)) {
                        int move = Util.nextInt(50);
                        move(pl.location.x + (Util.nextInt(0, 1) == 1 ? move : -move), this.location.y);
                    }
                    SkillService.gI().useSkill(this, pl, null, -1, null);
                    checkPlayerDie(pl);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}