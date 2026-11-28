/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bot;

import boss.Boss;
import consts.BossStatus;
import consts.ConstPlayer;
import java.util.Random;
import java.util.Set;
import managers.boss.BossManager;
import services.Service;
import services.SkillService;
import services.map.ChangeMapService;
import services.map.MapService;
import services.player.PlayerService;
import skill.Skill;
import utils.Util;

/**
 *
 * @author Administrator
 */
public class Sanb {

    public Bot bot;

    public Boss bossAttack;

    public long lastTimeSkill1;

    private long lastMoveTime;
    private long lastAttackTime;
    private final int minMoveIntervalMs = 700;
    private final int attackJitterMs;

    public Sanb(Bot b) {
        this.bot = b;
        this.attackJitterMs = 150 + new Random().nextInt(400);
        this.lastMoveTime = 0;
        this.lastAttackTime = 0;
    }

    public void update() {
        this.SanBot();
    }

    public boolean isMap(int mapId) {
        return (MapService.gI().isMapDoanhTrai(mapId) || MapService.gI().isMapBlackBallWar(mapId)
                || MapService.gI().isMapBanDoKhoBau(mapId) || MapService.gI().isMapMaBu(mapId)
                || MapService.gI().isMapMaBu(mapId)
                || MapService.gI().isMapConDuongRanDoc(mapId));
    }

    public void GetBoss(int status) {
        if (this.bossAttack != null && !this.bossAttack.isDie()) {
            return;
        }
        Boss candidate = null;
        Set<Integer> ids = BossManager.gI().getExistingBossIDs();
        if (ids == null || ids.isEmpty()) {
            this.bossAttack = null;
            return;
        }
        int pick = new Random().nextInt(ids.size());
        int i = 0;
        int chosenId = -1;
        for (int id : ids) {
            if (i++ == pick) { chosenId = id; break; }
        }
        if (chosenId != -1) {
            candidate = BossManager.gI().findBossByBossID(chosenId);
        }
        if (candidate == null || candidate.isDie()) {
            this.bossAttack = null;
            return;
        }
        map.Zone bossZone = candidate.zone;
        if (bossZone == null || bossZone.map == null) {
            this.bossAttack = null;
            return;
        }
        boolean canJoin = (!this.isMap(bossZone.map.mapId)
                && !bossZone.isFullPlayer()
                && bossZone.mobs != null
                && bossZone.mobs.size() >= 1);
        if (!canJoin) {
            this.bossAttack = null;
            return;
        }
        this.bossAttack = candidate;
        if (this.bossAttack.nPoint != null && this.bot.nPoint != null) {
            this.bot.nPoint.hpg = this.bossAttack.nPoint.hpMax / 2;
            this.bot.nPoint.mpg = this.bossAttack.nPoint.mpMax;
            this.bot.nPoint.dameg = this.bossAttack.nPoint.hpMax / 20;
            this.bot.nPoint.calPoint();
            this.bot.nPoint.setFullHpMp();
            Service.gI().point(this.bot);
        }
        ChangeMapService.gI().goToMap(this.bot, bossZone);
        if (this.bot.zone != null) {
            this.bot.zone.load_Me_To_Another(this.bot);
        }
    }

    public void GetSkil() {
        if (this.bot.playerSkill != null && this.bot.playerSkill.skills != null && !this.bot.playerSkill.skills.isEmpty()) {
            int idx;
            if (this.bot.playerSkill.skills.size() == 1) {
                idx = 0;
            } else {
                idx = Util.isTrue(50, 100) ? 0 : 1;
            }
            this.bot.playerSkill.skillSelect = this.bot.playerSkill.skills.get(Math.min(idx, this.bot.playerSkill.skills.size() - 1));
        }
        if (this.lastTimeSkill1 < System.currentTimeMillis() - 50000) {
            switch (this.bot.gender) {
                case ConstPlayer.XAYDA -> this.bot.useSkill(Skill.BIEN_KHI);
                case ConstPlayer.TRAI_DAT -> this.bot.useSkill(Skill.QUA_CAU_KENH_KHI);
                case ConstPlayer.NAMEC -> this.bot.useSkill(Skill.MAKANKOSAPPO);
            }
            this.lastTimeSkill1 = System.currentTimeMillis() - new Random().nextInt(150000);
        }
    }

    public void SanBot() {
        this.GetBoss(0);
        this.GetSkil();
        if (this.bossAttack != null && !this.bossAttack.isDie() && this.bossAttack.bossStatus == BossStatus.ACTIVE) {
            if (this.bot.zone != this.bossAttack.zone) {
                return;
            }

            this.bot.typePk = ConstPlayer.PK_ALL;
            long now = System.currentTimeMillis();

            if (this.bot.location != null && this.bossAttack.location != null) {
                int dx = Math.abs(this.bot.location.x - this.bossAttack.location.x);
                int dy = Math.abs(this.bot.location.y - this.bossAttack.location.y);
                if (dx > 80 || dy > 50) {
                    if (now - this.lastMoveTime >= this.minMoveIntervalMs) {
                        PlayerService.gI().playerMove(this.bot, this.bossAttack.location.x, this.bossAttack.location.y);
                        this.lastMoveTime = now;
                    }
                } else {
                    if (now - this.lastAttackTime >= this.attackJitterMs) {
                        SkillService.gI().useSkill(this.bot, this.bossAttack, null, -1, null);
                        this.lastAttackTime = now;
                    }
                }
            }
        }
    }
}
