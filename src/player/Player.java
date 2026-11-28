package player;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */
import utils.Functions;
import boss.event.newyear.LanCon;
import npc.NonInteractiveNPC;
import radar.Card;
import radar.RadarCard;
import services.RadarService;
import services.dungeon.MajinBuuService;
import skill.PlayerSkill;
import java.util.List;

import clan.Clan;
import intrinsic.IntrinsicPlayer;
import item.Item;
import item.ItemTime;
import npc.MagicTree;
import consts.ConstPlayer;
import consts.ConstTask;
import npc.MabuEgg;
import mob.MobMe;
import data.DataGame;
import clan.ClanMember;
import consts.ConstAchievement;
import map.Zone;
import interfaces.IPVP;
import matches.TYPE_LOSE_PVP;
import skill.Skill;
import services.Service;
import task.TaskPlayer;
import network.Message;
import server.Client;
import services.EffectSkillService;
import services.player.FriendAndEnemyService;
import services.map.MapService;
import services.player.PlayerService;
import services.TaskService;
import services.map.ChangeMapService;
import combine.Combine;
import daos.DailyGiftDAO;
import daos.HistoryTransactionDAO;
import utils.Logger;
import utils.Util;
import java.util.ArrayList;
import services.dungeon.BlackBallWarService;
import managers.tournament.The23rdMartialArtCongressManager;
import map.ItemMap;
import map.MaBuHold;
import dungeon.MajinBuu14H;
import services.dungeon.SuperDivineWaterService;
import services.player.InventoryService;
import services.dungeon.NgocRongNamecService;
import server.Maintenance;
import static item.ItemTime.TEXT_NHIEM_VU_HANG_NGAY;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import network.MySession;
import player.badges.Badges;
import player.badges.BadgesData;
import services.ItemTimeService;
import services.PetService;
import services.player.DailyGiftService;
import system.Shenron;
import task.BadgesTask;
import task.BadgesTaskService;
import task.KolTask;
import tournament.The23rdMartialArtCongress;

public class Player implements Runnable {

    public long lastTimeEatPea;
    public Map<Integer, Long> activeEffects = new HashMap<>();
    public MySession session;
    public long id;
    public String name;
    public byte gender;
    public boolean isNewMember;
    public short head;
    public int deltaTime;
    public byte typePk;
    public byte cFlag;
    public boolean haveTennisSpaceShip;
    public IDMark iDMark;

    public Badges badges;

    public PlayerEvent event;
    public boolean isCopy;

    public boolean beforeDispose;

    public int mbv = 0;
    public boolean baovetaikhoan;
    public long mbvtime;

    public int timeGohome;

    public long lastUpdateGohomeTime;

    public boolean goHome;

    public long lastPkCommesonTime;

    public boolean callBossPocolo;
    public Zone zoneSieuThanhThuy;
    public boolean winSTT;
    public long lastTimeWinSTT;
    public long lastTimeUpdateSTT;

    public MajinBuu14H maBu2H;
    public boolean isMabuHold;
    public MaBuHold maBuHold;
    public int precentMabuHold;
    public boolean isPhuHoMapMabu;

    public boolean danhanthoivang;
    public long lastRewardGoldBarTime;

    public String nameClan;
    public int levelBDKBDone;
    public long timeBDKBDone;
    public long lastTimeUpdateTopBDKB;
    
    public int timesPerDayBDKB = 0;
    public long lastTimeJoinBDKB;

    public boolean joinCDRD;
    public long lastTimeJoinCDRD;
    public boolean talkToThuongDe;
    public boolean talkToThanMeo;
    public long timeChangeMap144;

    public long lastTimeJoinDT;

    public int typeChibi;
    public long lastTimeChibi;
    public long lastTimeUpdateChibi;

    public String captcha = "";
    public boolean doesNotAttack;
    public long lastTimePlayerNotAttack;
    public int timeNotAttack = 1800000;

    public boolean isPet;
    public boolean isNewPet;
    public boolean isNewPet1;
    public boolean isBoss;
    public boolean isPlayer;
    public IPVP pvp;
    public byte maxTime = 30;
    public byte type = 0;
    public boolean isOffline = false;

    public String notify = null;

    public int mapIdBeforeLogout;
    public List<Zone> mapBlackBall;
    public List<Zone> mapMaBu;

    public List<Player> temporaryEnemies = new ArrayList<>();
    public List<String> textRuongGo = new ArrayList<>();
    public Zone zone;
    public Zone mapBeforeCapsule;
    public List<Zone> mapCapsule;
    public Pet pet;
    public NewPet newPet;
    public MobMe mobMe;
    public Location location;
    public SetClothes setClothes;
    public EffectSkill effectSkill;
    public MabuEgg mabuEgg;
    public TaskPlayer playerTask;
    public ItemTime itemTime;
    public Fusion fusion;
    public MagicTree magicTree;
    public IntrinsicPlayer playerIntrinsic;
    public Inventory inventory;
    public PlayerSkill playerSkill;
    public Combine combineNew;
    public IDMark idMark;
    public Charms charms;
    public EffectSkin effectSkin;
    public NPoint nPoint;
    public RewardBlackBall rewardBlackBall;
    public FightMabu fightMabu;
    public NewSkill newSkill;
    public Satellite satellite;
    public Achievement achievement;
    public GiftCode giftCode;
    public Traning traning;

    public Clan clan;
    public ClanMember clanMember;

    public List<Friend> friends;
    public List<Enemy> enemies;

    // mentor-disciple relation
    public int masterId = -1; // id master if this player is disciple
    public int discipleId = -1; // id disciple if this player is master

    public boolean justRevived;
    public long lastTimeRevived;

    public long timeChangeZone;
    public long lastUseOptionTime;

    public short idNRNM = -1;
    public short idGo = -1;
    public long lastTimePickNRNM;

    public List<Card> Cards = new ArrayList<>();

    public int levelWoodChest;
    public long goldChallenge;
    public long rubyChallenge;
    public long lastTimeRewardWoodChest;
    public List<Item> itemsWoodChest = new ArrayList<>();
    public int indexWoodChest;
    public long lastTimePKDHVT23;

    public boolean lostByDeath;

    public boolean isPKDHVT;

    public int xSend;
    public int ySend;
    public boolean isFly;

    // shenron event
    public long lastTimeShenronAppeared;
    public boolean isShenronAppear;
    public volatile Shenron shenronEvent;

    // vo dai sinh tu
    public long lastTimePKVoDaiSinhTu;
    public boolean haveRewardVDST;
    public int gemVoDaiSinhTu;
    public long timePKVDST;

    public int binhChonHatMit;
    public int binhChonPlayer;
    public Zone zoneBinhChon;

    public ItemEvent itemEvent;

    public int levelLuyenTap;
    public boolean isThachDau;
    public int tnsmLuyenTap;
    public boolean dangKyTapTuDong;
    public long lastTimeOffline;
    public int mapIdDangTapTuDong;
    public int lastMapOffline;
    public int lastZoneOffline;
    public int lastXOffline;
    public String thongBaoTapTuDong;
    public boolean teleTapTuDong;
    public byte vip;
    public long timevip;
    public int timesPerDayCuuSat;
    public long lastTimeCuuSat;
    public boolean nhanVangNangVIP;
    public boolean nhanDeTuNangVIP;
    public boolean nhanSKHVIP;

    public long totalDamageTaken;
    public boolean thongBaoChangeMap;
    public String textThongBaoChangeMap;
    public boolean thongBaoThua;
    public String textThongBaoThua;

    public SuperRank superRank;

    public volatile LanCon escortedLan;
    public boolean changeMapVIP;

    public int tayThong;
    public int ghiDanhPoint;
    public long ghiDanhPointTime;
    
    public int mayDoHitCount;
    public int mayDoPendingPoints;
    public long mayDoLastHitTime;

    public List<Item> itemsTradeWVP = new ArrayList<>();
    public long goldTradeWVP;
    public boolean tradeWVP;
    public long plIdWVP;

    private DropItem dropItem;
    public int eventPointType1;
    public int eventPointType2;
    public int eventPointType3;
    public int eventPointType4;
    public int eventPointType5;
    public int eventPointType6;
    public boolean checkDailyReward;
    public boolean checkTopReward1;
    public boolean checkTopReward2;
    public boolean checkTopReward3;
    private String lastChatMessage;
    public List<BadgesData> dataBadges = new ArrayList<>();
    public List<BadgesTask> dataTaskBadges = new ArrayList<>();
    public long lastTimeChangeBadges;
    public int autoTrainState = 0;

