package player;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */
import org.json.simple.JSONArray;
import org.json.simple.JSONValue;
import utils.Util;

public class ItemEvent {

    // Persisted as (remaining, lastReset) pairs. Append new types at the end.
    private enum Drop {
        TAT_VO_GIANG_SINH, HOA_HONG, BINH_NUOC, BANH_QUY, KEO_NGUOI_TUYET,
        CA_TUYET, CHUONG_DONG, KEO_DUONG, MANH_VO
    }

    private final int[] remaining = new int[Drop.values().length];
    private final long[] lastReset = new long[Drop.values().length];
    public Player player;

    public ItemEvent(Player player) {
        this.player = player;
    }

    private synchronized boolean take(Drop drop, int maxCount) {
        if (maxCount <= 0) {
            return false;
        }
        int index = drop.ordinal();
        if (Util.isAfterMidnight(lastReset[index])) {
            remaining[index] = maxCount;
            lastReset[index] = System.currentTimeMillis();
        }
        if (remaining[index] <= 0) {
            return false;
        }
        remaining[index]--;
        return true;
    }

    public synchronized String toJson() {
        JSONArray result = new JSONArray();
        for (int i = 0; i < remaining.length; i++) {
            result.add(remaining[i]);
            result.add(lastReset[i]);
        }
        return result.toJSONString();
    }

    public synchronized void loadJson(String json) {
        Object parsed = json == null ? null : JSONValue.parse(json);
        JSONArray data = parsed instanceof JSONArray array ? array : new JSONArray();
        for (int i = 0; i < remaining.length; i++) {
            remaining[i] = 0;
            lastReset[i] = 0;
            int offset = i * 2;
            if (offset + 1 < data.size()) {
                try {
                    int count = Integer.parseInt(String.valueOf(data.get(offset)));
                    long timestamp = Long.parseLong(String.valueOf(data.get(offset + 1)));
                    remaining[i] = Math.max(0, count);
                    lastReset[i] = Math.max(0L, timestamp);
                } catch (NumberFormatException ignored) {
                    // Older or malformed pairs leave only this drop at its default.
                }
            }
        }
    }

    public boolean canDropTatVoGiangSinh(int maxCount) {
        return take(Drop.TAT_VO_GIANG_SINH, maxCount);
    }

    public boolean canDropHoaHong(int maxCount) {
        return take(Drop.HOA_HONG, maxCount);
    }

    public boolean canDropBinhNuoc(int maxCount) {
        return take(Drop.BINH_NUOC, maxCount);
    }

    public boolean canDropRemainingBanhQuyCount(int maxCount) {
        return take(Drop.BANH_QUY, maxCount);
    }

    public boolean canDropRemainingKeoNguoiTuyetCount(int maxCount) {
        return take(Drop.KEO_NGUOI_TUYET, maxCount);
    }

    public boolean canDropRemainingCaTuyetCount(int maxCount) {
        return take(Drop.CA_TUYET, maxCount);
    }

    public boolean canDropRemainingChuongDongCount(int maxCount) {
        return take(Drop.CHUONG_DONG, maxCount);
    }

    public boolean canDropRemainingKeoDuongCount(int maxCount) {
        return take(Drop.KEO_DUONG, maxCount);
    }

    public boolean canDropManhVo(int maxCount) {
        return take(Drop.MANH_VO, maxCount);
    }
}
