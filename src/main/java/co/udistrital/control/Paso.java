package co.udistrital.control;

import co.udistrital.modelo.Hampon;

/**
 * Snapshot inmutable de un paso del algoritmo de ordenamiento.
 * Puede representar un paso de lista lineal (hampones o políticos)
 * o el estado final de matriz del auditorio.
 */
public class Paso {
    public final String[]  etiquetas;     // texto de cada celda (línea 1)
    public final String[]  subetiquetas;  // texto secundario de cada celda (línea 2), puede ser null
    public final int[]     activos;       // celdas comparándose (amarillo)
    public final int[]     intercambiados;// celdas que se intercambian (rojo)
    public final int[]     fijos;         // celdas ya en posición final (verde)
    public final String    descripcion;
    public final boolean   esFase2;       // marca el primer paso de ordenamiento por edad

    // Para el paso final de auditorio
    public final Hampon[]  hampones;      // null si no es paso de auditorio
    public final int       filas;
    public final int       columnas;

    /** Constructor para pasos de lista lineal */
    public Paso(String[] etiquetas, String[] subetiquetas,
                int[] activos, int[] intercambiados, int[] fijos, String descripcion) {
        this(etiquetas, subetiquetas, activos, intercambiados, fijos, descripcion, false);
    }

    /** Constructor para pasos de lista lineal con marcador de fase */
    public Paso(String[] etiquetas, String[] subetiquetas,
                int[] activos, int[] intercambiados, int[] fijos, String descripcion, boolean esFase2) {
        this.etiquetas      = etiquetas.clone();
        this.subetiquetas   = subetiquetas != null ? subetiquetas.clone() : null;
        this.activos        = activos;
        this.intercambiados = intercambiados;
        this.fijos          = fijos;
        this.descripcion    = descripcion;
        this.esFase2        = esFase2;
        this.hampones       = null;
        this.filas          = 0;
        this.columnas       = 0;
    }

    /** Constructor para el paso final de auditorio (matriz) */
    public Paso(Hampon[] hampones, int filas, int columnas, String descripcion) {
        this.hampones       = hampones.clone();
        this.filas          = filas;
        this.columnas       = columnas;
        this.descripcion    = descripcion;
        this.esFase2        = false;
        this.etiquetas      = null;
        this.subetiquetas   = null;
        this.activos        = null;
        this.intercambiados = null;
        this.fijos          = null;
    }

    public boolean esAuditorio() { return hampones != null; }
}