    public KolTask kolTask;
    
    public int rubyNormar;
    public int rubyVIP;
    public int id_CSMM_Ruby;
    
    public int gemNormar;
    public int gemVIP;
    public int id_CSMM_Gem;
    
    public int goldNormar;
    public int goldVIP;
    public int id_CSMM_Gold;
    
    public Date firstTimeLogin;
    
    public Long lastTimeOnline;
    public int goldXiu;
    public int goldTai;
    
    public List<Integer> BoughtSkill = new ArrayList<>();
    public LearnSkill LearnSkill;
    
    public int profanityWarnings = 0;
    public long accountLockUntil = 0; 
    
    public long lastHungVuongAttendance;
    public int soDuVND;
    public int soThoiVang;
    
    public long tongNapTrongNgay;
    public long thoiGianNapCuoi; 
    
    public int isBienBroly;
    
    public transient List<HistoryTransactionDAO.TransactionLog> lichSuGiaoDichDangXem;
    public transient int trangThaiLichSuGd;
    public List<DailyGiftDAO> dailyGiftDao = new ArrayList<>();
    public long lastDailyGiftReset = 0L;
    public transient boolean dailyGiftChecked = false;
    
    public boolean isBot;

    public boolean autoUnstuckEnabled = true; 
    public boolean autoUnstuckLogoutAfter = false;
    public long lastTimeAutoUnstuckAttempt;
    public int autoUnstuckAttempts;

    private short lastAuraId = -1;
    public long lastTimeUseRadarCard = 0;


    public Player() {
        LearnSkill = new LearnSkill();
        lastUseOptionTime = System.currentTimeMillis();
        location = new Location();
        nPoint = new NPoint(this);
        inventory = new Inventory();
        playerSkill = new PlayerSkill(this);
        setClothes = new SetClothes(this);
        effectSkill = new EffectSkill(this);
        fusion = new Fusion(this);
        playerIntrinsic = new IntrinsicPlayer();
        rewardBlackBall = new RewardBlackBall(this);
        fightMabu = new FightMabu(this);
        idMark = new IDMark();
        combineNew = new Combine();
        playerTask = new TaskPlayer();
        friends = new ArrayList<>();
        enemies = new ArrayList<>();
        itemTime = new ItemTime(this);
        charms = new Charms(this);
        effectSkin = new EffectSkin(this);
        newSkill = new NewSkill(this);
        satellite = new Satellite();
        achievement = new Achievement(this);
        giftCode = new GiftCode();
        traning = new Traning();
        itemEvent = new ItemEvent(this);
        superRank = new SuperRank(this);
        dropItem = new DropItem(this);
        event = new PlayerEvent(this);
        badges = new Badges();
        iDMark = new IDMark();

        // mentor relation defaults
        masterId = -1;
        discipleId = -1;

        // Khởi tạo điểm Ghi danh
        ghiDanhPoint = 0;
        ghiDanhPointTime = 0;
        
        // Máy đo sức mạnh
        mayDoHitCount = 0;
        mayDoPendingPoints = 0;
        mayDoLastHitTime = 0;
    }

    //--------------------------------------------------------------------------
    
    public boolean isAccountLocked() {
        return System.currentTimeMillis() < this.accountLockUntil;
    }
    
    public boolean isDie() {
        if (this.nPoint != null) {
            return this.nPoint.hp <= 0;
        }
        return true;
    }

    public void sendMessage(Message msg) {
        if (this.session != null) {
            session.sendMessage(msg);
        }
    }

    public boolean isPl() {
        return isPlayer && !isPet && !isBoss && !isNewPet && !isNewPet1 && !isBot && !(this instanceof NonInteractiveNPC);
    }
    
    public boolean traning() {
        return itemTime != null && itemTime.isUseTDLT;
    }
    
    
    public boolean isDisconnected() {
        return this.session == null;
    }
    
    @Override
    public void run() {
        Functions.sleep(500);
        while (!Maintenance.isRunning && session != null && session.isConnected() && this.name != null) {
            long st = System.currentTimeMillis();
            update();
            Functions.sleep(Math.max(1000 - (System.currentTimeMillis() - st), 10));
        }
    }

    public void start() {
        //new Thread(this, "Update player " + this.name).start();
    }

    public MySession getSession() {
        return session;
    }

    public void setSession(MySession session) {
        this.session = session;
    }

