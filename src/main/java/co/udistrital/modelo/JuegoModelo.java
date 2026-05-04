/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.udistrital.modelo;

public class JuegoModelo {
    private ListaEnlazadaSimple<Politico> listaPoliticos;

    public JuegoModelo() {
        this.listaPoliticos = new ListaEnlazadaSimple<>();
    }

    public void agregarPolitico(Politico p) {
        listaPoliticos.insertar(p);
    }

    public ListaEnlazadaSimple<Politico> getListaPoliticos() {
        return listaPoliticos;
    }
}