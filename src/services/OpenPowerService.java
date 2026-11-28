package services;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @ Zalo: 0818982246 */

import player.NPoint;
import player.Pet;
import player.Player;
import utils.Util;

public class OpenPowerService {
    public static final int COST_SPEED_OPEN_LIMIT_POWER = 100;

    private static OpenPowerService i;

    private OpenPowerService() {}

    public static OpenPowerService gI() {
        if (i == null) {
            i = new OpenPowerService();
        }
        return i;
    }


    public boolean openPowerBasic(Player player) {
        byte curLimit = player.nPoint.limitPower;
        if (curLimit >= NPoint.MAX_LIMIT) {
            Service.gI().sendThongBao(player, "Sức mạnh của bạn đã đạt tới mức tối đa");
            return false;
        }

        // Chỉ người chơi mới có thể tự mở dạng chờ, pet không tự mở được
        if (player.isPet) {
             Service.gI().sendThongBao(((Pet)player).master, "Đệ tử không thể tự mở giới hạn sức mạnh theo cách này.");
             return false;
        }

        if (!player.itemTime.isOpenPower && player.nPoint.canOpenPower()) {
            player.itemTime.isOpenPower = true;
            player.itemTime.lastTimeOpenPower = System.currentTimeMillis();
            ItemTimeService.gI().sendAllItemTime(player); // Giả sử có ItemTimeService
            Service.gI().sendThongBao(player, "Bắt đầu quá trình mở giới hạn sức mạnh.");
            return true;
        } else {
             if (player.itemTime.isOpenPower) {
                 Service.gI().sendThongBao(player, "Đang trong quá trình mở giới hạn sức mạnh rồi.");
             } else {
                 Service.gI().sendThongBao(player, "Sức mạnh của bạn không đủ để thực hiện hoặc đang có lỗi.");
             }
            return false;
        }
    }
    public boolean openPowerSpeed(Player player) {
        if (player.isPet) {
             if(((Pet)player).master != null){
                 Service.gI().sendThongBao(((Pet) player).master, "Đệ tử không thể dùng chức năng mở giới hạn nhanh.");
             }
            return false; // Pet không được dùng
        }
        if (player.pet == null) { 
            Service.gI().sendThongBao(player, "Bạn cần có đệ tử để sử dụng chức năng mở giới hạn sức mạnh nhanh.");
            return false; // Không có đệ tử, không thể mở nhanh
        }
        byte curLimit = player.nPoint.limitPower;
        long currentPower = player.nPoint.power;
        long requiredPower = player.nPoint.getPowerLimit(); 
        Player notifyTarget = player;
        String who = "ngươi";
        if (curLimit >= NPoint.MAX_LIMIT) {
            Service.gI().sendThongBao(notifyTarget, "Sức mạnh của bạn đã đạt tới mức tối đa");
            return false;
        }
        if (currentPower >= requiredPower) {
            player.nPoint.limitPower++;
            Service.gI().sendThongBao(notifyTarget, "Giới hạn sức mạnh của bạn đã được tăng lên " + Util.numberToMoney(player.nPoint.getPowerNextLimit()));
            return true;
        } else {
            String msg = "Cần đạt " + Util.numberToMoney(requiredPower) + " sức mạnh để mở giới hạn tiếp theo";
            Service.gI().sendThongBao(notifyTarget, msg);
            return false;
        }
    }
}