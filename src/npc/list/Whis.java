package npc.list;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */

import boss.BossID;
import combine.CombineService;
import consts.ConstNpc;
import item.Item;
import java.io.IOException;
import network.Message;
import npc.Npc;
import player.Player;
import services.ItemService;
import services.Service;
import services.SkillService;
import services.dungeon.TrainingService;
import services.map.ChangeMapService;
import services.player.InventoryService;
import services.top.TopWhisService;
import skill.Skill;
import utils.SkillUtil;
import utils.Util;

public class Whis extends Npc {

    private static final int COST_HD = 50000000;

    public Whis(int mapId, int status, int cx, int cy, int tempId, int avartar) {
        super(mapId, status, cx, cy, tempId, avartar);
    }

    @Override
    public void openBaseMenu(Player player) {
        if (canOpenNpc(player)) {
            switch (this.mapId) {
                case 154 ->  {
                    Item BiKiepTuyetKy = InventoryService.gI().findItem(player.inventory.itemsBag, 1229);
                    if (BiKiepTuyetKy != null) {
                        createOtherMenu(player, ConstNpc.BASE_MENU,
                                "Thử đánh với ta xem nào.\nNgươi còn 1 lượt nữa cơ mà.",
                                "Nói chuyện",
                                "Học\ntuyệt kỹ",
                                "Top 100",
                                "[LV:" + (player.traning.getTop() + 1) + "]",
                                "Đến vùng đất hủy diệt"
                        );
                    } else {
                        createOtherMenu(player, ConstNpc.BASE_MENU,
                                "Thử đánh với ta xem nào.\nNgươi còn 1 lượt nữa cơ mà.",
                                "Nói chuyện",
                                "Top 100",
                                "[LV:" + (player.traning.getTop() + 1) + "]",
                                "Đến vùng đất hủy diệt"
                        );
                    }
                }
                case 164 -> this.createOtherMenu(player, ConstNpc.BASE_MENU, "Ta có thể giúp gì cho ngươi ?",
                            "Quay về", "Từ chối");
                case 169 -> this.createOtherMenu(player, ConstNpc.BASE_MENU, "Cậu không chịu nổi khi ở đây sao?\nCậu sẽ khó mà mạnh lên được", "Trốn về", "Ở lại");
                case 48 -> this.createOtherMenu(player, ConstNpc.BASE_MENU, "Coming Soon");
            }
        }
    }

