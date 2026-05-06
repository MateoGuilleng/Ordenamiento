package co.udistrital.modelo;

public class Politico implements Comparable<Politico> {
    private String nombre;
    private double sobornoPretendido;

    public Politico(String nombre, double sobornoPretendido) {
        this.nombre = nombre;
        this.sobornoPretendido = sobornoPretendido;
    }

    public String getNombre()             { return nombre; }
    public double getSobornoPretendido()  { return sobornoPretendido; }

    /** Orden natural: por soborno pretendido (menor a mayor) */
    @Override
    public int compareTo(Politico otro) {
        return Double.compare(this.sobornoPretendido, otro.sobornoPretendido);
    }

    @Override
    public String toString() {
        return String.format("%s ($%d)", nombre, (int) sobornoPretendido);
    }
}