    public void update() {
        if (!this.beforeDispose) {
            try {
                if (this.zone != null || (!this.isPl() && this.zone == null)) {
                    if (itemTime != null) {
                        itemTime.update();
                    }
                    if (magicTree != null) {
                        magicTree.update();
                    }
                    if (this.zone != null && hasEffect(this, 7143)) {
                        activeEffects.entrySet().removeIf(entry -> System.currentTimeMillis() >= entry.getValue());
                        this.spreadEffectToNearbyPlayers();
                    }
                    if (this.isPl() && this.zone != null && this.zone.map.mapId == this.gender + 21 && (TaskService.gI().getIdTask(this) == ConstTask.TASK_0_0 || TaskService.gI().getIdTask(this) == ConstTask.TASK_0_1)) {
                        this.playerTask.taskMain.index = 2;
                        TaskService.gI().sendTaskMain(this);
                    }
                }
                if ((this.zone != null && !MapService.gI().isHome(this.zone.map.mapId)) || (!this.isPl() && this.zone == null)) {
                    if (isPl() && idMark != null && idMark.isBan() && Util.canDoWithTime(idMark.getLastTimeBan(), 5000)) {
                        Client.gI().kickSession(session);
                        return;
                    }
                    if (nPoint != null) {
                        nPoint.update();
                    }
                    if (fusion != null) {
                        fusion.update();
                    }
                    if (effectSkill != null) {
                        effectSkill.update();
                    }
                    if (mobMe != null) {
                        mobMe.update();
                    }
                    if (effectSkin != null) {
                        effectSkin.update();
                    }
                    if (pet != null) {
                        pet.update();
                    }
                    if (event != null) {
                        event.update();
                    }
                    if (newPet != null) {
                        newPet.update();
                    }
                    if (satellite != null) {
                        satellite.update();
                    }

                    if (!this.isPl() || this.isDie() || this.effectSkill == null) {
                        return;
                    }
                    if (Util.canDoWithTime(lastTimeChibi, 300000)
                            && !this.effectSkill.isChibi
                            && !MapService.gI().isMapBlackBallWar(this.zone.map.mapId)) {
                        lastTimeChibi = System.currentTimeMillis();
                        if (Util.isTrue(10, 100)) {
                            EffectSkillService.gI().setChibi(this, 600000);
                            System.out.println("Chibi activated for player: " + this.name);
                        }
                    }
                    if (this.isPl() && !this.isDie() && this.effectSkill != null && this.effectSkill.isChibi && Util.canDoWithTime(lastTimeUpdateChibi, 1000)) {
                        if (this.typeChibi == 1) {
                            if (this.nPoint.mp < this.nPoint.mpMax) {
                                if (this.nPoint.mpMax - this.nPoint.mp < this.nPoint.mpMax / 10) {
                                    this.nPoint.mp = this.nPoint.mpMax;
                                } else {
                                    this.nPoint.mp += this.nPoint.mpMax / 10;
                                }
                            }
                        } else if (this.typeChibi == 3) {
                            if (this.nPoint.hp < this.nPoint.hpMax) {
                                if (this.nPoint.hpMax - this.nPoint.hp < this.nPoint.hpMax / 10) {
                                    this.nPoint.hp = this.nPoint.hpMax;
                                } else {
                                    this.nPoint.hp += this.nPoint.hpMax / 10;
                                }
                            }
                        }
                        PlayerService.gI().sendInfoHpMp(this);
                        Service.gI().point(this);
                        lastTimeUpdateChibi = System.currentTimeMillis();
                    }

                    if (this.isPl() && this.achievement != null) {
                        this.achievement.done(ConstAchievement.HOAT_DONG_CHAM_CHI, 1000);
                    }

                    if (this.isPl() && this.effectSkill != null && this.effectSkill.isMabuHold) {
                        this.nPoint.subHP(this.nPoint.hpMax / 100);
                        if (Util.isTrue(1, 10)) {
                            Service.gI().chat(this, "Cứu tôi với");
                        }
                        PlayerService.gI().sendInfoHp(this);
                        if (this.precentMabuHold > 15) {
                            EffectSkillService.gI().removeMabuHold(this);
                        }
                        if (this.nPoint.hp <= 0) {
                            EffectSkillService.gI().removeMabuHold(this);
                            setDie();
                        }
                    }

                    if (this.zone != null && this.effectSkin != null && this.effectSkin.xHPKI > 1 && !MapService.gI().isMapBlackBallWar(this.zone.map.mapId)) {
                        this.effectSkin.xHPKI = 1;
                        this.nPoint.calPoint();
                        Service.gI().point(this);
                    }

                    if (this.zone != null && this.effectSkin != null && this.effectSkin.xDame > 1 && !MapService.gI().isMapBlackBallWar(this.zone.map.mapId)) {
                        this.effectSkin.xDame = 1;
                        this.nPoint.calPoint();
                        Service.gI().point(this);
                    }

                    if (this.isPl() && this.zone != null) {
                        fixBlackBallWar();
                    }

                    if (this.zone != null && this.zone.map.mapId == (21 + this.gender)) {
                        if (this.mabuEgg != null) {
                            this.mabuEgg.sendMabuEgg();
                        }
                    }

                    if (this.isPhuHoMapMabu && this.zone != null && !MapService.gI().isMapMabu2H(this.zone.map.mapId)) {
                        this.isPhuHoMapMabu = false;
                        this.nPoint.calPoint();
                        Service.gI().point(this);
                        Service.gI().Send_Info_NV(this);
                        Service.gI().Send_Caitrang(this);
                    }

                    if (this.isPl() && this.clan != null && this.clan.ConDuongRanDoc != null
                            && this.joinCDRD && this.clan.ConDuongRanDoc.allMobsDead
                            && this.talkToThanMeo && this.zone.map.mapId == 47
                            && Util.canDoWithTime(timeChangeMap144, 5000)) {
                        ChangeMapService.gI().changeMapYardrat(this, this.clan.ConDuongRanDoc.getMapById(144), 300 + Util.nextInt(-100, 100), 312);
                        this.timeChangeMap144 = System.currentTimeMillis();
                    }
                    if (this.isPl() && this.zone != null && !MapService.gI().isMapMaBu(this.zone.map.mapId) && (this.cFlag == 9 || this.cFlag == 10)) {
                        Service.gI().changeFlag(this, 0);
                    }
                    if (this.isPl()) {
                        autoSendBadges();
                        BadgesTaskService.updateDoneTask(this);
                        sendTextTimeDaiLyGift();
                        send_text_time_nhiem_vu();
                    }

                    if (this.isPl() && this.superRank != null) {
                        if (Util.isAfterMidnight(this.superRank.lastRewardTime)) {
                            this.superRank.reward();
                        }
                        if (this.superRank.rank < 10 && TaskService.gI().getIdTask(this) == ConstTask.TASK_34_0) {
                            //  TaskService.gI().checkDoneTaskSuperRank(this);
                        }
                    }

                    if (this.isPl() && this.zone != null && MapService.gI().isMapMaBu(this.zone.map.mapId) && this.cFlag != 9 && this.cFlag != 10) {
                        Service.gI().changeFlag(this, Util.nextInt(9, 10));
                    }
                    if (dropItem != null) {
                        dropItem.update();
                    }
                    MajinBuuService.gI().update(this);
                    SuperDivineWaterService.gI().update(this);
                    if (!isBoss && this.idMark != null && this.idMark.isGotoFuture() && Util.canDoWithTime(this.idMark.getLastTimeGoToFuture(), 60000)) {
                        ChangeMapService.gI().changeMapBySpaceShip(this, 102, -1, Util.nextInt(60, 200));
                        this.idMark.setGotoFuture(false);
                    }

//                if (this.isPl() && location != null && location.lastTimeplayerMove < System.currentTimeMillis() - 30 * 60 * 1000) {
//                    Client.gI().kickSession(getSession());
//                }
                }
            } catch (Exception e) {
                Logger.logException(Player.class, e, "Lỗi tại player: " + this.name);
            }
        }
    }

    public void autoSendBadges() {
        Iterator<BadgesData> iterator = dataBadges.iterator();
        while (iterator.hasNext()) {
            BadgesData data = iterator.next();
            if (System.currentTimeMillis() >= data.timeofUseBadges) {
                iterator.remove();
            } else if (data.isUse) {
                badges.idBadges = data.idBadGes;
            }
        }

        if (badges.idBadges != -1 && Util.canDoWithTime(badges.lastTimeSendBadges, 10000)) {
            Service.gI().sendBadgesPlayer(this, 5, badges.idBadges);
            badges.lastTimeSendBadges = System.currentTimeMillis();
            this.nPoint.update();
            Service.gI().point(this);
        }
    }

    private static final short[][] idOutfitFusion = {
        {380, 381, 382}, {383, 384, 385}, {391, 392, 393},
        {1204, 1205, 1206}, {2049, 2050, 2051}, {1210, 1211, 1212},
        {870, 871, 872}, {873, 874, 875}, {867, 868, 869},
        {2168, 2169, 2170}, {2174, 2175, 2176}, {2171, 2172, 2173},
        {1787, 1790, 1791}, {1792, 1795, 1796}, {1797, 1800, 1801}
    };

    public static final short[][] idOutfitGod = {
        {-1, 472, 473}, {-1, 476, 477}, {-1, 474, 475}
    };

    public static final short[][][] idOutfitHalloween = {
        {
            {545, 548, 549}, {547, 548, 549}, {546, 548, 549}
        },
        {
            {2082, 2085, 2086}, {2084, 2085, 2086}, {2083, 2085, 2086}
        },
        {
            {760, 761, 762}, {760, 761, 762}, {760, 761, 762}
        },
        {
            {654, 655, 656}, {654, 655, 656}, {654, 655, 656}
        },
        {
            {651, 652, 653}, {651, 652, 653}, {651, 652, 653}
        }};

    public static final short[][] idOutfitMafuba = {
        {2030, 2031, 2032}, {-1, -1, -1}, {1218, 1219, 1220}
    };

    public int getHat() {
        return -1;
    }

    public void updateAura() {
        short currentAura = getAura();
        if (currentAura != lastAuraId) {
            lastAuraId = currentAura;
            Service.gI().sendAura(this);
        }
    }

    public byte getAura() {
        if (!isPl() || this.Cards.isEmpty()) {
            return -1;
        }
        for (Card card : this.Cards) {
            if (card != null && card.Level > 1 && card.Used == 1) {
                RadarCard radarTemplate = RadarService.gI().RADAR_TEMPLATE.stream()
                        .filter(r -> r.Id == card.Id).findFirst().orElse(null);
                if (radarTemplate != null) {
                    return (byte) radarTemplate.AuraId;
                }
            }
        }
        return -1;
    }

