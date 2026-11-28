package npc.list;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */
import consts.ConstNpc;
import item.Item;
import managers.tournament.DeathOrAliveArenaManager;
import npc.Npc;
import player.Player;
import services.player.InventoryService;
import services.ItemService;
import services.Service;
import services.map.ChangeMapService;
import combine.CombineService;
import combine.list.CheTaoCuonSachCu;
import combine.list.DoiSachTuyetKy;
import daos.HistoryTransactionDAO;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import services.ShopService;
import consts.ConstEvent;
import server.Manager;
import services.player.DailyGiftService;
import services.tournament.DeathOrAliveArenaService;
import services.top.TopVoDaiSinhTuService;
import tournament.DeathOrAliveArena;
import utils.TimeUtil;
import utils.Util;

public class BaHatMit extends Npc {

    public BaHatMit(int mapId, int status, int cx, int cy, int tempId, int avartar) {
        super(mapId, status, cx, cy, tempId, avartar);
    }

    @Override
    public void openBaseMenu(Player player) {
        if (canOpenNpc(player)) {
            if (player.idMark != null && player.idMark.getIndexMenu() == ConstNpc.MENU_XEM_LS_GIAO_DICH) {
                if (player.lichSuGiaoDichDangXem != null) {
                    player.lichSuGiaoDichDangXem = null;
                }
            }
            switch (this.mapId) {
                case 5 -> {
                    List<String> menu = new ArrayList<>(List.of("Chức năng\npha lê", "Chuyển hoá\ntrang bị",
                            "Võ đài\n Sinh tử", "Nâng\n Ấn trang bị"));
                    int index = ConstNpc.BASE_MENU;
                    if (Manager.EVENT_SEVER == ConstEvent.SU_KIEN_HALLOWEEN) {
                        menu.add("Cửa hàng\nHalloween");
                        index = ConstNpc.MENU_BA_HAT_MIT_HALLOWEEN;
                    }
                    menu.add("Đóng");
                    createOtherMenu(player, index, "Ngươi tìm ta có việc gì?", menu.toArray(String[]::new));
                }
                case 112 -> {
                    if (Util.isAfterMidnight(player.lastTimePKVoDaiSinhTu)) {
                        player.haveRewardVDST = false;
                        player.gemVoDaiSinhTu = 0;
                    }
                    if (player.haveRewardVDST) {
                        this.createOtherMenu(player, ConstNpc.BASE_MENU,
                                "Đây là phần thưởng cho con.",
                                "1 ngọc băng\nngẫu nhiên", "1 bí ngô");
                        return;
                    }
                    if (DeathOrAliveArenaManager.gI().getVDST(player.zone) != null) {
                        if (DeathOrAliveArenaManager.gI().getVDST(player.zone).getPlayer().equals(player)) {
                            this.createOtherMenu(player, ConstNpc.BASE_MENU,
                                    "Ngươi muốn hủy đăng ký thi đấu võ đài?",
                                    "Top 100", "Đồng ý\n" + player.gemVoDaiSinhTu + " ngọc", "Từ chối", "Về\nđảo rùa");
                            return;
                        }
                        this.createOtherMenu(player, ConstNpc.BASE_MENU,
                                "Ngươi muốn đăng ký thi đấu võ đài?\nnhiều phần thưởng giá trị đang đợi ngươi đó",
                                "Top 100", "Bình chọn", "Đồng ý\n" + player.gemVoDaiSinhTu + " ngọc", "Từ chối", "Về\nđảo rùa");
                        return;
                    }
                    this.createOtherMenu(player, ConstNpc.BASE_MENU,
                            "Ngươi muốn đăng ký thi đấu võ đài?\nnhiều phần thưởng giá trị đang đợi ngươi đó",
                            "Top 100", "Đồng ý\n" + player.gemVoDaiSinhTu + " ngọc", "Từ chối", "Về\nđảo rùa");
                }
                case 174 ->
                    this.createOtherMenu(player, ConstNpc.BASE_MENU,
                            "Ngươi tìm ta có việc gì?",
                            "Quay về", "Từ chối");
                case 181 ->
                    this.createOtherMenu(player, ConstNpc.BASE_MENU,
                            "Ngươi tìm ta có việc gì?",
                            "Quay về", "Từ chối");
                default -> {
                    List<String> menu = new ArrayList<>(Arrays.asList("Kiểm tra\n Giao dịch\n 1 ngọc","Sách\nTuyệt Kỹ", "Cửa hàng\nBùa", "Nâng cấp\nVật phẩm", "Làm phép\nNhập đá", "Nhập\nNgọc Rồng"));
                    if (InventoryService.gI().findItem(player, 454) || InventoryService.gI().findItem(player, 921)) {
                        String labelBT = "Bông tai\nPorata";
                        if (InventoryService.gI().findItemBongTaiCap3(player)) {
                            labelBT = "Mở chỉ số\nBông tai\nPorata cấp\n3";
                        } else if (InventoryService.gI().findItemBongTaiCap2(player)) {
                            labelBT = "Nâng cấp\nBông tai\nPorata cấp\n3";
                        }
                        menu = new ArrayList<>(Arrays.asList("Kiểm tra\n Giao dịch\n 1 ngọc","Sách\nTuyệt Kỹ", "Cửa hàng\nBùa", "Nâng cấp\nVật phẩm", labelBT, "Làm phép\nNhập đá", "Nhập\nNgọc Rồng"));
                    }
                    if (DailyGiftService.checkDailyGift(player, DailyGiftService.NHAN_BUA_MIEN_PHI)) {
                        menu.add(0, "Thưởng\nBùa 1h\nngẫu nhiên");
                    }
                    String[] menus = menu.toArray(new String[0]);
                    this.createOtherMenu(player, ConstNpc.BASE_MENU, "Ngươi tìm ta có việc gì?", menus);
                }
            }
        }
    }
    @Override
    public void confirmMenu(Player player, int select) {
        if (canOpenNpc(player)) {
            int currentMenu = player.idMark.getIndexMenu();
            if (currentMenu == ConstNpc.MENU_XEM_LS_GIAO_DICH) {
                xuLyPhanTrangLichSu(player, select);
                return;
            }
            switch (this.mapId) {
                case 5 -> {
                    if (currentMenu == ConstNpc.MENU_BA_HAT_MIT_HALLOWEEN && select == 4) {
                        ShopService.gI().openHalloweenShop(player);
                        return;
                    }
                    if (player.idMark.isBaseMenu() || currentMenu == ConstNpc.MENU_BA_HAT_MIT_HALLOWEEN) {
                        switch (select) {
                            case 0 ->
                                createOtherMenu(player, 3,
                                        "Ta có thể giúp gì cho ngươi ?",
                                        "Ép sao\ntrang bị", "Pha lê\nhóa\ntrang bị", "Nâng cấp\nSao pha lê",
                                        "Đánh bóng\nSao pha lê", "Cường hóa\nlỗ sao\npha lê", "Tạo đá\nHematite", "Đóng");
                            case 1 ->
                                createOtherMenu(player, 6,
                                        "Ta sẽ biến trang bị mới cao cấp hơn của ngươi \n"
                                        + "Thành trang bị có cấp độ và sao pha lê của trang bị cũ",
                                        "Chuyển hóa\nDùng vàng", "Chuyển hóa\nDùng ngọc", "Đóng");
                            case 2 ->
                                ChangeMapService.gI().changeMapNonSpaceship(player, 112, 200 + Util.nextInt(-100, 100), 408);
                            case 3 -> CombineService.gI().openTabCombine(player, CombineService.NANG_CAP_AN_TRANG_BI);
                        }
                    } else if (player.idMark.getIndexMenu() == 3) {
                        switch (select) {
                            case 0 -> CombineService.gI().openTabCombine(player, CombineService.EP_SAO_TRANG_BI);
                            case 1 -> createOtherMenu(player, 9,
                                    "Ta có thể giúp gì cho ngươi ?",
                                        "Pha lê\nBằng vàng", "Pha lê\nBằng ngọc","Đóng");
                            case 2 -> CombineService.gI().openTabCombine(player, CombineService.NANG_CAP_SAO_PHA_LE);
                            case 3 -> CombineService.gI().openTabCombine(player, CombineService.DANH_BONG_SAO_PHA_LE);
                            case 4 -> CombineService.gI().openTabCombine(player, CombineService.CUONG_HOA_LO_SAO);
                            case 5 -> CombineService.gI().openTabCombine(player, CombineService.TAO_DA_HEMATITE);
                        }
                    } else if (player.idMark.getIndexMenu() == 6) {
                        switch (select) {
                            case 0 -> CombineService.gI().openTabCombine(player, CombineService.CHUYEN_HOA_TRANG_BI_DUNG_VANG);
                            case 1 -> CombineService.gI().openTabCombine(player, CombineService.CHUYEN_HOA_TRANG_BI_DUNG_NGOC);
                        }
                    }else if (player.idMark.getIndexMenu() == 9) {
                        switch (select) {
                            case 0 -> CombineService.gI().openTabCombine(player, CombineService.PHA_LE_HOA_TRANG_BI_VANG);
                            case 1 -> CombineService.gI().openTabCombine(player, CombineService.PHA_LE_HOA_TRANG_BI_NGOC);
                        }
                    } else if (player.idMark.getIndexMenu() == ConstNpc.MENU_START_COMBINE) {
                        switch (player.combineNew.typeCombine) {
                            case CombineService.EP_SAO_TRANG_BI, CombineService.PHA_LE_HOA_TRANG_BI_VANG,CombineService.PHA_LE_HOA_TRANG_BI_NGOC, CombineService.NANG_CAP_SAO_PHA_LE, CombineService.DANH_BONG_SAO_PHA_LE, CombineService.CUONG_HOA_LO_SAO, CombineService.NANG_CAP_AN_TRANG_BI,CombineService.TAO_DA_HEMATITE -> {
                                switch (select) {
                                    case 0 ->
                                        CombineService.gI().startCombine(player);
                                    case 1 ->
                                        CombineService.gI().startCombineVip(player, 10);
                                    case 2 ->
                                        CombineService.gI().startCombineVip(player, 100);
                                    default -> {
                                    }
                                }
                            }
                        }
                    }
                }
                case 112 -> {
                    if (player.idMark.isBaseMenu()) {
                        if (player.haveRewardVDST) {
                            switch (select) {
                                case 0 -> {
                                    if (InventoryService.gI().getCountEmptyBag(player) > 0) {
                                        Item item = ItemService.gI().createNewItem((short) (Util.nextInt(705, 708)));
                                        item.itemOptions.add(new Item.ItemOption(93, 30));
                                        InventoryService.gI().addItemBag(player, item);
                                        InventoryService.gI().sendItemBags(player);
                                        Service.gI().sendThongBao(player, "Bạn nhận được " + item.template.name);
                                        player.haveRewardVDST = false;
                                    } else {
                                        Service.gI().sendThongBao(player, "Hành trang không còn chỗ trống, không thể nhặt thêm");
                                    }
                                }
                                case 1 -> {
                                    if (InventoryService.gI().getCountEmptyBag(player) > 0) {
                                        Item item = ItemService.gI().createNewItem((short) 585);
                                        item.itemOptions.add(new Item.ItemOption(93, 30));
                                        InventoryService.gI().addItemBag(player, item);
                                        InventoryService.gI().sendItemBags(player);
                                        Service.gI().sendThongBao(player, "Bạn nhận được " + item.template.name);
                                        player.haveRewardVDST = false;
                                    } else {
                                        Service.gI().sendThongBao(player, "Hành trang không còn chỗ trống, không thể nhặt thêm");
                                    }
                                }
                            }
                            return;
                        }
                        if (DeathOrAliveArenaManager.gI().getVDST(player.zone) != null) {
                            if (DeathOrAliveArenaManager.gI().getVDST(player.zone).getPlayer().equals(player)) {
                                                            switch (select) {
                                case 0 -> {
                                    TopVoDaiSinhTuService.gI().showTop(player);
                                }
                                case 1 ->
                                    this.npcChat("Không thể thực hiện");
                                case 2 -> {
                                }
                                case 3 ->
                                    ChangeMapService.gI().changeMapBySpaceShip(player, 5, -1, 1156);
                            }
                                return;
                            }
                            switch (select) {
                                case 0 -> {
                                    TopVoDaiSinhTuService.gI().showTop(player);
                                }
                                case 1 ->
                                    this.createOtherMenu(player, ConstNpc.DAT_CUOC_HAT_MIT,
                                            "Phí bình chọn là 1 triệu vàng\nkhi trận đấu kết thúc\n90% tổng tiền bình chọn sẽ chia đều cho phe bình chọn chính xác",
                                            "Bình chọn cho " + DeathOrAliveArenaManager.gI().getVDST(player.zone).getPlayer().name + " (" + DeathOrAliveArenaManager.gI().getVDST(player.zone).getCuocPlayer() + ")",
                                            "Bình chọn cho hạt mít (" + DeathOrAliveArenaManager.gI().getVDST(player.zone).getCuocBaHatMit() + ")");
                                case 2 -> {
                                    if (player.nPoint != null && player.nPoint.power >= 100_000 && player.nPoint.power <= 150_000_000) {
                                        DeathOrAliveArenaService.gI().startChallenge(player);
                                    } else {
                                        this.npcChat(player, "Chỉ cho phép sức mạnh từ 100k tới 150 triệu");
                                    }
                                }
                                case 3 -> {
                                }
                                case 4 ->
                                    ChangeMapService.gI().changeMapBySpaceShip(player, 5, -1, 1156);
                            }
                            return;
                        }
                        switch (select) {
                            case 0 -> {
                                TopVoDaiSinhTuService.gI().showTop(player);
                            }
                            case 1 -> {
                                if (player.nPoint != null && player.nPoint.power >= 100_000 && player.nPoint.power <= 150_000_000) {
                                    DeathOrAliveArenaService.gI().startChallenge(player);
                                } else {
                                    this.npcChat(player, "Chỉ cho phép sức mạnh từ 100k tới 150 triệu");
                                }
                            }
                            case 2 -> {
                            }
                            case 3 ->
                                ChangeMapService.gI().changeMapBySpaceShip(player, 5, -1, 1156);
                        }
                    } else if (player.idMark.getIndexMenu() == ConstNpc.DAT_CUOC_HAT_MIT) {
                        if (DeathOrAliveArenaManager.gI().getVDST(player.zone) != null) {
                            switch (select) {
                                case 0 -> {
                                    if (player.inventory.gold >= 1_000_000) {
                                        DeathOrAliveArena vdst = DeathOrAliveArenaManager.gI().getVDST(player.zone);
                                        vdst.setCuocPlayer(vdst.getCuocPlayer() + 1);
                                        vdst.addBinhChon(player);
                                        player.binhChonPlayer++;
                                        player.zoneBinhChon = player.zone;
                                        player.inventory.gold -= 1_000_000;
                                        Service.gI().sendMoney(player);
                                    } else {
                                        Service.gI().sendThongBao(player, "Bạn không đủ vàng, còn thiếu " + Util.numberToMoney(1_000_000 - player.inventory.gold) + " vàng nữa");
                                    }
                                }
                                case 1 -> {
                                    if (player.inventory.gold >= 1_000_000) {
                                        DeathOrAliveArena vdst = DeathOrAliveArenaManager.gI().getVDST(player.zone);
                                        vdst.setCuocBaHatMit(vdst.getCuocBaHatMit() + 1);
                                        vdst.addBinhChon(player);
                                        player.binhChonHatMit++;
                                        player.zoneBinhChon = player.zone;
                                        player.inventory.gold -= 1_000_000;
                                        Service.gI().sendMoney(player);
                                    } else {
                                        Service.gI().sendThongBao(player, "Bạn không đủ vàng, còn thiếu " + Util.numberToMoney(1_000_000 - player.inventory.gold) + " vàng nữa");
                                    }
                                }
                            }
                        }
                    }
                }
                case 174 -> {
                    if (player.idMark.isBaseMenu()) {
                        switch (select) {
                            case 0 ->
                                ChangeMapService.gI().changeMapBySpaceShip(player, 5, -1, 1156);
                        }
                    }
                }
                case 181 -> {
                    if (player.idMark.isBaseMenu()) {
                        switch (select) {
                            case 0 ->
                                ChangeMapService.gI().changeMapBySpaceShip(player, 5, -1, 1156);
                        }
                    }
                }
                case 42, 43, 44, 84 -> {
                    if (player.idMark.isBaseMenu()) {
                        if (!DailyGiftService.checkDailyGift(player, DailyGiftService.NHAN_BUA_MIEN_PHI)) {
                            select++;
                        }
                        if (!InventoryService.gI().findItem(player, 454) && !InventoryService.gI().findItem(player, 921)) {
                            if (select >= 5) {
                                select++;
                            }
                        }
                        switch (select) {
                            case 0 -> {
                                if (DailyGiftService.checkDailyGift(player, DailyGiftService.NHAN_BUA_MIEN_PHI)) {
                                    int idItem = Util.nextInt(213, 219);
                                    player.charms.addTimeCharms(idItem, 60);
                                    Item bua = ItemService.gI().createNewItem((short) idItem);
                                    Service.gI().sendThongBao(player, "Bạn vừa nhận thưởng " + bua.template.name);
                                    DailyGiftService.updateDailyGift(player, DailyGiftService.NHAN_BUA_MIEN_PHI);
                                } else {
                                    Service.gI().sendThongBao(player, "Hôm nay bạn đã nhận bùa miễn phí rồi!!!");
                                }
                            }
                            case 1 -> kiemTraVaBatDauXemLichSuGiaoDich(player);
                            case 2 ->
                                createOtherMenu(player, ConstNpc.MENU_SACH_TUYET_KY, "Ta có thể giúp gì cho ngươi ?",
                                    "Đóng thành\nSách cũ",
                                    "Đổi Sách\nTuyệt kỹ",
                                    "Giám định\nSách",
                                    "Tẩy\nSách",
                                    "Nâng cấp\nSách\nTuyệt kỹ",
                                    "Hồi phục\nSách",
                                    "Phân rã\nSách",
                                    "Đóng");
                            case 3 ->
                                createOtherMenu(player, ConstNpc.MENU_OPTION_SHOP_BUA,
                                        "Bùa của ta rất lợi hại, nhìn ngươi yếu đuối thế này, chắc muốn mua bùa để "
                                        + "mạnh mẽ à, mua không ta bán cho, xài rồi lại thích cho mà xem.",
                                        "Bùa\n1 giờ", "Bùa\n8 giờ", "Bùa\n1 tháng", "Đóng");
                            case 4 ->
                                CombineService.gI().openTabCombine(player, CombineService.NANG_CAP_VAT_PHAM);
                            case 5 -> {
                                if (InventoryService.gI().findItemBongTaiCap3(player)) {
                                    CombineService.gI().openTabCombine(player, combine.CombineService.NANG_CHI_SO_BONG_TAI_CAP_3);
                                } else if (InventoryService.gI().findItemBongTaiCap2(player)) {
                                    createOtherMenu(player, 7777,
                                        "Con muốn làm gì nào?",
                                        "Nâng cấp\n Bông tai\nPorata cấp\n3", "Mở chỉ số\n Bông tai\nPorata cấp\n2", "Đóng");
                                } else {
                                    CombineService.gI().openTabCombine(player, CombineService.NANG_CAP_BONG_TAI);
                                }
                            }
                            case 6 ->
                                CombineService.gI().openTabCombine(player, CombineService.LAM_PHEP_NHAP_DA);
                            case 7 ->
                                CombineService.gI().openTabCombine(player, CombineService.NHAP_NGOC_RONG);
                        }
                        break;
                    } else if (player.idMark.getIndexMenu() == ConstNpc.MENU_SACH_TUYET_KY) {
                        switch (select) {
                            case 0 -> CheTaoCuonSachCu.showCombine(player);
                            case 1 -> DoiSachTuyetKy.showCombine(player);
                            case 2 -> CombineService.gI().openTabCombine(player, CombineService.GIAM_DINH_SACH);
                            case 3 -> CombineService.gI().openTabCombine(player, CombineService.TAY_SACH);
                            case 4 -> CombineService.gI().openTabCombine(player, CombineService.NANG_CAP_SACH_TUYET_KY);
                            case 5 -> CombineService.gI().openTabCombine(player, CombineService.HOI_PHUC_SACH);
                            case 6 -> CombineService.gI().openTabCombine(player, CombineService.PHAN_RA_SACH);
                        }
                    } else if (player.idMark.getIndexMenu() == ConstNpc.MENU_OPTION_SHOP_BUA) {
                        switch (select) {
                            case 0 ->
                                ShopService.gI().opendShop(player, "BUA_1H", true);
                            case 1 ->
                                ShopService.gI().opendShop(player, "BUA_8H", true);
                            case 2 ->
                                ShopService.gI().opendShop(player, "BUA_1M", true);
                        }
                    } else if (player.idMark.getIndexMenu() == ConstNpc.DONG_THANH_SACH_CU) {
                        CheTaoCuonSachCu.cheTaoCuonSachCu(player);
                            break;
                    } else if (player.idMark.getIndexMenu() == ConstNpc.DOI_SACH_TUYET_KY) {
                        DoiSachTuyetKy.doiSachTuyetKy(player);
                            break;
                    } else if (player.idMark.getIndexMenu() == 7777) { // submenu BT cấp 2
                        if (select == 0) { // Nâng cấp cấp 3
                            CombineService.gI().openTabCombine(player, combine.CombineService.NANG_CAP_BONG_TAI_CAP_3);
                        } else if (select == 1) { // Mở chỉ số cấp 2
                            CombineService.gI().openTabCombine(player, CombineService.NANG_CHI_SO_BONG_TAI);
                        }
                    } else if (player.idMark.getIndexMenu() == ConstNpc.MENU_START_COMBINE) {
                        switch (player.combineNew.typeCombine) {
                            case CombineService.NANG_CAP_VAT_PHAM, CombineService.NANG_CAP_BONG_TAI, CombineService.NANG_CHI_SO_BONG_TAI, CombineService.LAM_PHEP_NHAP_DA, CombineService.NHAP_NGOC_RONG -> {
                                if (select == 0) {
                                    CombineService.gI().startCombine(player);
                                }
                            }
                        }
                    }
                }
                default -> {
                }
            }
        }
    }
    private void kiemTraVaBatDauXemLichSuGiaoDich(Player player) {
        if (player == null) return;
        int gem = player.inventory.getGem();
        if (gem < 1) {
            Service.gI().sendThongBao(player, "Bạn không có đủ ngọc, còn thiếu " + (1 - gem) + " ngọc nữa");
            return;
        }
        player.inventory.subGem(1);
        batDauXemLichSuGiaoDich(player);
    }

