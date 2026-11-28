package services.map;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */
import consts.ConstNpc;
import consts.ConstEvent;
import consts.ConstMap;
import map.Map;
import map.Zone;
import services.Service;
import consts.ConstTask;
import npc.Npc;
import player.Player;
import server.Manager;
import services.TaskService;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class NpcManager {

    public static void refreshHungVuongVisibility() {
        Map village = MapService.gI().getMapById(ConstMap.LANG_ARU);
        if (village == null) {
            return;
        }
        for (Zone zone : village.zones) {
            for (Player player : new ArrayList<>(zone.getPlayers())) {
                if (player != null && player.zone == zone) {
                    sendHungVuongVisibility(player);
                }
            }
        }
    }

    public static void sendHungVuongVisibility(Player player) {
        Service.gI().sendHideNpc(player, ConstNpc.HUNG_VUONG, Manager.EVENT_SEVER != ConstEvent.SU_KIEN_HUNG_VUONG);
    }

    public static Npc getByIdAndMap(int id, int mapId) {
        for (Npc npc : Manager.NPCS) {
            if (npc.tempId == id && npc.mapId == mapId) {
                return npc;
            }
        }
        return null;
    }

    public static Npc getNpc(byte tempId) {
        for (Npc npc : Manager.NPCS) {
            if (npc.tempId == tempId) {
                return npc;
            }
        }
        return null;
    }

    public static List<Npc> getNpcsByMapPlayer(Player player) {
    List<Npc> list = new ArrayList<>();
    if (player.zone != null) {
        for (Npc npc : player.zone.map.npcs) {
            // Điều kiện loại trừ NPC QUẢ TRỨNG
            if (npc.tempId == ConstNpc.QUA_TRUNG && player.mabuEgg == null && player.zone.map.mapId == (21 + player.gender)) {
                continue;
            } 
            else if (npc.tempId == ConstNpc.CALICK && TaskService.gI().getIdTask(player) < ConstTask.TASK_21_0) {
                continue;
            } 
            else if (npc.tempId == ConstNpc.QUOC_VUONG && player.nPoint.power < 17000000000L) {
                continue;
            }
            list.add(npc);
        }
    }
    return list;
}

}
