package player;

import lombok.Getter;
import lombok.Setter;

/**
 * @author outcast c-cute hột me 😳
 */
@Setter
@Getter
public class PlayerEvent {
    private volatile int eventPoint;
    private Player player;

    public PlayerEvent(Player player) {
        this.player = player;
    }
    
    public synchronized void addEventPoint(int num) {
        eventPoint += num;
    }
    
    public synchronized void subEventPoint(int num) {
        eventPoint -= num;
    }

    public void update() {
       
    }

}