    @Override
    public void confirmMenu(Player player, int select) {
        if (canOpenNpc(player)) {
            switch (this.mapId) {
                case 154 -> {
                    if (player.idMark.isBaseMenu()) {
                        Item BiKiepTuyetKy = InventoryService.gI().findItem(player.inventory.itemsBag, 1229);
                        if (BiKiepTuyetKy != null) {
                            switch (select) {
                                case 0 -> this.createOtherMenu(player, 5,
                                            "Ta sẽ giúp ngươi chế tạo trang bị thiên sứ",
                                            "Chế tạo", "Đánh Thức Bill", "Từ chối");
                                case 1 -> HocTuyetKy(player, BiKiepTuyetKy);
                                case 2 -> TopWhisService.gI().showTop(player);
                                case 3 -> TrainingService.gI().callBoss(player, BossID.WHIS, false);
                                case 4 -> vaoMapHD(player);
                            }
                        } else {
                            switch (select) {
                                case 0 -> this.createOtherMenu(player, 5,
                                            "Ta sẽ giúp ngươi chế tạo trang bị thiên sứ",
                                            "Chế tạo", "Đánh Thức Bill", "Từ chối");
                                case 1 -> TopWhisService.gI().showTop(player);
                                case 2 -> TrainingService.gI().callBoss(player, BossID.WHIS, false);
                                case 3 -> vaoMapHD(player);
                            }
                        }
                    } else if (player.idMark.getIndexMenu() == 5) {
                        switch (select) {
                            case 0 -> {
                                if (!player.setClothes.checkSetDes()) {
                                    this.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                                            "Ngươi hãy trang bị đủ 5 món trang bị Hủy Diệt rồi ta nói chuyện tiếp.",
                                            "OK");
                                    return;
                                }
                                CombineService.gI().openTabCombine(player, CombineService.NANG_CAP_DO_TS);
                            }
                                
                            case 1 -> {
                                Item ChuongDong = InventoryService.gI().findItemBag(player, 1165);
                                Item CaTuyet = InventoryService.gI().findItemBag(player, 1166);
                                Item BanhQuy = InventoryService.gI().findItemBag(player, 1167);
                                Item KeoDuong = InventoryService.gI().findItemBag(player, 1168);
                                Item KeoNguoiTuyet = InventoryService.gI().findItemBag(player, 1169);
                                
                                if (ChuongDong == null || CaTuyet == null || BanhQuy == null || KeoDuong == null || KeoNguoiTuyet == null
                                        || ChuongDong.quantity < 30 || CaTuyet.quantity < 30 || BanhQuy.quantity < 30 || KeoDuong.quantity < 30 || KeoNguoiTuyet.quantity < 1) {
                                    this.npcChat(player, "Ngươi không đủ nguyên liệu.");
                                    return;
                                }
                                
                                if (InventoryService.gI().getCountEmptyBag(player) == 0) {
                                    this.npcChat(player, "Hành trang của bạn không đủ chỗ trống");
                                    return;
                                }
                                InventoryService.gI().subQuantityItemsBag(player, ChuongDong, 30);
                                InventoryService.gI().subQuantityItemsBag(player, CaTuyet, 30);
                                InventoryService.gI().subQuantityItemsBag(player, BanhQuy, 30);
                                InventoryService.gI().subQuantityItemsBag(player, KeoDuong, 30);
                                InventoryService.gI().subQuantityItemsBag(player, KeoNguoiTuyet, 1);
                                
                                Item goiQua = ItemService.gI().createNewItem((short) 1170);
                                InventoryService.gI().addItemBag(player, goiQua);
                                InventoryService.gI().sendItemBags(player);
                                this.npcChat(player, "Bạn Nhận Được 1 Gói Quà !");
                            }
                        }
                    } else if (player.idMark.getIndexMenu() == 6) {
                        if (select == 0) {
                            confirmHocTuyetKy(player);
                        }
                    }
                }
                case 164 -> {
                    if (player.idMark.isBaseMenu()) {
                        if (select == 0) {
                            ChangeMapService.gI().changeMapInYard(player, 154, -1, 758);
                        }
                    }
                }
                case 169 -> {
                    if (player.idMark.isBaseMenu()) {
                        if (select == 0) {
                            ChangeMapService.gI().changeMapBySpaceShip(player, 154, -1, 450);
                        }
                    }
                }
                case 48 -> {
                }
                default -> {
                }
            }
        }
    }

    private void HocTuyetKy(Player player, Item biKiep) {
        int idskill;
        idskill = switch (player.gender) {
            case 0 -> Skill.SUPER_KAME;
            case 2 -> Skill.LIEN_HOAN_CHUONG;
            default -> Skill.MA_PHONG_BA;
        };

        Skill curSkill = SkillUtil.getSkillbyId(player, idskill);
        boolean isFirstTimeLearn = curSkill == null || curSkill.point == 0;
        String skillName;
        int requiredBook;
        String menuText;

        if (isFirstTimeLearn) {
            requiredBook = 9999;
            skillName = switch (player.gender) {
                case 0 -> "Super kamejoko 1";
                case 1 -> "Ma phong ba 1";
                default -> "Ca đíc liên hoàn chưởng 1";
            };
            menuText = "|1|Ta sẽ dạy ngươi tuyệt kỹ " + skillName + "\n";
        } else {
            requiredBook = 999;
            skillName = switch (player.gender) {
                case 0 -> "Super kamejoko ";
                case 1 -> "Ma phong ba ";
                default -> "Ca đíc liên hoàn chưởng ";
            };
            menuText = "|1|Ta sẽ nâng cấp cho ngươi tuyệt kỹ " + skillName + (curSkill.point + 1) + "\n";
        }

        menuText += "|7|Bí kiếp tuyệt kỹ: " + biKiep.quantity + "/" + requiredBook + "\n"
                + "|2|Giá vàng: 10.000.000\n"
                + "|2|Giá ngọc: 99";
        this.createOtherMenu(player, 6, menuText, "Đồng ý", "Từ chối");
    }

    private void confirmHocTuyetKy(Player player) {
        Item sach = InventoryService.gI().findItemBag(player, 1229);

        if (sach == null) {
            Service.gI().sendThongBao(player, "Ngươi không có Bí kiếp tuyệt kỹ.");
            return;
        }
        if (player.nPoint.power < 60000000000L) {
            Service.gI().sendThongBao(player, "Ngươi không đủ sức mạnh để học tuyệt kỹ");
            return;
        }
        if (player.inventory.gold < 10000000) {
            Service.gI().sendThongBao(player, "Ngươi không đủ vàng.");
            return;
        }
        if (player.inventory.gem < 99) {
            Service.gI().sendThongBao(player, "Ngươi không đủ ngọc.");
            return;
        }

        int idskill;
        int iconSkill;
        switch (player.gender) {
            case 0 -> {
                idskill = Skill.SUPER_KAME;
                iconSkill = 11162;
            }
            case 2 -> {
                idskill = Skill.LIEN_HOAN_CHUONG;
                iconSkill = 11193;
            }
            default -> {
                idskill = Skill.MA_PHONG_BA;
                iconSkill = 11194;
            }
        }

        Skill curSkill = SkillUtil.getSkillbyId(player, idskill);
        boolean isFirstTimeLearn = curSkill == null || curSkill.point == 0;

        try {
            if (isFirstTimeLearn) {
                if (sach.quantity >= 9999) {
                    int trubk = 99;
                    String msg = "Tư chất kém!";
                    String msg2 = "Ngu dốt!";
                    if (Util.isTrue(15, 100)) {
                        trubk = 9999;
                        msg = "Học skill thành công!";
                        msg2 = "Chúc mừng con nhé!";
                        switch (player.gender) {
                            case 0 -> SkillService.gI().learSkillSpecial(player, Skill.SUPER_KAME);
                            case 1 -> SkillService.gI().learSkillSpecial(player, Skill.MA_PHONG_BA);
                            case 2 -> SkillService.gI().learSkillSpecial(player, Skill.LIEN_HOAN_CHUONG);
                        }
                    } else {
                        iconSkill = 15313;
                    }
                    sendEffectLearnSkill(player, sach, iconSkill, trubk == 99);
                    this.npcChat(player, msg2);
                    Service.gI().sendThongBao(player, msg);
                    InventoryService.gI().subQuantityItemsBag(player, sach, trubk);
                    player.inventory.gold -= 10000000;
                    player.inventory.gem -= 99;
                    InventoryService.gI().sendItemBags(player);
                } else {
                    int sosach = 9999 - sach.quantity;
                    Service.gI().sendThongBao(player, "Ngươi còn thiếu " + sosach + " bí kíp nữa.\nHãy tìm đủ rồi đến gặp ta.");
                }
            } else {
                if (sach.quantity >= 999) {
                    if (curSkill.point >= 9) {
                        npcChat(player, "Skill của ngươi đã đến cấp độ tối đa");
                    } else if (curSkill.currLevel < 1000) {
                        npcChat(player, "Ngươi chưa luyện skill đến mức thành thạo. Luyện thêm đi.");
                    } else {
                        int trubk = 99;
                        String msg = "Tư chất kém!";
                        String msg2 = "Ngu dốt!";
                        if (Util.isTrue(1, 30)) {
                            trubk = 999;
                            msg = "Nâng skill thành công!";
                            msg2 = "Chúc mừng con nhé!";
                            curSkill.point++;
                            curSkill.currLevel = 0;
                            SkillService.gI().sendCurrLevelSpecial(player, curSkill);
                        } else {
                            iconSkill = 15313;
                        }
                        sendEffectLearnSkill(player, sach, iconSkill, trubk == 99);
                        this.npcChat(player, msg2);
                        Service.gI().sendThongBao(player, msg);
                        InventoryService.gI().subQuantityItemsBag(player, sach, trubk);
                        player.inventory.gold -= 10000000;
                        player.inventory.gem -= 99;
                        InventoryService.gI().sendItemBags(player);
                    }
                } else {
                    int sosach = 999 - sach.quantity;
                    Service.gI().sendThongBao(player, "Ngươi còn thiếu " + sosach + " bí kíp nữa.\nHãy tìm đủ rồi đến gặp ta.");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void sendEffectLearnSkill(Player player, Item sach, int iconSkill, boolean isFailure) throws IOException {
        Message msgg;
        msgg = new Message(-81);
        msgg.writer().writeByte(0);
        msgg.writer().writeUTF("Skill 9");
        msgg.writer().writeUTF("NgocRongWhis");
        msgg.writer().writeShort(this.tempId);
        player.sendMessage(msgg);
        msgg.cleanup();

        msgg = new Message(-81);
        msgg.writer().writeByte(1);
        msgg.writer().writeByte(1);
        msgg.writer().writeByte(InventoryService.gI().getIndexItemBag(player, sach));
        player.sendMessage(msgg);
        msgg.cleanup();

        msgg = new Message(-81);
        msgg.writer().writeByte(isFailure ? 8 : 7);
        msgg.writer().writeShort(iconSkill);
        player.sendMessage(msgg);
        msgg.cleanup();
    }
    
    private void vaoMapHD(Player player) {
        if (player.nPoint.power >= 80000000000L && player.inventory.gold >= COST_HD) {
            player.inventory.gold -= COST_HD;
            Service.gI().sendMoney(player);
            ChangeMapService.gI().changeMapBySpaceShip(player, 169, -1, 168);
        } else {
            this.npcChat(player, "Bạn chưa đủ điều kiện để vào");
            Service.gI().sendThongBao(player, "Yêu cầu sức mạnh lớn hơn 80 Tỷ và 50 Tr vàng.");
        }
    }
}