    private void batDauXemLichSuGiaoDich(Player player) {
        List<HistoryTransactionDAO.TransactionLog> tatCaLog = HistoryTransactionDAO.getHistoryForPlayer(player, 50);

        if (tatCaLog == null || tatCaLog.isEmpty()) {
            Service.gI().sendThongBao(player, "Bạn chưa có lịch sử giao dịch nào.");
            if (player.lichSuGiaoDichDangXem != null) player.lichSuGiaoDichDangXem = null;
            return;
        }

        player.lichSuGiaoDichDangXem = tatCaLog;
        player.trangThaiLichSuGd = 1;
        hienThiTrangLichSuGiaoDich(player);
    }

    private boolean appendTransactionItems(StringBuilder sb, String rawItemsString, String timestamp, String actionPrefix, String otherPlayerName) {
        if (rawItemsString == null || rawItemsString.trim().isEmpty()) {
            return false;
        }

        String[] items = rawItemsString.split(",");
        boolean daAppendGiDo = false;

        for (String itemEntry : items) {
            itemEntry = itemEntry.trim();
            if (itemEntry.isEmpty()) {
                continue;
            }

            if (itemEntry.startsWith("Gold:")) {
                try {
                    String goldValueStr = itemEntry.substring("Gold:".length()).trim();
                    long goldAmount = Long.parseLong(goldValueStr);
                    if (goldAmount > 0) {
                        String formattedGold = String.format("%,d", goldAmount).replace(",", ".");
                        sb.append(String.format("[%s] %s %s: %s vàng\n", timestamp, actionPrefix, otherPlayerName, formattedGold));
                        daAppendGiDo = true;
                    }
                } catch (NumberFormatException e) {
                }
            } else {
                sb.append(String.format("[%s] %s %s: %s\n", timestamp, actionPrefix, otherPlayerName, itemEntry));
                daAppendGiDo = true;
            }
        }
        return daAppendGiDo;
    }

