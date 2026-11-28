package boss.event.newyear;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */
import boss.BossID;
import consts.BossStatus;
import consts.ConstEvent;
import map.Zone;
import server.Manager;
import boss.*;
import static consts.BossType.TET_EVENT;
import player.Player;
import server.Client;
import services.EffectSkillService;
import services.RewardService;
import services.Service;
import services.map.ChangeMapService;
import utils.Logger;
import utils.Util;

public class LanCon extends Boss {

    private long st;
    private int timeLeave;
    private long lastTimeAtt;
    private Player owner;
    private boolean afk;

    public LanCon() throws Exception {
        super(TET_EVENT, BossID.LAN_CON - Util.nextInt(1000000), BossesData.LAN_CON);
    }

    @Override
    public void joinMap() {
        if (zoneFinal != null) {
            joinMapByZone(zoneFinal);
            this.notifyJoinMap();
            this.changeStatus(BossStatus.CHAT_S);
            this.wakeupAnotherBossWhenAppear();
            st = System.currentTimeMillis();
            timeLeave = Util.nextInt(100000, 300000);
            return;
        }
        if (this.zone == null) {
            if (this.parentBoss != null) {
                this.zone = parentBoss.zone;
            } else if (this.lastZone == null) {
                this.zone = getMapJoin();
            } else {
                this.zone = this.lastZone;
            }
        }
        if (this.zone != null) {
            try {
                Zone available = null;
                for (Zone candidate : this.zone.map.zones) {
                    if (candidate.getNumOfPlayers() <= 10
                            && java.util.Arrays.stream(candidate.getBosses().toArray())
                                    .noneMatch(LanCon.class::isInstance)) {
                        available = candidate;
                        break;
                    }
                }
                if (available == null) {
                    this.leaveMapNew();
                    return;
                }
                this.zone = available;
                ChangeMapService.gI().changeMap(this, this.zone, Util.nextInt(100, 500), this.zone.map.yPhysicInTop(this.location.x,
                        this.location.y - 24));
                this.changeStatus(BossStatus.CHAT_S);
                st = System.currentTimeMillis();
                timeLeave = Util.nextInt(100000, 300000);
            } catch (Exception e) {
                Logger.error(this.data[0].getName() + ": Lỗi đang tiến hành REST\n");
                this.changeStatus(BossStatus.REST);
            }
        } else {
            Logger.error(this.data[0].getName() + ": Lỗi map đang tiến hành RESPAWN\n");
            this.changeStatus(BossStatus.RESPAWN);
        }
    }

    @Override
    public void chatM() {
        if (this.data[this.currentLevel].getTextM().length == 0) {
            return;
        }
        if (!Util.canDoWithTime(this.lastTimeChatM, this.timeChatM)) {
            return;
        }
        String textChat = this.data[this.currentLevel].getTextM()[Util.nextInt(0, this.data[this.currentLevel].getTextM().length - 1)];
        int prefix = Integer.parseInt(textChat.substring(1, textChat.lastIndexOf("|")));
        textChat = textChat.substring(textChat.lastIndexOf("|") + 1);
        this.chat(prefix, textChat);
        this.lastTimeChatM = System.currentTimeMillis();
        this.timeChatM = Util.nextInt(3000, 20000);
    }

    @Override
    public void autoLeaveMap() {
        if (Util.canDoWithTime(st, timeLeave)) {
            this.leaveMapNew();
        }
    }

    @Override
    public synchronized void leaveMap() {
        releaseEscort();
        ChangeMapService.gI().exitMap(this);
        this.lastZone = null;
        this.lastTimeRest = System.currentTimeMillis();
        this.changeStatus(BossStatus.REST);
    }

    @Override
    public void attack() {
        if (Util.canDoWithTime(this.lastTimeAttack, 250)) {
            this.lastTimeAttack = System.currentTimeMillis();
            try {
                Player pl = getPlayerAttack();
                if (pl == null || pl.location == null || pl.isDie()) {
                    return;
                }
                int dis = Util.getDistance(this, pl);
                if (dis > 450) {
                    move(pl.location.x - 24, pl.location.y);
                } else if (dis > 100) {
                    int dir = (this.location.x - pl.location.x < 0 ? 1 : -1);
                    int move = Util.nextInt(50, 100);
                    move(this.location.x + (dir == 1 ? move : -move), pl.location.y);
                } else {
                    if (Util.canDoWithTime(lastTimeAtt, 30000) && this.nPoint.hp < this.nPoint.hpMax) {
                        if (Util.isTrue(10, 100)) {
                            Service.gI().moveFast(pl, this.location.x, this.location.y);
                            pl.setDie();
                            Service.gI().sendThongBao(pl, "Bạn đã bị Lân con húc chết!");
                        }
                        lastTimeAtt = System.currentTimeMillis();
                    }
                }
            } catch (Exception ex) {
            }
        }
    }

