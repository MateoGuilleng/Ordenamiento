/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.udistrital.modelo;

public class Hampon {
    private String nombre;
    private int edad;
    private double dineroRobado;

    public Hampon(String nombre, int edad, double dineroRobado) {
        this.nombre = nombre;
        this.edad = edad;
        this.dineroRobado = dineroRobado;
    }

    public String getNombre() { return nombre; }
    public int getEdad() { return edad; }
    public double getDineroRobado() { return dineroRobado; }

    @Override
    public String toString() {
        return String.format("E:%d | $%s", edad, (int)dineroRobado);
    }
}