    private void hienThiTrangLichSuGiaoDich(Player player) {
        if (player.lichSuGiaoDichDangXem.isEmpty()) {
            Service.gI().sendThongBao(player, "Bạn không có lịch sử giao dịch nào.");
            return;
        }
        List<HistoryTransactionDAO.TransactionLog> tatCaLog = player.lichSuGiaoDichDangXem;
        int trangHienTai = player.trangThaiLichSuGd;
        int tongSoLog = tatCaLog.size();
        int tongSoTrang = (int) Math.ceil((double) tongSoLog / 1);

        if (trangHienTai < 1) trangHienTai = 1;
        if (trangHienTai > tongSoTrang && tongSoTrang > 0) trangHienTai = tongSoTrang;
        player.trangThaiLichSuGd = trangHienTai;

        int startIndex = (trangHienTai - 1) * 1;
        int endIndex = Math.min(startIndex + 1, tongSoLog);

        List<HistoryTransactionDAO.TransactionLog> logTrangNay = new ArrayList<>();
        if (startIndex >= 0 && startIndex < endIndex && endIndex <= tongSoLog) {
            logTrangNay = tatCaLog.subList(startIndex, endIndex);
        }

        StringBuilder noiDungTrang = new StringBuilder();
        String dinhDanhNguoiChoiHienTai = player.name + " (" + player.id + ")";

        if (!logTrangNay.isEmpty()) {
            for (HistoryTransactionDAO.TransactionLog log : logTrangNay) {
                String thoiGianFormat = TimeUtil.formatTime(log.transactionTime.getTime(), "yyyy-MM-dd HH:mm:ss");
                String tenNguoiChoiKhac;
                String vpPlayer1TrongLog = log.itemsExchangedByPlayer1;
                String vpPlayer2TrongLog = log.itemsExchangedByPlayer2;
                String vpBanDuaThucTe;
                String vpBanNhanThucTe;

                if (log.player1NameRecord.equals(dinhDanhNguoiChoiHienTai)) {
                    tenNguoiChoiKhac = log.player2NameRecord;
                    vpBanDuaThucTe = vpPlayer1TrongLog;
                    vpBanNhanThucTe = vpPlayer2TrongLog;
                } else {
                    tenNguoiChoiKhac = log.player1NameRecord;
                    vpBanDuaThucTe = vpPlayer2TrongLog;
                    vpBanNhanThucTe = vpPlayer1TrongLog;
                }

                boolean coGiDua = appendTransactionItems(noiDungTrang, vpBanDuaThucTe, thoiGianFormat, "Cho", tenNguoiChoiKhac);
                boolean coGiNhan = appendTransactionItems(noiDungTrang, vpBanNhanThucTe, thoiGianFormat, "Nhận từ", tenNguoiChoiKhac);

                if (!coGiDua && !coGiNhan) {
                }
                if (coGiDua || coGiNhan) {
                    noiDungTrang.append("\n");
                }
            }
        }

        if (noiDungTrang.length() > 0 && noiDungTrang.charAt(noiDungTrang.length() - 1) == '\n') {
            noiDungTrang.setLength(noiDungTrang.length() - 1);
        }


        String loiNpcNoi = noiDungTrang.toString().trim();
        if (loiNpcNoi.isEmpty()) {
            if (tongSoLog == 0) {
                loiNpcNoi = "Bạn không có lịch sử giao dịch nào.";
            } else {
                loiNpcNoi = "Không có thông tin giao dịch để hiển thị trên trang này.";
            }
        }

        List<String> tuyChonMenu = new ArrayList<>();
        if (tongSoTrang > 0) {
            String trangInfo = String.format("[%d/%d]", trangHienTai, tongSoTrang);
            if (trangHienTai > 1) {
                tuyChonMenu.add("Quay lại " + trangInfo);
            }
            if (trangHienTai < tongSoTrang) {
                tuyChonMenu.add("Tiếp theo " + trangInfo);
            }
        }
        tuyChonMenu.add("Đóng");

        this.createOtherMenu(player, ConstNpc.MENU_XEM_LS_GIAO_DICH, loiNpcNoi, tuyChonMenu.toArray(String[]::new));
    }

