package server;

import consts.ConstNpc;
import managers.GiftCodeManager;
import managers.boss.*;
import item.Item;
import player.Pet;
import player.Player;
import network.SessionManager;
import services.ItemService;
import services.PetService;
import services.Service;
import services.func.Input;
import services.map.ChangeMapService;
import services.map.NpcService;
import services.player.InventoryService;
import utils.SystemMetrics;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import services.TaskService;
import skill.Skill;
import utils.Logger;
import services.dungeon.TreasureUnderSeaService;
import services.dungeon.DestronGasService;
import services.dungeon.SnakeWayService;
import task.KolTaskService;

public class Command {

    private static Command instance;

    private final Map<String, Consumer<Player>> adminCommands = new HashMap<>();
    private final Map<String, BiConsumer<Player, String>> parameterizedCommands = new HashMap<>();

    public static Command gI() {
        if (instance == null) {
            instance = new Command();
        }
        return instance;
    }

    private Command() {
        initAdminCommands();
        initParameterizedCommands();
    }

    private void initAdminCommands() {
        adminCommands.put("gift", player -> GiftCodeManager.gI().checkInfomationGiftCode(player));
        adminCommands.put("boss", player -> BossManager.gI().showBossDashboard(player));
        adminCommands.put("broly", player -> BrolyManager.gI().showListBoss(player));
        adminCommands.put("antrom", player -> AnTromManager.gI().showListBoss(player));
        adminCommands.put("menu", player -> NpcService.gI().createMenuConMeo(player, ConstNpc.MENU_ADMIN, -1,
                "|0|Time start: " + ServerManager.timeStart + "\nClients: " + Client.gI().getPlayers().size()
                + " người chơi\n Sessions: " + SessionManager.gI().getNumSession() + "\nThreads: " + Thread.activeCount()
                + " luồng" + "\n" + SystemMetrics.ToString(),
                "Ngọc rồng", "Đệ tử", "Bảo trì", "Tìm kiếm\nngười chơi", "Boss", "Đóng"));
        
        adminCommands.put("item", player -> Input.gI().createFormGiveItem(player));
        adminCommands.put("getitem", player -> Input.gI().createFormGetItem(player));
        adminCommands.put("d", player -> Service.gI().setPos(player, player.location.x, player.location.y + 10));
        adminCommands.put("hs", player -> {
            for (Skill skill : player.playerSkill.skills) {
                skill.lastTimeUseThisSkill = System.currentTimeMillis() - (long) skill.coolDown;
            }
            Service.gI().sendTimeSkill(player);
        });
        adminCommands.put("donebd", player -> {
            boolean ok = TreasureUnderSeaService.gI().finishNow(player);
            Service.gI().sendThongBao(player, ok ? "Đã kết thúc BĐKB ngay lập tức." : "Không có phiên BĐKB đang mở cho bang của bạn.");
        });
        adminCommands.put("donekg", player -> {
            boolean ok = DestronGasService.gI().finishNow(player);
            Service.gI().sendThongBao(player, ok ? "Đã kết thúc KGHD ngay lập tức." : "Không có phiên KGHD đang mở cho bang của bạn.");
        });
        adminCommands.put("donerd", player -> {
            boolean ok = SnakeWayService.gI().finishNow(player);
            Service.gI().sendThongBao(player, ok ? "Đã kết thúc CDRD ngay lập tức." : "Không có phiên CDRD đang mở cho bang của bạn.");
        });
        adminCommands.put("donekol", player -> {
            if (player.kolTask == null) {
                KolTaskService.createTaskKolNull(player);
            }
            player.kolTask.count = player.kolTask.maxCount;
            player.kolTask.claimed = false;
            Service.gI().sendThongBao(player, "Đã hoàn thành nhiệm vụ KOL hiện tại! Hãy đến gặp Quy Lão Kame để nhận thưởng.");
        });
    }

    private void initParameterizedCommands() {
        parameterizedCommands.put("m ", (player, text) -> {
        try {
            String mapIdStr = text.replace("m ", "").trim();
            if (mapIdStr.isEmpty()) {
                return;
        }
        int mapId = Integer.parseInt(mapIdStr);
        ChangeMapService.gI().changeMapInYard(player, mapId, -1, -1);
            } catch (NumberFormatException e) {
                Logger.logError("Lỗi khi parse mapId: " + text, e);
            } 
        });

        parameterizedCommands.put("toado", (player, text) -> {
            Service.gI().sendThongBaoOK(player, "x: " + player.location.x + " - y: " + player.location.y);
        });
        parameterizedCommands.put("n", (player, text) -> {
                    int idTask = Integer.parseInt(text.replaceAll("n", ""));
                    player.playerTask.taskMain.id = idTask - 1;
                    player.playerTask.taskMain.index = 0;
                    TaskService.gI().sendNextTaskMain(player);
        });
        parameterizedCommands.put("i ", (player, text) -> {
            try {
                String[] parts = text.trim().split(" ");
                if (parts.length < 2) {
                    Service.gI().sendThongBao(player, "Cú pháp sai. Dùng: i <itemId> [số lượng]");
                    return;
                }

                int itemId = Integer.parseInt(parts[1]);
                int quantity = (parts.length >= 3) ? Integer.parseInt(parts[2]) : 1;

                if (quantity <= 0) {
                    Service.gI().sendThongBao(player, "Số lượng phải lớn hơn 0");
                    return;
                }

                for (int i = 0; i < quantity; i++) {
                    Item item = ItemService.gI().createNewItem((short) itemId);
                    List<Item.ItemOption> ops = ItemService.gI().getListOptionItemShop((short) itemId);
                    if (!ops.isEmpty()) {
                        item.itemOptions = ops;
                    }
                    InventoryService.gI().addItemBag(player, item);
                }

                InventoryService.gI().sendItemBags(player);
                String itemName = ItemService.gI().getTemplate((short) itemId).name;
                Service.gI().sendThongBao(player, "GET " + quantity + "x " + itemName + " [" + itemId + "] SUCCESS !");
            } catch (NumberFormatException e) {
                Service.gI().sendThongBao(player, "Lỗi: Item ID và số lượng phải là số hợp lệ.");
            } catch (Exception e) {
                Service.gI().sendThongBao(player, "Lỗi khi xử lý lệnh: " + e.getMessage());
            }
        });
    }

    public void chat(Player player, String text) {
        if (!check(player, text)) {
            Service.gI().chat(player, text);
        }
    }

    public boolean check(Player player, String text) {
        if (player.isAdmin()) {
            if (adminCommands.containsKey(text)) {
                adminCommands.get(text).accept(player);
                return true;
            }

            for (Map.Entry<String, BiConsumer<Player, String>> entry : parameterizedCommands.entrySet()) {
                if (text.startsWith(entry.getKey())) {
                    entry.getValue().accept(player, text);
                    return true;
                }
            }
        }

        if (text.startsWith("ten con la ")) {
            PetService.gI().changeNamePet(player, text.replaceAll("ten con la ", ""));
        }

        if (player.pet != null) {
            switch (text) {
                case "di theo", "follow" ->
                    player.pet.changeStatus(Pet.FOLLOW);
                case "bao ve", "protect" ->
                    player.pet.changeStatus(Pet.PROTECT);
                case "tan cong", "attack" ->
                    player.pet.changeStatus(Pet.ATTACK);
                case "ve nha", "go home" ->
                    player.pet.changeStatus(Pet.GOHOME);
                case "bien hinh" ->
                    player.pet.transform();
            }
        }
        return false;
    }
}