    public byte getEffFront() {
        if (this.inventory == null) {
            return -1;
        }
        if (this.inventory.itemsBody.isEmpty() || this.inventory.itemsBody.size() < 10) {
            return -1;
        }
        int levelAo = 0;
        Item.ItemOption optionLevelAo = null;
        int levelQuan = 0;
        Item.ItemOption optionLevelQuan = null;
        int levelGang = 0;
        Item.ItemOption optionLevelGang = null;
        int levelGiay = 0;
        Item.ItemOption optionLevelGiay = null;
        int levelNhan = 0;
        Item.ItemOption optionLevelNhan = null;
        Item itemAo = this.inventory.itemsBody.get(0);
        Item itemQuan = this.inventory.itemsBody.get(1);
        Item itemGang = this.inventory.itemsBody.get(2);
        Item itemGiay = this.inventory.itemsBody.get(3);
        Item itemNhan = this.inventory.itemsBody.get(4);
        for (Item.ItemOption io : itemAo.itemOptions) {
            if (io.optionTemplate.id == 72) {
                levelAo = io.param;
                optionLevelAo = io;
                break;
            }
        }
        for (Item.ItemOption io : itemQuan.itemOptions) {
            if (io.optionTemplate.id == 72) {
                levelQuan = io.param;
                optionLevelQuan = io;
                break;
            }
        }
        for (Item.ItemOption io : itemGang.itemOptions) {
            if (io.optionTemplate.id == 72) {
                levelGang = io.param;
                optionLevelGang = io;
                break;
            }
        }
        for (Item.ItemOption io : itemGiay.itemOptions) {
            if (io.optionTemplate.id == 72) {
                levelGiay = io.param;
                optionLevelGiay = io;
                break;
            }
        }
        for (Item.ItemOption io : itemNhan.itemOptions) {
            if (io.optionTemplate.id == 72) {
                levelNhan = io.param;
                optionLevelNhan = io;
                break;
            }
        }
        if (optionLevelAo != null && optionLevelQuan != null && optionLevelGang != null && optionLevelGiay != null && optionLevelNhan != null
                && levelAo >= 8 && levelQuan >= 8 && levelGang >= 8 && levelGiay >= 8 && levelNhan >= 8) {
            return 8;
        } else if (optionLevelAo != null && optionLevelQuan != null && optionLevelGang != null && optionLevelGiay != null && optionLevelNhan != null
                && levelAo >= 7 && levelQuan >= 7 && levelGang >= 7 && levelGiay >= 7 && levelNhan >= 7) {
            return 7;
        } else if (optionLevelAo != null && optionLevelQuan != null && optionLevelGang != null && optionLevelGiay != null && optionLevelNhan != null
                && levelAo >= 6 && levelQuan >= 6 && levelGang >= 6 && levelGiay >= 6 && levelNhan >= 6) {
            return 6;
        } else if (optionLevelAo != null && optionLevelQuan != null && optionLevelGang != null && optionLevelGiay != null && optionLevelNhan != null
                && levelAo >= 5 && levelQuan >= 5 && levelGang >= 5 && levelGiay >= 5 && levelNhan >= 5) {
            return 5;
        } else if (optionLevelAo != null && optionLevelQuan != null && optionLevelGang != null && optionLevelGiay != null && optionLevelNhan != null
                && levelAo >= 4 && levelQuan >= 4 && levelGang >= 4 && levelGiay >= 4 && levelNhan >= 4) {
            return 4;
        } else {
            return -1;
        }
    }

    private void updateItemTime(Player player, short itemIdToRemove, short itemIdToSend, int durationSeconds) {
        if (itemIdToRemove > 0) { 
            ItemTimeService.gI().removeItemTime(player, itemIdToRemove);
        }
        ItemTimeService.gI().sendItemTime(player, itemIdToSend, durationSeconds);
    }
    public short getHead() {
        if (effectSkill != null && effectSkill.isBinh) {
            return idOutfitMafuba[effectSkill.typeBinh][0];
        }
        if (effectSkill != null && effectSkill.isStone) {
            return 454;
        }
        if (effectSkill != null && effectSkill.isHalloween) {
            return idOutfitHalloween[effectSkill.idOutfitHalloween][this.gender][0];
        }
        if (effectSkill != null && effectSkill.isMonkey) {
            return (short) ConstPlayer.HEADMONKEY[effectSkill.levelMonkey - 1];
        }  else if (effectSkill != null && effectSkill.isSocola) {
            return 412;
        } else if (fusion != null && fusion.typeFusion != ConstPlayer.NON_FUSION) {
            if (nPoint != null && nPoint.isGogeta) {
                return 2100;
            } else if (fusion.typeFusion == ConstPlayer.LUONG_LONG_NHAT_THE) {
                return idOutfitFusion[this.gender == ConstPlayer.NAMEC ? 2 : 0][0];
            } else if (fusion.typeFusion == ConstPlayer.HOP_THE_PORATA) {
                return idOutfitFusion[this.gender == ConstPlayer.NAMEC ? 2 : 1][0];
            } else if (fusion.typeFusion == ConstPlayer.HOP_THE_PORATA2) {
                if (nPoint != null && nPoint.levelBT == 3) {
                    return idOutfitFusion[9 + this.gender][0];
                }
                return idOutfitFusion[6 + this.gender][0];
            } else if (fusion.typeFusion == ConstPlayer.HOP_THE_PORATA3) {
                return idOutfitFusion[12 + this.gender][0];
            }
        } else if (inventory != null && inventory.itemsBody.get(5).isNotNullItem()) {
            int headId = inventory.itemsBody.get(5).template.head;
            if (headId != -1) {
                return (short) headId;
            }
        }
        return this.head;
    }

    public short getBody() {
        if (effectSkill != null && effectSkill.isBinh) {
            return idOutfitMafuba[effectSkill.typeBinh][1];
        }
        if (effectSkill != null && effectSkill.isStone) {
            return 455;
        }
        if (effectSkill != null && effectSkill.isHalloween) {
            return idOutfitHalloween[effectSkill.idOutfitHalloween][this.gender][1];
        }
        if (effectSkill != null && effectSkill.isMonkey) {
            return 193;
        } else if (effectSkill != null && effectSkill.isSocola) {
            return 413;
        } else if (isPhuHoMapMabu && fusion != null && fusion.typeFusion == ConstPlayer.NON_FUSION) {
            return idOutfitGod[this.gender][1];
        } else if (fusion != null && fusion.typeFusion != ConstPlayer.NON_FUSION) {
            if (nPoint != null && nPoint.isGogeta) {
                return 2101;
            } else if (fusion.typeFusion == ConstPlayer.LUONG_LONG_NHAT_THE) {
                return idOutfitFusion[this.gender == ConstPlayer.NAMEC ? 2 : 0][1];
            } else if (fusion.typeFusion == ConstPlayer.HOP_THE_PORATA) {
//                if (this.pet.typePet == 1) {
//                    return idOutfitFusion[3 + this.gender][1];
//                }
                return idOutfitFusion[this.gender == ConstPlayer.NAMEC ? 2 : 1][1];
            } else if (fusion.typeFusion == ConstPlayer.HOP_THE_PORATA2) {
                if (nPoint != null && nPoint.levelBT == 3) {
                    return idOutfitFusion[9 + this.gender][1];
                }
                return idOutfitFusion[6 + this.gender][1];
            } else if (fusion.typeFusion == ConstPlayer.HOP_THE_PORATA3) {
                return idOutfitFusion[12 + this.gender][1];
            }
        } else if (inventory != null && inventory.itemsBody.get(5).isNotNullItem()) {
            int body = inventory.itemsBody.get(5).template.body;
            if (body != -1) {
                return (short) body;
            }
        }
        if (inventory != null && inventory.itemsBody.get(0).isNotNullItem()) {
            return inventory.itemsBody.get(0).template.part;
        }
        return (short) (gender == ConstPlayer.NAMEC ? 59 : 57);
    }

    public short getLeg() {
        if (effectSkill != null && effectSkill.isBinh) {
            return idOutfitMafuba[effectSkill.typeBinh][2];
        }
        if (effectSkill != null && effectSkill.isStone) {
            return 456;
        }
        if (effectSkill != null && effectSkill.isHalloween) {
            return idOutfitHalloween[effectSkill.idOutfitHalloween][this.gender][2];
        }
        if (effectSkill != null && effectSkill.isMonkey) {
            return 194;
        } else if (effectSkill != null && effectSkill.isSocola) {
            return 414;
        } else if (isPhuHoMapMabu && fusion != null && fusion.typeFusion == ConstPlayer.NON_FUSION) {
            return idOutfitGod[this.gender][2];
        } else if (fusion != null && fusion.typeFusion != ConstPlayer.NON_FUSION) {
            if (nPoint != null && nPoint.isGogeta) {
                return 2102;
            } else if (fusion.typeFusion == ConstPlayer.LUONG_LONG_NHAT_THE) {
                return idOutfitFusion[this.gender == ConstPlayer.NAMEC ? 2 : 0][2];
            } else if (fusion.typeFusion == ConstPlayer.HOP_THE_PORATA) {
//                if (this.pet.typePet == 1) {
//                    return idOutfitFusion[3 + this.gender][2];
//                }
                return idOutfitFusion[this.gender == ConstPlayer.NAMEC ? 2 : 1][2];
            } else if (fusion.typeFusion == ConstPlayer.HOP_THE_PORATA2) {
                if (nPoint != null && nPoint.levelBT == 3) {
                    return idOutfitFusion[9 + this.gender][2];
                }
                return idOutfitFusion[6 + this.gender][2];
            } else if (fusion.typeFusion == ConstPlayer.HOP_THE_PORATA3) {
                return idOutfitFusion[12 + this.gender][2];
            }
        } else if (inventory != null && inventory.itemsBody.get(5).isNotNullItem()) {
            int leg = inventory.itemsBody.get(5).template.leg;
            if (leg != -1) {
                return (short) leg;
            }
        }
        if (inventory != null && inventory.itemsBody.get(1).isNotNullItem()) {
            return inventory.itemsBody.get(1).template.part;
        }
        return (short) (gender == 1 ? 60 : 58);
    }

