package task;

import player.Player;
import services.ItemService;
import services.Service;
import services.player.InventoryService;
import item.Item;
import server.Manager;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import org.json.simple.parser.ParseException;

public class KolTaskService {

    public static synchronized void doneTaskKolBoMong(Player player) {
        createTaskKolNull(player);
        if (player.playerTask != null && player.playerTask.sideTask != null
                && player.playerTask.sideTask.level == consts.ConstTask.VERY_HARD) {
            increaseCount(player);
        }
    }

    public static synchronized void doneTaskKolKillMob(Player player) {
        createTaskKolNull(player);
        if (player.kolTask.missionId == 2) {
            increaseCount(player);
        }
    }

    public static synchronized void doneTaskKolTreasureUnderSea(Player player) {
        createTaskKolNull(player);
        if (player.kolTask.missionId == 3) {
            increaseCount(player);
        }
    }

    public static synchronized void doneTaskKolMartialArtsTournament(Player player) {
        createTaskKolNull(player);
        if (player.kolTask.missionId == 4) {
            increaseCount(player);
        }
    }

    public static synchronized void doneTaskKolGauTuongCuop(Player player) {
        createTaskKolNull(player);
        if (player.kolTask.missionId == 5) {
            increaseCount(player);
        }
    }

    public static synchronized void doneTaskKolKillAnyMob(Player player) {
        createTaskKolNull(player);
        if (player.kolTask.missionId == 6) {
            increaseCount(player);
        }
    }

    private static void increaseCount(Player player) {
        player.kolTask.count++;
        if (player.kolTask.count > player.kolTask.maxCount) {
            player.kolTask.count = player.kolTask.maxCount;
        }
    }
    
    public static void createTaskKolNull(Player player) {
        if (player.kolTask == null) {
            KolTaskTemplate chosen = null;
            if (Manager.KOL_TASKS_TEMPLATE != null && !Manager.KOL_TASKS_TEMPLATE.isEmpty()) {
                for (KolTaskTemplate tpl : Manager.KOL_TASKS_TEMPLATE.values()) {
                    if (tpl == null) continue;
                    if (chosen == null || tpl.id < chosen.id) {
                        chosen = tpl;
                    }
                }
            }
            KolTask t = new KolTask();
            if (chosen != null) {
                t.missionId = chosen.id;
                t.name = chosen.name;
                t.description = chosen.description;
                t.maxCount = chosen.maxCount;
            } else {
                t.missionId = -1;
                t.name = "Nhiệm vụ";
                t.description = "Chưa có nhiệm vụ KOl mới";
                t.maxCount = 1;
            }
            t.count = 0;
            t.claimed = false;
            player.kolTask = t;
        }
    }

    public static void newTaskKol(Player player) {
        createTaskKolNull(player);
        if (player.kolTask.isDone() && !player.kolTask.claimed) {
            return;
        }
        if (Manager.KOL_TASKS_TEMPLATE == null || Manager.KOL_TASKS_TEMPLATE.isEmpty()) {
        }
        KolTaskTemplate nextTask = null;
        int currentTaskId = player.kolTask.missionId;
        for (KolTaskTemplate tpl : Manager.KOL_TASKS_TEMPLATE.values()) {
            if (tpl != null && tpl.active && tpl.id > currentTaskId) {
                if (nextTask == null || tpl.id < nextTask.id) {
                    nextTask = tpl;
                }
            }
        }
        if (nextTask == null) {
            for (KolTaskTemplate tpl : Manager.KOL_TASKS_TEMPLATE.values()) {
                if (tpl != null && tpl.active) {
                    if (nextTask == null || tpl.id < nextTask.id) {
                        nextTask = tpl;
                    }
                }
            }
        }
        if (nextTask != null) {
            player.kolTask.missionId = nextTask.id;
            player.kolTask.name = nextTask.name;
            player.kolTask.description = nextTask.description;
            player.kolTask.maxCount = nextTask.maxCount;
            player.kolTask.count = 0;
            player.kolTask.claimed = false;
        } else {
            player.kolTask.missionId = -1;
            player.kolTask.name = "Nhiệm vụ";
            player.kolTask.description = "Chưa có nhiệm vụ KOl mới";
            player.kolTask.maxCount = 1;
            player.kolTask.count = 0;
            player.kolTask.claimed = false;
            Service.gI().sendThongBao(player, "Bạn đã hoàn thành tất cả nhiệm vụ KOL!");
        }
    }

