package co.udistrital.modelo.estrategia;

import co.udistrital.modelo.ListaEnlazadaSimple;
import co.udistrital.modelo.Nodo;
import java.util.Comparator;

/**
 * Insertion Sort: construye la lista ordenada un elemento a la vez,
 * re-enlazando nodos (no intercambia datos).
 * Complejidad: O(n^2) peor caso, O(n) mejor caso.
 */
public class OrdenamientoInsercion<T> implements EstrategiaOrdenamiento<T> {

    @Override
    public long ordenar(ListaEnlazadaSimple<T> lista, Comparator<T> comparador) {
        if (lista.getTamanno() < 2) return 0;

        long iteraciones = 0;
        Nodo<T> cabezaOrdenada = null;
        Nodo<T> actualOriginal = lista.getCabeza();

        while (actualOriginal != null) {
            Nodo<T> siguienteOriginal = actualOriginal.getSiguiente();

            // Insertar actualOriginal en la posición correcta de la sublista ordenada
            if (cabezaOrdenada == null ||
                    comparador.compare(cabezaOrdenada.getDato(), actualOriginal.getDato()) >= 0) {
                actualOriginal.setSiguiente(cabezaOrdenada);
                cabezaOrdenada = actualOriginal;
                iteraciones++;
            } else {
                Nodo<T> cursor = cabezaOrdenada;
                while (cursor.getSiguiente() != null &&
                        comparador.compare(cursor.getSiguiente().getDato(), actualOriginal.getDato()) < 0) {
                    cursor = cursor.getSiguiente();
                    iteraciones++;
                }
                iteraciones++;
                actualOriginal.setSiguiente(cursor.getSiguiente());
                cursor.setSiguiente(actualOriginal);
            }

            actualOriginal = siguienteOriginal;
        }

        lista.setCabeza(cabezaOrdenada);
        return iteraciones;
    }
}
