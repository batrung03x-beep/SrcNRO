/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package managers;

/**
 *
 * @author ADMIN PC
 * @param <E>
 */
public interface IManager <E> {

    void add(E e);

    void remove(E e);

    E findByID(int id);
}
