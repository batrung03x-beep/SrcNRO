package services.func;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */
import boss.miniboss.SoiHecQuyn;
import boss.miniboss.XinBaTo;
import services.shenron.SummonDragon;
import combine.CombineService;
import consts.ConstItem;
import radar.Card;
import services.RadarService;
import radar.RadarCard;
import consts.ConstMap;
import item.Item;
import consts.ConstNpc;
import consts.ConstPlayer;
import consts.ConstTaskBadges;
import item.Item.ItemOption;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import map.ItemMap;
import map.Zone;
import player.Inventory;
import services.map.NpcService;
import player.Player;
import skill.Skill;
import network.Message;
import services.map.ChangeMapService;
import utils.SkillUtil;
import services.Service;
import utils.Util;
import network.MySession;
import services.ItemService;
import services.ItemTimeService;
import services.PetService;
import services.RewardService;
import services.player.PlayerService;
import services.TaskService;
import services.player.InventoryService;
import services.map.MapService;
import services.dungeon.NgocRongNamecService;
import services.map.ItemMapService;
import services.shenron.ShenronService;
import task.BadgesTaskService;
import utils.Logger;

public class UseItem {

    private static final int ITEM_BOX_TO_BODY_OR_BAG = 0;
    private static final int ITEM_BAG_TO_BOX = 1;
    private static final int ITEM_BODY_TO_BOX = 3;
    private static final int ITEM_BAG_TO_BODY = 4;
    private static final int ITEM_BODY_TO_BAG = 5;
    private static final int ITEM_BAG_TO_PET_BODY = 6;
    private static final int ITEM_BODY_PET_TO_BAG = 7;

    private static final byte DO_USE_ITEM = 0;
    private static final byte DO_THROW_ITEM = 1;
    private static final byte ACCEPT_THROW_ITEM = 2;
    private static final byte ACCEPT_USE_ITEM = 3;

    private static UseItem instance;
    private UseItem() {

    }

    public static UseItem gI() {
        if (instance == null) {
            instance = new UseItem();
        }
        return instance;
    }

    public void getItem(MySession session, Message msg) {
        Player player = session.player;
        if (player == null) {
            return;
        }
        TransactionService.gI().cancelTrade(player);
        try {
            int type = msg.reader().readByte();
            int index = msg.reader().readByte();
            if (index == -1) {
                return;
            }
            switch (type) {
                case ITEM_BOX_TO_BODY_OR_BAG -> {
                    if (player.zone.map.mapId == 102) {
                        InventoryService.gI().itemBoxToBodyOrBag1(player, index);
                    } else {
                        InventoryService.gI().itemBoxToBodyOrBag(player, index);
                        TaskService.gI().checkDoneTaskGetItemBox(player);
                    }
                }
                case ITEM_BAG_TO_BOX -> {
                    if (player.zone.map.mapId == 102) {
                        InventoryService.gI().itemBagToBox1(player, index);
                    } else {
                        InventoryService.gI().itemBagToBox(player, index);
                    }
                }
                case ITEM_BODY_TO_BOX -> InventoryService.gI().itemBodyToBox(player, index);
                case ITEM_BAG_TO_BODY -> InventoryService.gI().itemBagToBody(player, index);
                case ITEM_BODY_TO_BAG -> InventoryService.gI().itemBodyToBag(player, index);
                case ITEM_BAG_TO_PET_BODY -> InventoryService.gI().itemBagToPetBody(player, index);
                case ITEM_BODY_PET_TO_BAG -> InventoryService.gI().itemPetBodyToBag(player, index);
            }
            if (player.setClothes != null) {
                player.setClothes.setup();
            }
            if (player.pet != null) {
                player.pet.setClothes.setup();
            }
            player.setClanMember();
            Service.gI().sendFlagBag(player);
            Service.gI().point(player);
            Service.gI().sendSpeedPlayer(player, -1);
        } catch (IOException e) {
            Logger.logException(UseItem.class, e);

        }
    }

    public Item finditem(Player player, int iditem) {
        for (Item item : player.inventory.itemsBag) {
            if (item.isNotNullItem() && item.template.id == iditem) {
                return item;
            }
        }
        return null;
    }

