package npc.list;

import consts.ConstNpc;
import item.Item;
import npc.Npc;
import player.Player;
import services.player.InventoryService;
import services.ItemService;
import services.Service;

public class GokuSSJ2 extends Npc {

    public GokuSSJ2(int mapId, int status, int cx, int cy, int tempId, int avartar) {
        super(mapId, status, cx, cy, tempId, avartar);
    }

    @Override
    public void openBaseMenu(Player player) {
        if (canOpenNpc(player)) {
            this.createOtherMenu(player, ConstNpc.BASE_MENU,
                "Hãy cố gắng luyện tập\nThu thập 9.999 bí kiếp để đổi trang phục Yardrat nhé!",
                "Nhận\nthưởng", "OK");
        }
    }

    @Override
    public void confirmMenu(Player player, int select) {
        if (!canOpenNpc(player)) {
            return;
        }

        if (select == 0) {
            int soluong = InventoryService.gI().getParam(player, 31, 590);

            if (soluong < 9999) {
                Service.gI().sendThongBao(player, "Bạn chưa đủ 9.999 bí kiếp để đổi trang phục.");
                return;
            }

            boolean subSuccess = InventoryService.gI().subParamItemsBag(player, 590, 31, 9999);
            if (!subSuccess) {
                Service.gI().sendThongBao(player, "Bạn chưa đủ bí kiếp để đổi trang phục.");
                return;
            }


            short itemId = (short) (592 + player.gender);
            Item yardrat = ItemService.gI().createNewItem(itemId);
            if (yardrat == null) {
                Service.gI().sendThongBao(player, "Lỗi tạo vật phẩm, vui lòng thử lại sau.");
                return;
            }

            if (yardrat.itemOptions == null) {
                yardrat.itemOptions = new java.util.ArrayList<>();
            }

            yardrat.itemOptions.add(new Item.ItemOption(47, 400));
            yardrat.itemOptions.add(new Item.ItemOption(97, 10));
            yardrat.itemOptions.add(new Item.ItemOption(14, 15));
            yardrat.itemOptions.add(new Item.ItemOption(147, 30));
            yardrat.itemOptions.add(new Item.ItemOption(108, 10));

            InventoryService.gI().addItemBag(player, yardrat);
            InventoryService.gI().sendItemBags(player);

            Service.gI().sendThongBao(player, "Bạn nhận được võ phục của người Yardrat");
        }
    }
}
