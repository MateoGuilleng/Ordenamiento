package co.udistrital.modelo;

import java.util.Comparator;

public class Hampon implements Comparable<Hampon> {

    private String nombre;
    private int edad;
    private double dineroRobado;

    // Comparators para los distintos criterios de ordenamiento
    public static final Comparator<Hampon> POR_DINERO = Comparator.comparingDouble(Hampon::getDineroRobado);
    public static final Comparator<Hampon> POR_EDAD = Comparator.comparingInt(Hampon::getEdad);

    public Hampon(String nombre, int edad, double dineroRobado) {
        this.nombre = nombre;
        this.edad = edad;
        this.dineroRobado = dineroRobado;
    }

    public String getNombre() {
        return nombre;
    }

    public int getEdad() {
        return edad;
    }

    public double getDineroRobado() {
        return dineroRobado;
    }

    /**
     * Orden natural: por dinero robado (menor a mayor)
     */
    @Override
    public int compareTo(Hampon otro) {
        return POR_DINERO.compare(this, otro);
    }

    @Override
    public String toString() {
        return String.format("%s | %da | $%d", nombre, edad, (int) dineroRobado);
    }
}
