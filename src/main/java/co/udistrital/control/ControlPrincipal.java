package co.udistrital.control;

import co.udistrital.modelo.*;
import co.udistrital.modelo.estrategia.*;
import co.udistrital.vista.JuegoVista;

import java.util.Random;

/**
 * Punto de arranque. Crea la vista y el ControlVista.
 * También centraliza la generación de datos y la lógica del auditorio.
 */
public class ControlPrincipal {

    public static final int FILAS    = 5;
    public static final int COLUMNAS = 5;

    public ControlPrincipal() {
        JuegoVista vista = new JuegoVista();
        new ControlVista(this, vista);
        vista.setVisible(true);
    }

    // Genera una lista nueva de hampones con datos aleatorios
    public ListaEnlazadaSimple<Hampon> generarHampones() {
        Random r = new Random();
        ListaEnlazadaSimple<Hampon> lista = new ListaEnlazadaSimple<>();
        for (int i = 0; i < FILAS * COLUMNAS; i++)
            lista.insertar(new Hampon("H" + (i + 1), r.nextInt(50) + 18, r.nextInt(5000) + 100));
        return lista;
    }

    // Genera una lista nueva de politicos con datos aleatorios
    public ListaEnlazadaSimple<Politico> generarPoliticos() {
        Random r = new Random();
        ListaEnlazadaSimple<Politico> lista = new ListaEnlazadaSimple<>();
        for (int i = 0; i < 10; i++)
            lista.insertar(new Politico("Pol" + (i + 1), r.nextInt(100000) + 1000));
        return lista;
    }

    /**
     * Distribuye la lista de hampones (ya ordenada por dinero) en la matriz
     * FILAS x COLUMNAS. El ordenamiento por edad dentro de cada fila
     * lo hace ControlVista con la estrategia elegida por el usuario.
     */
    public Hampon[][] construirAuditorio(ListaEnlazadaSimple<Hampon> lista) {
        Hampon[][] matriz = new Hampon[FILAS][COLUMNAS];
        Nodo<Hampon> nodo = lista.getCabeza();
        for (int f = 0; f < FILAS; f++)
            for (int c = 0; c < COLUMNAS; c++) {
                matriz[f][c] = nodo.getDato();
                nodo = nodo.getSiguiente();
            }
        return matriz;
    }
}
