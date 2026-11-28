package server;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */

import bot.BotManager;
import daos.HistoryTransactionDAO;
import interfaces.ISession;
import interfaces.ISessionAcceptHandler;
import java.io.File;
import managers.ConsignShopManager;
import managers.SuperRankManager;
import managers.boss.*;
import managers.tournament.DeathOrAliveArenaManager;
import managers.tournament.The23rdMartialArtCongressManager;
import managers.tournament.WorldMartialArtsTournamentManager;
import network.*;
import services.player.ClanService;
import utils.Logger;
import utils.TimeUtil;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import managers.ShenronManager;
import minigame.DecisionMaker;
import minigame.LuckyNumber;
import services.WebRewardService;
import utils.TaskSchedule;

public class ServerManager {

    public static String timeStart;
    public static final Map<Object, Object> CLIENTS = new HashMap<>();
    public static String DOMAIN = "https://ngocrongonline.com";
    public static String NAME = "Ngọc Rồng!";
    public static String IP = "gm.ngocrongBriar.com";
    public static int PORT = 14445;
    public static int EVENT_SEVER = 1;

    private static ServerManager instance;
    public static boolean isRunning;

    public static ServerManager gI() {
        if (instance == null) {
            instance = new ServerManager();
            instance.init();
        }
        return instance;
    }

    public static void main(String[] args) {
        timeStart = TimeUtil.getTimeNow("dd/MM/yyyy HH:mm:ss");
//        ServerManager.gI().run();
        new server.ServerManagerUI().setVisible(true);
        WebRewardService.gI().start();
    }
    

    public void init() {
        Manager.gI();
        HistoryTransactionDAO.deleteHistory();
    }

    public void run() {
        isRunning = true;
        activeServerSocket();
        Manager.MAPS.forEach(map.Map::initBoss);
        event.EventManager.gI().init();
        TaskSchedule.gI().scheduleAtFixedRate(() -> {
            for (map.Map m : Manager.MAPS) { m.updateTick(); }
        }, 0, 1000);
        new Thread(SuperRankManager.gI(), "Update Super Rank").start();
        new Thread(The23rdMartialArtCongressManager.gI(), "Update DHVT23").start();
        new Thread(DeathOrAliveArenaManager.gI(), "Update Võ Đài Sinh Tử").start();
        new Thread(WorldMartialArtsTournamentManager.gI(), "Update WMAT").start();
        new Thread(AutoMaintenance.gI(), "Update Bảo Trì Tự Động").start();
        new Thread(ShenronManager.gI(), "Update Shenron").start();
        new Thread(BossManager.gI(), "Update boss").start();
        new Thread(SkillSummonedManager.gI(), "Update Skill-summoned boss").start();
        new Thread(BrolyManager.gI(), "Update broly boss").start();
        new Thread(AnTromManager.gI(), "Update an trom boss").start();
        new Thread(OtherBossManager.gI(), "Update other boss").start();
        new Thread(FinalBossManager.gI(), "Update boss").start();
        new Thread(RedRibbonHQManager.gI(), "Update red ribbon hq boss").start();
        new Thread(TreasureUnderSeaManager.gI(), "Update treasure under sea boss").start();
        new Thread(SnakeWayManager.gI(), "Update snake way boss").start();
        new Thread(GasDestroyManager.gI(), "Update gas destroy boss").start();
        new Thread(BotManager.gI(), "Update Bot Manager").start();
        new Thread(TrungThuEventManager.gI(), "Update trung thu event boss").start();
        new Thread(HalloweenEventManager.gI(), "Update halloween event boss").start();
        new Thread(ChristmasEventManager.gI(), "Update christmas event boss").start();
        new Thread(HungVuongEventManager.gI(), "Update Hung Vuong event boss").start();
        new Thread(YardartManager.gI(), "Update yardart boss").start();
        new Thread(LunarNewYearEventManager.gI(), "Update lunar new year event boss").start();
        new Thread(LuckyNumber.gI(), "Update lucky number mini game").start();
        new Thread(DecisionMaker.gI(), "Update decision maker mini game").start();
    }

