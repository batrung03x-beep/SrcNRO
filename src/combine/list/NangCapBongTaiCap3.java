package combine.list;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */

import combine.CombineService;
import consts.ConstNpc;
import item.Item;
import player.Player;
import services.ItemService;
import services.Service;
import services.player.InventoryService;
import utils.Util;

public class NangCapBongTaiCap3 {

    private static final int GEM_REQUIRE = 500;
    private static final int RATIO_SUCCESS = 25;

    private static final int ID_BONG_TAI_CAP2 = 921;
    private static final int ID_MANH_VO_BONG_TAI_CAP3 = 1797;
    private static final int ID_BONG_TAI_CAP3 = 1798;

    public static void showInfoCombine(Player player) {
        if (player.combineNew.itemsCombine.size() < 2) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                "Cần 1 Bông tai Porata cấp 2 và 20000 Mảnh vỡ bông tai cấp 3", "Đóng");
            return;
        }
        Item bongTai2 = null, manhVo = null;
        for (Item it : player.combineNew.itemsCombine) {
            if (it.isNotNullItem()) {
                if (it.template.id == ID_BONG_TAI_CAP2) bongTai2 = it;
                else if (it.template.id == ID_MANH_VO_BONG_TAI_CAP3) manhVo = it;
            }
        }
        if (bongTai2 == null || manhVo == null) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                "Cần 1 Bông tai Porata cấp 2 và 20000 Mảnh vỡ bông tai cấp 3", "Đóng");
            return;
        }

        player.combineNew.gemCombine = GEM_REQUIRE;
        player.combineNew.ratioCombine = RATIO_SUCCESS;

        String npcSay = "|2|Bông tai Porata [+3]\n\n";
        npcSay += "|2|Tỉ lệ thành công: " + player.combineNew.ratioCombine + "%\n";
        if (manhVo.quantity < 20000) {
            npcSay += "|7|Cần 20000 " + manhVo.template.name + "\n";
            npcSay += "|2|Cần: " + Util.numberToMoney(player.combineNew.gemCombine) + " ngọc\n";
            npcSay += "|2|Còn thiếu\n" + (20000 - manhVo.quantity) + " " + manhVo.template.name;
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU, npcSay, "Đóng");
        } else if (player.inventory.getGem() >= player.combineNew.gemCombine) {
            npcSay += "|2|Cần 20000 " + manhVo.template.name + "\n";
            npcSay += "|2|Cần: " + Util.numberToMoney(player.combineNew.gemCombine) + " ngọc\n";
            npcSay += "|4|Thất bại -200 " + manhVo.template.name;
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.MENU_START_COMBINE, npcSay,
                "Nâng cấp " + Util.numberToMoney(player.combineNew.gemCombine) + " ngọc", "Từ chối");
        } else {
            npcSay += "|2|Cần 20000 " + manhVo.template.name + "\n";
            npcSay += "|7|Cần: " + Util.numberToMoney(player.combineNew.gemCombine) + " ngọc\n";
            npcSay += "|4|Thất bại -200 " + manhVo.template.name;
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU, npcSay, "Đóng");
        }
    }

    public static void nangCapBongTaiCap3(Player player) {
        if (player.combineNew.itemsCombine.size() < 2) return;
        if (player.inventory.gem < GEM_REQUIRE) {
            Service.gI().sendThongBao(player, "Không đủ ngọc để thực hiện");
            return;
        }
        Item bongTai2 = null, manhVo = null;
        for (Item it : player.combineNew.itemsCombine) {
            if (it.isNotNullItem()) {
                if (it.template.id == ID_BONG_TAI_CAP2) bongTai2 = it;
                else if (it.template.id == ID_MANH_VO_BONG_TAI_CAP3) manhVo = it;
            }
        }
        if (bongTai2 == null || manhVo == null) return;
        for (Item io : player.inventory.itemsBag) {
            if (io.isNotNullItem() && io.template.id == ID_BONG_TAI_CAP2) {
                for (Item.ItemOption opt : io.itemOptions) {
                    if (opt.optionTemplate.id == 72 && opt.param >= 3) {
                        Service.gI().sendThongBao(player, "Ngươi đã có bông tai Porata cấp 3 trong hành trang rồi.");
                        return;
                    }
                }
            }
        }
        player.inventory.gem -= GEM_REQUIRE;
        boolean success = Util.isTrue(player.combineNew.ratioCombine, 100);
        if (success) {
            bongTai2.template = ItemService.gI().getTemplate(ID_BONG_TAI_CAP3);
            bongTai2.itemOptions.clear();
            bongTai2.itemOptions.add(new Item.ItemOption(72, 3));
            CombineService.gI().sendEffectSuccessCombine(player);
            InventoryService.gI().subQuantityItemsBag(player, manhVo, 20000);
        } else {
            CombineService.gI().sendEffectFailCombine(player);
            InventoryService.gI().subQuantityItemsBag(player, manhVo, Math.min(manhVo.quantity, 200));
        }
        InventoryService.gI().sendItemBags(player);
        Service.gI().sendMoney(player);
        CombineService.gI().reOpenItemCombine(player);
    }
}


