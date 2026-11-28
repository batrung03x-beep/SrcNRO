package services.shenron;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */


import consts.ConstNpc;
import item.Item;
import managers.ShenronManager;
import player.Player;
import services.Service;
import services.map.NpcService;
import services.player.InventoryService;
import system.Shenron;
import utils.Util;

public class ShenronService {

    private static final ShenronService instance = new ShenronService();
    public static final short PUMPKIN_1_STAR = 702;
    public static final short PUMPKIN_7_STARS = 708;

    public static final short NGOC_RONG_1_SAO = 925;
    public static final short NGOC_RONG_2_SAO = 926;
    public static final short NGOC_RONG_3_SAO = 927;
    public static final short NGOC_RONG_4_SAO = 928;
    public static final short NGOC_RONG_5_SAO = 929;
    public static final short NGOC_RONG_6_SAO = 930;
    public static final short NGOC_RONG_7_SAO = 931;

    public static ShenronService gI() {
        return instance;
    }

    public void openMenuSummonShenron(Player pl, int type) {
        if (pl.shenronEvent != null || (type != Shenron.ICE && type != Shenron.BONE)) {
            return;
        }
        pl.idMark.setShenronType(type);
        String name = type == Shenron.BONE ? "Rồng Xương" : "Rồng Băng";
        NpcService.gI().createMenuConMeo(pl, ConstNpc.SUMMON_SHENRON_EVENT, -1,
                "Bạn có muốn dùng đủ 7 viên để gọi " + name + "?", "Đồng ý", "Từ chối");
    }

    public synchronized void summonShenron(Player player) {
        synchronized (player) {
            summonWithBagLocked(player);
        }
    }

    private void summonWithBagLocked(Player player) {
        int type = player.idMark.getShenronType();
        if (player.idMark.getIndexMenu() != ConstNpc.SUMMON_SHENRON_EVENT
                || (type != Shenron.ICE && type != Shenron.BONE) || player.beforeDispose) {
            return;
        }
        if (player.zone == null || !Shenron.canSummonAt(player.zone)) {
            Service.gI().sendThongBao(player, "Không thể gọi rồng ở đây");
            return;
        }
        if (player.shenronEvent != null || player.isShenronAppear || player.zone.shenronType != -1
                || ShenronManager.gI().hasDragon(player.id)) {
            Service.gI().sendThongBao(player, "Đang có rồng được triệu hồi");
            return;
        }
        if (!Util.canDoWithTime(player.lastTimeShenronAppeared, Shenron.timeResummonShenron)) {
            Service.gI().sendThongBao(player, "Vui lòng chờ hết thời gian hồi để gọi rồng");
            return;
        }
        if (type == Shenron.BONE && !player.itemTime.canExtendBoneWish()) {
            Service.gI().sendThongBao(player, "Thời gian ước đang đạt giới hạn");
            return;
        }
        int first = type == Shenron.BONE ? PUMPKIN_1_STAR : NGOC_RONG_1_SAO;
        Item[] balls = new Item[7];
        for (int star = 0; star < balls.length; star++) {
            balls[star] = InventoryService.gI().findItemBag(player, first + star);
            if (balls[star] == null || balls[star].quantity < 1) {
                String set = type == Shenron.BONE ? "Bí ngô" : "Ngọc rồng băng";
                Service.gI().sendThongBao(player, "Bạn còn thiếu " + set + " " + (star + 1) + " sao");
                return;
            }
        }

        Shenron dragon = new Shenron();
        dragon.setPlayer(player);
        dragon.setZone(player.zone);
        dragon.playerId = player.id;
        dragon.shenronType = type;
        dragon.lastTimeShenronWait = System.currentTimeMillis();
        synchronized (dragon) {
            player.lastTimeShenronAppeared = dragon.lastTimeShenronWait;
            player.shenronEvent = dragon;
            player.zone.shenronType = type;
            player.isShenronAppear = true;
            for (Item ball : balls) {
                InventoryService.gI().subQuantityItemsBag(player, ball, 1);
            }
            InventoryService.gI().sendItemBags(player);
            dragon.reSummonShenron();
            ShenronManager.gI().add(dragon);
        }
    }
}