    public void doItem(Player player, Message _msg) {
        TransactionService.gI().cancelTrade(player);
        Message msg = null;
        byte type;
        try {
            type = _msg.reader().readByte();
            int where = _msg.reader().readByte();
            int index = _msg.reader().readByte();
            switch (type) {
                case DO_USE_ITEM -> {
                    if (player != null && player.inventory != null) {
                        if (index != -1) {
                            if (index < 0) {
                                return;
                            }
                            Item item = player.inventory.itemsBag.get(index);
                            if (item.isNotNullItem()) {
                                if (item.template.type == 7) {
                                    msg = new Message(-43);
                                    msg.writer().writeByte(type);
                                    msg.writer().writeByte(where);
                                    msg.writer().writeByte(index);
                                    msg.writer().writeUTF("Bạn chắc chắn học " + player.inventory.itemsBag.get(index).template.name + "?");
                                    player.sendMessage(msg);
                                } else if (item.template.id == 570) {
                                    if (!Util.isAfterMidnight(player.lastTimeRewardWoodChest)) {
                                        Service.gI().sendThongBao(player, "Hãy chờ đến ngày mai");
                                        return;
                                    }
                                    msg = new Message(-43);
                                    msg.writer().writeByte(type);
                                    msg.writer().writeByte(where);
                                    msg.writer().writeByte(index);
                                    msg.writer().writeUTF("Bạn chắc muốn mở\n" + player.inventory.itemsBag.get(index).template.name + " ?");
                                    player.sendMessage(msg);
                                } else if (item.template.type == 22) {
                                    if (player.zone.items.stream().filter(it -> it != null && it.itemTemplate.type == 22).count() > 2) {
                                        Service.gI().sendThongBaoOK(player, "Mỗi map chỉ đặt được 3 Vệ Tinh");
                                        return;
                                    }
                                    msg = new Message(-43);
                                    msg.writer().writeByte(type);
                                    msg.writer().writeByte(where);
                                    msg.writer().writeByte(index);
                                    msg.writer().writeUTF("Bạn chắc muốn dùng\n" + player.inventory.itemsBag.get(index).template.name + " ?");
                                    player.sendMessage(msg);
                                } else {
                                    UseItem.gI().useItem(player, item, index);
                                }
                            }
                        } else {
                            int iditem = _msg.reader().readShort();
                            Item item = finditem(player, iditem);
                            UseItem.gI().useItem(player, item, index);
                        }
                    }
                }
                case DO_THROW_ITEM -> {
                    if (!(player.zone.map.mapId == 21 || player.zone.map.mapId == 22 || player.zone.map.mapId == 23)) {
                        Item item = null;
                        if (index < 0) {
                            return;
                        }
                        if (where == 0) {
                            item = player.inventory.itemsBody.get(index);
                        } else {
                            item = player.inventory.itemsBag.get(index);
                        }

                        if (item.isNotNullItem() && item.template.id == 570) {
                            Service.gI().sendThongBao(player, "Không thể bỏ vật phẩm này.");
                            return;
                        }
                        if (!item.isNotNullItem()) {
                            return;
                        }
                        msg = new Message(-43);
                        msg.writer().writeByte(type);
                        msg.writer().writeByte(where);
                        msg.writer().writeByte(index);
                        msg.writer().writeUTF("Bạn chắc chắn muốn vứt " + item.template.name + "?");
                        player.sendMessage(msg);
                    } else {
                        Service.gI().sendThongBao(player, "Không thể thực hiện");
                    }
                }
                case ACCEPT_THROW_ITEM -> {
                    InventoryService.gI().throwItem(player, where, index);
                    Service.gI().point(player);
                    InventoryService.gI().sendItemBags(player);
                }
                case ACCEPT_USE_ITEM -> UseItem.gI().useItem(player, player.inventory.itemsBag.get(index), index);
            }
        } catch (IOException e) {
            Logger.logException(UseItem.class, e);
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }

    private void useItem(Player pl, Item item, int indexBag) {
        if (item != null && item.isNotNullItem()) {

            if (item.template.id == 570) {
                if (!Util.isAfterMidnight(pl.lastTimeRewardWoodChest)) {
                    Service.gI().sendThongBao(pl, "Hãy chờ đến ngày mai");
                } else {
                    openRuongGo(pl);
                }
                return;
            }
            if (item.template.strRequire <= pl.nPoint.power) {
                switch (item.template.type) {
                    case 33:
                        UseCard(pl, item);
                        break;
                    case 7: 
                        learnSkill(pl, item);
                        break;
                    case 6: 
                        this.eatPea(pl);
                        break;
                    case 12: 
                        controllerCallRongThan(pl, item);
                        break;
                    case 23: 
                    case 24: 
                        openRuongRongThan(pl, item);
                        InventoryService.gI().itemBagToBody(pl, indexBag);
                        break;
                    case 11:
                        InventoryService.gI().itemBagToBody(pl, indexBag);
                        Service.gI().sendFlagBag(pl);
                        break;
                    case 72: {
                        InventoryService.gI().itemBagToBody(pl, indexBag);
                        Service.gI().sendPetFollow(pl, (short) (item.template.iconID - 1));
                        break;
                    }
                    case 98: {
                        InventoryService.gI().itemBagToBody(pl, indexBag);
                        Service.gI().sendEffPlayer(pl);
                        break;
                    }
                    case 30: {
                        InventoryService.gI().itemBagToBody(pl, indexBag);
                        break;
                    }
                    case 99: {
                        InventoryService.gI().itemBagToBody(pl, indexBag);
                        break;
                    }
                    default:
                        switch (item.template.id) {
                            case 992: 
                                pl.type = 2;
                                pl.maxTime = 5;
                                Service.gI().Transport(pl);
                                break;
                            case 361:
                                pl.idGo = (short) Util.nextInt(0, 6);
                                NgocRongNamecService.gI().menuCheckTeleNamekBall(pl);
                                InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                                InventoryService.gI().sendItemBags(pl);
                                break;
                            case 908:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 891, 892, 893, "Pet Thỏ Ú");
                                Service.gI().point(pl);
                                break;
                            case 909:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 894, 895, 896, "Pet Thỏ ốm");
                                Service.gI().point(pl);
                                break;
                            case 910:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 897, 898, 899, "Pet Thỏ mập");
                                Service.gI().point(pl);
                                break;
                            case 916:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 925, 926, 927, "Pet Lính bảo vệ tròn");
                                Service.gI().point(pl);
                                break;
                            case 917:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 928, 929, 930, "Pet Lính bảo vệ vuông");
                                Service.gI().point(pl);
                                break;
                            case 918:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 931, 932, 933, "Pet Lính bảo vệ tam giác");
                                Service.gI().point(pl);
                                break;
                            case 919:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 934, 935, 936, "Pet Búp bê");
                                Service.gI().point(pl);
                                break;
                            case 936:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 718, 719, 720, "Pet Tuần lộc nhí");
                                Service.gI().point(pl);
                                break;
                            case 942:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 966, 967, 968, "Pet Hổ mặp vàng");
                                Service.gI().point(pl);
                                break;
                            case 943:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 969, 970, 971, "Pet Hổ mặp trắng");
                                Service.gI().point(pl);
                                break;
                            case 944:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 972, 973, 974, "Pet Hổ mặp xanh");
                                Service.gI().point(pl);
                                break;
                            case 967:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1050, 1051, 1052, "Mèo mun đột biến");
                                Service.gI().point(pl);
                                break;
                            case 1008:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1074, 1075, 1076, "Pet Cua đỏ");
                                Service.gI().point(pl);
                                break;
                            case 1039:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1089, 1090, 1091, "Pet Thỏ ốm");
                                Service.gI().point(pl);
                                break;
                            case 1040:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1092, 1093, 1094, "Pet Thỏ mập");
                                Service.gI().point(pl);
                                break;
                            case 1046:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, -1, -1, -1, "Pet Khỉ Bong Bóng");
                                Service.gI().point(pl);
                                break;
                            case 1107:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1155, 1156, 1157, "Pet Bí Ma Vương");
                                Service.gI().point(pl);
                                break;
                            case 1114:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1158, 1159, 1160, "Pet Ma vàng phù thủy");
                                Service.gI().point(pl);
                                break;
                            case 1188:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1183, 1184, 1185, "Pet mèo đen đuôi vàng");
                                Service.gI().point(pl);
                                break;
                            case 1202:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1201, 1202, 1203, "Pet mèo trắng đuôi vàng");
                                Service.gI().point(pl);
                                break;
                            case 1203:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1201, 1202, 1203, "Pet mèo trắng đuôi vàng");
                                Service.gI().point(pl);
                                break;
                            case 1207:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1077, 1078, 1079, "Pet Minion");
                                Service.gI().point(pl);
                                break;
                            case 1224:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1227, 1228, 1229, "Pet Voi Chín Ngà");
                                Service.gI().point(pl);
                                break;
                            case 1225:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1233, 1234, 1235, "Pet Gà Chín Cựa");
                                Service.gI().point(pl);
                                break;
                            case 1226:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1230, 1231, 1232, "Pet Ngựa Chín Hồng mao");
                                Service.gI().point(pl);
                                break;
                            case 1243:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1245, 1246, 1247, "Pet bọ cánh cứng");
                                Service.gI().point(pl);
                                break;
                            case 1244:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1248, 1249, 1250, "Pet ngài đêm");
                                Service.gI().point(pl);
                                break;
                            case 1256:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1267, 1268, 1269, "Pet heo bướm");
                                Service.gI().point(pl);
                                break;
                            case 1318:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1299, 1300, 1301, "Pet Mông Quỷ");
                                Service.gI().point(pl);
                                break;
                            case 1347:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1302, 1303, 1304, "Pet Mèo Phù Thủy");
                                Service.gI().point(pl);
                                break;
                            case 1414:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1341, 1342, 1343, "Pet Shiba");
                                Service.gI().point(pl);
                                break;
                            case 1435:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1347, 1348, 1349, "Pet chim cánh cụt");
                                Service.gI().point(pl);
                                break;
                            case 1452:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1365, 1366, 1367, "Pet Ông già Noel");
                                Service.gI().point(pl);
                                break;
                            case 1458:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1368, 1369, 1370, "Pet Shiba đeo nơ");
                                Service.gI().point(pl);
                                break;
                            case 1482:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1398, 1399, 1400, "Pet rồng Pikachu thanh long");
                                Service.gI().point(pl);
                                break;
                            case 1497:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1401, 1402, 1403, "Pet rồng con thần tài");
                                Service.gI().point(pl);
                                break;
                            case 1550:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1428, 1429, 1430, "Pet Godzilla");
                                Service.gI().point(pl);
                                break;
                            case 1551:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1425, 1426, 1427, "Pet Kong");
                                Service.gI().point(pl);
                                break;
                            case 1564:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1437, 1438, 1439, "Pet Po");
                                Service.gI().point(pl);
                                break;
                            case 1568:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1443, 1444, 1445, "Pet Shimo");
                                Service.gI().point(pl);
                                break;
                            case 1573:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1446, 1447, 1448, "Pet Xe tăng Santa");
                                Service.gI().point(pl);
                                break;
                            case 1596:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1473, 1474, 1475, "Pet Albart");
                                Service.gI().point(pl);
                                break;
                            case 1597:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1473, 1474, 1475, "Pet Albart Cup");
                                Service.gI().point(pl);
                                break;
                            case 1611:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1488, 1494, 1495, "Pet Que kem");
                                Service.gI().point(pl);
                                break;
                            case 1620:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1496, 1497, 1498, "Pet Baby Shark");
                                Service.gI().point(pl);
                                break;
                            case 1629:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1505, 1506, 1507, "Pet Capybara đeo ba lô");
                                Service.gI().point(pl);
                                break;
                            case 1630:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1508, 1509, 1510, "Pet Capybara xì mũi");
                                Service.gI().point(pl);
                                break;
                            case 1631:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1513, 1516, 1517, "Pet Zịt vàng bối rối");
                                Service.gI().point(pl);
                                break;
                            case 1633:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1523, 1524, 1525, "Pet Mini Desutoron Gas");
                                Service.gI().point(pl);
                                break;
                            case 1654:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1526, 1529, 1530, "Pet Cerberus");
                                Service.gI().point(pl);
                                break;
                            case 1668:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1550, 1551, 1552, "Pet Capybara hồng");
                                Service.gI().point(pl);
                                break;
                            case 1682:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1558, 1559, 1560, "Pet Hải Ly");
                                Service.gI().point(pl);
                                break;
                            case 1683:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1561, 1562, 1563, "Pet Hải Ly Ong Vàng");
                                Service.gI().point(pl);
                                break;
                            case 1686:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1572, 1573, 1574, "Pet Thỏ Ú");
                                Service.gI().point(pl);
                                break;
                            case 1559:
                                UseItem.gI().CapsuleKichHoat(pl);
                                break;
                            case 1750:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1464, 1465, 1466, "Pet Khủng Long ngok");
                                Service.gI().point(pl);
                                break;
                            case 1775:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1691, 1692, 1693, "Baby Secret");
                                Service.gI().point(pl);
                                break;
                            case 1776:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1694, 1695, 1696, "Baby Rabbit");
                                Service.gI().point(pl);
                                break;
                            case 1777:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1697, 1698, 1699, "Baby Dino");
                                Service.gI().point(pl);
                                break;
                            case 1778:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1700, 1701, 1702, "Baby Panda");
                                Service.gI().point(pl);
                                break;
                            case 1761:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1665, 1666, 1667, "Pet Chó Địa Ngục");
                                Service.gI().point(pl);
                                break;
                            case 1961:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1730, 1731, 1732, "Rồng nhí 1 sao");
                                Service.gI().point(pl);
                                break;
                            case 1962:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1733, 1734, 1735, "Rồng nhí 2 sao");
                                Service.gI().point(pl);
                                break;
                            case 1963:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1736, 1737, 1738, "Rồng nhí 3 sao");
                                Service.gI().point(pl);
                                break;
                            case 1964:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1739, 1740, 1741, "Rồng nhí 4 sao");
                                Service.gI().point(pl);
                                break;
                            case 1965:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1742, 1743, 1744, "Rồng nhí 5 sao");
                                Service.gI().point(pl);
                                break;
                            case 1966:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1745, 1746, 1747, "Rồng nhí 6 sao");
                                Service.gI().point(pl);
                                break;
                            case 1967:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1748, 1749, 1750, "Rồng nhí 7 sao");
                                Service.gI().point(pl);
                                break;
                            case 1802:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1763, 1764, 1765, "Pikachu");
                                Service.gI().point(pl);
                                break;
                            case 1803:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1766, 1767, 1768, "Charmander");
                                Service.gI().point(pl);
                                break;
                            case 1804:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1769, 1770, 1771, "Squirtle");
                                Service.gI().point(pl);
                                break;
                            case 1805:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1772, 1773, 1774, "Bullbasaur");
                                Service.gI().point(pl);
                                break;
                            case 1806:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1781, 1782, 1783, "Meowth");
                                Service.gI().point(pl);
                                break;
                            case 1807:
                                InventoryService.gI().itemBagToBody(pl, indexBag);
                                PetService.Pet2(pl, 1775, 1776, 1778, "Meowtwo");
                                Service.gI().point(pl);
                                break;
                            case 211:
                            case 212: 
                                eatGrapes(pl, item);
                                break;
                            case 460:
                                giveBoneToSoi(pl, item);
                                break;
                            case 456:
                                givewaterToXinBaTo(pl);
                                break;
                            case 962:
                                Briar_C5(pl, item);
                                break;
                            case 963:
                                Briar_C7(pl, item);
                                break;
                            case 342:
                            case 343:
                            case 344:
                            case 345:
                                if (pl.zone.items.stream().filter(it -> it != null && it.itemTemplate.type == 22).count() < 3) {
                                    Service.gI().dropSatellite(pl, item, pl.zone, pl.location.x, pl.location.y);
                                    InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                                } else {
                                    Service.gI().sendThongBaoOK(pl, "Mỗi map chỉ đặt được 3 Vệ Tinh");
                                }
                                break;
                            case 380: //cskb
                                openCSKB(pl, item);
                                break;
                            case 1968:
                                openGoldenDragonPupEgg(pl, item);
                                break;
                            case 1773:
                                openBabyBox(pl, item);
                                break;
                            case 1757:
                                openCadicBox(pl, item);
                                break;
                            case 381:
                            case 382:
                            case 383:
                            case 384:
                            case 385:
                            case 379:
                            case 638:        
                            case 579:
                            case 1045:
                            case 663:
                            case 664:
                            case 665:
                            case 666:
                            case 667: 
                            case 764: 
                            case 1150:
                            case 1151:
                            case 1152:
                            case 1153:
                            case 1154:
                            case 1233:
                            case 1532:
                            case 1628:
                                useItemTime(pl, item);
                                break;
                            case 880:
                            case 881:
                            case 882:
                                if (pl.itemTime.isEatMeal2) {
                                    Service.gI().sendThongBao(pl, "Chỉ được sử dụng 1 cái");
                                    break;
                                }
                                useItemTime(pl, item);
                                break;
                            case 521:
                                useTDLT(pl, item);
                                break;
                            case 454:
                                UseItem.gI().usePorata(pl);
                                break;
                            case 921:
                                UseItem.gI().usePorata2(pl);
                                break;
                            case 1798:
                                UseItem.gI().usePorata3(pl);
                                break;
                            case 193:
                                openCapsuleUI(pl);
                                InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                            case 194:
                                openCapsuleUI(pl);
                                break;
                            case 401:
                                changePet(pl, item);
                                break;
                            case 402: 
                            case 403:
                            case 404: 
                            case 759:
                                upSkillPet(pl, item);
                                break;
                            case 726:
                                UseItem.gI().ItemManhGiay(pl, item);
                                break;
                            case 727:
                            case 728:
                                UseItem.gI().ItemSieuThanThuy(pl, item);
                                break;
                            case 1770:
                                UseItem.gI().OpenHopThanlinh(pl, item.template.id);
                                break;
                            case 2001:
                                UseItem.gI().TuiVang(pl, item);
                                break;
                            case 2002:
                                Input.gI().createFormTangRuby(pl);
                                break;
                            case 648:
                                UseItem.gI().NoelItemBox(pl, item);
                                break;
                            case 1171:
                                UseItem.gI().ChuLunBox(pl, item);
                                break;
                            case 1560:
                                if (InventoryService.gI().findItem(pl.inventory.itemsBag, 1561) != null) {
                                    UseItem.gI().RuongNgocRong(pl, item);
                                } else {
                                    Service.gI().sendThongBao(pl, "Bạn không có chía khoá vàng!");
                                }
                                break;
                            case 1170:
                                UseItem.gI().WhisItemBoxEventNoel(pl, item);
                                break;
                            case 736:
                                ItemService.gI().OpenItem736(pl, item);
                                break;
                            case 987:
                                Service.gI().sendThongBao(pl, "Bảo vệ trang bị không bị rớt cấp"); //đá bảo vệ
                                break;
                            case 2006:
                                Input.gI().createFormChangeNameByItem(pl);
                                break;
                            case 457:
                                Service.gI().sendThongBaoAllPlayer("Thỏi vàng chỉ có thể bán vào shop không thể sử dụng!!!");
                                break;
                            case 1575:
                                PhaoHoa_ByBriar(pl,item);
                                break;
                            case 1576:
                                PhaoHoa_ByBriar_Vip(pl,item);
                                break;
                            case 1786:
                                TayakiTrade(pl);
                                break;
                            case 1787:
                                KeoTaoTrade(pl);
                                break;
                            case 1788:
                                QueKemDoiTrade(pl);
                                break;
                            case 1789:
                                MochiTrade(pl);
                                break;
                            case 1790:
                                RauBachTuocTrade(pl);
                                break;
                            case 1791:
                                MiRaMenTrade(pl);
                                break;
                            case 1784:
                                BinhHutNangLuong(pl, item);
                                break;
                            case 1956:
                                openRuongRongThan(pl, item);
                                break;
                        }
                        break;
                }
                TaskService.gI().checkDoneTaskUseItem(pl, item);
                InventoryService.gI().sendItemBags(pl);
            } else {
                Service.gI().sendThongBaoOK(pl, "Sức mạnh không đủ yêu cầu");
            }
        }
    }

    public void openRuongGo(Player player) {
        Item ruongGo = InventoryService.gI().findItemBag(player, 570);
        if (ruongGo != null) {
            int level = InventoryService.gI().getParam(player, 72, 570);
            int requiredSlots = calculateRequiredEmptySlots(level);
            if (InventoryService.gI().getCountEmptyBag(player) < requiredSlots) {
                Service.gI().sendThongBao(player, "Cần ít nhất " + (requiredSlots - InventoryService.gI().getCountEmptyBag(player)) + " ô trống trong hành trang");
            } else {
                player.itemsWoodChest.clear();
                if (level == 0) {
                    InventoryService.gI().subQuantityItemsBag(player, ruongGo, 1);
                    InventoryService.gI().sendItemBags(player);
                    Item item = ItemService.gI().createNewItem((short) 190);
                    item.quantity = 1;  
                    InventoryService.gI().addItemBag(player, item);
                    InventoryService.gI().sendItemBags(player);
                    Service.gI().sendThongBao(player, "reward");
                    return;  
                }
                int baseGoldAmount = 100 * level;  
                int randomFactor = Util.nextInt(-15, 15);
                int goldAmount = baseGoldAmount + (baseGoldAmount * randomFactor / 100);
                Item itemGold = ItemService.gI().createNewItem((short) 190);
                itemGold.quantity = goldAmount * 1000; 
                player.itemsWoodChest.add(itemGold);  
                if (level >= 9) {
                    int quantity = 100 + (level - 9) * 20;
                    Item item77 = ItemService.gI().createNewItem((short) 77);
                    item77.quantity = quantity;
                    player.itemsWoodChest.add(item77);
                }
                int clothesCount = 1;
                if (level >= 5 && level <= 8) {
                    clothesCount = 2;  
                } else if (level >= 10 && level <= 12) {
                    clothesCount = 3; 
                }
                for (int i = 0; i < clothesCount; i++) {
                    int randItemId = randClothes(level); 
                    Item rewardItem = ItemService.gI().createNewItem((short) randItemId);
                    List<Item.ItemOption> ops = ItemService.gI().getListOptionItemShop((short) randItemId);
                    if (ops != null && !ops.isEmpty()) {
                        rewardItem.itemOptions.addAll(ops);  
                    }
                    rewardItem.quantity = 1;  
                    player.itemsWoodChest.add(rewardItem); 
                }
                int[] rewardItems = {17, 18, 19, 20, 380, 381, 382, 383, 384, 385, 1229};
                int rewardCount = 2;
                if (level >= 5 && level <= 8) {
                    rewardCount = 3;
                } else if (level >= 10 && level <= 12) {
                    rewardCount = 4;
                }
                Set<Integer> selectedItems = new HashSet<>();
                while (selectedItems.size() < rewardCount) {
                    int randItemId = rewardItems[Util.nextInt(0, rewardItems.length - 1)];
                    if (!selectedItems.contains(randItemId)) {
                        selectedItems.add(randItemId);
                        Item rewardItem = ItemService.gI().createNewItem((short) randItemId);
                        rewardItem.quantity = Util.nextInt(1, level); 
                        player.itemsWoodChest.add(rewardItem); 
                    }
                }
                int saoPhaLeCount = (level > 9) ? 2 : 1;  
                for (int i = 0; i < saoPhaLeCount; i++) {
                    int rand = Util.nextInt(0, 6);
                    Item level1 = ItemService.gI().createNewItem((short) (441 + rand));
                    level1.itemOptions.add(new Item.ItemOption(95 + rand, (rand == 3 || rand == 4) ? 3 : 5));
                    level1.quantity = Util.nextInt(1, 3);  
                    player.itemsWoodChest.add(level1);  
                }
                int dncCount = (level > 9) ? 2 : 1;
                for (int i = 0; i < dncCount; i++) {
                    int rand = Util.nextInt(0, 4);
                    Item dnc = ItemService.gI().createNewItem((short) (220 + rand));
                    dnc.itemOptions.add(new Item.ItemOption(71 - rand, 0));
                    dnc.quantity = Util.nextInt(1, level * 2);
                    player.itemsWoodChest.add(dnc);
                }
                InventoryService.gI().subQuantityItemsBag(player, ruongGo, 1);
                InventoryService.gI().sendItemBags(player);
                for (Item it : player.itemsWoodChest) {
                    InventoryService.gI().addItemBag(player, it);
                }
                InventoryService.gI().sendItemBags(player);
                player.indexWoodChest = player.itemsWoodChest.size() - 1;
                int i = player.indexWoodChest;
                if (i < 0) {
                    return;
                }
                Item itemWoodChest = player.itemsWoodChest.get(i);
                player.indexWoodChest--;
                String info = "|1|" + itemWoodChest.template.name;
                if (itemWoodChest.quantity > 1) {
                    info += " (x" + itemWoodChest.quantity + ")";
                }
                String info2 = "\n|2|";
                if (!itemWoodChest.itemOptions.isEmpty()) {
                    for (Item.ItemOption io : itemWoodChest.itemOptions) {
                        if (io.optionTemplate.id != 102 && io.optionTemplate.id != 73) {
                            info2 += io.getOptionString() + "\n";
                        }
                    }
                }
                info = (info2.length() > "\n|2|".length() ? (info + info2).trim() : info.trim()) + "\n|0|" + itemWoodChest.template.description;
                NpcService.gI().createMenuConMeo(player, ConstNpc.RUONG_GO, -1, "Bạn nhận được\n"
                        + info.trim(), "OK" + (i > 0 ? " [" + i + "]" : ""));
            }
        }
    }

    public int calculateRequiredEmptySlots(int level) {
        int requiredSlots = 0;
        int baseGoldAmount = 100 * level;
        int randomFactor = Util.nextInt(-15, 15);
        int goldAmount = baseGoldAmount + (baseGoldAmount * randomFactor / 100);
        if (goldAmount > 0) {
            requiredSlots++;
        }
        int clothesCount = 1;
        if (level >= 5 && level <= 8) {
            clothesCount = 2;
        } else if (level >= 10 && level <= 12) {
            clothesCount = 3;
        }
        requiredSlots += clothesCount;
        int rewardCount = 2;

        if (level >= 5 && level <= 8) {
            rewardCount = 3;
        } else if (level >= 10 && level <= 12) {
            rewardCount = 4;
        }
        requiredSlots += rewardCount;
        int saoPhaLeCount = (level > 9) ? 2 : 1;
        requiredSlots += saoPhaLeCount;
        int dncCount = (level > 9) ? 2 : 1;
        requiredSlots += dncCount;
        return requiredSlots;
    }

    private int randClothes(int level) {
        int result = level - Util.nextInt(2, 4);
        if (result < 1) {
            result = 1;
        }
        return ConstItem.LIST_ITEM_CLOTHES[Util.nextInt(0, 2)][Util.nextInt(0, 4)][result];
    }

    private void changePet(Player player, Item item) {
        if (player.pet != null) {
            int gender = player.pet.gender + 1;
            if (gender > 2) {
                gender = 0;
            }
            PetService.gI().changeNormalPet(player, gender);
            InventoryService.gI().subQuantityItemsBag(player, item, 1);
        } else {
            Service.gI().sendThongBao(player, "Không thể thực hiện");
        }
    }

    private void eatGrapes(Player pl, Item item) {
        int percentCurrentStatima = pl.nPoint.stamina * 100 / pl.nPoint.maxStamina;
        if (percentCurrentStatima > 50) {
            Service.gI().sendThongBao(pl, "Thể lực vẫn còn trên 50%");
            return;
        } else if (item.template.id == 211) {
            pl.nPoint.stamina = pl.nPoint.maxStamina;
            Service.gI().sendThongBao(pl, "Thể lực của bạn đã được hồi phục 100%");
        } else if (item.template.id == 212) {
            pl.nPoint.stamina += (pl.nPoint.maxStamina * 20 / 100);
            Service.gI().sendThongBao(pl, "Thể lực của bạn đã được hồi phục 20%");
        }
        InventoryService.gI().subQuantityItemsBag(pl, item, 1);
        InventoryService.gI().sendItemBags(pl);
        PlayerService.gI().sendCurrentStamina(pl);
    }

    private void openCSKB(Player pl, Item item) {
        if (InventoryService.gI().getCountEmptyBag(pl) > 0) {
            short[] temp = {76, 188, 189, 190, 381, 382, 383, 384, 385};
            int[][] gold = {{5000, 20000}};
            byte index = (byte) Util.nextInt(0, temp.length - 1);
            short[] icon = new short[2];
            icon[0] = item.template.iconID;
            if (index <= 3) {
                pl.inventory.gold += Util.nextInt(gold[0][0], gold[0][1]);
                if (pl.inventory.gold > Inventory.LIMIT_GOLD) {
                    pl.inventory.gold = Inventory.LIMIT_GOLD;
                }
                PlayerService.gI().sendInfoHpMpMoney(pl);
                icon[1] = 930;
            } else {
                Item it = ItemService.gI().createNewItem(temp[index]);
                it.itemOptions.add(new ItemOption(73, 0));
                InventoryService.gI().addItemBag(pl, it);
                icon[1] = it.template.iconID;
            }
            InventoryService.gI().subQuantityItemsBag(pl, item, 1);
            InventoryService.gI().sendItemBags(pl);

            CombineService.gI().sendEffectOpenItem(pl, icon[0], icon[1]);
        } else {
            Service.gI().sendThongBao(pl, "Hàng trang đã đầy");
        }
    }

    private void useItemTime(Player pl, Item item) {
        switch (item.template.id) {
            case 379 -> {
                pl.itemTime.lastTimeUseMayDo = System.currentTimeMillis();
                pl.itemTime.isUseMayDo = true;
                InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                break;
            }

            case 381 -> {
                if (pl.itemTime.isUseCuongNo2) {
                    Service.gI().sendThongBao(pl, "Chỉ có thể sự dụng cùng lúc 1 vật phẩm bổ trợ cùng loại");
                    return;
                }
                pl.itemTime.lastTimeCuongNo = System.currentTimeMillis();
                pl.itemTime.isUseCuongNo = true;
                Service.gI().point(pl);
                break;
            }
            case 382 -> {
                if (pl.itemTime.isUseBoHuyet2) {
                    Service.gI().sendThongBao(pl, "Chỉ có thể sự dụng cùng lúc 1 vật phẩm bổ trợ cùng loại");
                    return;
                }
                pl.itemTime.lastTimeBoHuyet = System.currentTimeMillis();
                pl.itemTime.isUseBoHuyet = true;
                Service.gI().point(pl);
                break;
            }
            case 383 -> {
                if (pl.itemTime.isUseBoKhi2) {
                    Service.gI().sendThongBao(pl, "Chỉ có thể sự dụng cùng lúc 1 vật phẩm bổ trợ cùng loại");
                    return;
                }
                pl.itemTime.lastTimeBoKhi = System.currentTimeMillis();
                pl.itemTime.isUseBoKhi = true;
                Service.gI().point(pl);
                break;
            }
            case 384 -> {
                if (pl.itemTime.isUseGiapXen2) {
                    Service.gI().sendThongBao(pl, "Chỉ có thể sự dụng cùng lúc 1 vật phẩm bổ trợ cùng loại");
                    return;
                }
                pl.itemTime.lastTimeGiapXen = System.currentTimeMillis();
                pl.itemTime.isUseGiapXen = true;
                Service.gI().point(pl);
                break;
            }
            case 385 -> {
                pl.itemTime.lastTimeAnDanh = System.currentTimeMillis();
                pl.itemTime.isUseAnDanh = true;
                break;
            }
            case 764 -> {
                pl.itemTime.lastTimeKhauTrang = System.currentTimeMillis();
                pl.itemTime.isUseKhauTrang = true;
                break;
            }
            case 1150 -> {
                if (pl.itemTime.isUseCuongNo) {
                    Service.gI().sendThongBao(pl, "Chỉ có thể sự dụng cùng lúc 1 vật phẩm bổ trợ cùng loại");
                    return;
                }
                pl.itemTime.lastTimeCuongNo2 = System.currentTimeMillis();
                pl.itemTime.isUseCuongNo2 = true;
                Service.gI().point(pl);
                break;
            }

            case 1151 -> {
                if (pl.itemTime.isUseBoKhi) {
                    Service.gI().sendThongBao(pl, "Chỉ có thể sự dụng cùng lúc 1 vật phẩm bổ trợ cùng loại");
                    return;
                }
                pl.itemTime.lastTimeBoKhi2 = System.currentTimeMillis();
                pl.itemTime.isUseBoKhi2 = true;
                Service.gI().point(pl);
                break;
            }

            case 1152 -> {
                if (pl.itemTime.isUseBoHuyet) {
                    Service.gI().sendThongBao(pl, "Chỉ có thể sự dụng cùng lúc 1 vật phẩm bổ trợ cùng loại");
                    return;
                }
                pl.itemTime.lastTimeBoHuyet2 = System.currentTimeMillis();
                pl.itemTime.isUseBoHuyet2 = true;
                Service.gI().point(pl);
                break;
            }

            case 1153 -> {
                if (pl.itemTime.isUseGiapXen) {
                    Service.gI().sendThongBao(pl, "Chỉ có thể sự dụng cùng lúc 1 vật phẩm bổ trợ cùng loại");
                    return;
                }
                pl.itemTime.lastTimeGiapXen2 = System.currentTimeMillis();
                pl.itemTime.isUseGiapXen2 = true;
                Service.gI().point(pl);
                break;
            }

            case 1154 -> {
                pl.itemTime.lastTimeAnDanh2 = System.currentTimeMillis();
                pl.itemTime.isUseAnDanh2 = true;
                break;
            }

            case 638 -> {
                pl.itemTime.lastTimeUseCMS = System.currentTimeMillis();
                pl.itemTime.isUseCMS = true;
                break;
            }
            case 1233 -> {
                pl.itemTime.lastTimeUseNCD = System.currentTimeMillis();
                pl.itemTime.isUseNCD = true;
                break;
            }
            case 579, 1045 -> {
                pl.itemTime.lastTimeUseDK = System.currentTimeMillis();
                pl.itemTime.isUseDK = true;
                break;
            }
            case 663, 664, 665, 666, 667 -> {
                pl.itemTime.lastTimeEatMeal = System.currentTimeMillis();
                pl.itemTime.isEatMeal = true;
                ItemTimeService.gI().removeItemTime(pl, pl.itemTime.iconMeal);
                pl.itemTime.iconMeal = item.template.iconID;
                break;
            }
            case 880, 881, 882 -> 
            {
                if (pl.itemTime.isEatMeal2) {
                    Service.gI().sendThongBao(pl, "Chỉ được sử dụng 1 cái");
                    break;
                }
                pl.itemTime.lastTimeEatMeal2 = System.currentTimeMillis();
                pl.itemTime.isEatMeal2 = true;
                ItemTimeService.gI().removeItemTime(pl, pl.itemTime.iconMeal2);
                pl.itemTime.iconMeal2 = item.template.iconID;
                break;
            }
            case 1532 ->
            {
                pl.itemTime.lastTimeUseKhoBauX2 = System.currentTimeMillis();
                pl.itemTime.isUseKhoBauX2 = true;
                break;
            }
            case 1628 -> 
            {
                long currentTime = System.currentTimeMillis();
                if (pl.itemTime.isUseBuaSanta) {
                    pl.itemTime.lastTimeBuaSanta += 1_800_000; 
                } else {
                    pl.itemTime.lastTimeBuaSanta = currentTime + 1; 
                    pl.itemTime.isUseBuaSanta = true;
                    break;
                }
            }
        }
        Service.gI().point(pl);
        ItemTimeService.gI().sendAllItemTime(pl);
        InventoryService.gI().subQuantityItemsBag(pl, item, 1);
        InventoryService.gI().sendItemBags(pl);
    }

    private void controllerCallRongThan(Player pl, Item item) {
        int tempId = item.template.id;
        if (tempId >= SummonDragon.NGOC_RONG_1_SAO && tempId <= SummonDragon.NGOC_RONG_7_SAO) {
            switch (tempId) {
                case SummonDragon.NGOC_RONG_1_SAO, SummonDragon.NGOC_RONG_2_SAO, SummonDragon.NGOC_RONG_3_SAO -> SummonDragon.gI().openMenuSummonShenron(pl, (byte) (tempId - 13));
                default -> NpcService.gI().createMenuConMeo(pl, ConstNpc.TUTORIAL_SUMMON_DRAGON,
                        -1, "Bạn chỉ có thể gọi rồng từ ngọc 3 sao, 2 sao, 1 sao", "Hướng\ndẫn thêm\n(mới)", "OK");
            }
        } else if (tempId >= ShenronService.NGOC_RONG_1_SAO && tempId <= ShenronService.NGOC_RONG_7_SAO) {
            ShenronService.gI().openMenuSummonShenron(pl, 0);
        }
    }

    private void learnSkill(Player pl, Item item) {
        Message msg;
        try {
            if (item.template.gender == pl.gender || item.template.gender == 3) {
                String[] subName = item.template.name.split("");
                byte level = Byte.parseByte(subName[subName.length - 1]);
                Skill curSkill = SkillUtil.getSkillByItemID(pl, item.template.id);
                if (curSkill.point == 7) {
                    Service.gI().sendThongBao(pl, "Kỹ năng đã đạt tối đa!");
                } else {
                    if (curSkill.point == 0) {
                        if (level == 1) {
                            curSkill = SkillUtil.createSkill(SkillUtil.getTempSkillSkillByItemID(item.template.id), level);
                            SkillUtil.setSkill(pl, curSkill);
                            InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                            msg = Service.gI().messageSubCommand((byte) 23);
                            msg.writer().writeShort(curSkill.skillId);
                            pl.sendMessage(msg);
                            msg.cleanup();
                        } else {
                            Skill skillNeed = SkillUtil.createSkill(SkillUtil.getTempSkillSkillByItemID(item.template.id), level);
                            Service.gI().sendThongBao(pl, "Vui lòng học " + skillNeed.template.name + " cấp " + skillNeed.point + " trước!");
                        }
                    } else {
                        if (curSkill.point + 1 == level) {
                            curSkill = SkillUtil.createSkill(SkillUtil.getTempSkillSkillByItemID(item.template.id), level);
                            pl.BoughtSkill.add((int) item.template.id);
                            SkillUtil.setSkill(pl, curSkill);
                            InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                            msg = Service.gI().messageSubCommand((byte) 62);
                            msg.writer().writeShort(curSkill.skillId);
                            pl.sendMessage(msg);
                            msg.cleanup();
                        } else {
                            Service.gI().sendThongBao(pl, "Vui lòng học " + curSkill.template.name + " cấp " + (curSkill.point + 1) + " trước!");
                        }
                    }
                    InventoryService.gI().sendItemBags(pl);
                }
            } else {
                Service.gI().sendThongBao(pl, "Không thể thực hiện");
            }
        } catch (IOException | NumberFormatException e) {
            Logger.logException(UseItem.class, e);
        }
    }

    private void useTDLT(Player pl, Item item) {
        if (pl.itemTime.isUseTDLT) {
            ItemTimeService.gI().turnOffTDLT(pl, item);
        } else {
            ItemTimeService.gI().turnOnTDLT(pl, item);
        }
    }
    
    private void usePorata3(Player pl) {
        if (pl.pet == null || pl.fusion.typeFusion == 4) {
            Service.gI().sendThongBao(pl, "Không thể thực hiện");
        } else {
            if (pl.fusion.typeFusion == ConstPlayer.NON_FUSION) {
                pl.pet.fusion3(true);
            } else {
                pl.pet.unFusion();
            }
        }
    }

    private void usePorata2(Player pl) {
        if (pl.pet == null || pl.fusion.typeFusion == 4) {
            Service.gI().sendThongBao(pl, "Không thể thực hiện");
        } else {
            if (pl.fusion.typeFusion == ConstPlayer.NON_FUSION) {
                pl.pet.fusion2(true);
            } else {
                pl.pet.unFusion();
            }
        }
    }

    private void usePorata(Player pl) {
        if (pl.pet == null || pl.fusion.typeFusion == 4) {
            Service.gI().sendThongBao(pl, "Không thể thực hiện");
        } else {
            if (pl.fusion.typeFusion == ConstPlayer.NON_FUSION) {
                pl.pet.fusion(true);
            } else {
                pl.pet.unFusion();
            }
        }
    }

    private void openCapsuleUI(Player pl) {
        pl.idMark.setTypeChangeMap(ConstMap.CHANGE_CAPSULE);
        ChangeMapService.gI().openChangeMapTab(pl);
    }

    public void choseMapCapsule(Player pl, int index) {

        if (pl.idNRNM != -1) {
            Service.gI().sendThongBao(pl, "Không thể mang ngọc rồng này lên Phi thuyền");
            Service.gI().hideWaitDialog(pl);
            return;
        }
        int zoneId = -1;
        if (index > pl.mapCapsule.size() - 1 || index < 0) {
            Service.gI().sendThongBao(pl, "Không thể thực hiện");
            Service.gI().hideWaitDialog(pl);
            return;
        }
        Zone zoneChose = pl.mapCapsule.get(index);
        if (zoneChose.getNumOfPlayers() > 25
                || MapService.gI().isMapDoanhTrai(zoneChose.map.mapId)
                || MapService.gI().isMapMaBu(zoneChose.map.mapId)
                || MapService.gI().isMapHuyDiet(zoneChose.map.mapId)) {
            Service.gI().sendThongBao(pl, "Hiện tại không thể vào được khu!");
            return;
        }
        if (index != 0 || zoneChose.map.mapId == 21
                || zoneChose.map.mapId == 22
                || zoneChose.map.mapId == 23) {
            pl.mapBeforeCapsule = pl.zone;
        } else {
            zoneId = pl.mapBeforeCapsule != null ? pl.mapBeforeCapsule.zoneId : -1;
            pl.mapBeforeCapsule = null;
        }
        pl.changeMapVIP = true;
        ChangeMapService.gI().changeMapBySpaceShip(pl, pl.mapCapsule.get(index).map.mapId, zoneId, -1);
    }

    public void eatPea(Player player) {
        if (!Util.canDoWithTime(player.lastTimeEatPea, 1000)) {
            return;
        }
        player.lastTimeEatPea = System.currentTimeMillis();
        Item pea = null;
        for (Item item : player.inventory.itemsBag) {
            if (item.isNotNullItem() && item.template.type == 6) {
                pea = item;
                break;
            }
        }
        if (pea != null) {
            long hpKiHoiPhuc = 0;
            int lvPea = Integer.parseInt(pea.template.name.substring(13));
            for (Item.ItemOption io : pea.itemOptions) {
                if (io.optionTemplate.id == 2) {
                    hpKiHoiPhuc = io.param * 1000;
                    break;
                }
                if (io.optionTemplate.id == 48) {
                    hpKiHoiPhuc = io.param;
                    break;
                }
            }
            player.nPoint.setHp(player.nPoint.hp + hpKiHoiPhuc);
            player.nPoint.setMp(player.nPoint.mp + hpKiHoiPhuc);
            PlayerService.gI().sendInfoHpMp(player);
            Service.gI().sendInfoPlayerEatPea(player);
            if (player.pet != null && player.zone.equals(player.pet.zone) && !player.pet.isDie()) {
                int statima = 100 * lvPea;
                player.pet.nPoint.stamina += statima;
                if (player.pet.nPoint.stamina > player.pet.nPoint.maxStamina) {
                    player.pet.nPoint.stamina = player.pet.nPoint.maxStamina;
                }
                player.pet.nPoint.setHp(player.pet.nPoint.hp + hpKiHoiPhuc);
                player.pet.nPoint.setMp(player.pet.nPoint.mp + hpKiHoiPhuc);
                Service.gI().sendInfoPlayerEatPea(player.pet);
                Service.gI().chatJustForMe(player, player.pet, "Cám ơn sư phụ");
            }

            InventoryService.gI().subQuantityItemsBag(player, pea, 1);
            InventoryService.gI().sendItemBags(player);
        }
    }

    private void upSkillPet(Player pl, Item item) {
        if (pl.pet == null) {
            Service.gI().sendThongBao(pl, "Không thể thực hiện");
            return;
        }
        try {
            switch (item.template.id) {
                case 402 -> {
                    if (SkillUtil.upSkillPet(pl.pet.playerSkill.skills, 0)) {
                        Service.gI().chatJustForMe(pl, pl.pet, "Cám ơn sư phụ");
                        InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                    } else {
                        Service.gI().sendThongBao(pl, "Không thể thực hiện");
                    }
                }
                case 403 -> {
                    if (SkillUtil.upSkillPet(pl.pet.playerSkill.skills, 1)) {
                        Service.gI().chatJustForMe(pl, pl.pet, "Cám ơn sư phụ");
                        InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                    } else {
                        Service.gI().sendThongBao(pl, "Không thể thực hiện");
                    }
                }
                case 404 -> {
                    if (SkillUtil.upSkillPet(pl.pet.playerSkill.skills, 2)) {
                        Service.gI().chatJustForMe(pl, pl.pet, "Cám ơn sư phụ");
                        InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                    } else {
                        Service.gI().sendThongBao(pl, "Không thể thực hiện");
                    }
                }
                case 759 -> {
                    if (SkillUtil.upSkillPet(pl.pet.playerSkill.skills, 3)) {
                        Service.gI().chatJustForMe(pl, pl.pet, "Cám ơn sư phụ");
                        InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                    } else {
                        Service.gI().sendThongBao(pl, "Không thể thực hiện");
                    }
                }

            }

        } catch (Exception e) {
            Service.gI().sendThongBao(pl, "Không thể thực hiện");
        }
    }

    public void OpenHopThanlinh(Player player, int itemUseiD) {
        if (InventoryService.gI().getCountEmptyBag(player) > 4) {
            Item itemused = InventoryService.gI().findItemBag(player, itemUseiD);
            int[][] items = {{555, 556, 562, 563, 561}, {557, 558, 564, 565, 561}, {559, 560, 566, 567, 561}};
            Item aotl = ItemService.gI().createNewItem((short) items[player.gender][0]);
            Item wTl = ItemService.gI().createNewItem((short) items[player.gender][1]);
            Item gTl = ItemService.gI().createNewItem((short) items[player.gender][2]);
            Item jayTl = ItemService.gI().createNewItem((short) items[player.gender][3]);
            Item RdTl = ItemService.gI().createNewItem((short) items[player.gender][4]);
            RewardService.gI().initChiSoItem(aotl);
            RewardService.gI().initChiSoItem(wTl);
            RewardService.gI().initChiSoItem(gTl);
            RewardService.gI().initChiSoItem(jayTl);
            RewardService.gI().initChiSoItem(RdTl);
            aotl.itemOptions.add(new ItemOption(30, 1));
            wTl.itemOptions.add(new ItemOption(30, 1));
            gTl.itemOptions.add(new ItemOption(30, 1));
            jayTl.itemOptions.add(new ItemOption(30, 1));
            RdTl.itemOptions.add(new ItemOption(30, 1));
            InventoryService.gI().addItemBag(player, aotl);
            InventoryService.gI().addItemBag(player, wTl);
            InventoryService.gI().addItemBag(player, gTl);
            InventoryService.gI().addItemBag(player, jayTl);
            InventoryService.gI().addItemBag(player, RdTl);
            InventoryService.gI().subQuantityItemsBag(player, itemused, 1);
            InventoryService.gI().sendItemBags(player);
            Service.gI().sendThongBao(player, "Bạn vừa nhận được Set thần linh");
        } else {
            Service.gI().sendThongBao(player, "Yêu cầu có 5 ô trống hành trang");
        }
    }
    
    private void ItemManhGiay(Player pl, Item item) {
        if (pl.winSTT && !Util.isAfterMidnight(pl.lastTimeWinSTT)) {
            Service.gI().sendThongBao(pl, "Hãy gặp thần mèo Karin để sử dụng");
            return;
        } 
        else if (pl.winSTT && Util.isAfterMidnight(pl.lastTimeWinSTT)) {
            pl.winSTT = false;
            pl.callBossPocolo = false;
            pl.zoneSieuThanhThuy = null;
        }
        NpcService.gI().createMenuConMeo(pl, item.template.id, 564,
                "Đây chính là dấu hiệu riêng của...\nĐại Ma Vương Pôcôlô\n" +
                "Đó là một tên quỷ dữ đội lốt người, một kẻ đại gian ác\n" +
                "có sức mạnh vô địch và lòng tham không đáy...\n" +
                "Đối phó với hắn không phải dễ\n" +
                "Con có chắc chắn muốn tìm hắn không?",
                "Đồng ý", "Từ chối");
        InventoryService.gI().subQuantityItemsBag(pl, item, 1);
        InventoryService.gI().sendItemBags(pl);
    }

    private void giveBoneToSoi(Player pl, Item item) {
        List<Player> bossPlayers = pl.zone.getBosses();
        synchronized (bossPlayers) {
            for (Player bossPlayer : bossPlayers) {
                if (!(bossPlayer instanceof SoiHecQuyn)) continue;
                SoiHecQuyn boss = (SoiHecQuyn) bossPlayer;
                if (boss.hasPickedBone()) {
                    Service.gI().sendThongBao(pl, "Sói đã no rồi");
                    continue;
                }
                boss.pickBone();
                int x = pl.location.x;
                if (x < 0 || x >= pl.zone.map.mapWidth) return;
                int y = pl.zone.map.yPhysicInTop(x, pl.location.y - 24);
                ItemMap boneMap = new ItemMap(pl.zone, 460, 1, x, y, pl.id);
                boneMap.isPickedUp = true;
                boneMap.createTime -= 23000;
                Service.gI().dropItemMap(pl.zone, boneMap);
                InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                InventoryService.gI().sendItemBags(pl);

                if (Util.nextInt(4) < 3) {
                    int rand = Util.nextInt(0, 6);
                    short idItem = (short) (441 + rand);
                    Item reward = ItemService.gI().createNewItem(idItem);
                    reward.itemOptions.add(new Item.ItemOption(95 + rand, (rand == 3 || rand == 4) ? 3 : 5));
                    if (InventoryService.gI().getCountEmptyBag(pl) > 0) {
                        InventoryService.gI().addItemBag(pl, reward);
                        Service.gI().sendThongBao(pl, "Bạn vừa nhận được " + reward.template.name);
                    } else {
                        Service.gI().sendThongBao(pl, "Hành trang không đủ chỗ trống.");
                    }
                } else {
                    short idItem = 459;
                    Item reward = ItemService.gI().createNewItem(idItem);
                    reward.itemOptions.add(new Item.ItemOption(112, 80));
                    reward.itemOptions.add(new Item.ItemOption(93, 90));
                    reward.itemOptions.add(new Item.ItemOption(20, Util.nextInt(10000)));
                    if (InventoryService.gI().getCountEmptyBag(pl) > 0) {
                        InventoryService.gI().addItemBag(pl, reward);
                        Service.gI().sendThongBao(pl, "Bạn vừa nhận được " + reward.template.name);
                    } else {
                        Service.gI().sendThongBao(pl, "Hành trang không đủ chỗ trống.");
                    }
                }
                new Thread(() -> {
                    try {
                        Thread.sleep(5000);
                        ItemMapService.gI().removeItemMapAndSendClient(boneMap);
                        if (!boss.isDie()) {
                            boss.leaveMapNew();
                        }
                    } catch (InterruptedException e) {
                        Logger.error("Error delaying cleanup bone: " + e.getMessage());
                    }
                }).start();

                break;
            }
            InventoryService.gI().sendItemBags(pl);
            BadgesTaskService.updateCountBagesTask(pl, ConstTaskBadges.KE_THAO_TUNG_SOI, 1);
        }
    }
    
    private void givewaterToXinBaTo(Player pl) {
        // Định nghĩa các hằng số để dễ quản lý và đọc code
//        final short ID_ITEM_NUOC = 456;
//        final int SO_LUONG_NUOC_CAN = 99;
//        final short ID_BONG_TAI_PORATA_2 = 459;

        // --- Bước 1: Tìm boss XinBaTo trong khu vực ---
        // Sử dụng stream để code ngắn gọn và dễ đọc hơn
        XinBaTo xinBaTo = (XinBaTo) pl.zone.getBosses().stream()
                .filter(boss -> boss instanceof XinBaTo)
                .findFirst()
                .orElse(null);

        // --- Bước 2: Kiểm tra tất cả các điều kiện tiên quyết ---
        // Mỗi điều kiện sai sẽ thoát khỏi hàm ngay lập tức
        if (xinBaTo == null) {
            Service.gI().sendThongBao(pl, "Xin Ba To hiện không xuất hiện ở khu vực này.");
            return;
        }
        if (xinBaTo.hasDrunkWater()) {
            Service.gI().sendThongBao(pl, "Xin Ba To đã uống nước rồi.");
            return;
        }
        if (InventoryService.gI().getCountEmptyBag(pl) <= 0) {
            Service.gI().sendThongBao(pl, "Hành trang đầy! Vui lòng dọn chỗ trống trước khi cho Xin Ba To uống nước.");
            return;
        }

        // --- Bước 3: Kiểm tra và trừ vật phẩm ---
        // Đếm tổng số lượng nước người chơi có
        int totalWater = pl.inventory.itemsBag.stream()
                .filter(item -> item != null && item.template != null && item.template.id == 456)
                .mapToInt(item -> item.quantity)
                .sum();

        if (totalWater < 99) {
            Service.gI().sendThongBao(pl, "Bạn cần ít nhất " + 99 + " bình nước để cho Xin Ba To uống. (Hiện có: " + totalWater + "/" + 99 + ")");
            return;
        }

        // Nếu tất cả điều kiện đã thỏa mãn, tiến hành trừ vật phẩm.
        // Logic này đảm bảo trừ chính xác số lượng cần thiết qua nhiều ô vật phẩm.
        int needToRemove = 99;
        for (Item item : pl.inventory.itemsBag) {
            if (item != null && item.template != null && item.template.id == 456) {
                int quantityToRemove = Math.min(needToRemove, item.quantity);
                InventoryService.gI().subQuantityItemsBag(pl, item, quantityToRemove);
                needToRemove -= quantityToRemove;

                if (needToRemove <= 0) {
                    break; // Đã trừ đủ, thoát khỏi vòng lặp
                }
            }
        }
        InventoryService.gI().sendItemBags(pl);

        // --- Bước 4: Trao thưởng và cập nhật trạng thái ---
        xinBaTo.drinkWater();

        Item reward;
        if (Util.nextInt(4) < 3) { // Tỷ lệ 75% ra trang bị ngẫu nhiên
            int rand = Util.nextInt(0, 6); // Random từ 0 đến 5
            short idItem = (short) (441 + rand);
            reward = ItemService.gI().createNewItem(idItem);
            // Thêm option tương ứng
            reward.itemOptions.add(new Item.ItemOption(95 + rand, (rand == 3 || rand == 4) ? 3 : 5));
        } else { 
            reward = ItemService.gI().createNewItem((short) 456);
            reward.itemOptions.add(new Item.ItemOption(112, 80)); 
            reward.itemOptions.add(new Item.ItemOption(93, 90));
            reward.itemOptions.add(new Item.ItemOption(20, Util.nextInt(10000))); // ID người chế tạo
        }

        InventoryService.gI().addItemBag(pl, reward);
        Service.gI().sendThongBao(pl, "Bạn vừa nhận được " + reward.template.name);
        BadgesTaskService.updateCountBagesTask(pl, ConstTaskBadges.NUOC_ANH_BAO, 1);
    }
    
    public void NoelItemBox(Player pl, Item item) {
        if (InventoryService.gI().getCountEmptyBag(pl) > 0) {
            int spl = Util.nextInt(441, 445);
            int dnc = Util.nextInt(381, 384);
            int nr = Util.nextInt(17, 20);
            int nrBang = Util.nextInt(925, 931);
            int mts = Util.nextInt(1066, 1070);

            if (Util.isTrue(5, 90)) {
                int ruby = Util.nextInt(10, 20);
                pl.inventory.gem += ruby;
                PlayerService.gI().sendInfoHpMpMoney(pl);
                InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                InventoryService.gI().sendItemBags(pl);
                Service.gI().sendThongBao(pl, "Bạn nhận được " + ruby + "  Ngọc");
            } else {
                int[] temp = {spl, dnc, nr, nrBang, mts, 533, 380};
                byte index = (byte) Util.nextInt(0, temp.length - 1);
                short[] icon = new short[2];
                icon[0] = item.template.iconID;
                Item it = ItemService.gI().createNewItem((short) temp[index]);
                if (temp[index] >= 441 && temp[index] <= 443) {// sao pha le
                    it.itemOptions.add(new ItemOption(temp[index] - 346, 5));
                    it.quantity = Util.nextInt(1, 5);
                } else if (temp[index] >= 444 && temp[index] <= 445) {
                    it.itemOptions.add(new ItemOption(temp[index] - 346, 3));
                    it.quantity = Util.nextInt(1, 5);
                } else if (temp[index] >= 381 && temp[index] <= 384) {
                    it.quantity = Util.nextInt(1, 5);
                } else if (temp[index] >= 1066 && temp[index] <= 1070) { 
                    it.quantity = Util.nextInt(1, 5);
                } else if (temp[index] >= 387 && temp[index] <= 393) {
                    it.itemOptions.add(new ItemOption(50, Util.nextInt(30, 40)));
                    it.itemOptions.add(new ItemOption(77, Util.nextInt(30, 40)));
                    it.itemOptions.add(new ItemOption(103, Util.nextInt(30, 40)));
                    it.itemOptions.add(new ItemOption(80, Util.nextInt(10, 20)));
                    it.itemOptions.add(new ItemOption(106, 0));
                    it.itemOptions.add(new ItemOption(93, Util.nextInt(1, 3)));
                    it.itemOptions.add(new ItemOption(199, 0));
                } else if (temp[index] == 936) { // tuan loc
                    it.itemOptions.add(new ItemOption(50, Util.nextInt(5, 10)));
                    it.itemOptions.add(new ItemOption(77, Util.nextInt(5, 10)));
                    it.itemOptions.add(new ItemOption(103, Util.nextInt(5, 10)));
                    it.itemOptions.add(new ItemOption(93, Util.nextInt(3, 30)));
                } else if (temp[index] == 822) { 
                    it.itemOptions.add(new ItemOption(50, Util.nextInt(10, 20)));
                    it.itemOptions.add(new ItemOption(77, Util.nextInt(10, 20)));
                    it.itemOptions.add(new ItemOption(103, Util.nextInt(10, 20)));
                    it.itemOptions.add(new ItemOption(93, Util.nextInt(3, 30)));
                    it.itemOptions.add(new ItemOption(30, 0));
                    it.itemOptions.add(new ItemOption(74, 0));
                } else if (temp[index] == 746) { 
                    it.itemOptions.add(new ItemOption(74, 0));
                    it.itemOptions.add(new ItemOption(30, 0));
                    if (Util.isTrue(99, 100)) {
                        it.itemOptions.add(new ItemOption(93, Util.nextInt(30, 360)));
                    }
                } else if (temp[index] == 821) {
                    it.itemOptions.add(new ItemOption(30, 0));
                } else {
                    it.itemOptions.add(new ItemOption(73, 0));
                }
                InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                icon[1] = it.template.iconID;
                InventoryService.gI().addItemBag(pl, it);
                InventoryService.gI().sendItemBags(pl);
            }
        } else {
            Service.gI().sendThongBao(pl, "Hàng trang đã đầy");
        }
    }
     public void HopQuaChinhChu(Player pl,Item item) {
        if (InventoryService.gI().getCountEmptyBag(pl) > 0) {
            int tst = Util.nextInt(637,642);
            int itc1 = Util.nextInt(1150,1154);
            {
                int[] temp = {tst, itc1};
                byte index = (byte) Util.nextInt(0, temp.length - 1);
                short[] icon = new short[2];
                icon[0] = item.template.iconID;
                Item it = ItemService.gI().createNewItem((short) temp[index]);
                if (temp[index] == 1503 && temp[index] == 1504) { 
                    it.itemOptions.add(new ItemOption(50, Util.nextInt(19, 25)));
                    it.itemOptions.add(new ItemOption(77, Util.nextInt(18, 25)));
                    it.itemOptions.add(new ItemOption(103, Util.nextInt(17, 25)));
                    it.itemOptions.add(new ItemOption(47, Util.nextInt(13, 12)));
                    it.itemOptions.add(new ItemOption(106, 0));
                    it.itemOptions.add(new ItemOption(93, Util.nextInt(1, 7)));
                } else if (temp[index] == 681) { 
                    it.itemOptions.add(new ItemOption(50, Util.nextInt(19, 25)));
                    it.itemOptions.add(new ItemOption(77, Util.nextInt(18, 25)));
                    it.itemOptions.add(new ItemOption(103, Util.nextInt(17, 25)));
                    it.itemOptions.add(new ItemOption(47, Util.nextInt(13, 12)));
                    it.itemOptions.add(new ItemOption(106, 0));
                    it.itemOptions.add(new ItemOption(93, Util.nextInt(1, 7)));
                }
                InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                icon[1] = it.template.iconID;
                InventoryService.gI().addItemBag(pl, it);
                InventoryService.gI().sendItemBags(pl);
            }
        } else {
            Service.gI().sendThongBao(pl, "Hàng trang đã đầy");
        }
    }
  public void HopQuaNheNhang(Player pl, Item item) {
        if (InventoryService.gI().getCountEmptyBag(pl) > 0) {
            int tst = Util.nextInt(381, 385);
            int itc1 = Util.nextInt(628, 636); {
                int[] temp = {tst, itc1};
                byte index = (byte) Util.nextInt(0, temp.length - 1);
                short[] icon = new short[2];
                icon[0] = item.template.iconID;
                Item it = ItemService.gI().createNewItem((short) temp[index]);
                if (temp[index] == 1503 && temp[index] == 1504) {
                    it.itemOptions.add(new ItemOption(50, Util.nextInt(19, 25)));
                    it.itemOptions.add(new ItemOption(77, Util.nextInt(18, 25)));
                    it.itemOptions.add(new ItemOption(103, Util.nextInt(17, 25)));
                    it.itemOptions.add(new ItemOption(47, Util.nextInt(13, 12)));
                    it.itemOptions.add(new ItemOption(106, 0));
                    it.itemOptions.add(new ItemOption(93, Util.nextInt(1, 7)));
                } else if (temp[index] == 681) { // tuan loc
                    it.itemOptions.add(new ItemOption(50, Util.nextInt(19, 25)));
                    it.itemOptions.add(new ItemOption(77, Util.nextInt(18, 25)));
                    it.itemOptions.add(new ItemOption(103, Util.nextInt(17, 25)));
                    it.itemOptions.add(new ItemOption(47, Util.nextInt(13, 12)));
                    it.itemOptions.add(new ItemOption(106, 0));
                    it.itemOptions.add(new ItemOption(93, Util.nextInt(1, 7)));
                }
                InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                icon[1] = it.template.iconID;
                InventoryService.gI().addItemBag(pl, it);
                InventoryService.gI().sendItemBags(pl);
            }
        } else {
            Service.gI().sendThongBao(pl, "Hàng trang đã đầy");
        }
    }

    public void WhisItemBoxEventNoel(Player pl, Item item) {
        if (InventoryService.gI().getCountEmptyBag(pl) > 0) {
            int hanhtinh = pl.gender;
            int[] caitrangdietquy = {1087, 1088, 1089, 1090, 1091};

            int itemwhis = Util.nextInt(0, 3) == 0 ? 746
                    : // 1/3%
                    Util.nextInt(0, 3) == 1 ? (hanhtinh == 0 ? 1155 : hanhtinh == 1 ? 1157 : 1156)
                    : // Cải trang Noel
                    Util.nextInt(0, 3) == 2 ? (hanhtinh == 0 ? 1018 : hanhtinh == 1 ? 1019 : 1020)
                    : // Cải trang Broly
                    caitrangdietquy[Util.nextInt(0, caitrangdietquy.length - 1)]; // Cải Trang Diệt Wỹ

            Item it = ItemService.gI().createNewItem((short) itemwhis);
            if (itemwhis == 746) { // Xe trượt tuyết
                if (Util.isTrue(1, 100)) { 
                    it.itemOptions.add(new ItemOption(73, 0)); 
                } else {
                    it.itemOptions.add(new ItemOption(93, Util.nextInt(7, 30)));
                }
            } else if (itemwhis == 1155 || itemwhis == 1156 || itemwhis == 1157
                    || itemwhis == 1018 || itemwhis == 1019 || itemwhis == 1020) { 
                it.itemOptions.add(new ItemOption(50, 23));
                it.itemOptions.add(new ItemOption(77, 23));
                it.itemOptions.add(new ItemOption(103, 23));
                if (Util.isTrue(95, 100)) {
                    it.itemOptions.add(new ItemOption(93, Util.nextInt(1, 3)));
                } else {
                    it.itemOptions.add(new ItemOption(73, 0)); 
                }
            } else if (itemwhis >= 1087 && itemwhis <= 1191) {
                it.itemOptions.add(new ItemOption(50, 22));
                it.itemOptions.add(new ItemOption(77, 21));
                it.itemOptions.add(new ItemOption(103, 21));
                if (Util.isTrue(95, 100)) {
                    it.itemOptions.add(new ItemOption(93, Util.nextInt(1, 3)));
                } else {
                    it.itemOptions.add(new ItemOption(73, 0)); 
                }
            }
            InventoryService.gI().subQuantityItemsBag(pl, item, 1);
            InventoryService.gI().addItemBag(pl, it); 
            InventoryService.gI().sendItemBags(pl); 
        } else {
            Service.gI().sendThongBao(pl, "Hàng trang đã đầy");
        }
    }

    public void Briar_C5(Player pl, Item item) {
        if (InventoryService.gI().getCountEmptyBag(pl) > 0) {
            int[] itemList = {1087, 1088, 1089, 1090, 1091};
            int itemwhis = itemList[Util.nextInt(0, itemList.length - 1)];
            Item it = ItemService.gI().createNewItem((short) itemwhis);
            it.itemOptions.add(new ItemOption(50, Util.nextInt(1, 16))); //
            it.itemOptions.add(new ItemOption(77, Util.nextInt(1, 17))); // 
            it.itemOptions.add(new ItemOption(103, Util.nextInt(1, 15))); // 
            it.itemOptions.add(new ItemOption(95, Util.nextInt(1, 5))); //
            it.itemOptions.add(new ItemOption(96, Util.nextInt(1, 5))); // 

            int[] options = {94, 97, 108};
            int randomOption = options[Util.nextInt(0, options.length - 1)];
            it.itemOptions.add(new ItemOption(randomOption, Util.nextInt(3, 5)));
            if (Util.isTrue(98, 100)) {
                it.itemOptions.add(new ItemOption(93, 5));
            }
            InventoryService.gI().subQuantityItemsBag(pl, item, 1);
            InventoryService.gI().addItemBag(pl, it);
            InventoryService.gI().sendItemBags(pl); 
        } else {
            Service.gI().sendThongBao(pl, "Hàng trang đã đầy");
        }
    }

    public void Briar_C7(Player pl, Item item) {
        if (InventoryService.gI().getCountEmptyBag(pl) > 0) {
            int[] itemList = {1087, 1088, 1089, 1090, 1091};
            int itemwhis = itemList[Util.nextInt(0, itemList.length - 1)];
            Item it = ItemService.gI().createNewItem((short) itemwhis);
            it.itemOptions.add(new ItemOption(50, Util.nextInt(1, 16))); 
            it.itemOptions.add(new ItemOption(77, Util.nextInt(1, 17))); 
            it.itemOptions.add(new ItemOption(103, Util.nextInt(1, 15))); 
            it.itemOptions.add(new ItemOption(95, Util.nextInt(1, 5))); 
            it.itemOptions.add(new ItemOption(96, Util.nextInt(1, 5)));
            int[] options = {94, 97, 108};
            int randomOption = options[Util.nextInt(0, options.length - 1)];
            it.itemOptions.add(new ItemOption(randomOption, Util.nextInt(3, 5)));
            if (Util.isTrue(100, 100)) {
                it.itemOptions.add(new ItemOption(93, 7));
            }
            InventoryService.gI().subQuantityItemsBag(pl, item, 1); 
            InventoryService.gI().addItemBag(pl, it); 
            InventoryService.gI().sendItemBags(pl); 
        } else {
            Service.gI().sendThongBao(pl, "Hàng trang đã đầy");
        }
    }

    public void ChuLunBox(Player pl, Item item) {
        if (InventoryService.gI().getCountEmptyBag(pl) > 0) {
            int[] itemList = {1158, 1159, 1160, 1161, 1162, 1163, 1164};
            int itemwhis = itemList[Util.nextInt(0, itemList.length - 1)];
            Item it = ItemService.gI().createNewItem((short) itemwhis);
            it.itemOptions.add(new ItemOption(50, 11));
            it.itemOptions.add(new ItemOption(77, 13));
            it.itemOptions.add(new ItemOption(103, 13)); 
            int[] options = {94, 97, 108};
            int randomOption = options[Util.nextInt(0, options.length - 1)]; 
            it.itemOptions.add(new ItemOption(randomOption, Util.nextInt(3, 5))); 
            if (Util.isTrue(98, 100)) {
                it.itemOptions.add(new ItemOption(93, Util.nextInt(1, 3)));
            } else {
                it.itemOptions.add(new ItemOption(73, 0));
            }
            InventoryService.gI().subQuantityItemsBag(pl, item, 1); 
            InventoryService.gI().addItemBag(pl, it); 
            InventoryService.gI().sendItemBags(pl); 
        } else {
            Service.gI().sendThongBao(pl, "Hàng trang đã đầy");
        }
    }

    public void NonNoelDo(Player pl, Item item) {
        if (InventoryService.gI().getCountEmptyBag(pl) > 0) {
            int hanhtinh = pl.gender;
            int itemwhis = (hanhtinh == 0 ? 387 : hanhtinh == 1 ? 390 : 393);
            Item it = ItemService.gI().createNewItem((short) itemwhis);
            it.itemOptions.add(new ItemOption(50, Util.nextInt(10, 20)));
            it.itemOptions.add(new ItemOption(80, Util.nextInt(30, 50)));
            it.itemOptions.add(new ItemOption(103, Util.nextInt(10, 20)));
            it.itemOptions.add(new ItemOption(106, 1));
            if (Util.isTrue(95, 100)) {
                it.itemOptions.add(new ItemOption(93, Util.nextInt(1, 3))); 
            } else {
                it.itemOptions.add(new ItemOption(73, 0)); 
            }
            // Cập nhật túi đồ
            InventoryService.gI().subQuantityItemsBag(pl, item, 1); 
            InventoryService.gI().addItemBag(pl, it); 
            InventoryService.gI().sendItemBags(pl); 
        } else {
            Service.gI().sendThongBao(pl, "Hàng trang đã đầy");
        }
    }

    public void CapsuleKichHoat(Player player) {
        Item item = InventoryService.gI().findItem(player.inventory.itemsBag, 1559);
        if (item == null || item.quantity < 1) {
            return;
        }

        int emtyBag = 1;
        if (InventoryService.gI().getCountEmptyBag(player) >= emtyBag) {
            InventoryService.gI().subQuantityItemsBag(player, item, 1);
            int[] ID_Option;
            ID_Option = switch (player.gender) {
                case 0 -> new int[]{127, 128, 129};
                case 1 -> new int[]{130, 131, 132};
                default -> new int[]{133, 134, 135};
            };
            int ID_TrangBi = ID_Option[Util.nextInt(0, ID_Option.length - 1)];
            short itemId = ConstItem.TrangBiKichHoat[Util.nextInt(0, 4)][player.gender][0];
            Item ID_SetKichHoat = ItemService.gI().createNewItem(itemId);
            RewardService.gI().initChiSoItem(ID_SetKichHoat);
            ItemService.gI().Briar_Option(ID_SetKichHoat, ID_TrangBi);

            if (ID_SetKichHoat != null) {
                InventoryService.gI().addItemBag(player, ID_SetKichHoat);
                InventoryService.gI().sendItemBags(player);
                Service.gI().sendThongBao(player, "Bạn vừa nhận được " + ID_SetKichHoat.template.name);
            }
        } else {
            Service.gI().sendThongBao(player, "Hành trang cần ít nhất " + emtyBag + " ô trống");
        }
    }

    public void TuiVang(Player pl, Item item) {
        if (InventoryService.gI().getCountEmptyBag(pl) > 0) {
            pl.inventory.gold += Util.nextInt(100000, 10000000);
            int itemwhis = 190;
            Item it = ItemService.gI().createNewItem((short) itemwhis);
            int randomValue = Util.nextInt(3, 333);
            it.itemOptions.add(new ItemOption(1, randomValue));
            InventoryService.gI().subQuantityItemsBag(pl, item, 1);
            InventoryService.gI().addItemBag(pl, it);
            InventoryService.gI().sendItemBags(pl);
            Service.gI().sendThongBao(pl, "Happy");
        } else {
            Service.gI().sendThongBao(pl, "Hàng trang đã đầy");
        }
    }

    private void ItemSieuThanThuy(Player pl, Item item) {
        long tnsm = 5_000_000;
        int n = 0;
        switch (item.template.id) {
            case 727 -> n = 2;
            case 728 -> n = 10;
        }
        InventoryService.gI().subQuantityItemsBag(pl, item, 1);
        InventoryService.gI().sendItemBags(pl);
        if (Util.isTrue(90, 100)) {
            Service.gI().sendThongBao(pl, "Bạn đã bị chết vì độc của thuốc tăng lực siêu thần thủy.");
            pl.setDie();
        } else {
            for (int i = 0; i < n; i++) {
                Service.gI().addSMTN(pl, (byte) 2, tnsm, true);
            }
        }
    }

    public void UseCard(Player pl, Item item) {
        RadarCard radarTemplate = RadarService.gI().RADAR_TEMPLATE.stream().filter(c -> c.Id == item.template.id).findFirst().orElse(null);
        if (radarTemplate == null) {
            return;
        }
        if (radarTemplate.Require != -1) {
            RadarCard radarRequireTemplate = RadarService.gI().RADAR_TEMPLATE.stream().filter(r -> r.Id == radarTemplate.Require).findFirst().orElse(null);
            if (radarRequireTemplate == null) {
                return;
            }
            Card cardRequire = pl.Cards.stream().filter(r -> r.Id == radarRequireTemplate.Id).findFirst().orElse(null);
            if (cardRequire == null || cardRequire.Level < radarTemplate.RequireLevel) {
                Service.gI().sendThongBao(pl, "Bạn cần sưu tầm " + radarRequireTemplate.Name + " ở cấp độ " + radarTemplate.RequireLevel + " mới có thể sử dụng thẻ này");
                return;
            }
        }
        Card card = pl.Cards.stream().filter(r -> r.Id == item.template.id).findFirst().orElse(null);
        if (card == null) {
            Card newCard = new Card(item.template.id, (byte) 1, radarTemplate.Max, (byte) -1, radarTemplate.Options);
            pl.Cards.add(newCard);
            RadarService.gI().RadarSetAmount(pl, newCard.Id, newCard.Amount, newCard.MaxAmount);
            RadarService.gI().RadarSetLevel(pl, newCard.Id, newCard.Level);
            InventoryService.gI().subQuantityItemsBag(pl, item, 1);
            InventoryService.gI().sendItemBags(pl);
        } else {
            if (card.Level >= 2) {
                Service.gI().sendThongBao(pl, "Thẻ này đã đạt cấp tối đa");
                return;
            }
            card.Amount++;
            if (card.Amount >= card.MaxAmount) {
                card.Amount = 0;
                if (card.Level == -1) {
                    card.Level = 1;
                } else {
                    card.Level++;
                }
                Service.gI().point(pl);
            }
            RadarService.gI().RadarSetAmount(pl, card.Id, card.Amount, card.MaxAmount);
            RadarService.gI().RadarSetLevel(pl, card.Id, card.Level);
            InventoryService.gI().subQuantityItemsBag(pl, item, 1);
            InventoryService.gI().sendItemBags(pl);
        }
    }

    private void RuongNgocRong(Player pl, Item item) {
        if (InventoryService.gI().getCountEmptyBag(pl) > 0) {
            int random = Util.nextInt(0, 100);
            int itemwhis;
            if (random < 85) {
                int[] itemList = {20, 19, 18, 17};  
                itemwhis = itemList[Util.nextInt(0, itemList.length - 1)];
            }
            else if (random < 95) {
                itemwhis = 16; 
            } 
            else {
                itemwhis = Util.nextInt(14, 15);
            }
            Item it = ItemService.gI().createNewItem((short) itemwhis);
            Item item1561 = InventoryService.gI().findItem(pl.inventory.itemsBag, 1561);
            if (item1561 != null) {
                InventoryService.gI().subQuantityItemsBag(pl, item, 1);
                InventoryService.gI().subQuantityItemsBag(pl, item1561, 1);
                InventoryService.gI().addItemBag(pl, it); 
                InventoryService.gI().sendItemBags(pl);
                Service.gI().sendThongBao(pl, "Bạn vừa nhận được " + it.template.name);
            } else {
                Service.gI().sendThongBao(pl, "Bạn không có chìa khoá vàng");
            }
        } else {
            Service.gI().sendThongBao(pl, "Hàng trang đã đầy");
        }
    }
    
    
    public void openGoldenDragonPupEgg(Player pl, Item eggItem) {
        if (InventoryService.gI().getCountEmptyBag(pl) <= 0) {
            Service.gI().sendThongBao(pl, "Hành trang đã đầy, cần ít nhất 1 ô trống.");
            return;
        }
        short[] dragonPupIds = {
            (short) 1961, (short) 1962, (short) 1963,
            (short) 1964, (short) 1965, (short) 1966,
            (short) 1967
        };
        int[] rates = {30, 25, 18, 12, 8, 5, 2}; 
        int totalRate = 0;
        for (int rate : rates) {
            totalRate += rate;
        }
        int randomPick = Util.nextInt(1, totalRate);
        short selectedPupId = (short) 1961;
        int cumulativeRate = 0;
        for (int i = 0; i < rates.length; i++) {
            cumulativeRate += rates[i];
            if (randomPick <= cumulativeRate) {
                selectedPupId = dragonPupIds[i];
                break;
            }
        }
        Item pet = ItemService.gI().createNewItem(selectedPupId);
        pet.itemOptions.add(new ItemOption(30, 0)); 
        int randDurationType = Util.nextInt(1, 100);
        int durationInDays = 0;
        boolean isPermanent = false;
        if (randDurationType <= 3) { 
            isPermanent = true;
            Service.gI().sendThongBaoAllPlayer(pl.name + " đã may mắn mở Trứng Vàng Rồng Nhí nhận được " + pet.template.name + " hạn dùng vĩnh viễn!");
        } else if (randDurationType <= 43) { 
            durationInDays = 30;
        } else { 
            durationInDays = 15;
        }
        if (!isPermanent) {
            pet.itemOptions.add(new ItemOption(93, durationInDays)); // ID 93: HSD # ngày
        }
        switch (selectedPupId) {
            case 1961 -> {
                pet.itemOptions.add(new ItemOption(77, Util.nextInt(10, 15)));  // ID 77: HP+#%
                pet.itemOptions.add(new ItemOption(50, Util.nextInt(10, 15))); // ID 50: Sức đánh+#%
                pet.itemOptions.add(new ItemOption(103, Util.nextInt(5, 10))); // ID 103: KI +#%
            }
            case 1962 -> {
                pet.itemOptions.add(new ItemOption(77, 22));  // HP+#%
                pet.itemOptions.add(new ItemOption(50, 22));  // Sức đánh+#%
                pet.itemOptions.add(new ItemOption(103, Util.nextInt(10, 15))); // KI +#%
                pet.itemOptions.add(new ItemOption(94, 8));   // ID 94: Giảm #% sát thương
                pet.itemOptions.add(new ItemOption(5, 11));   // ID 5: +#% sức đánh chí mạng
                pet.itemOptions.add(new ItemOption(14, 8));   // ID 14: Chí mạng+#%
                if (Util.isTrue(20,100)) pet.itemOptions.add(new ItemOption(106,0)); // ID 106: Chống lạnh
            }
            case 1963 -> {
                pet.itemOptions.add(new ItemOption(77, 18));  // HP+#%
                pet.itemOptions.add(new ItemOption(50, Util.nextInt(15, 18))); // Sức đánh+#%
                pet.itemOptions.add(new ItemOption(103, Util.nextInt(10, 15))); // KI +#%
                pet.itemOptions.add(new ItemOption(94, 5));   // Giảm #% sát thương
                pet.itemOptions.add(new ItemOption(108, 7));  // ID 108: #% Né đòn
            }
            case 1964 -> {
                pet.itemOptions.add(new ItemOption(77, 18));  // HP+#%
                pet.itemOptions.add(new ItemOption(50, Util.nextInt(18, 20))); // Sức đánh+#%
                pet.itemOptions.add(new ItemOption(103, Util.nextInt(12, 18))); // KI +#%
                pet.itemOptions.add(new ItemOption(5, 7));    // +#% sức đánh chí mạng
                if (Util.isTrue(30,100)) pet.itemOptions.add(new ItemOption(108, Util.nextInt(3,6))); // #% Né đòn
            }
            case 1965 -> {
                pet.itemOptions.add(new ItemOption(77, Util.nextInt(15, 20))); // HP+#%
                pet.itemOptions.add(new ItemOption(50, 18));  // Sức đánh+#%
                pet.itemOptions.add(new ItemOption(103, Util.nextInt(12, 18))); // KI +#%
                pet.itemOptions.add(new ItemOption(94, 5));   // Giảm #% sát thương
                pet.itemOptions.add(new ItemOption(108, 7));  // #% Né đòn
            }
            case 1966 -> {
                pet.itemOptions.add(new ItemOption(77, Util.nextInt(20, 22))); // HP+#%
                pet.itemOptions.add(new ItemOption(50, 18));  // Sức đánh+#%
                pet.itemOptions.add(new ItemOption(103, Util.nextInt(15, 20))); // KI +#%
                pet.itemOptions.add(new ItemOption(5, 7));    // +#% sức đánh chí mạng
                pet.itemOptions.add(new ItemOption(14, Util.nextInt(6, 9)));   // Chí mạng+#%
                if (Util.isTrue(50,100)) pet.itemOptions.add(new ItemOption(108, Util.nextInt(5,8))); // #% Né đòn
                if (Util.isTrue(30,100)) pet.itemOptions.add(new ItemOption(106,0)); // Chống lạnh
            }
            case 1967 -> {
                pet.itemOptions.add(new ItemOption(77, 16));  // HP+#%
                pet.itemOptions.add(new ItemOption(50, 16));  // Sức đánh+#%
                pet.itemOptions.add(new ItemOption(103, Util.nextInt(18, 22))); // KI +#%
                pet.itemOptions.add(new ItemOption(94, Util.nextInt(6, 10)));   // Giảm #% sát thương
                pet.itemOptions.add(new ItemOption(5, Util.nextInt(8, 11)));    // +#% sức đánh chí mạng
                pet.itemOptions.add(new ItemOption(14, Util.nextInt(8, 10)));   // Chí mạng+#%
                pet.itemOptions.add(new ItemOption(108, Util.nextInt(7, 10)));  // #% Né đòn
                if (Util.isTrue(50,100)) pet.itemOptions.add(new ItemOption(106,0)); // Chống lạnh
            }
        }
        InventoryService.gI().subQuantityItemsBag(pl, eggItem, 1);
        InventoryService.gI().addItemBag(pl, pet);
        InventoryService.gI().sendItemBags(pl);
        PlayerService.gI().sendInfoHpMpMoney(pl);

        String hsdString = isPermanent ? "(Vĩnh viễn)" : "(HSD: " + durationInDays + " ngày)";
        Service.gI().sendThongBao(pl, "Bạn nhận được " + pet.template.name + " " + hsdString);
        CombineService.gI().sendEffectOpenItem(pl, eggItem.template.iconID, pet.template.iconID);
    }
    
    public void openBabyBox(Player pl, Item boxItem) {
        if (boxItem == null || boxItem.template.id != 1773) {
            Service.gI().sendThongBao(pl, "Vật phẩm không hợp lệ.");
            return;
        }
        if (InventoryService.gI().getCountEmptyBag(pl) <= 0) {
            Service.gI().sendThongBao(pl, "Hành trang đã đầy, cần ít nhất 1 ô trống.");
            return;
        }
        short[] babyPetIds = {1775, 1778, 1777, 1776};
        int[] petRates = {5, 15, 30, 50};

        int random = Util.nextInt(1, 100);
        int cumulative = 0;
        short selectedPetId = babyPetIds[3];

        for (int i = 0; i < petRates.length; i++) {
            cumulative += petRates[i];
            if (random <= cumulative) {
                selectedPetId = babyPetIds[i];
                break;
            }
        }
        Item pet = ItemService.gI().createNewItem(selectedPetId);
        pet.itemOptions.add(new ItemOption(30, 0));

        boolean isPermanent = false;
        int durationDays = 7;

        int randDuration = Util.nextInt(1, 100);
        if (randDuration <= 5) {
            isPermanent = true;
            Service.gI().sendThongBaoAllPlayer(pl.name + " đã may mắn mở Hộp mù Bé Ba nhận được " + pet.template.name + " hạn dùng vĩnh viễn!");
        } else if (randDuration <= 20) {
            durationDays = 45;
        } else if (randDuration <= 50) {
            durationDays = 15;
        }

        if (!isPermanent) {
            pet.itemOptions.add(new ItemOption(93, durationDays));
        }
        switch (selectedPetId) {
            case 1775 -> {
                pet.itemOptions.add(new ItemOption(77, Util.nextInt(20, 25)));
                pet.itemOptions.add(new ItemOption(50, Util.nextInt(20, 25)));
                pet.itemOptions.add(new ItemOption(94, Util.nextInt(7, 10)));
                pet.itemOptions.add(new ItemOption(5, Util.nextInt(10, 13)));
                pet.itemOptions.add(new ItemOption(14, Util.nextInt(7, 10)));
            }
            case 1776 -> {
                pet.itemOptions.add(new ItemOption(77, Util.nextInt(15, 20)));
                pet.itemOptions.add(new ItemOption(94, Util.nextInt(4, 6)));
                pet.itemOptions.add(new ItemOption(108, Util.nextInt(6, 8)));
            }
            case 1777 -> {
                pet.itemOptions.add(new ItemOption(77, Util.nextInt(15, 20)));
                pet.itemOptions.add(new ItemOption(5, Util.nextInt(6, 8)));
                pet.itemOptions.add(new ItemOption(14, Util.nextInt(4, 6)));
            }
            case 1778 -> {
                pet.itemOptions.add(new ItemOption(50, Util.nextInt(14, 18)));
                pet.itemOptions.add(new ItemOption(77, Util.nextInt(14, 18)));
                pet.itemOptions.add(new ItemOption(103, Util.nextInt(14, 18)));
                pet.itemOptions.add(new ItemOption(236, Util.nextInt(18, 22)));
            }
        }
        InventoryService.gI().subQuantityItemsBag(pl, boxItem, 1);
        InventoryService.gI().addItemBag(pl, pet);
        InventoryService.gI().sendItemBags(pl);
        PlayerService.gI().sendInfoHpMpMoney(pl);

        String hsdStr = isPermanent ? "(Vĩnh viễn)" : "(HSD: " + durationDays + " ngày)";
        Service.gI().sendThongBao(pl, "Bạn nhận được " + pet.template.name + " " + hsdStr);
        CombineService.gI().sendEffectOpenItem(pl, boxItem.template.iconID, pet.template.iconID);
    }
    
    //by Nông Tiến Nghị zl 0818982246
    public void openCadicBox(Player pl, Item cadicVipBoxItem) {
        if (cadicVipBoxItem == null) {
            Service.gI().sendThongBao(pl, "Vật phẩm không hợp lệ.");
            return;
        }

        if (InventoryService.gI().getCountEmptyBag(pl) <= 0) {
            Service.gI().sendThongBao(pl, "Hành trang đã đầy, cần ít nhất 1 ô trống.");
            return;
        }
        short[] cadicFormIds = {1741, 1742, 1743, 1744, 1745, 1746};
        short selectedCadicId = cadicFormIds[Util.nextInt(0, cadicFormIds.length - 1)];
        Item cadicTransformation = ItemService.gI().createNewItem(selectedCadicId);
        if (cadicTransformation.itemOptions == null) {
            cadicTransformation.itemOptions = new ArrayList<>();
        }
        cadicTransformation.itemOptions.add(new ItemOption(30, 0));
        boolean isPermanent = false;
        int durationDays = 0;
        int randPermanence = Util.nextInt(1, 100);
        if (randPermanence <= 10) {
            isPermanent = true;
            Service.gI().sendThongBaoAllPlayer(pl.name + " đã may mắn mở Hộp quà Cadic VIP nhận được " + cadicTransformation.template.name + " hạn dùng vĩnh viễn!");
        } else if (randPermanence <= 40) {
            durationDays = 30;
        } else if (randPermanence <= 70) {
            durationDays = 15;
        } else {
            durationDays = 7;
        }
        if (!isPermanent) {
            cadicTransformation.itemOptions.add(new ItemOption(93, durationDays));
        }
        switch (selectedCadicId) {
            case 1741 -> {
                cadicTransformation.itemOptions.add(new ItemOption(50, 18));
                cadicTransformation.itemOptions.add(new ItemOption(77, 18));
                cadicTransformation.itemOptions.add(new ItemOption(103, 18));
            }
            case 1742 -> {
                cadicTransformation.itemOptions.add(new ItemOption(50, 21));
                cadicTransformation.itemOptions.add(new ItemOption(77, 21));
                cadicTransformation.itemOptions.add(new ItemOption(103, 21));
            }
            case 1743 -> {
                cadicTransformation.itemOptions.add(new ItemOption(50, 22));
                cadicTransformation.itemOptions.add(new ItemOption(77, 22));
                cadicTransformation.itemOptions.add(new ItemOption(103, 22));
            }
            case 1744 -> {
                cadicTransformation.itemOptions.add(new ItemOption(50, 23));
                cadicTransformation.itemOptions.add(new ItemOption(77, 23));
                cadicTransformation.itemOptions.add(new ItemOption(103, 23));
            }
            case 1745 -> {
                cadicTransformation.itemOptions.add(new ItemOption(50, 25));
                cadicTransformation.itemOptions.add(new ItemOption(77, 25));
                cadicTransformation.itemOptions.add(new ItemOption(103, 25));
            }
            case 1746 -> {
                cadicTransformation.itemOptions.add(new ItemOption(50, 27));
                cadicTransformation.itemOptions.add(new ItemOption(77, 27));
                cadicTransformation.itemOptions.add(new ItemOption(103, 27));
            }
        }
        int minHiddenLines = 1, maxHiddenLines = 3;
        switch (selectedCadicId) {
            case 1746 -> {
                minHiddenLines = 3;
                maxHiddenLines = 5;
            }
            case 1745 -> {
                minHiddenLines = 2;
                maxHiddenLines = 4;
            }
            case 1744 -> {
                minHiddenLines = 2;
                maxHiddenLines = 3;
            }
            default -> {
            }
        }
        int numHiddenLines = Util.nextInt(minHiddenLines, maxHiddenLines);
        cadicTransformation.itemOptions.add(new ItemOption(210, numHiddenLines));
        Map<Integer, Supplier<Integer>> possibleHiddenOptionsMap = new HashMap<>();
        possibleHiddenOptionsMap.put(17, () -> Util.nextInt(5, 15));
        possibleHiddenOptionsMap.put(14, () -> Util.nextInt(5, 15));
        possibleHiddenOptionsMap.put(5, () -> Util.nextInt(10, 20));
        possibleHiddenOptionsMap.put(114, () -> Util.nextInt(10, 25));
        possibleHiddenOptionsMap.put(97, () -> Util.nextInt(5, 10));
        possibleHiddenOptionsMap.put(94, () -> Util.nextInt(5, 10));
        possibleHiddenOptionsMap.put(204, () -> Util.nextInt(10, 20));
        possibleHiddenOptionsMap.put(197, () -> Util.nextInt(5, 15));
        possibleHiddenOptionsMap.put(45, () -> Util.nextInt(5, 15));
        possibleHiddenOptionsMap.put(46, () -> Util.nextInt(5, 15));
        possibleHiddenOptionsMap.put(200, () -> Util.nextInt(5, 10));
        possibleHiddenOptionsMap.put(199, () -> Util.nextInt(5, 10));
        possibleHiddenOptionsMap.put(198, () -> Util.nextInt(5, 10));
        possibleHiddenOptionsMap.put(108, () -> Util.nextInt(5, 10));
        possibleHiddenOptionsMap.put(95, () -> Util.nextInt(3, 8));
        possibleHiddenOptionsMap.put(96, () -> Util.nextInt(3, 8));
        possibleHiddenOptionsMap.put(106, () -> 0);
        possibleHiddenOptionsMap.put(28, () -> Util.nextInt(100, 500));
        possibleHiddenOptionsMap.put(27, () -> Util.nextInt(100, 500));

        List<Integer> optionPoolKeys = new ArrayList<>(possibleHiddenOptionsMap.keySet());
        Collections.shuffle(optionPoolKeys);
        Set<Integer> addedOptionIds = new HashSet<>();

        for (int i = 0; i < numHiddenLines && i < optionPoolKeys.size(); i++) {
            int selectedOptionId = optionPoolKeys.get(i);
            int attempts = 0;
            while (addedOptionIds.contains(selectedOptionId) && attempts < optionPoolKeys.size()) {
                selectedOptionId = optionPoolKeys.get((i + attempts) % optionPoolKeys.size());
                attempts++;
            }

            Supplier<Integer> valueSupplier = possibleHiddenOptionsMap.get(selectedOptionId);
            if (valueSupplier != null) {
                int value = valueSupplier.get();
                cadicTransformation.itemOptions.add(new ItemOption(selectedOptionId, value));
                addedOptionIds.add(selectedOptionId);
            }
        }

        InventoryService.gI().subQuantityItemsBag(pl, cadicVipBoxItem, 1);
        InventoryService.gI().addItemBag(pl, cadicTransformation);
        InventoryService.gI().sendItemBags(pl);
        PlayerService.gI().sendInfoHpMpMoney(pl);

        String hsdStr = isPermanent ? "(Vĩnh viễn)" : "(HSD: " + durationDays + " ngày)";
        Service.gI().sendThongBao(pl, "Bạn nhận được " + cadicTransformation.template.name + " " + hsdStr);
    }

    private void PhaoHoa_ByBriar(Player pl, Item item) {
        Service.gI().LogicEffect(pl, 1011, 1, -1, 1, 1, 15000);
        Service.gI().LogicEffect(pl, 63, 1, -1, 1, 1, 5000);
        Service.gI().LogicEffect(pl, 64, 1, -1, 1, 1, 5000); 
        Service.gI().LogicEffect(pl, 65, 1, -1, 1, 1, 5000);
        InventoryService.gI().subQuantityItemsBag(pl, item, 1);
        InventoryService.gI().sendItemBags(pl);
    }
    private void PhaoHoa_ByBriar_Vip(Player pl, Item item) {
        Service.gI().LogicEffect(pl, 1011, 1, -1, 1, 1, 15000);
        Service.gI().LogicEffect(pl, 65, 1, -1, 1, 1, 5000);
        InventoryService.gI().subQuantityItemsBag(pl, item, 1);
        InventoryService.gI().sendItemBags(pl);
    } 
    private void TayakiTrade(Player pl) {
        Item tayaki = InventoryService.gI().findItemBag(pl, 1786);
        if (tayaki != null && tayaki.quantity > 0) {
            NpcService.gI().createMenuConMeo(pl, ConstNpc.TRADE_TAYAKI, 5067,
//                "Ngươi có muốn đổi " + tayaki.quantity + " Tayaki lấy " + tayaki.quantity + " phiếu ăn không?",
                    "Ngươi có muốn đổi " + tayaki.quantity + " Tayaki lấy " + tayaki.quantity + " phiếu ăn không?",
                "Đồng ý", "Từ chối");
        }
    }

    private void KeoTaoTrade(Player player) {
        Item keotao = InventoryService.gI().findItemBag(player, 1787);
        if (keotao != null && keotao.quantity > 0) {
            int sl = keotao.quantity;
            NpcService.gI().createMenuConMeo(player, ConstNpc.TRADE_KEO_TAO, 5067,
               "Ngươi có muốn đổi " + sl + " Kẹo táo lấy " + (sl * 2) + " Phiếu Ăn không?",
                "Đồng ý", "Từ chối");
        } else {
            Service.gI().sendThongBao(player, "Bạn không có Kem que đôi.");
        }
    }

    private void QueKemDoiTrade(Player player) {
        Item kem = InventoryService.gI().findItemBag(player, 1788);
        if (kem != null && kem.quantity > 0) {
            int sl = kem.quantity;
            NpcService.gI().createMenuConMeo(player, ConstNpc.TRADE_QUE_KEM_DOI, 5067,
                "Ngươi có muốn đổi " + sl + " Kem que đôi lấy " + (sl * 3) + " Phiếu Ăn không?",
                "Đồng ý", "Từ chối");
        } else {
            Service.gI().sendThongBao(player, "Bạn không có Kem que đôi.");
        }
    }

    private void MochiTrade(Player player) {
        Item mochi = InventoryService.gI().findItemBag(player, 1789);
        if (mochi != null && mochi.quantity > 0) {
            int sl = mochi.quantity;
            NpcService.gI().createMenuConMeo(player, ConstNpc.TRADE_MOCHI, 5067,
                "Ngươi có muốn đổi " + sl + " Mochi lấy " + (sl * 5) + " Phiếu Ăn không?",
                "Đồng ý", "Từ chối");
        } else {
            Service.gI().sendThongBao(player, "Bạn không có Kem que đôi.");
        }
    }

    private void RauBachTuocTrade(Player player) {
        Item rau = InventoryService.gI().findItemBag(player, 1790);
        if (rau != null && rau.quantity > 0) {
            int sl = rau.quantity;
            NpcService.gI().createMenuConMeo(player, ConstNpc.TRADE_RAU_BACH_TUOC, 5067,
                "Ngươi có muốn đổi " + sl + " Râu bạch tuộc lấy " + (sl * 10) + " Phiếu Ăn không?",
                "Đồng ý", "Từ chối");
        } else {
            Service.gI().sendThongBao(player, "Bạn không có Kem que đôi.");
        }
    }

    private void MiRaMenTrade(Player player) {
        Item ramen = InventoryService.gI().findItemBag(player, 1791);
        if (ramen != null && ramen.quantity > 0) {
            int sl = ramen.quantity;
            NpcService.gI().createMenuConMeo(player, ConstNpc.TRADE_MI_RA_MEN, 5067,
                "Ngươi có muốn đổi " + sl + " Mì Ramen lấy " + (sl * 20) + " Phiếu Ăn không?",
                "Đồng ý", "Từ chối");
        } 
    }
    private void BinhHutNangLuong(Player player, Item item) {
        if (item == null) {
            return;
        }
        int currentEnergy = 0;
        Item.ItemOption energyOption = null;
        if (item.itemOptions != null) {
            for (Item.ItemOption io : item.itemOptions) {
                if (io.optionTemplate.id == 250) {
                    energyOption = io;
                    currentEnergy = io.param;
                    break;
                }
            }
        }
        if (energyOption == null) {
            return;
        }
        if (currentEnergy < 3000) {
            return;
        }
        energyOption.param = currentEnergy - 3000;
        InventoryService.gI().sendItemBags(player);

        int pick = Util.nextInt(1, 3);
        PetService.gI().setChildPet(player, pick, player.gender);
    }
    
    private void openRuongRongThan(Player pl, Item boxItem) {
        if (boxItem == null || boxItem.template.id != 1956) {
            return;
        }
        if (InventoryService.gI().getCountEmptyBag(pl) <= 0) {
            Service.gI().sendThongBao(pl, "Hành trang đã đầy, cần ít nhất 1 ô trống.");
            return;
        }
        short[] mountIds = {1952, 1953, 1954, 1955};
        short selectedId = mountIds[Util.nextInt(0, mountIds.length - 1)];
        Item mount = ItemService.gI().createNewItem(selectedId);
        int core = Util.nextInt(10, 15);
        switch (selectedId) {
            case 1952 -> {
                mount.itemOptions.add(new Item.ItemOption(77, core)); 
                mount.itemOptions.add(new Item.ItemOption(80, 10));
            }
            case 1953 -> {
                mount.itemOptions.add(new Item.ItemOption(103, core)); 
                mount.itemOptions.add(new Item.ItemOption(81, 10));
                mount.itemOptions.add(new Item.ItemOption(106, 0));
            }
            case 1954 -> {
                mount.itemOptions.add(new Item.ItemOption(147, core)); 
                mount.itemOptions.add(new Item.ItemOption(95, 15));
            }
            case 1955 -> {
                mount.itemOptions.add(new Item.ItemOption(147, core)); 
                mount.itemOptions.add(new Item.ItemOption(3, 15));
            }
        }
        mount.itemOptions.add(new Item.ItemOption(85, 0)); 
        boolean isPermanent = Util.isTrue(5, 100); 
        int durationDays = (selectedId == 1953) ? 30 : 15;
        if (!isPermanent) {
            mount.itemOptions.add(new Item.ItemOption(93, durationDays));
        } else {
            Service.gI().sendThongBaoAllPlayer(pl.name + " đã may mắn mở Rương Rồng Thần nhận được " + mount.template.name + " vĩnh viễn!");
        }
        mount.itemOptions.add(new Item.ItemOption(30, 0));
        
        InventoryService.gI().subQuantityItemsBag(pl, boxItem, 1);
        InventoryService.gI().addItemBag(pl, mount);
        InventoryService.gI().sendItemBags(pl);
        PlayerService.gI().sendInfoHpMpMoney(pl);

        String hsdStr = isPermanent ? "(Vĩnh viễn)" : "(HSD: " + durationDays + " ngày)";
        Service.gI().sendThongBao(pl, "Bạn nhận được " + mount.template.name + " " + hsdStr);
        short boxIcon = (boxItem.template != null) ? boxItem.template.iconID : 0;
        CombineService.gI().sendEffectOpenItem(pl, boxIcon, mount.template.iconID);
    }
}
