/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bot;

import java.util.Random;
import mob.Mob;
import services.SkillService;
import services.player.PlayerService;
import utils.Util;

/**
 *
 * @author Administrator
 */
public class Mobb {

    private Mob mAttack;

    public long lastTimeChanM;

    public Bot bot;

    private long lastMoveTime;
    private long lastAttackTime;
    private final int minMoveIntervalMs = 1000;
    private final int attackJitterMs;

    public Mobb(Bot b) {
        this.bot = b;
        this.attackJitterMs = 500 + new Random().nextInt(500);
        this.lastMoveTime = 0;
        this.lastAttackTime = 0;
    }

    public void update() {
        this.Attack();
        this.chanGeMap();
    }

    public void GetMobAttack() {
        if (this.bot.zone != null && !this.bot.zone.mobs.isEmpty()) {
            if (this.mAttack == null || this.mAttack.isDie()) {
                mAttack = this.bot.zone.mobs.get(new Random().nextInt(this.bot.zone.mobs.size()));
            }
        } else {
            mAttack = null;
        }
    }

    public void Attack() {
        this.GetMobAttack();
        if (this.bot.playerSkill != null && !this.bot.playerSkill.skills.isEmpty()) {
            if (this.bot.playerSkill.skills.size() == 1) {
                this.bot.playerSkill.skillSelect = this.bot.playerSkill.skills.get(0);
            } else {
                this.bot.playerSkill.skillSelect = this.bot.playerSkill.skills.get(Util.isTrue(50, 100) ? 0 : 1);
            }
        }
        
        if (this.mAttack != null && !this.mAttack.isDie()) {
            long now = System.currentTimeMillis();
            int dx = Math.abs(this.bot.location.x - this.mAttack.location.x);
            int dy = Math.abs(this.bot.location.y - this.mAttack.location.y);

            if (dx > 60 || dy > 40) {
                if (now - this.lastMoveTime >= this.minMoveIntervalMs) {
                    PlayerService.gI().playerMove(this.bot, this.mAttack.location.x, this.mAttack.location.y);
                    this.lastMoveTime = now;
                }
            } else {
                if (now - this.lastAttackTime >= this.attackJitterMs) {
                    SkillService.gI().useSkill(this.bot, null, this.mAttack, -1, null);
                    this.lastAttackTime = now;
                }
            }
        }
    }

    public void chanGeMap() {
        if (this.lastTimeChanM < ((System.currentTimeMillis() - 150000) - new Random().nextInt(150000))) {
            this.bot.joinMap();
        }
    }

    public void scaleStatsToZone(map.Zone zone) {
        if (zone == null || zone.mobs.isEmpty()) {
            return;
        }

        long totalMobHp = 0;
        int mobCount = 0;
        for (Mob mob : zone.mobs) {
            if (mob.point != null) {
                totalMobHp += mob.point.getHpFull();
                mobCount++;
            }
        }

        if (mobCount > 0) {
            long avgMobHp = totalMobHp / mobCount;
            this.bot.nPoint.hpg = (int) Math.min(2_000_000_000, avgMobHp * 2);
            this.bot.nPoint.mpg = (int) Math.min(2_000_000_000, avgMobHp * 5);
            this.bot.nPoint.dameg = (int) (avgMobHp / 30);
            this.bot.nPoint.calPoint();
            this.bot.nPoint.setFullHpMp();
        }
    }
}
