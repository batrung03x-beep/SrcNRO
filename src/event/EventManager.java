
package event;

import static consts.ConstEvent.SU_KIEN_HALLOWEEN;
import server.Manager;

/*
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */
public class EventManager {
    private static EventManager instance;

    public static EventManager gI() {
        if (instance == null) {
            instance = new EventManager();
        }
        return instance;
    }
    
    public void init()
    {
        if(Manager.EVENT_SEVER==SU_KIEN_HALLOWEEN){
            new Halloween().init();
        }
    }
}
