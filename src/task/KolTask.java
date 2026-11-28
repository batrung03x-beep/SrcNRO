package task;

/*
 * @Author: Ngô Quốc Linh-BriarDev (edited for KOL task feature)
 */

public class KolTask {

    public int missionId;

    public String name;

    public String description;

    public int count;

    public int maxCount;

    public boolean claimed;

    public KolTask() {
        missionId = -1;
        name = null;
        description = null;
        count = -1;
        maxCount = -1;
        claimed = false;
    }

    public boolean isDone() {
        return count >= maxCount;
    }

    public int getPercent() {
        if (maxCount <= 0) {
            return 0;
        }
        if (count >= maxCount) {
            return 100;
        }
        return (int) ((long) count * 100 / maxCount);
    }
}