    @Override
    public synchronized void afk() {
        if (Util.canDoWithTime(this.lastTimeAttack, 500)) {
            this.lastTimeAttack = System.currentTimeMillis();
            Player pl = owner;
            if (pl == null || Client.gI().getPlayer(pl.id) != pl || pl.zone == null || pl.isDie()
                    || Manager.EVENT_SEVER != ConstEvent.SU_KIEN_TET) {
                releaseEscort();
                leaveMapNew();
                return;
            }
            if (this.zone.equals(pl.zone)) {
                int dis = Util.getDistance(this, pl);
                if (dis <= 300) {
                    if (dis > 50) {
                        int dir = (this.location.x - pl.location.x < 0 ? 1 : -1);
                        int move = Util.nextInt(50, 100);
                        move(this.location.x + (dir == 1 ? move : -move), pl.location.y);
                        st = System.currentTimeMillis();
                    }
                    afk = false;
                } else {
                    afk = true;
                }
            } else if (!afk) {
                if (pl.changeMapVIP) {
                    pl.changeMapVIP = false;
                    afk = true;
                    return;
                }
                ChangeMapService.gI().changeMap(this, pl.zone, pl.location.x + Util.nextInt(-10, 10), pl.location.y);
            }
        }
    }

    public synchronized boolean canDeliver(Player player) {
        return Manager.EVENT_SEVER == ConstEvent.SU_KIEN_TET && owner == player && player.escortedLan == this
                && bossStatus == BossStatus.AFK && zone != null && zone == player.zone
                && !player.isDie() && Util.getDistance(this, player) <= 300;
    }

    public synchronized void deliver(Player player) {
        if (!canDeliver(player)) {
            Service.gI().sendThongBao(player, "Lân con chưa ở cạnh bạn để bàn giao.");
            return;
        }
        if (RewardService.gI().rewardLancon(player)) {
            releaseEscort();
            leaveMapNew();
        }
    }

    private void releaseEscort() {
        if (owner != null) {
            synchronized (owner) {
                if (owner.escortedLan == this) {
                    owner.escortedLan = null;
                }
            }
            owner = null;
        }
        afk = false;
    }

    @Override
    public synchronized int injured(Player plAtt, long damage, boolean piercing, boolean isMobAttack) {
        if (isDie() || bossStatus != BossStatus.ACTIVE || plAtt == null || !plAtt.isPl()
                || plAtt.isDie() || plAtt.zone != zone || Manager.EVENT_SEVER != ConstEvent.SU_KIEN_TET) {
            return 0;
        }
        if (!piercing && Util.isTrue(100, 1000)) {
            chat("Xí hụt");
            return 0;
        }
        damage = nPoint.subDameInjureWithDeff(damage);
        if (!piercing && effectSkill.isShielding) {
            if (damage > nPoint.hpMax) {
                EffectSkillService.gI().breakShield(this);
            }
            damage = 1;
        }
        damage = Math.min(damage, 500_000);
        if (damage >= nPoint.hp || isPlayerChatThang(plAtt)) {
            synchronized (plAtt) {
                if (plAtt.escortedLan != null) {
                    return 0;
                }
                owner = plAtt;
                plAtt.escortedLan = this;
                plAtt.changeMapVIP = false;
            }
            plAtt.setLastChatMessage(null);
            afk = false;
            st = System.currentTimeMillis();
            changeToTypeNonPK();
            nPoint.hp = nPoint.hpMax;
            changeStatus(BossStatus.AFK);
            Service.gI().chat(plAtt, "Đi thôi lân con!");
            return 0;
        }
        nPoint.subHP(damage);
        return (int) damage;
    }

    private boolean isPlayerChatThang(Player player) {
        String lastChat = player.getLastChatMessage();
        return lastChat != null && lastChat.toLowerCase(java.util.Locale.ROOT).contains("thang");
    }

    @Override
    public void reward(Player plKill) {
    }
}
