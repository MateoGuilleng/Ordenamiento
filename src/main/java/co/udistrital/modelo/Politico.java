/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.udistrital.modelo;

public class Politico {
    private String nombre;
    private double sobornoPretendido;

    public Politico(String nombre, double sobornoPretendido) {
        this.nombre = nombre;
        this.sobornoPretendido = sobornoPretendido;
    }

    public String getNombre() { return nombre; }
    public double getSobornoPretendido() { return sobornoPretendido; }

    @Override
    public String toString() {
        return String.format("%s ($%d)", nombre, (int)sobornoPretendido);
    }
}