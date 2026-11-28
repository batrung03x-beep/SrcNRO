package system;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */


import network.Message;
import consts.ConstNpc;
import consts.ConstPlayer;
import item.Item;
import player.Player;
import lombok.Getter;
import lombok.Setter;
import managers.ShenronManager;
import map.Zone;
import server.Client;
import services.ItemService;
import item.ItemTime;
import services.player.InventoryService;
import services.ItemTimeService;
import services.map.NpcService;
import services.Service;
import services.player.IntrinsicService;
import utils.Util;

public class Shenron {

    @Setter
    @Getter
    private Player player;

    @Setter
    @Getter
    private Zone zone;

    public long playerId;
    public volatile boolean isPlayerDisconnect;
    private byte select = -1;
    public int shenronType;
    public boolean leaveMap;

    public static final byte WISHED = 0;
    public static final byte TIME_UP = 1;

    public static final int ICE = 0;
    public static final int BONE = 1;
    public static final byte DRAGON_EVENT = 1;
    private static final String BONE_WISH = "+10% HP, KI và sức đánh trong 30 phút";

    public long lastTimeShenronWait;
    public static int timeResummonShenron = 60000;
    public static int timeShenronWait = 60000;

    public static final String SHENRONEVENT_SAY
            = "Ta sẽ ban cho người 1 điều ước, ngươi có 1 phút, hãy chọn đi:\n1) Đổi skill 3, 4 đệ tử (có thể trùng skill trước đó).\n2) Thay đổi nội tại.\n3) Cải trang siêu thần HSD 90 ngày.\n4) Cải trang Black Gohan Rose HSD 90 ngày.";

    public static final String[] SHENRON_WISHES
            = new String[]{"Điều ước 1", "Điều ước 2", "Điều ước 3", "Điều ước 4"};

    public boolean shenronLeave;

    public static boolean canSummonAt(Zone zone) {
        int map = zone.map.mapId;
        return map != 0 && map != 7 && map != 14;
    }

    public synchronized void update() {
        if (shenronLeave) {
            return;
        }
        if (Util.canDoWithTime(lastTimeShenronWait, timeShenronWait)) {
            leaveMap = true;
            if (!isPlayerDisconnect && player != null && player.zone == zone) {
                NpcService.gI().createMenuRongThieng(player, ConstNpc.IGNORE_MENU, "Đã hết thời gian chọn điều ước.", "Đóng");
            }
            shenronLeave();
            return;
        }
        if (isPlayerDisconnect) {
            Player online = Client.gI().getPlayer(playerId);
            if (online != null && !online.beforeDispose && online.zone != null && canSummonAt(online.zone)) {
                synchronized (services.shenron.ShenronService.gI()) {
                    if (online.zone != zone && online.zone.shenronType != -1) {
                        return;
                    }
                    if (zone != online.zone) {
                        activeShenron(false, DRAGON_EVENT);
                        zone.shenronType = -1;
                        zone = online.zone;
                        zone.shenronType = shenronType;
                    }
                }
                if (player != null && player != online) {
                    player.shenronEvent = null;
                }
                player = online;
                player.shenronEvent = this;
                player.idMark.setShenronType(shenronType);
                player.isShenronAppear = true;
                isPlayerDisconnect = false;
                reSummonShenron();
            }
        }
    }

    public synchronized void reSummonShenron() {
        activeShenron(true, DRAGON_EVENT);
        sendWhishesShenron();
    }

    private boolean canChoose() {
        return !shenronLeave && !isPlayerDisconnect && player != null && !player.beforeDispose
                && player.shenronEvent == this && player.zone == zone
                && !Util.canDoWithTime(lastTimeShenronWait, timeShenronWait);
    }

