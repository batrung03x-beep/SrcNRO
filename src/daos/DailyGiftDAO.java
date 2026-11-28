/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package daos;

/**
 *
 * @author ADMIN PC
 */
public class DailyGiftDAO {

    public byte id;
    public boolean daNhan;

    public DailyGiftDAO() {
        id = -1;
        daNhan = false;
    }

    @Override
    public String toString() {
        final String n = "\"";
        return "{" + n + "id" + n + ":" + n + id + n + "," + n + "daNhan" + n + ":" + n + daNhan + n + "}";
    }
}
