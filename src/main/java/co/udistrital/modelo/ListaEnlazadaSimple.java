/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.udistrital.modelo;

public class ListaEnlazadaSimple<T> {
    private Nodo<T> cabeza;
    private int tamanno;

    public void insertar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (cabeza == null) cabeza = nuevo;
        else {
            Nodo<T> temp = cabeza;
            while (temp.getSiguiente() != null) temp = temp.getSiguiente();
            temp.setSiguiente(nuevo);
        }
        tamanno++;
    }

    public Nodo<T> getCabeza() { return cabeza; }
    public void setCabeza(Nodo<T> cabeza) { this.cabeza = cabeza; }
    public int getTamanno() { return tamanno; }
}