    public synchronized void sendWhishesShenron() {
        if (!canChoose()) {
            return;
        }
        select = -1;
        if (shenronType == BONE) {
            NpcService.gI().createMenuRongThieng(player, ConstNpc.SHOW_SHENRON_EVENT_CONFIRM,
                    "Rồng Xương sẽ ban cho ngươi một điều ước.", BONE_WISH);
        } else {
            NpcService.gI().createMenuRongThieng(player, ConstNpc.SHOW_SHENRON_EVENT_CONFIRM, SHENRONEVENT_SAY, SHENRON_WISHES);
        }
    }

    public synchronized void showConfirmShenron(Player actor, byte choice) {
        if (actor != player || !canChoose() || player.idMark.getIndexMenu() != ConstNpc.SHOW_SHENRON_EVENT_CONFIRM
                || choice < 0 || choice >= (shenronType == BONE ? 1 : SHENRON_WISHES.length)) {
            return;
        }
        select = choice;
        String wish = shenronType == BONE ? BONE_WISH : SHENRON_WISHES[choice];
        NpcService.gI().createMenuRongThieng(player, ConstNpc.SHENRON_EVENT_CONFIRM, "Ngươi có chắc muốn ước?", wish, "Từ chối");
    }

    public void activeShenron(boolean appear, byte type) {
        Message msg;
        try {
            msg = new Message(-83);
            msg.writer().writeByte(appear ? 0 : (byte) 1);
            if (appear) {
                msg.writer().writeShort(player.zone.map.mapId);
                msg.writer().writeShort(player.zone.map.bgId);
                msg.writer().writeByte(player.zone.zoneId);
                msg.writer().writeInt((int) player.id);
                msg.writer().writeUTF("NgocRongWhis");
                msg.writer().writeShort(player.location.x);
                msg.writer().writeShort(player.location.y);
                msg.writer().writeByte(type);
            }
            Service.gI().sendMessAllPlayerInMap(zone, msg);
        } catch (Exception e) {
        }
    }

