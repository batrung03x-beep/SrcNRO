package shop;

import consts.ConstEvent;
import consts.ConstItem;
import consts.ConstNpc;
import item.Item;
import java.util.Map;
import java.util.List;
import npc.Npc;
import player.Player;
import server.Manager;
import services.ItemService;
import services.Service;
import services.player.InventoryService;

public class HalloweenShop extends Shop {
    private static final int PRICE = 10;

    public HalloweenShop(byte shopType) {
        npcId = ConstNpc.BA_HAT_MIT;
        tagName = "HALLOWEEN_BI_NGO";
        typeShop = shopType;

        TabShop tab = new TabShop();
        tab.shop = this;
        tab.name = "Bí ngô sao";
        tabShops.add(tab);
        int currencyIcon = ItemService.gI().getTemplate(ConstItem.BI_NGO).iconID;
        for (int id = ConstItem.BI_NGO_1_SAO; id <= ConstItem.BI_NGO_7_SAO; id++) {
            ItemShop offer = new ItemShop();
            offer.temp = ItemService.gI().getTemplate(id);
            offer.tabShop = tab;
            offer.cost = PRICE;
            offer.iconSpec = currencyIcon;
            tab.itemShops.add(offer);
        }
    }

    public static boolean canTrade(Player player) {
        if (Manager.EVENT_SEVER != ConstEvent.SU_KIEN_HALLOWEEN
                || player.zone == null || player.zone.map.mapId != 5) {
            return false;
        }
        Npc npc = player.idMark.getNpcChose();
        return npc != null && npc.tempId == ConstNpc.BA_HAT_MIT
                && player.zone.map.getNpc(player, ConstNpc.BA_HAT_MIT) == npc;
    }

    public void buy(Player player, int itemId) {
        synchronized (player) {
            if (!canTrade(player) || !tagName.equals(player.idMark.getTagNameShop())) {
                Service.gI().sendThongBao(player, "Chỉ có thể đổi bí ngô tại Bà Hạt Mít ở map 5 trong sự kiện Halloween.");
                return;
            }
            ItemShop offer = getItemShop(itemId);
            if (offer == null) {
                Service.gI().sendThongBao(player, "Vật phẩm không có trong cửa hàng Halloween.");
                return;
            }

            InventoryService inventory = InventoryService.gI();
            Item ball = ItemService.gI().createItemFromItemShop(offer);
            if (!inventory.exchangeBagItems(player, Map.of(ConstItem.BI_NGO, offer.cost), List.of(ball))) {
                Service.gI().sendThongBao(player, "Cần " + offer.cost + " Bí ngô và đủ chỗ trong hành trang để nhận " + offer.temp.name + ".");
                return;
            }
            inventory.sendItemBags(player);
            Service.gI().sendThongBao(player, "Đã đổi " + offer.cost + " Bí ngô lấy " + offer.temp.name + ".");
        }
    }
}
