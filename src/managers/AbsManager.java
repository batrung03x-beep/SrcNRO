/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package managers;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ADMIN PC
 * @param <E>
 */
public abstract class AbsManager<E> implements IManager<E> {

    protected List<E> list = new ArrayList<>();

    public void add(E e) {
        list.add(e);
    }

    public void remove(E e) {
        list.remove(e);
    }

    public abstract E findByID(int id);

    public List<E> getList() {
        return list;
    }
}