    private void activeServerSocket() {
        try {
            Network.gI().init().setAcceptHandler(new ISessionAcceptHandler() {
                @Override
                public void sessionInit(ISession is) {
                    if (!canConnectWithIp(is.getIP())) {
                        is.disconnect();
                        return;
                    }
                    is.setMessageHandler(Controller.gI())
                            .setSendCollect(new MessageSendCollect())
                            .setKeyHandler(new MyKeyHandler())
                            .startCollect().startQueueHandler();
                }

                @Override
                public void sessionDisconnect(ISession session) {
                    Client.gI().kickSession((MySession) session);
                }
            }).setTypeSessionClone(MySession.class)
                    .setDoSomeThingWhenClose(() -> {
                        Logger.error("SERVER CLOSE\n");
                        System.exit(0);
                    })
                    .start(PORT);
        } catch (Exception e) {
        }
    }

    private boolean canConnectWithIp(String ipAddress) {
        Object o = CLIENTS.get(ipAddress);
        if (o == null) {
            CLIENTS.put(ipAddress, 1);
            return true;
        } else {
            int n = Integer.parseInt(String.valueOf(o));
            if (n < Manager.MAX_PER_IP) {
                n++;
                CLIENTS.put(ipAddress, n);
                return true;
            } else {
                return false;
            }
        }
    }

    public void disconnect(MySession session) {
        Object o = CLIENTS.get(session.getIP());
        if (o != null) {
            int n = Integer.parseInt(String.valueOf(o));
            n--;
            if (n < 0) {
                n = 0;
            }
            CLIENTS.put(session.getIP(), n);
        }
    }

    public void close() {
        isRunning = false;

        try {
            ClanService.gI().close();
        } catch (Exception ignored) {}

        try {
            ConsignShopManager.gI().save();
        } catch (Exception ignored) {}

        try {
            if (Client.gI() != null) {
                Client.gI().close();
            }
        } catch (Exception ignored) {}
        
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

//        if (ServerManagerUI.REQUEST_AUTO_RESTART) {
//            String osName = System.getProperty("os.name").toLowerCase();
//            String currentDir = System.getProperty("user.dir");
            // ẩn cmd
//            if (osName.contains("windows")) {
//                File runBatFile = new File(currentDir, "run.bat");
//                if (runBatFile.exists() && runBatFile.isFile()) {
//                    try {
//                        String command = String.format("cmd.exe /c start \"\" /b \"%s\"", runBatFile.getAbsolutePath());
//                        ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", "start", "\"\"", "/b", runBatFile.getAbsolutePath());
//                        pb.directory(new File(currentDir));
//                        pb.redirectErrorStream(true);
//                        pb.start();
//                        Thread.sleep(2000);
//                    } catch (Exception ignored) {}
//                }
            // hiện cmd
//            if (osName.contains("windows")) {
//                File runBatFile = new File(currentDir, "run.bat");
//                if (runBatFile.exists() && runBatFile.isFile()) {
//                    try {
//                        ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", runBatFile.getAbsolutePath());
//                        pb.directory(new File(currentDir));
//                        pb.start();
//
//                        Thread.sleep(2000);
//                    } catch (Exception ignored) {}
//                }
            // hiện ở neetbeen muốn chỉnh thì xóa //  
//            if (osName.contains("windows")) {
//                File runBatFile = new File(currentDir, "run.bat");
//                if (runBatFile.exists() && runBatFile.isFile()) {
//                    try {
//                        ProcessBuilder pb = new ProcessBuilder(runBatFile.getAbsolutePath());
//                        pb.directory(new File(currentDir));
//                        pb.inheritIO();
//                        pb.start();
//
//                        Thread.sleep(2000);
//                    } catch (Exception ignored) {}
//                }
//            } else if (osName.contains("linux")) {
//                try {
//                    String jarName = "Dragon.jar";
//                    String linuxCommandStr = String.format(
//                        "cd /root/nro && nohup java -server -Xms512M -Xmx1536M -XX:MaxHeapFreeRatio=50 -jar %s </dev/null >nohup.out 2>nohup.err &",
//                        jarName
//                    );
//                    ProcessBuilder pb = new ProcessBuilder("/bin/bash", "-c", linuxCommandStr);
//                    pb.start();
//
//                    Thread.sleep(2000);
//                } catch (Exception ignored) {}
//            }
//        }

        System.exit(0);
    }

    public void resetNhanQuaHangNgay() {
        String url = "jdbc:mysql://localhost:3306/nrobriar";
        String username = "root";
        String password = "";

        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            String sql = "UPDATE player SET checkNhanQua = ?";
            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setString(1, "[1,1]");
            int rowsUpdated = statement.executeUpdate();
            Logger.success("SUCCESSFULLY UPDATE NHẬN QUÀ HẰNG NGÀY: " + rowsUpdated);
        } catch (SQLException e) {
            Logger.error("Lỗi khi reset nhận quà hằng ngày: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