    public short getFlagBag() {
        if (this.idMark.isHoldBlackBall()) {
            return 31;
        } else if (this.idNRNM >= 353 && this.idNRNM <= 359) {
            return 30;
        }
        if (TaskService.gI().getIdTask(this) == ConstTask.TASK_3_2) {
            return 28;
        }
        if (this.inventory.itemsBody.size() >= 11) {
            if (this.inventory.itemsBody.get(8).isNotNullItem()) {
                return this.inventory.itemsBody.get(8).template.part;
            }
        }
        if (this.isPet && this.inventory.itemsBody.size() >= 8) {
            if (this.inventory.itemsBody.get(7).isNotNullItem()) {
                return this.inventory.itemsBody.get(7).template.part;
            }
        }
        if (this.clan != null) {
            return (short) this.clan.imgId;
        }
        return -1;
    }

    public short getMount() {
        if (this.inventory.itemsBody.isEmpty() || this.inventory.itemsBody.size() < 10) {
            return -1;
        }
        Item item = this.inventory.itemsBody.get(9);
        if (!item.isNotNullItem()) {
            return -1;
        }
        if (item.template.type == 24) {
            if (item.template.gender == 3 || item.template.gender == this.gender) {
                return item.template.id;
            } else {
                return -1;
            }
        } else {
            if (item.template.id < 500) {
                return item.template.id;
            } else {
                return (short) DataGame.MAP_MOUNT_NUM.get(item.template.id);
            }
        }
    }

    public synchronized int injured(Player plAtt, long damage, boolean piercing, boolean isMobAttack) {
        if (!this.isDie()) {
            if (plAtt != null && !plAtt.equals(this)) {
                setTemporaryEnemies(plAtt);
            }

            if (plAtt != null && plAtt.playerSkill.skillSelect != null && !plAtt.isBoss && MapService.gI().isMapMaBu(this.zone.map.mapId)) {
                switch (plAtt.playerSkill.skillSelect.template.id) {
                    case Skill.KAMEJOKO, Skill.MASENKO, Skill.ANTOMIC, Skill.DRAGON, Skill.DEMON, Skill.GALICK, Skill.LIEN_HOAN, Skill.KAIOKEN ->
                        damage = damage > this.nPoint.hpMax / 20 ? this.nPoint.hpMax / 20 : damage;
                }
            }
            if (plAtt != null && plAtt.isBoss) {
                this.effectSkin.isVoHinh = false;
                this.effectSkin.lastTimeVoHinh = System.currentTimeMillis();
            }
            if (plAtt != null && plAtt.effectSkill != null && plAtt.effectSkill.isBinh
                    && !Util.canDoWithTime(plAtt.effectSkill.lastTimeUpBinh, 3000)) {
                return 0;
            }
            if (plAtt != null && plAtt.isPl() && this.maBuHold != null && this.zone != null && this.zone.map.mapId == 128) {
                this.precentMabuHold++;
                damage = 1;
            }
            if (plAtt != null && plAtt.idNRNM != -1 && (this.isBoss || this.isNewPet)) {
                return 1;
            }
            if (plAtt != null && (plAtt.idNRNM != -1 || this.idNRNM != -1) && plAtt.clan != null && this.clan != null && plAtt.clan == this.clan) {
                Service.gI().chatJustForMe(plAtt, this, "Ê cùng bang mà");
                return 0;
            }
            if (!Util.canDoWithTime(this.lastTimeRevived, 1500)) {
                return 0;
            }

            if (plAtt != null && plAtt.playerSkill.skillSelect != null) {
                switch (plAtt.playerSkill.skillSelect.template.id) {
                    case Skill.KAMEJOKO, Skill.MASENKO, Skill.ANTOMIC -> {
                        if (this.nPoint.voHieuChuong > 0) {
                            PlayerService.gI().hoiPhuc(this, 0, (int) (damage * this.nPoint.voHieuChuong / 100));
                            return 0;
                        }
                    }
                }
            }

            int tlGiap = this.nPoint.tlGiap;
            int tlNeDon = this.nPoint.tlNeDon;

            if (plAtt != null && !isMobAttack && plAtt.playerSkill.skillSelect != null) {
                switch (plAtt.playerSkill.skillSelect.template.id) {
                    case Skill.KAMEJOKO, Skill.MASENKO, Skill.ANTOMIC, Skill.DRAGON, Skill.DEMON, Skill.GALICK, Skill.LIEN_HOAN, Skill.KAIOKEN, Skill.QUA_CAU_KENH_KHI, Skill.MAKANKOSAPPO, Skill.DICH_CHUYEN_TUC_THOI ->
                        tlNeDon -= plAtt.nPoint.tlchinhxac;
                    default ->
                        tlNeDon = 0;
                }

                switch (plAtt.playerSkill.skillSelect.template.id) {
                    case Skill.KAMEJOKO, Skill.MASENKO, Skill.ANTOMIC -> {
                        if (tlGiap - plAtt.nPoint.tlxgc >= 0) {
                            tlGiap -= plAtt.nPoint.tlxgc;
                        } else {
                            tlGiap = 0;
                        }
                    }
                    case Skill.DRAGON, Skill.DEMON, Skill.GALICK, Skill.LIEN_HOAN, Skill.KAIOKEN -> {
                        if (tlGiap - plAtt.nPoint.tlxgcc >= 0) {
                            tlGiap -= plAtt.nPoint.tlxgcc;
                        } else {
                            tlGiap = 0;
                        }
                    }
                }
            }

            if (piercing) {
                tlGiap = 0;
            }

            if (tlNeDon > 90) {
                tlNeDon = 90;
            }
            if (tlGiap > 86) {
                tlGiap = 86;
            }

            if (Util.isTrue(tlNeDon, 100)) {
                return 0;
            }

            damage -= ((damage / 100) * tlGiap);

            if (!piercing) {
                damage = this.nPoint.subDameInjureWithDeff(damage);
            }

            boolean isUseGX = false;
            if (!piercing && plAtt != null && plAtt.playerSkill.skillSelect != null) {
                switch (plAtt.playerSkill.skillSelect.template.id) {
                    case Skill.KAMEJOKO, Skill.MASENKO, Skill.ANTOMIC, Skill.DRAGON, Skill.DEMON, Skill.GALICK, Skill.LIEN_HOAN, Skill.KAIOKEN, Skill.QUA_CAU_KENH_KHI, Skill.MAKANKOSAPPO, Skill.DICH_CHUYEN_TUC_THOI ->
                        isUseGX = true;
                }
            }
            if ((isUseGX || isMobAttack) && this.itemTime != null) {
                if (this.itemTime.isUseGiapXen && !this.itemTime.isUseGiapXen2) {
                    damage /= 2;
                }
                if (this.itemTime.isUseGiapXen2) {
                    damage = damage / 100 * 40;
                }
            }

            if (!piercing && effectSkill.isShielding && !isMobAttack) {
                if (this.idMark != null) {
                    this.idMark.setDamePST((int) Math.min(damage, 9000000000000000000L));
                }
                if (damage > nPoint.hpMax) {
                    EffectSkillService.gI().breakShield(this);
                }
                damage = 1;
                if (MapService.gI().isMapPhoBan(this.zone.map.mapId)) {
                    damage = 10;
                }
            }
            damage = Math.min(damage, 9000000000000000000L); // Giới hạn damage không vượt quá 2 tỷ
            if (isMobAttack && this.charms.tdBatTu > System.currentTimeMillis() && damage >= this.nPoint.hp) {
                damage = this.nPoint.hp - 1;
            }

            if (this.zone.map.mapId == 129) {
                if (damage >= this.nPoint.hp) {
                    this.lostByDeath = true;
                    The23rdMartialArtCongress mc = The23rdMartialArtCongressManager.gI().getMC(zone);
                    if (mc != null) {
                        mc.die();
                    }
                    return 0;
                }
            }
            if (this.zone.map.mapId == 51) {
                this.totalDamageTaken += damage;
            }
            this.nPoint.subHP(damage);
            if ((plAtt != null || isMobAttack) && isDie() && !isBoss && !isNewPet && !isNewPet1) {
                if (plAtt != null && this.isPl()) {
                    TaskService.gI().checkDoneTaskPK(plAtt);
                    if (this.idMark != null && this.idMark.isHoldBlackBall()) {
                        //   TaskService.gI().checkDoneTaskNRSD(plAtt);
                    }
                }
                if (Util.isTrue(this.nPoint.tlBom, 100)) {
                    setBom(plAtt);
                } else {
                    setDie(plAtt);
                }
            }

            return (int) damage;
        } else {
            return 0;
        }
    }

