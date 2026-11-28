/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bot;

import java.util.ArrayList;
import java.util.List;
import server.Maintenance;

/**
 *
 * @author Administrator
 */
public class BotManager implements Runnable {

    public static BotManager i;
    
    public List<Bot> bot =  new ArrayList<>();
    
    
    public static BotManager gI(){
        if(i == null){
            i = new BotManager();
        }
        return i;
    }
    
    public void addBot(Bot bot) {
        synchronized (this.bot) {
            this.bot.add(bot);
        }
    }
    
    public void removeBot(Bot bot) {
        synchronized (this.bot) {
            this.bot.remove(bot);
        }
    }
    
    public int getBotCount() {
        synchronized (this.bot) {
            return this.bot.size();
        }
    }
    
    public List<Bot> getBotCopy() {
        synchronized (this.bot) {
            return new ArrayList<>(this.bot);
        }
    }
    
    @Override
    public void run() {
        while (!Maintenance.isRunning) {
            try {
                long st = System.currentTimeMillis();
                List<Bot> botCopy;
                synchronized (this.bot) {
                    botCopy = new ArrayList<>(this.bot);
                }
                for (Bot bot : botCopy) {
                    bot.update();
                }
                long elapsed = System.currentTimeMillis() - st;
                long delay = Math.max(10, 150 - elapsed);
                Thread.sleep(delay);
            } catch (Exception ignored) {
            }
        }
    }
}