    public static void claimReward(Player player) {
        createTaskKolNull(player);
        if (player.kolTask != null && player.kolTask.isDone() && !player.kolTask.claimed) {
            KolTaskTemplate temp = Manager.KOL_TASKS_TEMPLATE != null ? Manager.KOL_TASKS_TEMPLATE.get(player.kolTask.missionId) : null;
            if (temp != null && temp.rewardData != null && !temp.rewardData.trim().isEmpty()) {
                try {
                    if (InventoryService.gI().getCountEmptyBag(player) >= 1) {
                        Item it = dataReward(temp.rewardData);
                        if (it != null && InventoryService.gI().addItemBag(player, it)) {
                            InventoryService.gI().sendItemBags(player);
                            Service.gI().sendThongBao(player, "Bạn đã nhận được " + it.quantity + "x " + it.template.name);
                            player.kolTask.claimed = true;
                        } else {
                            Service.gI().sendThongBao(player, "Không thể thêm vật phẩm thưởng vào túi đồ");
                        }
                    } else {
                        Service.gI().sendThongBao(player, "Hành trang không đủ chỗ trống để nhận thưởng!");
                    }
                } catch (Exception e) {
                    Service.gI().sendThongBao(player, "Không thể trao thưởng, vui lòng thử lại");
                }
            } else {
                player.kolTask.claimed = true;
                Service.gI().sendThongBao(player, "Hoàn thành nhiệm vụ KOL!");
            }
        } else if (player.kolTask != null && !player.kolTask.isDone()) {
            Service.gI().sendThongBao(player, "Chưa hoàn thành nhiệm vụ KOL");
        } else {
            Service.gI().sendThongBao(player, "Bạn đã nhận thưởng nhiệm vụ này rồi");
        }
    }

    private static Item dataReward(String rewardData) {
        try {
            JSONArray rewardArray = (JSONArray) JSONValue.parseWithException(rewardData.trim());
            if (rewardArray == null || rewardArray.isEmpty()) {
                return null; 
            }
            JSONObject rewardObject = (JSONObject) rewardArray.get(0);
            int itemId = Integer.parseInt(rewardObject.get("id").toString());
            int quantity = Integer.parseInt(rewardObject.get("quantity").toString());
            if (quantity <= 0) quantity = 1;
            Item item = ItemService.gI().createNewItem((short) itemId);
            if (item == null || item.template == null) {
                return null; 
            }
            item.quantity = quantity;
            JSONArray optionsArray = (JSONArray) rewardObject.get("options");
            if (optionsArray != null) {
                for (Object opt : optionsArray) {
                    JSONObject optionObject = (JSONObject) opt;
                    int optionId = Integer.parseInt(optionObject.get("id").toString());
                    int param = Integer.parseInt(optionObject.get("param").toString());
                    item.itemOptions.add(new Item.ItemOption(optionId, param));
                }
            }
            return item; 
        } catch (NumberFormatException | ParseException e) {
            return null;
        }
    }

    public static String getItemNameById(int itemId) {
        try {
            if (Manager.ITEM_TEMPLATES != null && !Manager.ITEM_TEMPLATES.isEmpty()) {
                for (int i = 0; i < Manager.ITEM_TEMPLATES.size(); i++) {
                    if (Manager.ITEM_TEMPLATES.get(i).id == itemId) {
                        return Manager.ITEM_TEMPLATES.get(i).name;
                    }
                }
            }
        } catch (Exception e) {
        }
        return "";
    }
    
    public static String createRewarText(String rewardData) {
        if (rewardData == null || rewardData.trim().isEmpty()) {
            return "";
        }

        try {
            Item item = dataReward(rewardData);
            if (item != null && item.template != null) {
                StringBuilder descriptionBuilder = new StringBuilder();
                descriptionBuilder.append("\nThưởng ").append(item.quantity).append(" ").append(item.template.name);
                if (item.itemOptions != null) {
                    for (Item.ItemOption option : item.itemOptions) {
                        if (option.optionTemplate != null && option.optionTemplate.id == 93) {
                            descriptionBuilder.append(" ").append(option.param).append(" ngày");
                            break; 
                        }
                    }
                }
                return descriptionBuilder.toString();
            }
        } catch (Exception e) {
        }
        return "";
    }
}