    public void setTemporaryEnemies(Player pl) {
        if (!temporaryEnemies.contains(pl)) {
            temporaryEnemies.add(pl);
        }
    }

    protected void setBom(Player plAtt) {
        setDie(plAtt);
    }

    public void setDie() {
        this.setDie(null);
    }

    protected void setDie(Player plAtt) {
        if (this.isPl()) {
            double vangtru = this.nPoint.power / 1_000_000L;
            if (vangtru > 32000) {
                vangtru = 32000;
            }
            int vang = (int) (vangtru - Util.nextInt(10, 100));
            if (this.inventory.gold >= vang && vang >= 1) {
                this.inventory.gold -= vang;
                Service.gI().sendMoney(this);

                int vangDrop = vang * 95 / 100;
                int itemId;
                if (vangDrop < 10000) {
                    itemId = 189;
                } else if (vangDrop < 20000) {
                    itemId = 188;
                } else {
                    itemId = 190;
                }
                Service.gI().dropItemMap(this.zone, new ItemMap(zone, itemId, vangDrop, this.location.x, this.location.y, this.id));
            }
        }

        int mapid = this.zone.map.mapId;
        double phanTramSucManhBiTru = 0.0;
        if (MapService.gI().isMapUpPorata(mapid)) {
            phanTramSucManhBiTru = 0.004;
        } else if (MapService.gI().isMap3Planets(mapid)) {
            phanTramSucManhBiTru = 0.002;
        }

        if (phanTramSucManhBiTru > 0) {
            int dieuKien = (int) (this.nPoint.power * phanTramSucManhBiTru);
            if (dieuKien < 1) {
                dieuKien = 1;
            }
            if (this.nPoint.power >= dieuKien) {
                this.nPoint.power -= dieuKien;
                Service.gI().point(this);
            }
        }

        boolean needUpdatePoint = false;

        if (this.effectSkin.xHPKI > 1) {
            this.effectSkin.xHPKI = 1;
            needUpdatePoint = true;
        }
        if (this.effectSkin.xDame > 1) {
            this.effectSkin.xDame = 1;
            needUpdatePoint = true;
        }
        if (needUpdatePoint) {
            Service.gI().point(this);
        }
        
        this.playerSkill.prepareQCKK = false;
        this.playerSkill.prepareLaze = false;
        this.playerSkill.prepareTuSat = false;
        this.effectSkill.removeSkillEffectWhenDie();
        this.nPoint.setHp(0);
        this.nPoint.setMp(0);

        if (this.mobMe != null) {
            this.mobMe.mobMeDie();
            this.mobMe.dispose();
            this.mobMe = null;
        }

        Service.gI().charDie(this);
        if (!this.isPet && !this.isNewPet && !this.isNewPet1 && !this.isBoss &&
            plAtt != null && !plAtt.isPet && !plAtt.isNewPet && !plAtt.isNewPet1 && !plAtt.isBoss && !isBot) {

            if (!plAtt.itemTime.isUseAnDanh) {
                FriendAndEnemyService.gI().addEnemy(this, plAtt);

                if (TaskService.gI().getIdTask(plAtt) == ConstTask.TASK_14_0) {
                    TaskService.gI().checkDoneTaskKillPlayer(plAtt);
                }
            }
        }

        this.typePk = 0;
        if (this.pvp != null && this.zone.map.mapId != 140) {
            this.pvp.lose(this, TYPE_LOSE_PVP.DEAD);
        }
        BlackBallWarService.gI().dropBlackBall(this);
        NgocRongNamecService.gI().dropNamekBall(this);
    }


    public void setClanMember() {
        if (this.clanMember != null) {
            this.clanMember.powerPoint = this.nPoint.power;
            this.clanMember.head = this.getHead();
            this.clanMember.body = this.getBody();
            this.clanMember.leg = this.getLeg();
        }
    }
    
    public String getName() {
        return this.name;
    }

    public boolean isAdmin() {
        return this.session != null && this.session.isAdmin;
    }

    public void setJustRevivaled() {
        this.justRevived = true;
        this.lastTimeRevived = System.currentTimeMillis();
    }

    public boolean isActive() {
        return (this.isPl() && this.session != null && this.session.actived) || (this.isPet && ((Pet) this).master.session != null && ((Pet) this).master.session.actived);
    }
    
