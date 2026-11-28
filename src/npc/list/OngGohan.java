package npc.list;

import consts.ConstNpc;
import npc.Npc;
import player.Player;
import services.PetService;
import services.Service;
import services.TaskService;
import services.func.Input;
import utils.Util;

public class OngGohan extends Npc {

    public boolean daNhanNgocXanh = false;
    public OngGohan(int mapId, int status, int cx, int cy, int tempId, int avartar) {
        super(mapId, status, cx, cy, tempId, avartar);
    }

    @Override
    public void openBaseMenu(Player player) {
        if (TaskService.gI().checkDoneTaskTalkNpc(player, this)) return;

        if (canOpenNpc(player)) {
            this.createOtherMenu(player, ConstNpc.BASE_MENU,
                    "Hãy nhập mã tân thủ để nhận những phần quà hấp dẫn.",
                    "Nhập mã",
                    "Nhận phần thưởng");
        }
    }

    @Override
    public void confirmMenu(Player player, int select) {
        if (!canOpenNpc(player)) return;

        if (player.idMark.isBaseMenu()) {
            switch (select) {
                case 0 -> Input.gI().createFormGiftCode(player); 
                case 1 -> openMenuNhanQua(player);              
                default -> Service.gI().sendThongBao(player, "Tùy chọn không khả dụng!");
            }
        } else if (player.idMark.getIndexMenu() == 3) {
            switch (select) {
                case 0 -> nhanDeTu(player);
                case 1 -> nhanNgocXanh(player);
                case 2 -> Service.gI().sendThongBao(player, "Đã đóng menu.");
                default -> Service.gI().sendThongBao(player, "Lựa chọn không hợp lệ!");
            }
        }
    }

    private void openMenuNhanQua(Player player) {
        player.idMark.setIndexMenu(3);
        this.createOtherMenu(player, 3,
                "Con có các phần quà sau để ta giúp con nhận:",
                "Nhận\nĐệ tử",
                "Nhận\nNgọc xanh",
                "Đóng");
    }

    private void nhanDeTu(Player player) {
        if (!player.session.actived) {
            Service.gI().sendThongBao(player, "Bạn cần kích hoạt thành viên để nhận đệ tử!");
        } else if (player.pet == null) {
            PetService.gI().createNormalPet(player);
            Service.gI().sendThongBao(player, "Con vừa nhận được đệ tử miên phí!");
        } else {
            Service.gI().sendThongBao(player, "Con đã nhận được đệ tử miên phí rồi");
        }
    }

    private void nhanNgocXanh(Player player) {
        if (player.inventory.gem >= 1000000 || player.inventory.ruby >= 1000000) {
            Service.gI().sendThongBao(player, "Con đã nhận được 1Tr Ngọc Xanh rồi");
            return;
        }
        int soLuongNgoc = 1_000_000;
        player.inventory.gem += soLuongNgoc;
        player.inventory.ruby += soLuongNgoc;
        Service.gI().sendMoney(player);
        Service.gI().sendThongBao(player, "Bạn vừa nhận " + Util.numberToMoney(soLuongNgoc) + " ngọc xanh và đỏ");
    }
}
