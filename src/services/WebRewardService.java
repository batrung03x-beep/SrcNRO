package services;

import data.AlyraManager;
import data.AlyraResultSet;
import player.Player;
import server.Client;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import utils.Logger;

public class WebRewardService {

    private static WebRewardService instance;
    private ScheduledExecutorService executor;

    private WebRewardService() {}

    public static WebRewardService gI() {
        if (instance == null) {
            instance = new WebRewardService();
        }
        return instance;
    }

    public void start() {
        executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleAtFixedRate(this::processRewards, 10, 10, TimeUnit.SECONDS);
        Logger.log("WebRewardService started.\n");
    }

    private void processRewards() {
        try {
            AlyraResultSet rs = AlyraManager.executeQuery("SELECT id, account_id, quantity, history_id FROM pending_rewards WHERE processed = 0");
            while (rs.next()) {
                int id = rs.getInt("id");
                int accountId = rs.getInt("account_id");
                int rewardAmount = rs.getInt("quantity");
                int historyId = rs.getInt("history_id");
                Player player = Client.gI().getPlayerByUser(accountId);
                if (player != null) { 
                    player.inventory.gem += rewardAmount;
                    Service.gI().sendMoney(player);
                    Service.gI().sendThongBao(player, "Bạn nhận được " + rewardAmount + " ngọc từ trang web.");

                    AlyraManager.executeUpdate("UPDATE `account` SET `napngoc` = `napngoc` + ? WHERE `id` = ?", rewardAmount, accountId);
                    
                    AlyraManager.executeUpdate("UPDATE `pending_rewards` SET `processed` = 1 WHERE `id` = ?", id);
                    if (historyId > 0) {
                        AlyraManager.executeUpdate("UPDATE `lichsu_napngoc` SET `status` = 'successful' WHERE `id` = ?", historyId);
                    }
                    Logger.log("Processed web reward for online player account_id: " + accountId + ", amount: " + rewardAmount);
                } else { 
//                    AlyraManager.executeUpdate("UPDATE `player` SET `gem` = `gem` + ? WHERE `account_id` = ?", rewardAmount, accountId);
                    AlyraManager.executeUpdate("UPDATE `account` SET `napngoc` = `napngoc` + ? WHERE `id` = ?", rewardAmount, accountId);
                    AlyraManager.executeUpdate("UPDATE `pending_rewards` SET `processed` = 1 WHERE `id` = ?", id);
                     if (historyId > 0) {
                        AlyraManager.executeUpdate("UPDATE `lichsu_napngoc` SET `status` = 'successful' WHERE `id` = ?", historyId);
                    }
                    Logger.log("Processed web reward for offline player account_id: " + accountId + ", amount: " + rewardAmount);
                }
            }
        } catch (Exception e) {
            Logger.logException(WebRewardService.class, e, "Error processing web rewards");
        }
    }
}
