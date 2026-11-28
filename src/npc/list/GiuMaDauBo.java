package npc.list;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */
import consts.ConstNpc;
import npc.Npc;
import player.Player;
import services.Service;

public class GiuMaDauBo extends Npc {

    public GiuMaDauBo(int mapId, int status, int cx, int cy, int tempId, int avartar) {
        super(mapId, status, cx, cy, tempId, avartar);
    }

    @Override
    public void openBaseMenu(Player player) {
        if (canOpenNpc(player)) {
            this.createOtherMenu(player, ConstNpc.BASE_MENU, "Ngươi đang muốn tìm mảnh vỡ và mảnh hồn bông tai Porata trong truyền thuyết, ta sẽ đưa ngươi đến đó ?",
                    "Khiêu chiến\nBoss", "Điểm danh\n+1 Capsule\nBang", "OK", "Đóng");
        }
    }

    @Override
    public void confirmMenu(Player player, int select) {
        if (canOpenNpc(player)) {
            switch (select) {
                case 0 -> {
                    this.createOtherMenu(player, 733, "Thời gian khiêu chiến boss là 30 phút\n Top 5 đánh boss +15 Capsule Bang\n Top 10 đánh boss +10 Capsule Bang\n Top 11 trở lên +5 Capsule Bang\n Người đánh Boss cuối cùng thưởng thêm 10 Capsule Bang\n Mở cửa vào ngày thứ 7 và Chủ nhật hàng tuần.",
                    "Miễn phí", "Đóng");
                }
                case 2 -> {
                    if (player.nPoint.power < 80_000_000_000L) {
                        Service.gI().sendThongBao(player, "KHÔNG ĐỦ SỨC MẠNH");
                    } else {
                        player.type = 5;
                        player.maxTime = 5;
                        Service.gI().Transport(player);
                    }
                }
                default -> {

                }
            }
        }
    }
}