    private void xuLyPhanTrangLichSu(Player player, int luaChonSelect) {
        if (player.lichSuGiaoDichDangXem == null) {
            return;
        }
        int trangHienTai = player.trangThaiLichSuGd;
        int tongSoTrang = (int) Math.ceil((double) player.lichSuGiaoDichDangXem.size() / 1);

        List<String> cacTuyChonDaHienThi = new ArrayList<>();
        if (tongSoTrang > 0) {
            if (trangHienTai > 1) cacTuyChonDaHienThi.add("Quay lại");
            if (trangHienTai < tongSoTrang) cacTuyChonDaHienThi.add("Tiếp theo");
        }
        cacTuyChonDaHienThi.add("Đóng");

        if (luaChonSelect < 0 || luaChonSelect >= cacTuyChonDaHienThi.size()) {
            player.lichSuGiaoDichDangXem = null;
            return;
        }

        String hanhDong = cacTuyChonDaHienThi.get(luaChonSelect);

        if (hanhDong.startsWith("Quay lại")) {
            player.trangThaiLichSuGd--;
            hienThiTrangLichSuGiaoDich(player);
        } else if (hanhDong.startsWith("Tiếp theo")) {
            player.trangThaiLichSuGd++;
            hienThiTrangLichSuGiaoDich(player);
        } else if (hanhDong.equals("Đóng")) {
            player.lichSuGiaoDichDangXem = null;
        } else {
            player.lichSuGiaoDichDangXem = null;
        }
    }
}
