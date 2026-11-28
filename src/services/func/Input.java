package services.func;

import clan.Clan;
import clan.ClanMember;
import consts.ConstMiniGame;
import data.AlyraManager;
import consts.ConstNpc;
import static consts.ConstNpc.CON_SO_MAY_MAN_VANG;
import daos.PlayerDAO;
import item.Item;
import map.Zone;
import npc.Npc;
import services.map.NpcManager;
import player.Player;
import network.Message;
import interfaces.ISession;
import item.Item.ItemOption;
import server.Client;
import services.Service;
import services.GiftCodeService;
import services.player.InventoryService;
import services.ItemService;
import services.map.NpcService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import minigame.LuckyNumberService;
import player.Inventory;
import server.Manager;
import services.player.ClanService;
import services.map.ChangeMapService;
import services.player.PlayerService;
import utils.Util;


public class Input {

    private static final Map<Integer, Object> PLAYER_ID_OBJECT = new HashMap<>();

    public static final int CHANGE_PASSWORD = 500;
    public static final int GIFT_CODE = 501;
    public static final int FIND_PLAYER = 502;
    public static final int CHANGE_NAME = 503;
    public static final int CHOOSE_LEVEL_BDKB = 504;
    public static final int NAP_THE = 505;
    public static final int CHANGE_NAME_BY_ITEM = 506;
    public static final int GIVE_IT = 507;
    public static final int GET_IT = 508;
    public static final int DANGKY = 509;
    public static final int CHOOSE_LEVEL_KGHD = 510;
    public static final int CHOOSE_LEVEL_CDRD = 511;
    public static final int DISSOLUTION_CLAN = 513;
    public static final int TANG_NGOC_HONG = 514;
    public static final int SELECT_LUCKYNUMBER = 515;

    public static final int EVENT_LAM_BANH_CHUNG = 530;
    public static final int EVENT_LAM_BANH_DAY = 531;
    public static final int EVENT_DOI_PET_VOI = 532;
    public static final int EVENT_DOI_PET_GA = 533;
    public static final int EVENT_DOI_PET_NGUA = 534;
    public static final int NHAN_THOI_VANG = 535;


    public static final byte NUMERIC = 0;
    public static final byte ANY = 1;
    public static final byte PASSWORD = 2;
    public static final byte MBV = 23;
    public static final byte BANSLL = 24;
    public static final byte BANGHOI = 25;

    private static Input intance;

    private Input() {

    }

    public static Input gI() {
        if (intance == null) {
            intance = new Input();
        }
        return intance;
    }

