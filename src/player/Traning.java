package player;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */


import lombok.Getter;
import lombok.Setter;

public class Traning {

    @Setter
    @Getter
    private int top;

    @Setter
    @Getter
    public int topWhis;

    @Setter
    @Getter
    private int time;

    @Setter
    @Getter
    private long lastTime;

    @Setter
    @Getter
    private int lastTop;

    @Setter
    @Getter
    private long lastRewardTime;

}
