package co.udistrital.modelo.estrategia;

import co.udistrital.modelo.ListaEnlazadaSimple;
import co.udistrital.modelo.Nodo;
import java.util.Comparator;

/**
 * Quick Sort: usa el último nodo como pivote e intercambia datos.
 * Complejidad: O(n log n) promedio, O(n^2) peor caso.
 */
public class OrdenamientoQuickSort<T> implements EstrategiaOrdenamiento<T> {

    private long iteraciones;
    private Comparator<T> comparador;

    @Override
    public long ordenar(ListaEnlazadaSimple<T> lista, Comparator<T> comp) {
        if (lista.getTamanno() < 2) return 0;
        this.iteraciones = 0;
        this.comparador = comp;

        Nodo<T> cola = encontrarCola(lista.getCabeza());
        quickSortRecursivo(lista.getCabeza(), cola);
        // Intercambio de datos: la cabeza estructural no cambia
        lista.setCabeza(lista.getCabeza());
        return iteraciones;
    }

    private Nodo<T> encontrarCola(Nodo<T> nodo) {
        while (nodo != null && nodo.getSiguiente() != null) nodo = nodo.getSiguiente();
        return nodo;
    }

    private void quickSortRecursivo(Nodo<T> cabeza, Nodo<T> cola) {
        if (cabeza == null || cola == null || cabeza == cola || cabeza == cola.getSiguiente()) return;

        Nodo<T>[] resultado = particionar(cabeza, cola);
        Nodo<T> pivote = resultado[0];
        Nodo<T> antesPivote = resultado[1];

        if (antesPivote != null && pivote != cabeza) {
            quickSortRecursivo(cabeza, antesPivote);
        }
        if (pivote != null && pivote != cola) {
            quickSortRecursivo(pivote.getSiguiente(), cola);
        }
    }

    @SuppressWarnings("unchecked")
    private Nodo<T>[] particionar(Nodo<T> cabeza, Nodo<T> cola) {
        T valorPivote = cola.getDato();
        Nodo<T> i = null;
        Nodo<T> actual = cabeza;

        while (actual != cola) {
            iteraciones++;
            if (comparador.compare(actual.getDato(), valorPivote) < 0) {
                i = (i == null) ? cabeza : i.getSiguiente();
                T temp = actual.getDato();
                actual.setDato(i.getDato());
                i.setDato(temp);
            }
            actual = actual.getSiguiente();
        }

        i = (i == null) ? cabeza : i.getSiguiente();
        T temp = cola.getDato();
        cola.setDato(i.getDato());
        i.setDato(temp);

        // Encontrar nodo antes de i
        Nodo<T> antesPivote = null;
        if (i != cabeza) {
            Nodo<T> buscador = cabeza;
            while (buscador != null && buscador.getSiguiente() != i) buscador = buscador.getSiguiente();
            antesPivote = buscador;
        }

        Nodo<T>[] res = (Nodo<T>[]) new Nodo<?>[2];
        res[0] = i;
        res[1] = antesPivote;
        return res;
    }
}
