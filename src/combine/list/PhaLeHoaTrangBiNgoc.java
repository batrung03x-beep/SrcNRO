package combine.list;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */
import consts.ConstNpc;
import item.Item;
import combine.CombineService;
import static combine.CombineService.MAX_STAR_ITEM;
import combine.CombineSystem;
import player.Player;
import server.ServerNotify;
import services.player.InventoryService;
import services.Service;
import utils.Util;

public class PhaLeHoaTrangBiNgoc {

    public static void showInfoCombine(Player player) {
        if (player.combineNew.itemsCombine.size() != 1) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU, "Hãy chọn 1 vật phẩm để pha lê hóa", "Đóng");
            return;
        }

        Item item = player.combineNew.itemsCombine.get(0);
        if (!CombineSystem.isTrangBiPhaLeHoa(item)) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU, "Vật phẩm này không thể đục lỗ", "Đóng");
            return;
        }

        int star = 0;
        int epStar = -1; // Giá trị mặc định là chưa ép
        for (Item.ItemOption io : item.itemOptions) {
            if (io.optionTemplate.id == 107) {
                star = io.param; // Lấy số sao hiện tại
            }
            if (io.optionTemplate.id == 102) {
                epStar = io.param; // Lấy số sao đã ép
            }
        }

        if (star >= MAX_STAR_ITEM) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU, "Vật phẩm đã đạt tối đa sao pha lê", "Đóng");
            return;
        }

        if (star < 7) {
            processPhaLeHoa(player, item, star);
            return;
        }

        if (epStar == -1 || epStar != star) {
            String message = (star == 8)
                    ? "Cần cường hóa và ép lỗ thứ 8 để tiếp tục pha lê hóa"
                    : "Chưa ép hết lỗ sao, không thể pha lê hóa";
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU, message, "Đóng");
            return;
        }

        processPhaLeHoa(player, item, star);
    }

    private static void processPhaLeHoa(Player player, Item item, int star) {
        player.combineNew.gemCombine = CombineSystem.getGemPhaLeHoa(star);
        player.combineNew.ratioCombine = CombineSystem.getRatioPhaLeHoa(star);

        String npcSay = item.template.name + "\n|2|";
        for (Item.ItemOption io : item.itemOptions) {
            if (io.optionTemplate.id != 102) {
                npcSay += io.getOptionString() + "\n";
            }
        }
        npcSay += "|7|Tỉ lệ thành công: " + player.combineNew.ratioCombine + "%" + "\n";
        npcSay += "|1|Cần " + player.combineNew.gemCombine + " ngọc";

        if (player.inventory.gem >= player.combineNew.gemCombine) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.MENU_START_COMBINE, npcSay,
                    "Nâng cấp\n" + player.combineNew.gemCombine + " ngọc", "Nâng cấp 10 lần", "Nâng cấp 100 lần");
        } else {
            npcSay += "\nCòn thiếu " + (player.combineNew.gemCombine - player.inventory.gem) + " ngọc";
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU, npcSay, "Đóng");
        }
    }

    public static void phaLeHoaNgoc(Player player, int... numm) {
        if (player.idMark != null && !Util.canDoWithTime(player.idMark.getLastTimeCombine(), 500)) {
            return;
        }
        player.idMark.setLastTimeCombine(System.currentTimeMillis());

        int n = (numm.length > 0) ? numm[0] : 1;

        if (!player.combineNew.itemsCombine.isEmpty()) {
            int gem = player.combineNew.gemCombine;
            if (player.inventory.gem < gem) {
                Service.gI().sendThongBao(player, "Không đủ ngọc để thực hiện");
                return;
            }

            int num = 0;
            int star = 0;
            boolean success = false;
            int fail = 0;
            Item item = null;
            Item.ItemOption optionStar = null;

            for (int i = 0; i < n; i++) {
                num = i;
                gem = player.combineNew.gemCombine;

                if (player.inventory.gem < gem) break;

                item = player.combineNew.itemsCombine.get(0);
                if (CombineSystem.isTrangBiPhaLeHoa(item)) {
                    star = 0;
                    optionStar = null;

                    for (Item.ItemOption io : item.itemOptions) {
                        if (io.optionTemplate.id == 107) {
                            star = io.param;
                            optionStar = io;
                            break;
                        }
                    }

                    if (star < MAX_STAR_ITEM) {
                        player.combineNew.gemCombine = CombineSystem.getGemPhaLeHoa(star);
                        player.combineNew.ratioCombine = CombineSystem.getRatioPhaLeHoa(star);
                        player.inventory.gem -= gem;

                        int ratioBoost = 100;
                        switch (star) {
                            case 4, 5, 6, 7, 8, 9 -> ratioBoost = 120;
                        }

                        if (Util.isTrue(player.combineNew.ratioCombine, ratioBoost)) {
                            success = true;
                            break;
                        } else {
                            fail++;
                        }
                    }
                } else break;
            }

            if (success) {
                star++;
                if (item != null) {
                    if (optionStar == null) {
                        item.itemOptions.add(new Item.ItemOption(107, star));
                    } else {
                        optionStar.param = star;
                    }

                    if (star >= 7) {
                        ServerNotify.gI().notify("Chúc mừng " + player.name + " vừa pha lê hóa thành công " + item.template.name + " lên " + star + " sao pha lê");
                    }
                }

                if (n > 1 && num > 1) {
                    Service.gI().sendThongBao(player, "Pha lê hóa lên " + star + " sao thành công sau " + num + " lần nâng cấp!");
                }

                CombineService.gI().sendEffectSuccessCombine(player);
            } else {
                CombineService.gI().sendEffectFailCombine(player);
            }

            InventoryService.gI().sendItemBags(player);
            Service.gI().sendMoney(player);
        }
    }
}
