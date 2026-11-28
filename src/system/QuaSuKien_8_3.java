/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package system;

import java.util.List;
import item.Item;
import item.Item.ItemOption;
import services.ItemService;
import player.Player;
import services.Service;
import services.player.InventoryService;
import utils.Util;

/**
 *
 * @author Administrator
 */
public class QuaSuKien_8_3 {

    public static final int HOP_NHE_NHANG = 1510;
    public static final int HOP_CHINH_CHU = 1511;

    public static void HopQuaChinhChu(Player player) {
        open(player, InventoryService.gI().findItemBag(player, HOP_CHINH_CHU));
    }

    public static void HopQuaNheNhang(Player player) {
        open(player, InventoryService.gI().findItemBag(player, HOP_NHE_NHANG));
    }

    public static void open(Player player, Item box) {
        synchronized (player) {
            if (box == null || !box.isNotNullItem() || box.quantity < 1
                    || !player.inventory.itemsBag.contains(box)) {
                return;
            }
            int id = box.template.id;
            if (id != HOP_NHE_NHANG && id != HOP_CHINH_CHU) {
                return;
            }
            boolean chinhChu = id == HOP_CHINH_CHU;
            ItemService items = ItemService.gI();
            Item bonus = items.createNewItem((short) (chinhChu ? Util.nextInt(381, 384) : Util.nextInt(1150, 1154)));
            Item costume = items.createNewItem((short) Util.nextInt(1503, 1504));
            Item fragment = items.createNewItem((short) (chinhChu ? Util.nextInt(828, 836) : Util.nextInt(837, 842)));
            if (bonus == null || costume == null || fragment == null) {
                Service.gI().sendThongBao(player, "Thiếu dữ liệu phần thưởng. Hộp quà vẫn ở trong hành trang.");
                return;
            }
            bonus.itemOptions.add(new ItemOption(73, 1));
            costume.itemOptions.add(new ItemOption(50, Util.nextInt(19, 25)));
            costume.itemOptions.add(new ItemOption(77, Util.nextInt(19, 25)));
            costume.itemOptions.add(new ItemOption(103, Util.nextInt(19, 25)));
            costume.itemOptions.add(new ItemOption(47, Util.nextInt(2, 10)));
            costume.itemOptions.add(new ItemOption(97, Util.nextInt(1, 37)));
            fragment.itemOptions.add(new ItemOption(30, 1));

            InventoryService inventory = InventoryService.gI();
            if (!inventory.openBagItem(player, box, List.of(bonus, costume, fragment))) {
                Service.gI().sendThongBao(player, "Hành trang chưa đủ chỗ cho ba phần quà.");
                return;
            }
            inventory.sendItemBags(player);
        }
    }
}
