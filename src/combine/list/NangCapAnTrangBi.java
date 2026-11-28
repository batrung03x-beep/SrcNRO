package combine.list;

import combine.CombineService;
import consts.ConstNpc;
import item.Item;
import item.Item.ItemOption;
import java.util.Optional;
import player.Player;
import services.player.InventoryService;
import utils.Util;

public class NangCapAnTrangBi {

    private static final int GOLD_COST = 500_000_000;
    private static final int STONE_COST = 10;

    public static void showInfoCombine(Player player) {
        if (InventoryService.gI().getCountEmptyBag(player) <= 0) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                    "Hành trang cần ít nhất 1 chỗ trống", "Đóng");
            return;
        }

        Item daAn = player.combineNew.itemsCombine.stream()
                .filter(item -> item != null && (item.template.id >= 1904 && item.template.id <= 1906) && item.quantity >= STONE_COST)
                .findFirst().orElse(null);

        if (daAn == null) {
        int stoneId = 1904; 
            Optional<Item> optionalStone = player.combineNew.itemsCombine.stream()
                    .filter(item -> item != null && (item.template.id >= 1904 && item.template.id <= 1906))
                    .findFirst();
            if(optionalStone.isPresent()) {
                stoneId = optionalStone.get().template.id;
            }
                
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                    "Cần ít nhất 10 " + getDarkStoneNameById(stoneId) + ".", "Đóng");
            return;
        }

        Item itemNangCap = player.combineNew.itemsCombine.stream()
                .filter(item -> item != null && item.template.type < 5 && (item.template.id < 1904 || item.template.id > 1906))
                .findAny().orElse(null);

        if (itemNangCap == null) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                    "Thiếu trang bị cần nâng cấp.", "Đóng");
            return;
        }

        long countValidItems = player.combineNew.itemsCombine.stream().filter(Item::isNotNullItem).count();
        if (countValidItems != 2 || player.combineNew.itemsCombine.size() != 2) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                    "Vui lòng đặt đúng 2 vật phẩm: 1 trang bị và 1 loại Đá.", "Đóng");
            return;
        }

        boolean hasExistingSeal = itemNangCap.itemOptions.stream()
                .anyMatch(io -> io.optionTemplate.id >= 246 && io.optionTemplate.id <= 248);

        String moTaAn = switch (daAn.template.id) {
            case 1904 -> "Tăng 10% KI";
            case 1905 -> "Tăng 10% HP";
            case 1906 -> "Tăng 10% Sức đánh";
            default -> "Không rõ";
        };

        StringBuilder npcSay = new StringBuilder();
            npcSay.append("|0|Trang bị: \"").append(itemNangCap.template.name).append("\"\n");

            if (hasExistingSeal) {
                npcSay.append("|1|Trang bị đã có Ấn, có muốn thay bằng Ấn mới? (Sẽ mất Ấn cũ)\n");
            } else {
                npcSay.append("|1|Sau khi nâng cấp sẽ thêm chỉ số bóng tối HP, KI hoặc Sức đánh.\n");
            }

            npcSay.append("|8|Tỷ lệ thành công: 1%\n")
                  .append("|7|Hiệu ứng: ").append(moTaAn).append("\n")
                  .append("|2|Cần ")
                  .append(Util.numberToMoney(GOLD_COST))
                  .append(" vàng và ")
                  .append(STONE_COST)
                  .append(" ")
                  .append(getDarkStoneNameById(daAn.template.id))
                  .append("\n");

            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.MENU_START_COMBINE,
                    npcSay.toString(), "Nâng cấp\n x1 lần", "Nâng cấp\n x10 lần", "Nâng cấp\n x100 lần", "Từ chối");
        }

    public static void ThucHienAnTrangBi(Player player, int soLan) {
        if (InventoryService.gI().getCountEmptyBag(player) <= 0) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                    "Hành trang cần ít nhất 1 chỗ trống.", "Đóng");
            return;
        }

        if (player.combineNew.itemsCombine.size() != 2) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                    "Vui lòng đặt đúng vật phẩm.", "Đóng");
            return;
        }

        Item itemNangCap = player.combineNew.itemsCombine.stream()
                .filter(item -> item != null && item.template.type < 5 && (item.template.id < 1904 || item.template.id > 1906))
                .findAny().orElse(null);

        Item daAn = player.combineNew.itemsCombine.stream()
                .filter(item -> item != null && (item.template.id >= 1904 && item.template.id <= 1906))
                .findAny().orElse(null);

        if (itemNangCap == null || daAn == null || daAn.quantity < STONE_COST) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                    "Thiếu trang bị hoặc không đủ Đá Ấn.", "Đóng");
            return;
        }

        int optionId = switch (daAn.template.id) {
            case 1904 -> 248;
            case 1905 -> 247;
            case 1906 -> 246;
            default -> -1;
        };

        if (optionId == -1) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                    "Đá tinh ấn không hợp lệ.", "Đóng");
            return;
        }

        int daTieuHao = 0;
        boolean daThanhCong = false;

        for (int i = 0; i < soLan; i++) {
            if (daAn.quantity < STONE_COST) break;

            boolean success = Util.isTrue(1, 100);
            daTieuHao += STONE_COST;
            daAn.quantity -= STONE_COST;

            if (success) {
                itemNangCap.itemOptions.removeIf(io -> io.optionTemplate.id >= 246 && io.optionTemplate.id <= 248);
                itemNangCap.itemOptions.add(new ItemOption(optionId, 0));
                daThanhCong = true;
                break;
            }
        }

        if (daThanhCong) {
            CombineService.gI().sendEffectSuccessCombine(player);
        } else {
            CombineService.gI().sendEffectFailCombine(player);
        }

        InventoryService.gI().subQuantityItemsBag(player, daAn, daTieuHao);
        InventoryService.gI().sendItemBags(player);
        CombineService.gI().reOpenItemCombine(player);
    }

    private static String getDarkStoneNameById(int id) {
        return switch (id) {
            case 1904 -> "Mảnh tinh ấn";
            case 1905 -> "Mảnh nguyệt ấn";
            case 1906 -> "Mảnh nhật ấn";
            default -> "Đá ấn không rõ";
        };
    }
}
