package npc.list;

import consts.ConstEvent;
import consts.ConstNpc;
import server.Manager;
import utils.Util;
import item.Item;
import npc.Npc;
import player.Player;
import services.Service;
import services.map.NpcService;
import services.func.Input;
import services.player.InventoryService;
import services.ItemService;

public class VuaHung extends Npc {

    public VuaHung(int mapId, int status, int cx, int cy, int tempId, int avartar) {
        super(mapId, status, cx, cy, tempId, avartar);
    }

    @Override
    public boolean canOpenNpc(Player player) {
        if (Manager.EVENT_SEVER != ConstEvent.SU_KIEN_HUNG_VUONG) {
            Service.gI().sendThongBao(player, "Sự kiện Giỗ Tổ Hùng Vương đã đóng.");
            return false;
        }
        return super.canOpenNpc(player);
    }

    @Override
    public void openBaseMenu(Player player) {
        if (canOpenNpc(player)) {
            String diemDanhOptionText = "Điểm danh";
            if (!Util.isAfterMidnight(player.lastHungVuongAttendance)) {
                diemDanhOptionText = "Đã điểm danh";
            }

            createOtherMenu(player, ConstNpc.BASE_MENU,
                    "Kính chào con đã đến với Đền Hùng linh thiêng!\n" +
                    "Ta có những lễ vật quý giá dành cho người xứng đáng.\n" +
                    "Con muốn làm gì nào?",
                    "Hướng dẫn\nSự kiện",
//                    "Cửa Hàng",
                    diemDanhOptionText,
                    "Làm Bánh Chưng",
                    "Làm Bánh Dầy",
                    "Đổi Pet\nVoi Chín Ngà",
                    "Đổi Pet\nGà Chín Cựa",
                    "Đổi Pet\nNgựa Chín Hồng Mao",
                    "Đóng"
            );
        }
    }


    @Override
    public void confirmMenu(Player player, int select) {
        if (canOpenNpc(player)) {
            if (player.idMark.isBaseMenu()) {
                switch (select) {
                    case 0:
                        NpcService.gI().createTutorial(player, tempId, avartar,
                                "Để làm Bánh Chưng, con cần:\b" +
                                "- 5 Cơm nếp \b" +
                                "- 3 Đậu xanh\b" +
                                "- 2 Thịt tươi\n" +
                                "Để làm Bánh Dầy, con cần:\b" +
                                "- 10 Bột gạo \b" +
                                "- 5 Đậu xanh \n" +
                                "Để đổi Pet Voi Chín Ngà, Gà Chín Cựa, hoặc Ngựa Chín Hồng Mao, con cần:\b" +
                                "- 99 Bánh Chưng và 99 Bánh Dầy cho mỗi pet.\n" +
                                "Mỗi ngày con có thể điểm danh để nhận 1 Bánh Chưng và 1 Bánh Dầy.\b" +
                                "Pet nhận được sẽ có các chỉ số bonus ngẫu nhiên.\b" +
                                "Hãy thu thập đủ nguyên liệu và quay lại gặp ta nhé!");
                        break;
                    case 1:
                        handleDailyAttendance(player);
                        break;
                    case 2:
                        Input.gI().createForm(player, Input.EVENT_LAM_BANH_CHUNG, "LÀM BÁNH CHƯNG",
                                new Input.SubInput("Số lượng Bánh Chưng (1-100)", Input.NUMERIC)
                        );
                        break;
                    case 3:
                        Input.gI().createForm(player, Input.EVENT_LAM_BANH_DAY, "LÀM BÁNH DẦY",
                                new Input.SubInput("Số lượng Bánh Dầy (1-100)", Input.NUMERIC)
                        );
                        break;
                    case 4:
                        Input.gI().createForm(player, Input.EVENT_DOI_PET_VOI, "ĐỔI PET VOI CHÍN NGÀ",
                                new Input.SubInput("Số lượng Pet muốn đổi (1-100)", Input.NUMERIC)
                        );
                        break;
                    case 5:
                        Input.gI().createForm(player, Input.EVENT_DOI_PET_GA, "ĐỔI PET GÀ CHÍN CỰA",
                                new Input.SubInput("Số lượng Pet muốn đổi (1-100)", Input.NUMERIC)
                        );
                        break;
                    case 6:
                        Input.gI().createForm(player, Input.EVENT_DOI_PET_NGUA, "ĐỔI PET NGỰA CHÍN HỒNG MAO",
                                new Input.SubInput("Số lượng Pet muốn đổi (1-100)", Input.NUMERIC)
                        );
                        break;
                }
            }
        }
    }

    private void handleDailyAttendance(Player player) {
        synchronized (player) {
            if (!Util.isAfterMidnight(player.lastHungVuongAttendance)) {
                Service.gI().sendThongBao(player, "Con đã điểm danh hôm nay rồi. Hãy quay lại vào ngày mai nhé!");
            } else if (InventoryService.gI().getCountEmptyBag(player) < 2) {
                Service.gI().sendThongBao(player, "Con cần 2 ô hành trang trống để nhận quà điểm danh.");
            } else {
                Item banhChung = ItemService.gI().createNewItem((short) 1219);
                Item banhDay = ItemService.gI().createNewItem((short) 1542);
                InventoryService.gI().addItemBag(player, banhChung);
                InventoryService.gI().addItemBag(player, banhDay);
                player.lastHungVuongAttendance = System.currentTimeMillis();
                InventoryService.gI().sendItemBags(player);
                Service.gI().sendThongBao(player, "Điểm danh thành công! Con nhận được 1 Bánh Chưng và 1 Bánh Dầy.");
            }
        }
        openBaseMenu(player);
    }
}