    public void sendNewPet() {
        if (isPl() && inventory != null && inventory.itemsBody.get(7) != null) {
            Item it = inventory.itemsBody.get(7);
            if (it != null && it.isNotNullItem() && newPet == null) {
                switch (it.template.id) {
                    case 908 -> {
                        PetService.Pet2(this, 891, 892, 893, "Pet Thỏ Ú");
                        Service.gI().point(this);
                    }
                    case 909 -> {
                        PetService.Pet2(this, 894, 895, 896, "Pet Thỏ ốm");
                        Service.gI().point(this);
                    }
                    case 910 -> {
                        PetService.Pet2(this, 897, 898, 899, "Pet Thỏ mập");
                        Service.gI().point(this);
                    }
                    case 916 -> {
                        PetService.Pet2(this, 925, 926, 927, "Pet Lính bảo vệ tròn");
                        Service.gI().point(this);
                    }
                    case 917 -> {
                        PetService.Pet2(this, 928, 929, 930, "Pet Lính bảo vệ vuông");
                        Service.gI().point(this);
                    }
                    case 918 -> {
                        PetService.Pet2(this, 931, 932, 933, "Pet Lính bảo vệ tam giác");
                        Service.gI().point(this);
                    }
                    case 919 -> {
                        PetService.Pet2(this, 934, 935, 936, "Pet Búp bê");
                        Service.gI().point(this);
                    }
                    case 936 -> {
                        PetService.Pet2(this, 718, 719, 720, "Pet Tuần lộc nhí");
                        Service.gI().point(this);
                    }
                    case 942 -> {
                        PetService.Pet2(this, 966, 967, 968, "Pet Hổ mặp vàng");
                        Service.gI().point(this);
                    }
                    case 943 -> {
                        PetService.Pet2(this, 969, 970, 971, "Pet Hổ mặp trắng");
                        Service.gI().point(this);
                    }
                    case 944 -> {
                        PetService.Pet2(this, 972, 973, 974, "Pet Hổ mặp xanh");
                        Service.gI().point(this);
                    }
                    case 967 -> {
                        PetService.Pet2(this, 1050, 1051, 1052, "Mèo mun đột biến");
                        Service.gI().point(this);
                    }
                    case 1008 -> {
                        PetService.Pet2(this, 1074, 1075, 1076, "Pet Cua đỏ");
                        Service.gI().point(this);
                    }
                    case 1039 -> {
                        PetService.Pet2(this, 1089, 1090, 1091, "Pet Thỏ ốm");
                        Service.gI().point(this);
                    }
                    case 1040 -> {
                        PetService.Pet2(this, 1092, 1093, 1094, "Pet Thỏ mập");
                        Service.gI().point(this);
                    }
                    case 1046 -> {
                        PetService.Pet2(this, -1, -1, -1, "Pet Khỉ Bong Bóng");
                        Service.gI().point(this);
                    }
                    case 1107 -> {
                        PetService.Pet2(this, 1155, 1156, 1157, "Pet Bí Ma Vương");
                        Service.gI().point(this);
                    }
                    case 1114 -> {
                        PetService.Pet2(this, 1158, 1159, 1160, "Pet Ma vàng phù thủy");
                        Service.gI().point(this);
                    }
                    case 1188 -> {
                        PetService.Pet2(this, 1183, 1184, 1185, "Pet mèo đen đuôi vàng");
                        Service.gI().point(this);
                    }
                    case 1202 -> {
                        PetService.Pet2(this, 1201, 1202, 1203, "Pet mèo trắng đuôi vàng");
                        Service.gI().point(this);
                    }
                    case 1203 -> {
                        PetService.Pet2(this, 1201, 1202, 1203, "Pet mèo trắng đuôi vàng");
                        Service.gI().point(this);
                    }
                    case 1207 -> {
                        PetService.Pet2(this, 1077, 1078, 1079, "Pet Minion");
                        Service.gI().point(this);
                    }
                    case 1224 -> {
                        PetService.Pet2(this, 1227, 1228, 1229, "Pet Voi Chín Ngà");
                        Service.gI().point(this);
                    }
                    case 1225 -> {
                        PetService.Pet2(this, 1233, 1234, 1235, "Pet Gà Chín Cựa");
                        Service.gI().point(this);
                    }
                    case 1226 -> {
                        PetService.Pet2(this, 1230, 1231, 1232, "Pet Ngựa Chín Hồng mao");
                        Service.gI().point(this);
                    }
                    case 1243 -> {
                        PetService.Pet2(this, 1245, 1246, 1247, "Pet bọ cánh cứng");
                        Service.gI().point(this);
                    }
                    case 1244 -> {
                        PetService.Pet2(this, 1248, 1249, 1250, "Pet ngài đêm");
                        Service.gI().point(this);
                    }
                    case 1256 -> {
                        PetService.Pet2(this, 1267, 1268, 1269, "Pet heo bướm");
                        Service.gI().point(this);
                    }
                    case 1318 -> {
                        PetService.Pet2(this, 1299, 1300, 1301, "Pet Mông Quỷ");
                        Service.gI().point(this);
                    }
                    case 1347 -> {
                        PetService.Pet2(this, 1302, 1303, 1304, "Pet Mèo Phù Thủy");
                        Service.gI().point(this);
                    }
                    case 1414 -> {
                        PetService.Pet2(this, 1341, 1342, 1343, "Pet Shiba");
                        Service.gI().point(this);
                    }
                    case 1435 -> {
                        PetService.Pet2(this, 1347, 1348, 1349, "Pet chim cánh cụt");
                        Service.gI().point(this);
                    }
                    case 1452 -> {
                        PetService.Pet2(this, 1365, 1366, 1367, "Pet Ông già Noel");
                        Service.gI().point(this);
                    }
                    case 1458 -> {
                        PetService.Pet2(this, 1368, 1369, 1370, "Pet Shiba đeo nơ");
                        Service.gI().point(this);
                    }
                    case 1482 -> {
                        PetService.Pet2(this, 1398, 1399, 1400, "Pet rồng Pikachu thanh long");
                        Service.gI().point(this);
                    }
                    case 1497 -> {
                        PetService.Pet2(this, 1401, 1402, 1403, "Pet rồng con thần tài");
                        Service.gI().point(this);
                    }
                    case 1550 -> {
                        PetService.Pet2(this, 1428, 1429, 1430, "Pet Godzilla");
                        Service.gI().point(this);
                    }
                    case 1551 -> {
                        PetService.Pet2(this, 1425, 1426, 1427, "Pet Kong");
                        Service.gI().point(this);
                    }
                    case 1564 -> {
                        PetService.Pet2(this, 1437, 1438, 1439, "Pet Po");
                        Service.gI().point(this);
                    }
                    case 1568 -> {
                        PetService.Pet2(this, 1443, 1444, 1445, "Pet Shimo");
                        Service.gI().point(this);
                    }
                    case 1573 -> {
                        PetService.Pet2(this, 1446, 1447, 1448, "Pet Xe tăng Santa");
                        Service.gI().point(this);
                    }
                    case 1596 -> {
                        PetService.Pet2(this, 1473, 1474, 1475, "Pet Albart");
                        Service.gI().point(this);
                    }
                    case 1597 -> {
                        PetService.Pet2(this, 1473, 1474, 1475, "Pet Albart Cup");
                        Service.gI().point(this);
                    }
                    case 1611 -> {
                        PetService.Pet2(this, 1488, 1494, 1495, "Pet Que kem");
                        Service.gI().point(this);
                    }
                    case 1620 -> {
                        PetService.Pet2(this, 1496, 1497, 1498, "Pet Baby Shark");
                        Service.gI().point(this);
                    }
                    case 1629 -> {
                        PetService.Pet2(this, 1505, 1506, 1507, "Pet Capybara đeo ba lô");
                        Service.gI().point(this);
                    }
                    case 1630 -> {
                        PetService.Pet2(this, 1508, 1509, 1510, "Pet Capybara xì mũi");
                        Service.gI().point(this);
                    }
                    case 1631 -> {
                        PetService.Pet2(this, 1513, 1516, 1517, "Pet Zịt vàng bối rối");
                        Service.gI().point(this);
                    }
                    case 1633 -> {
                        PetService.Pet2(this, 1523, 1524, 1525, "Pet Mini Desutoron Gas");
                        Service.gI().point(this);
                    }
                    case 1654 -> {
                        PetService.Pet2(this, 1526, 1529, 1530, "Pet Cerberus");
                        Service.gI().point(this);
                    }
                    case 1668 -> {
                        PetService.Pet2(this, 1550, 1551, 1552, "Pet Capybara hồng");
                        Service.gI().point(this);
                    }
                    case 1682 -> {
                        PetService.Pet2(this, 1558, 1559, 1560, "Pet Hải Ly");
                        Service.gI().point(this);
                    }
                    case 1683 -> {
                        PetService.Pet2(this, 1561, 1562, 1563, "Pet Hải Ly Ong Vàng");
                        Service.gI().point(this);
                    }
                    case 1686 -> {
                        PetService.Pet2(this, 1572, 1573, 1574, "Pet Thỏ Ú");
                        Service.gI().point(this);
                    }
                    case 1750 -> {
                        PetService.Pet2(this, 1464, 1465, 1466, "Pet Khủng Long ngok");
                        Service.gI().point(this);
                    }
                    case 1775 -> {
                        PetService.Pet2(this, 1691, 1692, 1693, "Baby Secret");
                        Service.gI().point(this);
                    }
                    case 1776 -> {
                        PetService.Pet2(this, 1694, 1695, 1696, "Baby Rabbit");
                        Service.gI().point(this);
                    }
                    case 1777 -> {
                        PetService.Pet2(this, 1697, 1698, 1699, "Baby Dino");
                        Service.gI().point(this);
                    }
                    case 1778 -> {
                        PetService.Pet2(this, 1700, 1701, 1702, "Baby Panda");
                        Service.gI().point(this);
                    }
                    case 1761 -> {
                        PetService.Pet2(this, 1665, 1666, 1667, "Pet Chó Địa Ngục");
                        Service.gI().point(this);
                    }
                    case 1961 -> {
                        PetService.Pet2(this, 1730, 1731, 1732, "Rồng nhí 1 sao");
                        Service.gI().point(this);
                    }
                    case 1962 -> {
                        PetService.Pet2(this, 1733, 1734, 1735, "Rồng nhí 2 sao");
                        Service.gI().point(this);
                    }
                    case 1963 -> {
                        PetService.Pet2(this, 1736, 1737, 1738, "Rồng nhí 3 sao");
                        Service.gI().point(this);
                    }
                    case 1964 -> {
                        PetService.Pet2(this, 1739, 1740, 1741, "Rồng nhí 4 sao");
                        Service.gI().point(this);
                    }
                    case 1965 -> {
                        PetService.Pet2(this, 1742, 1743, 1744, "Rồng nhí 5 sao");
                        Service.gI().point(this);
                    }
                    case 1966 -> {
                        PetService.Pet2(this, 1745, 1746, 1747, "Rồng nhí 6 sao");
                        Service.gI().point(this);
                    }
                    case 1967 -> {
                        PetService.Pet2(this, 1748, 1749, 1750, "Rồng nhí 7 sao");
                        Service.gI().point(this);
                    }
                    case 1802 -> {
                        PetService.Pet2(this, 1763, 1764, 1765, "Picachu");
                        Service.gI().point(this);
                    }
                    case 1803 -> {
                        PetService.Pet2(this, 1766, 1767, 1768, "Charmander");
                        Service.gI().point(this);
                    }
                    case 1804 -> {
                        PetService.Pet2(this, 1769, 1770, 1771, "Squirtle");
                        Service.gI().point(this);
                    }
                    case 1805 -> {
                        PetService.Pet2(this, 1772, 1773, 1774, "Bullbasaur");
                        Service.gI().point(this);
                    }
                    case 1808 -> {
                        PetService.Pet2(this, 1781, 1782, 1783, "Meowth");
                        Service.gI().point(this);
                    }
                    case 1809-> {
                        PetService.Pet2(this, 1775, 1776, 1778, "Huyền thoại");
                        Service.gI().point(this);
                    }
                }
            }
        }
    }

