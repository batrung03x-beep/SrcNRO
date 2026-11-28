package combine.list;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */

import combine.CombineService;
import consts.ConstNpc;
import item.Item;
import player.Player;
import services.Service;
import services.player.InventoryService;
import utils.Util;

public class NangChiSoBongTaiCap3 {

    private static final int GEM_REQUIRE = 500;
    private static final int RATIO_SUCCESS = 50;

    private static final int ID_BONG_TAI = 1798;
    private static final int ID_MANH_HON = 934;
    private static final int ID_DA_XANH_LAM = 935;

    public static void showInfoCombine(Player player) {
        if (player.combineNew.itemsCombine.size() < 3) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                "Cần 1 Bông tai Porata cấp 3, 99 Mảnh hồn bông tai và 1 Đá xanh lam", "Đóng");
            return;
        }
        Item bongTai3 = null, hon = null, da = null;
        for (Item it : player.combineNew.itemsCombine) {
            if (it.isNotNullItem()) {
                if (it.template.id == ID_BONG_TAI) bongTai3 = it;
                else if (it.template.id == ID_MANH_HON) hon = it;
                else if (it.template.id == ID_DA_XANH_LAM) da = it;
            }
        }
        if (bongTai3 == null || hon == null || da == null) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                "Cần 1 Bông tai Porata cấp 3, 99 Mảnh hồn bông tai và 1 Đá xanh lam", "Đóng");
            return;
        }

        boolean isCap3 = false;
        if (bongTai3.itemOptions != null) {
            for (Item.ItemOption io : bongTai3.itemOptions) {
                if (io.optionTemplate.id == 72 && io.param >= 3) {
                    isCap3 = true;
                    break;
                }
            }
        }
        if (!isCap3) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                "Bông tai phải là cấp 3 mới có thể mở chỉ số", "Đóng");
            return;
        }
        player.combineNew.gemCombine = GEM_REQUIRE;
        player.combineNew.ratioCombine = RATIO_SUCCESS;

        String npcSay = "|2|Bông tai Porata [+3]\n\n";
        npcSay += "|2|Tỉ lệ thành công: " + player.combineNew.ratioCombine + "%\n";
        if (da.quantity < 1) {
            npcSay += "|2|Cần 99 " + hon.template.name + "\n";
            npcSay += "|7|Cần 1 " + da.template.name + "\n";
            npcSay += "|2|Cần: " + player.combineNew.gemCombine + " ngọc\n";
            npcSay += "|1|+2 Chỉ số ngẫu nhiên";
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU, npcSay, "Đóng");
        } else if (hon.quantity < 99) {
            npcSay += "|7|Cần 99 " + hon.template.name + "\n";
            npcSay += "|2|Cần 1 " + da.template.name + "\n";
            npcSay += "|2|Cần: " + player.combineNew.gemCombine + " ngọc\n";
            npcSay += "|1|+2 Chỉ số ngẫu nhiên";
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU, npcSay, "Đóng");
        } else if (player.inventory.gem >= player.combineNew.gemCombine) {
            npcSay += "|2|Cần 99 " + hon.template.name + "\n";
            npcSay += "|2|Cần 1 " + da.template.name + "\n";
            npcSay += "|2|Cần: " + player.combineNew.gemCombine + " ngọc\n";
            npcSay += "|1|+2 Chỉ số ngẫu nhiên";
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.MENU_START_COMBINE, npcSay,
                "Nâng cấp\n" + player.combineNew.gemCombine + " ngọc", "Từ chối");
        } else {
            npcSay += "|2|Cần 99 " + hon.template.name + "\n";
            npcSay += "|2|Cần 1 " + da.template.name + "\n";
            npcSay += "|7|Cần: " + player.combineNew.gemCombine + " ngọc\n";
            npcSay += "|1|+2 Chỉ số ngẫu nhiên";
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU, npcSay, "Đóng");
        }
    }

    public static void nangChiSoBongTaiCap3(Player player) {
        if (player.inventory.gem < player.combineNew.gemCombine) {
            Service.gI().sendThongBao(player, "Bạn không đủ ngọc, còn thiếu " + Util.powerToString(player.combineNew.gemCombine - player.inventory.gem) + " ngọc nữa!");
            return;
        }
        player.inventory.gem -= player.combineNew.gemCombine;
        Service.gI().sendMoney(player);
        Item bongTai3 = null, hon = null, da = null;
        for (Item it : player.combineNew.itemsCombine) {
            if (it.template.id == ID_BONG_TAI) bongTai3 = it;
            if (it.template.id == ID_MANH_HON) hon = it;
            if (it.template.id == ID_DA_XANH_LAM) da = it;
        }
        boolean isCap3 = false;
        if (bongTai3 != null && bongTai3.itemOptions != null) {
            for (Item.ItemOption io : bongTai3.itemOptions) {
                if (io.optionTemplate.id == 72 && io.param >= 3) { isCap3 = true; break; }
            }
        }
        if (!isCap3) {
            Service.gI().sendThongBao(player, "Bông tai phải là cấp 3");
            return;
        }
        if (Util.isTrue(player.combineNew.ratioCombine, 100)) {
            byte[] option = {77, 80, 81, 103, 50, 94, 5};
            byte optionid = option[Util.nextInt(0, option.length - 1)];
            byte param = (byte) Util.nextInt(10, 30);
            bongTai3.itemOptions.clear();
            bongTai3.itemOptions.add(new Item.ItemOption(optionid, param));
            bongTai3.itemOptions.add(new Item.ItemOption(38, 0));
            bongTai3.itemOptions.add(new Item.ItemOption(72, 3));
            CombineService.gI().sendEffectSuccessCombine(player);
        } else {
            CombineService.gI().sendEffectFailCombine(player);
        }
        InventoryService.gI().subQuantityItemsBag(player, hon, 99);
        InventoryService.gI().subQuantityItemsBag(player, da, 1);
        InventoryService.gI().sendItemBags(player);
        CombineService.gI().reOpenItemCombine(player);
    }
}


