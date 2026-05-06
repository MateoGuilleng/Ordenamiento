package co.udistrital.modelo.estrategia;

import java.util.Comparator;
import java.util.Objects;

import co.udistrital.modelo.ListaEnlazadaSimple;
import co.udistrital.modelo.Nodo;

/**
 * Implementación de la {@link EstrategiaOrdenamiento} utilizando el algoritmo
 * de Inserción (Insertion Sort). Este algoritmo construye la lista ordenada
 * final un elemento a la vez, tomando elementos de la lista de entrada y
 * colocándolos en su posición correcta dentro de una sublista ya ordenada. Es
 * eficiente para listas pequeñas o casi ordenadas.
 *
 * <p>
 * Esta implementación modifica los enlaces {@code siguiente} de los
 * {@link Nodo}s para reordenar la lista.</p>
 *
 * <p>
 * Complejidad Temporal: O(n^2) en peor y caso promedio, O(n) en mejor caso (ya
 * ordenada).</p>
 * <p>
 * Complejidad Espacial: O(1) (ordenación in situ).</p>
 *
 * @param <T> El tipo de elementos en la lista, debe ser {@link Comparable}.
 * @author devapps
 * @version 1.1
 */
public class OrdenamientoInsercion<T extends Comparable<T>> implements EstrategiaOrdenamiento<T> {

    private Nodo<T> cabezaOrdenada;

    @Override
    public long ordenar(ListaEnlazadaSimple<T> lista) {
        return ordenar(lista, Comparator.naturalOrder());
    }

    @Override
    public long ordenar(ListaEnlazadaSimple<T> lista, Comparator<T> comparador) {
        Objects.requireNonNull(lista, "La lista a ordenar no puede ser null.");
        if (lista.getTamanno() <= 1) return 0;

        long iteraciones = 0;
        Nodo<T> actualOriginal = lista.getCabeza();
        this.cabezaOrdenada = null;

        while (actualOriginal != null) {
            Nodo<T> siguienteOriginal = actualOriginal.getSiguiente();
            iteraciones += insertarEnOrden(actualOriginal, comparador);
            actualOriginal = siguienteOriginal;
        }

        lista.setCabeza(this.cabezaOrdenada);
        return iteraciones;
    }

    private long insertarEnOrden(Nodo<T> nodoAInsertar, Comparator<T> comparador) {
        long iteraciones = 0;
        if (this.cabezaOrdenada == null
                || comparador.compare(this.cabezaOrdenada.getDato(), nodoAInsertar.getDato()) >= 0) {
            nodoAInsertar.setSiguiente(this.cabezaOrdenada);
            this.cabezaOrdenada = nodoAInsertar;
            iteraciones++;
        } else {
            Nodo<T> actual = this.cabezaOrdenada;
            while (actual.getSiguiente() != null
                    && comparador.compare(actual.getSiguiente().getDato(), nodoAInsertar.getDato()) < 0) {
                actual = actual.getSiguiente();
                iteraciones++;
            }
            iteraciones++;
            nodoAInsertar.setSiguiente(actual.getSiguiente());
            actual.setSiguiente(nodoAInsertar);
        }
        return iteraciones;
    }
}