    private void fixBlackBallWar() {
        int x = this.location.x;
        int y = this.location.y;
        switch (this.zone.map.mapId) {
            case 85, 86, 87, 88, 89, 90, 91 -> {
                if (this.isPl()) {
                    if (x < 24 || x > this.zone.map.mapWidth - 24 || y < 0 || y > this.zone.map.mapHeight - 24) {
                        if (MapService.gI().getWaypointPlayerIn(this) == null) {
                            Service.gI().resetPoint(this, x, this.zone.map.yPhysicInTop(this.location.x, 100));
                            this.nPoint.hp -= this.nPoint.hpMax / 10;
                            PlayerService.gI().sendInfoHp(this);
                            return;
                        }
                    }
                    int yTop = this.zone.map.yPhysicInTop(this.location.x, this.location.y);
                    if (yTop >= this.zone.map.mapHeight - 24) {
                        Service.gI().resetPoint(this, x, this.zone.map.yPhysicInTop(this.location.x, 100));
                        this.nPoint.hp -= this.nPoint.hpMax / 10;
                        PlayerService.gI().sendInfoHp(this);
                    }
                }
            }
        }
    }

    public void move(int _toX, int _toY) {
        if (_toX != this.location.x) {
            this.location.x = _toX;
        }
        if (_toY != this.location.y) {
            this.location.y = _toY;
        }
        MapService.gI().sendPlayerMove(this);
    }

    public void dispose() {
        if (itemsTradeWVP != null) {
            if (!itemsTradeWVP.isEmpty()) {
                for (Item item : itemsTradeWVP) {
                    InventoryService.gI().addItemBag(this, item);
                }
            }
            itemsTradeWVP.clear();
            itemsTradeWVP = null;
        }
        if (pet != null) {
            pet.dispose();
            pet = null;
        }
        if (newPet != null) {
            newPet.dispose();
            newPet = null;
        }
        if (mapBlackBall != null) {
            mapBlackBall.clear();
            mapBlackBall = null;
        }
        zone = null;
        mapBeforeCapsule = null;
        if (mapMaBu != null) {
            mapMaBu.clear();
            mapMaBu = null;
        }
        mapBeforeCapsule = null;
        if (mapCapsule != null) {
            mapCapsule.clear();
            mapCapsule = null;
        }
        if (mobMe != null) {
            mobMe.dispose();
            mobMe = null;
        }
        location = null;
        if (setClothes != null) {
            setClothes.dispose();
            setClothes = null;
        }
        if (effectSkill != null) {
            effectSkill.dispose();
            effectSkill = null;
        }
        if (mabuEgg != null) {
            mabuEgg.dispose();
            mabuEgg = null;
        }
        if (playerTask != null) {
            playerTask.dispose();
            playerTask = null;
        }
        if (itemTime != null) {
            itemTime.dispose();
            itemTime = null;
        }
        if (fusion != null) {
            fusion.dispose();
            fusion = null;
        }
        if (magicTree != null) {
            magicTree.dispose();
            magicTree = null;
        }
        if (playerIntrinsic != null) {
            playerIntrinsic.dispose();
            playerIntrinsic = null;
        }
        if (inventory != null) {
            inventory.dispose();
            inventory = null;
        }
        if (playerSkill != null) {
            playerSkill.dispose();
            playerSkill = null;
        }
        if (combineNew != null) {
            combineNew.dispose();
            combineNew = null;
        }
        if (idMark != null) {
            idMark.dispose();
            idMark = null;
        }
        iDMark = null;
        if (charms != null) {
            charms.dispose();
            charms = null;
        }
        if (effectSkin != null) {
            effectSkin.dispose();
            effectSkin = null;
        }
        if (nPoint != null) {
            nPoint.dispose();
            nPoint = null;
        }
        if (rewardBlackBall != null) {
            rewardBlackBall.dispose();
            rewardBlackBall = null;
        }
        if (pvp != null) {
            pvp.dispose();
            pvp = null;
        }
        if (superRank != null) {
            superRank.dispose();
            superRank = null;
        }
        if (dropItem != null) {
            dropItem.dispose();
            dropItem = null;
        }
        if (satellite != null) {
            satellite = null;
        }
        if (achievement != null) {
            achievement.dispose();
            achievement = null;
        }
        if (giftCode != null) {
            giftCode.dispose();
            giftCode = null;
        }
        if (traning != null) {
            traning = null;
        }
        if (mapCapsule != null) {
            mapCapsule.clear();
            mapCapsule = null;
        }
        if (Cards != null) {
            Cards.clear();
            Cards = null;
        }
        if (itemsWoodChest != null) {
            itemsWoodChest.clear();
            itemsWoodChest = null;
        }
        if (friends != null) {
            friends.clear();
            friends = null;
        }
        if (enemies != null) {
            enemies.clear();
            enemies = null;
        }
        if (temporaryEnemies != null) {
            temporaryEnemies.clear();
            temporaryEnemies = null;
        }
        itemsWoodChest = null;
        Cards = null;
        itemEvent = null;
        maBu2H = null;
        maBuHold = null;
        zoneSieuThanhThuy = null;
        thongBaoTapTuDong = null;
        notify = null;
        clan = null;
        clanMember = null;
        friends = null;
        enemies = null;
        session = null;
        newSkill = null;
        name = null;
        textThongBaoChangeMap = null;
        textThongBaoThua = null;
    }
    

    public String getLastChatMessage() {
        return lastChatMessage; 
    }

    public void setLastChatMessage(String message) {
        this.lastChatMessage = message;  
    }

    public boolean hasEffect(Player player, int effectId) {
        Long effectEndTime = player.activeEffects.get(effectId);
        return effectEndTime != null && System.currentTimeMillis() < effectEndTime;
    }

    public void spreadEffectToNearbyPlayers() {
        if (hasEffect(this, 7143)) {
            try {
                List<Player> playersMap = this.zone.getNotBosses();
                for (Player targetPlayer : playersMap) {
                    if (targetPlayer != null && !targetPlayer.isDie() && targetPlayer != this
                            && !hasEffect(targetPlayer, 7143) && Util.getDistance(this, targetPlayer) <= 200) {

                        long effectDuration = 10000; 
                        long effectEndTime = System.currentTimeMillis() + effectDuration;
                        targetPlayer.activeEffects.put(7143, effectEndTime);
                        ItemTimeService.gI().sendItemTime(targetPlayer, 7143, (int) (effectDuration / 1000));
                        Service.gI().chat(targetPlayer, "Bạn đã bị lây hiệu ứng từ " + this.name + "!");

                        System.out.println("[DEBUG] Hiệu ứng lan sang: " + targetPlayer.name);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("[DEBUG] Không có hiệu ứng 7143, không lan ra cho người chơi khác.");
        }
    }
    
    public long lastimelogin3;
    public void send_text_time_nhiem_vu() {
        if (this.playerTask != null && this.playerTask.sideTask != null && this.playerTask.sideTask.template != null) {
            if (Util.canDoWithTime(lastimelogin3, 60_000)) {
                try {
                    String name = this.playerTask.sideTask.getName();
                    int percent = this.playerTask.sideTask.getPercentProcess();
                    ItemTimeService.gI().sendTextTime(this, TEXT_NHIEM_VU_HANG_NGAY,
                            "Nhiệm vụ hằng ngày: " + name + " (" + percent + "%)", 20);
                    lastimelogin3 = System.currentTimeMillis();
                } catch (Exception e) {
                    Logger.error("Lỗi khi gửi nhiệm vụ hằng ngày: " + e.getMessage());
                }
            }
        }
    }

    public long lastTimeSendTextTime;
    public void sendTextTimeDaiLyGift() {
        if (Util.canDoWithTime(lastTimeSendTextTime, 300000)) {
            if (DailyGiftService.checkDailyGift(this, DailyGiftService.NHAN_BUA_MIEN_PHI)) {
                ItemTimeService.gI().sendTextTime(this, ItemTime.TEXT_NHAN_BUA_MIEN_PHI, "Nhận ngẫu nhiên bùa 1h mỗi ngày tại Bà Hạt Mít ở vách núi", 30);
            }
            lastTimeSendTextTime = System.currentTimeMillis();
        }
    }
}
