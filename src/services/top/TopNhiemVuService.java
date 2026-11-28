package services.top;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */

import data.AlyraManager;
import data.AlyraResultSet;
import network.Message;
import player.Player;
import utils.Logger;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TopNhiemVuService {

    private static TopNhiemVuService instance;

    public static TopNhiemVuService gI() {
        if (instance == null) {
            instance = new TopNhiemVuService();
        }
        return instance;
    }

    public List<TopRowService> queryTop(int limit) {
        List<TopRowService> list = new ArrayList<>();
        try {
            String sql = "SELECT id, name, head, gender, CAST(JSON_UNQUOTE(JSON_EXTRACT(data_task, '$[2]')) AS UNSIGNED) AS last_time FROM player "
                    + "ORDER BY CAST(JSON_UNQUOTE(JSON_EXTRACT(data_task, '$[0]')) AS UNSIGNED) DESC, CAST(JSON_UNQUOTE(JSON_EXTRACT(data_task, '$[1]')) AS UNSIGNED) DESC LIMIT " + limit;
            AlyraResultSet rs = AlyraManager.executeQuery(sql);
            while (rs.next()) {
                int pid = rs.getInt("id");
                long dbLast = 0L;
                try {
                    Object v = rs.getObject("last_time");
                    if (v instanceof Number) {
                        dbLast = ((Number) v).longValue();
                    } else {
                        String s = rs.getString("last_time");
                        if (s != null && !s.isEmpty()) {
                            s = s.replaceAll("[^0-9-]", "");
                            if (!s.isEmpty()) dbLast = Long.parseLong(s);
                        }
                    }
                } catch (Exception ignored) {}

                if (dbLast > 0 && dbLast < 10_000_000_000L) dbLast *= 1000L;
                String name = rs.getString("name");
                int head = rs.getInt("head");
                int gender = 0; try { gender = rs.getInt("gender"); } catch (Exception ignored) {}
                int body = (gender == 1) ? 59 : 57;
                int leg = (gender == 1) ? 60 : 58;
                short[] parts = TopAppearanceCache.getAppearance(pid, (short) head, (short) body, (short) leg);
                list.add(new TopRowService(pid, name, parts[0], parts[1], parts[2], dbLast));
            }
        } catch (Exception e) {
            Logger.error("TopNhiemVuService.queryTop error: " + e);
        }
        return list;
    }

    public void showTop(Player viewer) {
        if (viewer == null) return;
        Message msg = null;
        try {
            List<TopRowService> list = queryTop(100);
            if (list.isEmpty()) {
                long lt = (viewer.playerTask != null && viewer.playerTask.taskMain != null) ? viewer.playerTask.taskMain.lastTime : 0L;
                if (lt > 0 && lt < 10_000_000_000L) lt *= 1000L;
                list.add(new TopRowService((int) viewer.id, viewer.name, viewer.getHead(), viewer.getBody(), viewer.getLeg(), lt));
            }
            viewer.idMark.setMenuType(1);
            msg = new Message(-96);
            msg.writer().writeByte(0);
            msg.writer().writeUTF("Top 100");
            msg.writer().writeByte(list.size());

            int rank = 1;
            for (TopRowService r : list) {
                msg.writer().writeInt(rank);
                msg.writer().writeInt(r.id);
                msg.writer().writeShort((short) r.head);
                if (viewer.getSession().version > 214) msg.writer().writeShort(-1);
                msg.writer().writeShort((short) r.body);
                msg.writer().writeShort((short) r.leg);
                msg.writer().writeUTF(r.name);
                msg.writer().writeUTF(relativeTimeShort(r.lastTime));
                msg.writer().writeUTF("...");
                rank++;
            }
            viewer.sendMessage(msg);
        } catch (IOException e) {
            Logger.error("TopNhiemVuService.showTop error: " + e);
        } finally {
            if (msg != null) msg.cleanup();
        }
    }

    private String relativeTimeShort(long last) {
        if (last <= 0) return "vừa xong";

        long ms = System.currentTimeMillis() - last;
        if (ms < 0) ms = 0;

        long minutes = ms / 60_000L;
        long hours = ms / 3_600_000L;
        long days = ms / 86_400_000L;

        if (days >= 30) {
            long months = days / 30;
            return months + " tháng trước";
        }
        if (days > 0) return days + "n trước";
        if (hours > 0) return hours + "g trước";
        if (minutes > 0) return minutes + "p trước";
        return "vừa xong";
    }
}
