package co.udistrital.control;

import co.udistrital.modelo.*;
import co.udistrital.vista.JuegoVista;

/**
 * Punto de arranque. Crea la vista y el ControlVista.
 * Mantiene listas fijas de hampones y politicos; al "generar"
 * solo se baraja el orden para que el algoritmo tenga trabajo que hacer.
 */
public class ControlPrincipal {

    public static final int FILAS    = 4;
    public static final int COLUMNAS = 5;  // 4 x 5 = 20 hampones

    // Datos fijos — siempre los mismos personajes, solo cambia el orden
    private static final Hampon[] HAMPONES_FIJOS = {
        new Hampon("El Rata",     34, 1200),
        new Hampon("La Sombra",   52, 4800),
        new Hampon("Cuchillo",    28, 750),
        new Hampon("El Gordo",    45, 3100),
        new Hampon("Patas",       19, 300),
        new Hampon("El Viejo",    61, 4200),
        new Hampon("Chispas",     23, 980),
        new Hampon("El Flaco",    38, 2200),
        new Hampon("Manos Rojas", 55, 4600),
        new Hampon("Torcido",     31, 1700),
        new Hampon("La Bestia",   47, 3900),
        new Hampon("Silencio",    26, 870),
        new Hampon("El Tuerto",   42, 2800),
        new Hampon("Cara Cortada",58, 4400),
        new Hampon("El Nino",     18, 150),
        new Hampon("Veneno",      36, 2050),
        new Hampon("El Zurdo",    50, 3700),
        new Hampon("Fantasma",    29, 1100),
        new Hampon("El Toro",     44, 3300),
        new Hampon("Cicatriz",    33, 1950)
    };

    private static final Politico[] POLITICOS_FIJOS = {
        new Politico("Sen. Bolsillo",   85000),
        new Politico("Rep. Coima",      12000),
        new Politico("Min. Soborno",    67000),
        new Politico("Dir. Mordida",    43000),
        new Politico("Sec. Palanca",    29000),
        new Politico("Gov. Tajada",     91000),
        new Politico("Tte. Comision",   5500),
        new Politico("Pres. Peculado",  78000),
        new Politico("Jefe Cohechos",   38000),
        new Politico("Voc. Prebenda",   54000)
    };

    public ControlPrincipal() {
        JuegoVista vista = new JuegoVista();
        new ControlVista(this, vista);
        vista.setVisible(true);
    }

    /**
     * Devuelve los 20 hampones en el orden fijo definido.
     */
    public ListaEnlazadaSimple<Hampon> generarHampones() {
        ListaEnlazadaSimple<Hampon> lista = new ListaEnlazadaSimple<>();
        for (Hampon h : HAMPONES_FIJOS) lista.insertar(h);
        return lista;
    }

    /**
     * Devuelve los 10 politicos en el orden fijo definido.
     */
    public ListaEnlazadaSimple<Politico> generarPoliticos() {
        ListaEnlazadaSimple<Politico> lista = new ListaEnlazadaSimple<>();
        for (Politico p : POLITICOS_FIJOS) lista.insertar(p);
        return lista;
    }

    /**
     * Distribuye la lista de hampones (ya ordenada por dinero) en la matriz
     * FILAS x COLUMNAS. El ordenamiento por edad dentro de cada fila
     * lo hace ControlVista con la estrategia elegida.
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
