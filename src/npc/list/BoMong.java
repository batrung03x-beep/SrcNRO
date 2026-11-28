package npc.list;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */

import consts.ConstNpc;
import consts.ConstTask;
import daos.PlayerDAO;
import npc.Npc;
import player.Player;
import services.AchievementService;
import services.Service;
import services.TaskService;
import services.func.Input;
import services.map.NpcService;
import task.BadgesTaskService;
import utils.Util;

public class BoMong extends Npc {

    public BoMong(int mapId, int status, int cx, int cy, int tempId, int avartar) {
        super(mapId, status, cx, cy, tempId, avartar);
    }

    @Override
    public void openBaseMenu(Player player) {
        if (TaskService.gI().checkDoneTaskTalkNpc(player, this)) {
            return;
        }
        if (canOpenNpc(player)) {
            if (this.mapId == 47 || this.mapId == 84) {
                String dialog = "Muốn có thêm thỏi vàng, có nhiều cách, nạp thẻ cào là nhanh nhất, "
                              + "còn không thì chịu khó làm vài nhiệm vụ sẽ được thưởng thỏi vàng.";

                this.createOtherMenu(player, ConstNpc.BASE_MENU,
                        dialog, "Nạp Ngọc", "Nhận ngọc\nMiễn phí", "Nhiệm vụ\nhàng ngày");
            }
        }
    }

    @Override
    public void confirmMenu(Player player, int select) {
        if (!canOpenNpc(player)) {
            return;
        }

        if (this.mapId != 47 && this.mapId != 84) {
            return;
        }

        if (player.idMark.isBaseMenu()) {
            switch (select) {
                case 0 -> this.createOtherMenu(player, ConstNpc.MENU_NAP_TIEN,
                        "Ngươi có muốn có thêm ngọc thì chịu khó làm nhiệm vụ sẽ nhận được ngọc thưởng",
                        "Hướng\n dẫn\n nạp thẻ", "Nhập\n Gift Code");
                case 1 -> AchievementService.gI().openAchievementUI(player);
                case 2 -> {
                    if (player.playerTask.sideTask.template != null) {
                        String npcSay = "Bạn đang làm nhiệm vụ " + player.playerTask.sideTask.getName() + " (" +
//                                player.playerTask.sideTask.getLevel() + ")" +
                                "\nHiện tại đã hoàn thành: " + player.playerTask.sideTask.count + "/" +
                                player.playerTask.sideTask.maxCount + " (" +
                                player.playerTask.sideTask.getPercentProcess() + "%)\nSố nhiệm vụ còn lại trong ngày: " +
                                player.playerTask.sideTask.leftTask + "/" + ConstTask.MAX_SIDE_TASK;
                        this.createOtherMenu(player, ConstNpc.MENU_OPTION_PAY_SIDE_TASK,
                                npcSay, "Chi tiết\nNhiệm vụ", "Hủy\n nhiệm vụ");
                    } else {
                        this.createOtherMenu(player, ConstNpc.MENU_OPTION_LEVEL_SIDE_TASK,
                                "Bạn còn " + player.playerTask.sideTask.leftTask + " nhiệm vụ chưa nhận\n Phần thưởng sẽ tương xứng tùy vào từng nhiệm vụ\nBạn muốn chọn nhiệm vụ khó hay dễ ?",
                                "Siêu khó", "Khó", "Dễ", "Từ chối");
                    }
                }
                default -> {
                }
            }
        } else if (player.idMark.getIndexMenu() == ConstNpc.MENU_NAP_TIEN) {
            switch (select) {
                case 0 -> {
                    NpcService.gI().createTutorial(player, tempId, this.avartar, ConstNpc.HUONG_DAN_NAP_NGOC);
                }
                case 1 -> 
                    Input.gI().createFormGiftCode(player);
            }
        } else if (player.idMark.getIndexMenu() == ConstNpc.MENU_OPTION_LEVEL_SIDE_TASK) {
            switch (select) {
                case 0, 1, 2 -> TaskService.gI().changeSideTask(player, (byte) select);
                case 3 -> openBaseMenu(player);
            }
        } else if (player.idMark.getIndexMenu() == ConstNpc.MENU_OPTION_PAY_SIDE_TASK) {
            switch (select) {
                case 0 -> TaskService.gI().paySideTask(player);
                case 1 -> TaskService.gI().removeSideTask(player);
            }
        }
    }

    public static void processThoiVangPurchase(Player player, int requiredVndBar, int thoiVangAmount) {
        if (player.soDuVND >= requiredVndBar) {
            if (!Util.isSameDay(player.thoiGianNapCuoi, System.currentTimeMillis())) {
                player.tongNapTrongNgay = 0; 
                BadgesTaskService.setCoutBagesTask(player, consts.ConstTaskBadges.DAI_GIA_MOI_NHU, 0);
            }
            player.soDuVND -= requiredVndBar;
            player.soThoiVang += thoiVangAmount;
            player.tongNapTrongNgay += requiredVndBar; 
            player.thoiGianNapCuoi = System.currentTimeMillis(); 
            BadgesTaskService.setCoutBagesTask(player, consts.ConstTaskBadges.DAI_GIA_MOI_NHU, (int) player.tongNapTrongNgay);
            PlayerDAO.subvnd(player, requiredVndBar);
            PlayerDAO.subGoldBar(player, thoiVangAmount);
            Service.gI().sendThongBao(player, "Bạn nhận được " + Util.numberToMoney(thoiVangAmount) + " thỏi vàng!");
            BadgesTaskService.updateDoneTask(player);

        } else {
            Service.gI().sendThongBao(player, "Bạn không đủ số dư để đổi thỏi vàng.");
        }
    }
}
