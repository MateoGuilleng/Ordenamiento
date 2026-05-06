package co.udistrital.modelo.estrategia;

import co.udistrital.modelo.ListaEnlazadaSimple;
import java.util.Comparator;

/**
 * Contrato para las estrategias de ordenamiento sobre una ListaEnlazadaSimple.
 * Ambos metodos retornan el numero de iteraciones realizadas.
 */
public interface EstrategiaOrdenamiento<T> {

    /** Ordena usando el orden natural de T. Retorna el numero de iteraciones. */
    long ordenar(ListaEnlazadaSimple<T> lista);

    /** Ordena usando el Comparator dado. Retorna el numero de iteraciones. */
    long ordenar(ListaEnlazadaSimple<T> lista, Comparator<T> comparador);
}