    public void doInput(Player player, Message msg) {
        try {
            String[] text = new String[msg.reader().readByte()];
            for (int i = 0; i < text.length; i++) {
                text[i] = msg.reader().readUTF();
            }
            switch (player.idMark.getTypeInput()) {
                case GIVE_IT:
                    String name = text[0];
                    int id = Integer.parseInt(text[1]);
                    int op = Integer.parseInt(text[2]);
                    int pr = Integer.parseInt(text[3]);
                    int q = Integer.parseInt(text[4]);

                    if (Client.gI().getPlayer(name) != null) {
                        Item item = ItemService.gI().createNewItem(((short) id));
                        List<Item.ItemOption> ops = ItemService.gI().getListOptionItemShop((short) id);
                        if (ops != null && !ops.isEmpty()) {
                            item.itemOptions = ops;
                        }
                        item.quantity = q;
                        item.itemOptions.add(new Item.ItemOption(op, pr));
                        InventoryService.gI().addItemBag(Client.gI().getPlayer(name), item);
                        InventoryService.gI().sendItemBags(Client.gI().getPlayer(name));
                        Service.gI().sendThongBao(Client.gI().getPlayer(name), "Nhận " + item.template.name + " từ " + player.name);

                    } else {
                        Service.gI().sendThongBao(player, "Không online");
                    }
                    break;
                case GET_IT:
                    id = Integer.parseInt(text[0]);
                    op = Integer.parseInt(text[1]);
                    pr = Integer.parseInt(text[2]);
                    q = Integer.parseInt(text[3]);

                    if (player.isAdmin()) {
                        Item item = ItemService.gI().createNewItem(((short) id));
                        List<Item.ItemOption> ops = ItemService.gI().getListOptionItemShop((short) id);
                        if (ops != null && !ops.isEmpty()) {
                            item.itemOptions = ops;
                        }
                        item.quantity = q;
                        item.itemOptions.add(new Item.ItemOption(op, pr));
                        InventoryService.gI().addItemBag(player, item);
                        InventoryService.gI().sendItemBags(player);
                        Service.gI().sendThongBao(player, "Nhận " + item.template.name + " !");

                    } else {
                        Service.gI().sendThongBao(player, "Không đủ quyền hạn!");
                    }
                    break;
                case SELECT_LUCKYNUMBER: {
                    int number = Integer.parseInt(text[0]);
                    if (number >= 0 && number <= 99) {
                        LuckyNumberService.addNumber(player, number);
                    } else {
                        Service.gI().sendThongBao(player, "Số phải từ 0 đến 99!");
                    }
                }
                break;
                case CHANGE_PASSWORD:
                    Service.gI().changePassword(player, text[0], text[1], text[2]);
                    break;
                case GIFT_CODE:
                    GiftCodeService.gI().giftCode(player, text[0]);
                    break;
                case FIND_PLAYER:
                    Player pl = Client.gI().getPlayer(text[0]);
                    if (pl != null) {
                        NpcService.gI().createMenuConMeo(player, ConstNpc.MENU_FIND_PLAYER, -1, "Ngài muốn..?",
                                new String[]{"Đi tới\n" + pl.name, "Gọi " + pl.name + "\ntới đây", "Đổi tên", "Ban", "Kick"},
                                pl);
                    } else {
                        Service.gI().sendThongBao(player, "Người chơi không tồn tại hoặc đang offline");
                    }
                    break;
                case CHANGE_NAME: {
                    Player plChanged = (Player) PLAYER_ID_OBJECT.get((int) player.id);
                    if (plChanged != null) {
                        if (AlyraManager.executeQuery("select * from player where name = ?", text[0]).next()) {
                            Service.gI().sendThongBao(player, "Tên nhân vật đã tồn tại");
                        } else {
                            plChanged.name = text[0];
                            AlyraManager.executeUpdate("update player set name = ? where id = ?", plChanged.name, plChanged.id);
                            Service.gI().player(plChanged);
                            Service.gI().Send_Caitrang(plChanged);
                            Service.gI().sendFlagBag(plChanged);
                            Zone zone = plChanged.zone;
                            ChangeMapService.gI().changeMap(plChanged, zone, plChanged.location.x, plChanged.location.y);
                            Service.gI().sendThongBao(plChanged, "Chúc mừng bạn đã có cái tên mới đẹp đẽ hơn tên ban đầu");
                            Service.gI().sendThongBao(player, "Đổi tên người chơi thành công");
                        }
                    }
                }
                break;
                case CHANGE_NAME_BY_ITEM: {
                    if (player != null) {
                        if (AlyraManager.executeQuery("select * from player where name = ?", text[0]).next()) {
                            Service.gI().sendThongBao(player, "Tên nhân vật đã tồn tại");
                            createFormChangeNameByItem(player);
                        } else if (Util.haveSpecialCharacter(text[0])) {
                            Service.gI().sendThongBaoOK(player, "Tên nhân vật không được chứa ký tự đặc biệt");
                        } else if (text[0].length() < 5) {
                            Service.gI().sendThongBaoOK(player, "Tên nhân vật quá ngắn");
                        } else if (text[0].length() > 10) {
                            Service.gI().sendThongBaoOK(player, "Tên nhân vật chỉ đồng ý các ký tự a-z, 0-9 và chiều dài từ 5 đến 10 ký tự");
                        } else {
                            Item theDoiTen = InventoryService.gI().findItemBag(player, (short)2006);
                            if (theDoiTen == null) {
                                Service.gI().sendThongBao(player, "Không tìm thấy thẻ đổi tên");
                            } else {
                                InventoryService.gI().subQuantityItemsBag(player, theDoiTen, 1);
                                player.name = text[0].toLowerCase();
                                AlyraManager.executeUpdate("update player set name = ? where id = ?", player.name, player.id);
                                Service.gI().player(player);
                                Service.gI().Send_Caitrang(player);
                                Service.gI().sendFlagBag(player);
                                Zone zone = player.zone;
                                ChangeMapService.gI().changeMap(player, zone, player.location.x, player.location.y);
                                Service.gI().sendThongBao(player, "Chúc mừng bạn đã có cái tên mới đẹp đẽ hơn tên ban đầu");
                            }
                        }
                    }
                }
                break;
                case CHOOSE_LEVEL_BDKB:
                    int level = Integer.parseInt(text[0]);
                    if (level >= 1 && level <= 110) {
                        Npc npc = NpcManager.getByIdAndMap(ConstNpc.QUY_LAO_KAME, player.zone.map.mapId);
                        if (npc != null) {
                            npc.createOtherMenu(player, ConstNpc.MENU_ACCEPT_GO_TO_BDKB,
                                    "Con có chắc muốn đến\nhang kho báu cấp độ " + level + " ?",
                                    new String[]{"Đồng ý", "Từ chối"}, level);
                        }
                    } else {
                        Service.gI().sendThongBao(player, "Không thể thực hiện");
                    }

                    break;
                case CHOOSE_LEVEL_KGHD:
                    level = Integer.parseInt(text[0]);
                    if (level >= 1 && level <= 110) {
                        Npc npc = NpcManager.getByIdAndMap(ConstNpc.MR_POPO, player.zone.map.mapId);
                        if (npc != null) {
                            npc.createOtherMenu(player, 2,
                                    "Cậu có chắc muốn đến\nDestron Gas cấp độ " + level + " ?",
                                    new String[]{"Đồng ý", "Từ chối"}, level);
                        }
                    }
                    break;
                case CHOOSE_LEVEL_CDRD:
                    level = Integer.parseInt(text[0]);
                    if (level >= 1 && level <= 110) {
                        Npc npc = NpcManager.getByIdAndMap(ConstNpc.THAN_VU_TRU, player.zone.map.mapId);
                        if (npc != null) {
                            npc.createOtherMenu(player, 3,
                                    "Con có chắc muốn đến\ncon đường rắn độc cấp độ " + level + " ?",
                                    new String[]{"Đồng ý", "Từ chối"}, level);
                        }
                    }
                    break;
                case MBV:
                    int mbv = Integer.parseInt(text[0]);
                    int nmbv = Integer.parseInt(text[1]);
                    int rembv = Integer.parseInt(text[2]);
                    if ((mbv + "").length() != 6 || (nmbv + "").length() != 6 || (rembv + "").length() != 6) {
                        Service.gI().sendThongBao(player, "Trêu bố mày à?");
                    } else if (player.mbv == 0) {
                        Service.gI().sendThongBao(player, "Bạn chưa cài mã bảo vệ!");
                    } else if (player.mbv != mbv) {
                        Service.gI().sendThongBao(player, "Mã bảo vệ không đúng");
                    } else if (nmbv != rembv) {
                        Service.gI().sendThongBao(player, "Mã bảo vệ không trùng khớp");
                    } else {
                        player.mbv = nmbv;
                        Service.gI().sendThongBao(player, "Đổi mã bảo vệ thành công!");
                    }
                    break;
                case BANSLL:
                    int sltv;
                    try {
                        sltv = Integer.parseInt(text[0]);
                    } catch (NumberFormatException e) {
                        Service.gI().sendThongBao(player, "Số lượng không hợp lệ.");
                        return;
                    }

                    if (sltv <= 0) {
                        Service.gI().sendThongBao(player, "Số lượng bán phải lớn hơn 0.");
                        return;
                    }

                    Item thoiVang = InventoryService.gI().findItemBag(player, (short)457);

                    if (thoiVang == null || thoiVang.quantity == 0) {
                        Service.gI().sendThongBao(player, "Bạn không có Thỏi vàng để bán.");
                        return;
                    }

                    if (thoiVang.quantity < sltv) {
                        Service.gI().sendThongBao(player, "Bạn chỉ có " + thoiVang.quantity + " Thỏi vàng. Không đủ để bán " + sltv + " thỏi.");
                        return;
                    }

                    long costPerItem = 500_000_000L;
                    long totalCost = sltv * costPerItem;

                    if (player.inventory.gold >= Inventory.LIMIT_GOLD) {
                        player.inventory.gold = Inventory.LIMIT_GOLD;
                        Service.gI().sendMoney(player);
                        Service.gI().sendThongBao(player, "Bạn đã đạt giới hạn vàng, không thể bán thêm.");
                        return;
                    }

                    long newGoldAmount = player.inventory.gold + totalCost;
                    if (newGoldAmount > Inventory.LIMIT_GOLD) {
                        long remainingCapacity = Inventory.LIMIT_GOLD - player.inventory.gold;
                        int maxSellableQuantity = (int) (remainingCapacity / costPerItem);

                        if (maxSellableQuantity < 1) {
                            Service.gI().sendThongBao(player, "Vàng sau khi bán sẽ vượt quá giới hạn. Bạn không thể bán thêm Thỏi vàng nào vào lúc này.");
                        } else {
                            maxSellableQuantity = Math.min(maxSellableQuantity, thoiVang.quantity);
                            Service.gI().sendThongBao(player, "Vàng sau khi bán sẽ vượt giới hạn. Bạn chỉ có thể bán tối đa " + maxSellableQuantity + " Thỏi vàng.");
                        }
                        return;
                                        }
 
                    InventoryService.gI().subQuantityItemsBag(player, thoiVang, sltv);
                    InventoryService.gI().sendItemBags(player);

                    player.inventory.gold += totalCost;
                    Service.gI().sendMoney(player);
                    Service.gI().sendThongBao(player, "Đã bán " + sltv + " Thỏi vàng, thu được " + Util.numberToMoney(totalCost) + " vàng.");
                    break;
                case TANG_NGOC_HONG:
                    pl = Client.gI().getPlayer(text[0]);
                    int numruby = Integer.parseInt((text[1]));
                    if (pl != null) {
                        if (numruby > 0 && player.inventory.ruby >= numruby) {
                            Item item = InventoryService.gI().findItemBag(player, (short)2002);
                            player.inventory.subGem(numruby);
                            PlayerService.gI().sendInfoHpMpMoney(player);
                            pl.inventory.ruby += numruby;
                            PlayerService.gI().sendInfoHpMpMoney(pl);
                            Service.gI().sendThongBao(player, "Tặng ngọc thành công");
                            Service.gI().sendThongBao(pl,
                                    "Bạn được " + player.name + " tặng " + numruby + " ngọc xanh");
                            if (item != null) {
                                InventoryService.gI().subQuantityItemsBag(player, item, 1);
                                InventoryService.gI().sendItemBags(player);
                            }
                        } else {
                            Service.gI().sendThongBao(player, "Không đủ ngọc xanh để tặng");
                        }
                    } else {
                        Service.gI().sendThongBao(player, "Người chơi không tồn tại hoặc đang offline");
                    }
                    break;
                case BANGHOI:
                    Clan clan = player.clan;
                    if (clan != null) {
                        ClanMember cm = clan.getClanMember((int) player.id);
                        if (clan.isLeader(player)) {
                            if (clan.canUpdateClan(player)) {
                                String tenvt = text[0];
                                if (!Util.haveSpecialCharacter(tenvt) && tenvt.length() > 1 && tenvt.length() < 5) {
                                    clan.name2 = tenvt;
                                    clan.update();
                                    Service.gI().sendThongBao(player, "[" + tenvt + "] OK");
                                } else {
                                    Service.gI().sendThongBaoOK(player, "Chỉ chấp nhận các ký tự a-z, 0-9 và chiều dài từ 2 đến 4 ký tự");
                                }
                            }
                        }
                    }
                    break;
                case DISSOLUTION_CLAN:
                    String xacNhan = text[0];
                    if (xacNhan.equalsIgnoreCase("OK")) {
                        clan = player.clan;
                        if (clan != null && clan.isLeader(player)) {
                            clan.deleteDB(clan.id);
                            Manager.CLANS.remove(clan);
                            player.clan = null;
                            player.clanMember = null;
                            ClanService.gI().sendMyClan(player);
                            ClanService.gI().sendClanId(player);
                            Service.gI().sendThongBao(player, "Bang hội đã giải tán thành công.");
                        } else {
                             Service.gI().sendThongBao(player, "Không thể thực hiện.");
                        }
                    }
                    break;
                case EVENT_LAM_BANH_CHUNG: {
                    try {
                        int quantity = Integer.parseInt(text[0]);
                        if (quantity <= 0 || quantity > 100) {
                            Service.gI().sendThongBao(player, "Số lượng không hợp lệ (1-100).");
                            return;
                        }

                        int reqComNep = 5 * quantity;
                        int reqDauXanh = 3 * quantity;
                        int reqThitTuoi = 2 * quantity;

                        Item itComNep = InventoryService.gI().findItemBag(player, (short)1546);
                        Item itDauXanh = InventoryService.gI().findItemBag(player, (short)1548);
                        Item itThitTuoi = InventoryService.gI().findItemBag(player, (short)1549);

                        if (itComNep == null || itComNep.quantity < reqComNep) {
                            Service.gI().sendThongBao(player, "Không đủ Cơm nếp.");
                            return;
                        }
                        if (itDauXanh == null || itDauXanh.quantity < reqDauXanh) {
                            Service.gI().sendThongBao(player, "Không đủ Đậu xanh.");
                            return;
                        }
                        if (itThitTuoi == null || itThitTuoi.quantity < reqThitTuoi) {
                            Service.gI().sendThongBao(player, "Không đủ Thịt tươi.");
                            return;
                        }

                        if (InventoryService.gI().getCountEmptyBag(player) == 0) {
                             Service.gI().sendThongBao(player, "Hành trang của con không đủ chỗ trống để chứa Bánh Trưng.");
                             return;
                        }

                        InventoryService.gI().subQuantityItemsBag(player, itComNep, reqComNep);
                        InventoryService.gI().subQuantityItemsBag(player, itDauXanh, reqDauXanh);
                        InventoryService.gI().subQuantityItemsBag(player, itThitTuoi, reqThitTuoi);

                        Item banhChungThanhPham = ItemService.gI().createNewItem((short)1219);
                        banhChungThanhPham.quantity = quantity;
                        InventoryService.gI().addItemBag(player, banhChungThanhPham);
                        InventoryService.gI().sendItemBags(player);
                        Service.gI().sendThongBao(player, "Con đã làm thành công " + quantity + " Bánh Trưng!");
                    } catch (NumberFormatException e) {
                        Service.gI().sendThongBao(player, "Vui lòng nhập số lượng hợp lệ.");
                    }
                    break;
                }
                case EVENT_LAM_BANH_DAY: {
                    try {
                        int quantity = Integer.parseInt(text[0]);
                        if (quantity <= 0 || quantity > 100) {
                            Service.gI().sendThongBao(player, "Số lượng không hợp lệ (1-100).");
                            return;
                        }
                        int reqBotGao = 10 * quantity;
                        int reqDauXanh = 5 * quantity;

                        Item itBotGao = InventoryService.gI().findItemBag(player, (short)1547);
                        Item itDauXanh = InventoryService.gI().findItemBag(player, (short)1548);

                        if (itBotGao == null || itBotGao.quantity < reqBotGao) {
                            Service.gI().sendThongBao(player, "Không đủ Bột gạo.");
                            return;
                        }
                        if (itDauXanh == null || itDauXanh.quantity < reqDauXanh) {
                            Service.gI().sendThongBao(player, "Không đủ Đậu xanh.");
                            return;
                        }
                        if (InventoryService.gI().getCountEmptyBag(player) == 0) {
                             Service.gI().sendThongBao(player, "Hành trang của con không đủ chỗ trống để chứa Bánh Dầy.");
                             return;
                        }
                        InventoryService.gI().subQuantityItemsBag(player, itBotGao, reqBotGao);
                        InventoryService.gI().subQuantityItemsBag(player, itDauXanh, reqDauXanh);

                        Item banhDayThanhPham = ItemService.gI().createNewItem((short)1542);
                        banhDayThanhPham.quantity = quantity;
                        InventoryService.gI().addItemBag(player, banhDayThanhPham);
                        InventoryService.gI().sendItemBags(player);
                        Service.gI().sendThongBao(player, "Con đã làm thành công " + quantity + " Bánh Dầy!");

                    } catch (NumberFormatException e) {
                        Service.gI().sendThongBao(player, "Vui lòng nhập số lượng hợp lệ.");
                    }
                    break;
                }

                case EVENT_DOI_PET_VOI:
                    handleExchangePetInputEvent(player, text, (short)1224, "Pet Voi Chín Ngà");
                    break;
                case EVENT_DOI_PET_GA:
                    handleExchangePetInputEvent(player, text, (short)1225, "Pet Gà Chín Cựa");
                    break;
                case EVENT_DOI_PET_NGUA:
                    handleExchangePetInputEvent(player, text, (short)1226, "Pet Ngựa Chín Hồng Mao");
                    break;
                case NHAN_THOI_VANG:
                    if (text.length == 0) {
                        Service.gI().sendThongBao(player, "Chưa nhập số thỏi vàng");
                        return;
                    }
                    int soVang;
                    try {
                        soVang = Integer.parseInt(text[0].trim());
                    } catch (NumberFormatException e) {
                        Service.gI().sendThongBao(player, "Số thỏi vàng không hợp lệ");
                        return;
                    }

                    if (soVang <= 0) {
                        Service.gI().sendThongBao(player, "Số thỏi vàng phải lớn hơn 0");
                        return;
                    }

                    if (InventoryService.gI().getCountEmptyBag(player) <= 0) {
                        Service.gI().sendThongBao(player, "Cần ít nhất 1 ô trống trong hành trang");
                        return;
                    }

                    if (player.soThoiVang < soVang) {
                        Service.gI().sendThongBao(player, "Bạn không đủ số thỏi vàng");
                        return;
                    }

                    Item thoivang = ItemService.gI().createNewItem((short)457); 
                    thoivang.itemOptions.add(new ItemOption(86, 0));
                    thoivang.itemOptions.add(new ItemOption(100, 1));
                    boolean success = PlayerDAO.subGoldBar(player, soVang);
                    if (!success) {
                        Service.gI().sendThongBao(player, "Lỗi khi trừ thỏi vàng, vui lòng thử lại");
                        return;
                    }

                    InventoryService.gI().addItemBag(player, thoivang);
                    player.soThoiVang -= soVang;
                    InventoryService.gI().sendItemBags(player);
                    Service.gI().sendThongBao(player, "Bạn nhận được " + thoivang.getName());
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleExchangePetInputEvent(Player player, String[] text, short petItemTemplateId, String petName) {
        try {
            int quantityToExchange = Integer.parseInt(text[0]);

            if (quantityToExchange <= 0 || quantityToExchange > 100) {
                Service.gI().sendThongBao(player, "Số lượng không hợp lệ (phải từ 1 đến 100).");
                return;
            }

            int totalBanhTrungNeeded = 99 * quantityToExchange;
            int totalBanhDayNeeded = 99 * quantityToExchange;

            Item banhTrungInBag = InventoryService.gI().findItemBag(player, (short)1219);
            if (banhTrungInBag == null || banhTrungInBag.quantity < totalBanhTrungNeeded) {
                Service.gI().sendThongBao(player, "Không đủ Bánh Trưng. Cần " + totalBanhTrungNeeded +
                        ", bạn đang có " + (banhTrungInBag == null ? 0 : banhTrungInBag.quantity) + ".");
                return;
            }

            Item banhDayInBag = InventoryService.gI().findItemBag(player, (short)1542);
            if (banhDayInBag == null || banhDayInBag.quantity < totalBanhDayNeeded) {
                Service.gI().sendThongBao(player, "Không đủ Bánh Dầy. Cần " + totalBanhDayNeeded +
                        ", bạn đang có " + (banhDayInBag == null ? 0 : banhDayInBag.quantity) + ".");
                return;
            }

            if (InventoryService.gI().getCountEmptyBag(player) < quantityToExchange) {
                Service.gI().sendThongBao(player, "Hành trang không đủ chỗ trống để nhận " + quantityToExchange + " " + petName + ".");
                return;
            }

            InventoryService.gI().subQuantityItemsBag(player, banhTrungInBag, totalBanhTrungNeeded);
            InventoryService.gI().subQuantityItemsBag(player, banhDayInBag, totalBanhDayNeeded);
            InventoryService.gI().sendItemBags(player);

            Service.gI().sendThongBao(player, "Đang tiến hành đổi " + quantityToExchange + " " + petName + "...");

            for (int i = 0; i < quantityToExchange; i++) {
                Item petItem = ItemService.gI().createNewItem(petItemTemplateId);
                if (petItem == null) {
                    Service.gI().sendThongBao(player, "Có lỗi xảy ra khi tạo " + petName + " thứ " + (i + 1) + ". Vui lòng thử lại sau.");
                    continue;
                }
                petItem.quantity = 1;

                int paramMax = 0;
                petItem.itemOptions.add(new Item.ItemOption(50, paramMax + (8 + Util.nextInt(3))));
                petItem.itemOptions.add(new Item.ItemOption(77, paramMax + (8 + Util.nextInt(3))));
                petItem.itemOptions.add(new Item.ItemOption(103, paramMax + (8 + Util.nextInt(3))));
                petItem.itemOptions.add(new Item.ItemOption(94, paramMax + Util.nextInt(3)));
                petItem.itemOptions.add(new Item.ItemOption(30, 0));
                petItem.itemOptions.add(new Item.ItemOption(76, 1));

                InventoryService.gI().addItemBag(player, petItem);

                Service.gI().sendThongBao(player, "Bạn đã nhận được " + petName + " (" + (i + 1) + "/" + quantityToExchange + ").");
            }

            InventoryService.gI().sendItemBags(player);
            Service.gI().sendThongBao(player, "Đổi thành công " + quantityToExchange + " " + petName + "!");

        } catch (NumberFormatException e) {
            Service.gI().sendThongBao(player, "Vui lòng nhập số lượng là một số hợp lệ.");
        } catch (Exception e) {
            Service.gI().sendThongBao(player, "Đã có lỗi không mong muốn xảy ra trong quá trình đổi Pet. Vui lòng thử lại sau.");
            e.printStackTrace();
        }
    }


    public void createForm(Player pl, int typeInput, String title, SubInput... subInputs) {
        pl.idMark.setTypeInput(typeInput);
        Message msg = null;
        try {
            msg = new Message(-125);
            msg.writer().writeUTF(title);
            msg.writer().writeByte(subInputs.length);
            for (SubInput si : subInputs) {
                msg.writer().writeUTF(si.name);
                msg.writer().writeByte(si.typeInput);
            }
            pl.sendMessage(msg);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }

    public void createForm(ISession session, int typeInput, String title, SubInput... subInputs) {
        if (session instanceof Player) {
            ((Player)session).idMark.setTypeInput(typeInput);
        }
        Message msg = null;
        try {
            msg = new Message(-125);
            msg.writer().writeUTF(title);
            msg.writer().writeByte(subInputs.length);
            for (SubInput si : subInputs) {
                msg.writer().writeUTF(si.name);
                msg.writer().writeByte(si.typeInput);
            }
            session.sendMessage(msg);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }
     public void createFormChangePassword(Player pl) {
        createForm(pl, CHANGE_PASSWORD, "Đổi mật khẩu", new SubInput("Mật khẩu cũ", PASSWORD),
                new SubInput("Mật khẩu mới", PASSWORD),
                new SubInput("Nhập lại mật khẩu mới", PASSWORD));
    }

    public void createFormGiveItem(Player pl) {
        createForm(pl, GIVE_IT, "Tặng vật phẩm", new SubInput("Tên", ANY), new SubInput("Id Item", ANY), new SubInput("ID OPTION", ANY), new SubInput("PARAM", ANY), new SubInput("Số lượng", ANY));
    }

    public void createFormGetItem(Player pl) {
        createForm(pl, GET_IT, "Get vật phẩm", new SubInput("Id Item", ANY), new SubInput("ID OPTION", ANY), new SubInput("PARAM", ANY), new SubInput("Số lượng", ANY));
    }
    public void createFormGiftCode(Player pl) {
        switch (pl.zone.map.mapId) {
            case 5, 20, 13 -> createForm(pl, GIFT_CODE, "Mã quà tặng", new SubInput("Gift Code", ANY));
            case 47 -> createForm(pl, GIFT_CODE, "Nhập mã Gift Code gồm 16 chữ số", new SubInput("Nhập Gift Code gồm 16 chữ số", ANY));
            default -> createForm(pl, GIFT_CODE, "Nhập Giftcode", new SubInput("Gift-code", ANY));
        }
    }

    public void createFormMBV(Player pl) {
        createForm(pl, MBV, "Đồ ngu! Đồ ăn hại! Cút mẹ mày đi!", new SubInput("Nhập Mã Bảo Vệ Đã Quên", NUMERIC), new SubInput("Nhập Mã Bảo Vệ Mới", NUMERIC), new SubInput("Nhập Lại Mã Bảo Vệ Mới", NUMERIC));
    }

    public void createFormBangHoi(Player pl) {
        createForm(pl, BANGHOI, "Nhập tên viết tắt bang hội", new SubInput("Tên viết tắt từ 2 đến 4 kí tự", ANY));
    }

    public void createFormFindPlayer(Player pl) {
        createForm(pl, FIND_PLAYER, "Tìm kiếm người chơi", new SubInput("Tên người chơi", ANY));
    }

    public void createFormNapThe(Player pl, byte loaiThe) {
        pl.idMark.setLoaiThe(loaiThe);
        createForm(pl, NAP_THE, "Nạp thẻ", new SubInput("Mã thẻ", ANY), new SubInput("Seri", ANY));
    }
    
    public void createFormTangRuby(Player pl) {
        createForm(pl, TANG_NGOC_HONG, "Tặng ngọc", new SubInput("Tên nhân vật", ANY),
                new SubInput("Số Hồng Ngọc Muốn Tặng", NUMERIC));
    }
    public void createFormChangeName(Player pl, Player plChanged) {
        PLAYER_ID_OBJECT.put((int) pl.id, plChanged);
        createForm(pl, CHANGE_NAME, "Đổi tên " + plChanged.name, new SubInput("Tên mới", ANY));
    }

    public void createFormChangeNameByItem(Player pl) {
        createForm(pl, CHANGE_NAME_BY_ITEM, "Đổi tên " + pl.name, new SubInput("Tên mới", ANY));
    }

    public void createFormChooseLevelBDKB(Player pl) {
        createForm(pl, CHOOSE_LEVEL_BDKB, "Hãy chọn cấp độ hang kho báu từ 1-110", new SubInput("Cấp độ", NUMERIC));
    }

    public void createFormChooseLevelCDRD(Player pl) {
        createForm(pl, CHOOSE_LEVEL_CDRD, "Hãy chọn cấp độ từ 1-110", new SubInput("Cấp độ", NUMERIC));
    }

    public void createFormChooseLevelKGHD(Player pl) {
        createForm(pl, CHOOSE_LEVEL_KGHD, "Hãy chọn cấp độ từ 1-110", new SubInput("Cấp độ", NUMERIC));
    }

    public void createFormBanSLL(Player pl) {
        short itemIdThoiVang = 457;
        long costPerThoiVang = 500_000_000L;
        int maxSellableQuantity = 0;

        Item thoiVang = InventoryService.gI().findItemBag(pl, itemIdThoiVang);
        int soLuongDangCo = (thoiVang != null) ? thoiVang.quantity : 0;

        if (soLuongDangCo > 0 && pl.inventory.gold < Inventory.LIMIT_GOLD) {
            long remainingGoldCapacity = Inventory.LIMIT_GOLD - pl.inventory.gold;

            if (remainingGoldCapacity >= costPerThoiVang) {
                int sellableByGoldLimit = (int) (remainingGoldCapacity / costPerThoiVang);
                maxSellableQuantity = Math.min(sellableByGoldLimit, soLuongDangCo);
            }
        }

        StringBuilder prompt = new StringBuilder("Bạn muốn bán bao nhiêu [Thỏi vàng]?");
        if (soLuongDangCo == 0) {
            prompt.append("\n(Bạn không có Thỏi vàng nào để bán)");
        } else if (maxSellableQuantity == 0) {
            prompt.append("\n(Vàng đã gần hoặc đạt giới hạn, không thể bán thêm)");
        } else {
            prompt.append("\n(Hiện có: ").append(soLuongDangCo)
                  .append(", Tối đa bán được: ").append(maxSellableQuantity).append(")");
        }

        createForm(pl, BANSLL, prompt.toString(), new SubInput("Số lượng", NUMERIC));
    }

    public void createFormGiaiTanBangHoi(Player pl) {
        createForm(pl, DISSOLUTION_CLAN, "Nhập OK để xác nhận giải tán bang hội.", new SubInput("", ANY));
    }

    public void creatFormLumberLucky(Player pl, boolean isGem) {
        String title = isGem ? "Hãy chọn 1 số từ 0 đến 99 giá 450 ngọc" : "Hãy chọn 1 số từ 0 đến 99 giá 1.000.000 vàng";
        createForm(pl, CON_SO_MAY_MAN_VANG, title, new SubInput("Số bạn chọn", NUMERIC));
    }

    public void createFormNhanThoiVang(Player pl) {
        createForm(pl, NHAN_THOI_VANG, "Nhập thỏi vàng", new SubInput("Nhập thỏi vàng", NUMERIC));
    }
    
    public void createFormSelectOneNumberLuckyNumber(Player pl, boolean isGem) {
        String text = "";
        if (isGem) {
            text = "Hãy chọn 1 số từ 0 đến 99 giá " + Util.number(ConstMiniGame.COST_PLAY_GEM) + " ngọc";
        } else {
            text = "Hãy chọn 1 số từ 0 đến 99 giá " + Util.number(ConstMiniGame.COST_PLAY_GOLD) + " vàng";
        }
        createForm(pl, SELECT_LUCKYNUMBER, text, new SubInput("Số bạn chọn", NUMERIC));
    }

    public static class SubInput {
        private String name;
        private byte typeInput;

        public SubInput(String name, byte typeInput) {
            this.name = name;
            this.typeInput = typeInput;
        }
    }
}