    public synchronized void confirmWish(Player actor) {
        if (actor != player || !canChoose() || select < 0 || player.idMark.getIndexMenu() != ConstNpc.SHENRON_EVENT_CONFIRM) {
            return;
        }
        if (shenronType == BONE) {
            select = -1;
            if (!player.itemTime.extendBoneWish()) {
                Service.gI().sendThongBao(player, "Thời gian ước đang đạt giới hạn");
                sendWhishesShenron();
                return;
            }
            // Close the one-shot wish before publishing the updated stats and timer.
            shenronLeave();
            ItemTimeService.gI().sendItemTime(player, ItemTime.BONE_WISH_ICON,
                    (player.itemTime.remainingBoneWishMs() + 999) / 1000);
            player.nPoint.calPoint();
            player.nPoint.setHp(player.nPoint.hpMax);
            player.nPoint.setMp(player.nPoint.mpMax);
            Service.gI().point(player);
            return;
        }
        switch (shenronType) {
            case ICE:
                switch (this.select) {
                     case 0: //thay chiêu 3-4 đệ tử
                        if (player.pet != null) {
                            if (player.pet.playerSkill.skills.get(2).skillId != -1) {
                                player.pet.openSkill3();
                                if (player.pet.playerSkill.skills.get(3).skillId != -1) {
                                    player.pet.openSkill4();
                                }
                            } else {
                                Service.gI().sendThongBao(player, "Ít nhất đệ tử ngươi phải có chiêu 3 chứ!");
                                sendWhishesShenron();
                                return;
                            }
                        } else {
                            Service.gI().sendThongBao(player, "Ngươi làm gì có đệ tử?");
                            sendWhishesShenron();
                            return;
                        }
                        break;
                    case 1:
                        if (player.getSession().player.nPoint.power >= 10_000_000_000L) {
                        IntrinsicService.gI().doinoitai(player);
                          } else {
                            Service.gI().sendThongBao(player, "10Tỷ Sức Mạnh?");
                            sendWhishesShenron();
                            return;
                        }
                        break;
                        
                    case 2:
                        if (InventoryService.gI().getCountEmptyBag(player) > 0) {
                            byte gender = this.player.gender;
                            Item avtVip = ItemService.gI().createNewItem((short) (gender == ConstPlayer.TRAI_DAT ? 905
                                    : gender == ConstPlayer.NAMEC ? 907 : 911));
                            avtVip.itemOptions.add(new Item.ItemOption(50, 22));
                            avtVip.itemOptions.add(new Item.ItemOption(47, 400));
                            avtVip.itemOptions.add(new Item.ItemOption(108, 30));
                            avtVip.itemOptions.add(new Item.ItemOption(33, 1));
                            avtVip.itemOptions.add(new Item.ItemOption(93, 90));
                            InventoryService.gI().addItemBag(player, avtVip);
                            InventoryService.gI().sendItemBags(player);
                        } else {
                            Service.gI().sendThongBao(player, "Hành trang đã đầy");
                            reSummonShenron();
                            return;
                        }
                        break;
                    case 3:
                        if (InventoryService.gI().getCountEmptyBag(player) > 0) {
                            byte gender = this.player.gender;
                            Item avtVip = ItemService.gI().createNewItem((short) (gender == ConstPlayer.TRAI_DAT ? 883
                                    : gender == ConstPlayer.NAMEC ? 883 : 883));
                            avtVip.itemOptions.add(new Item.ItemOption(50, 24));
                            avtVip.itemOptions.add(new Item.ItemOption(14, 3));
                            avtVip.itemOptions.add(new Item.ItemOption(103, 19));
                            avtVip.itemOptions.add(new Item.ItemOption(80, 10));
                            avtVip.itemOptions.add(new Item.ItemOption(93, 90));
                            InventoryService.gI().addItemBag(player, avtVip);
                            InventoryService.gI().sendItemBags(player);
                        } else {
                            Service.gI().sendThongBao(player, "Hành trang đã đầy");
                            reSummonShenron();
                            return;
                        }
                        break;
                    case 99: //quần đang đeo lên 1 cấp
                        Item item = this.player.inventory.itemsBody.get(1);
                        if (item.isNotNullItem()) {
                            int level = 0;
                            for (Item.ItemOption io : item.itemOptions) {
                                if (io.optionTemplate.id == 72) {
                                    level = io.param;
                                    if (level < 7) {
                                        io.param++;
                                    }
                                    break;
                                }
                            }
                            if (level < 7) {
                                if (level == 0) {
                                    item.itemOptions.add(new Item.ItemOption(72, 1));
                                }
                                for (Item.ItemOption io : item.itemOptions) {
                                    if (InventoryService.gI().optionCanUpgrade(io.optionTemplate.id)) {
                                        io.param += (io.param * 10 / 100);
                                    }
                                }
                                InventoryService.gI().sendItemBody(player);
                            } else {
                                Service.gI().sendThongBao(player, "Quần của ngươi đã đạt cấp tối đa");
                                sendWhishesShenron();
                                return;
                            }
                        } else {
                            Service.gI().sendThongBao(player, "Ngươi hiện tại có mang quần đâu");
                            sendWhishesShenron();
                            return;
                        }
                }
                break;
        }
        shenronLeave();
    }

    public synchronized void shenronLeave() {
        if (!shenronLeave) {
            shenronLeave = true;
            if (player != null && player.shenronEvent == this) {
                player.shenronEvent = null;
                player.isShenronAppear = false;
                player.lastTimeShenronAppeared = System.currentTimeMillis();
                if (!leaveMap && player.zone == zone) {
                    NpcService.gI().createTutorial(player, 0, "Điều ước của ngươi đã được thực hiện...tạm biệt");
                }
            }
            select = -1;
            if (zone != null) {
                activeShenron(false, DRAGON_EVENT);
                zone.shenronType = -1;
            }
            ShenronManager.gI().remove(this);
        }
    }
}
