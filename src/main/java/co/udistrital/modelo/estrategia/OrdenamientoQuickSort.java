package co.udistrital.modelo.estrategia;

import co.udistrital.modelo.ListaEnlazadaSimple;
import co.udistrital.modelo.Nodo;
import java.util.Comparator;
import java.util.Objects;

public class OrdenamientoQuickSort<T extends Comparable<T>> implements EstrategiaOrdenamiento<T> {

    private Comparator<T> comp;
    private long iteraciones;

    @Override
    public long ordenar(ListaEnlazadaSimple<T> lista) {
        return ordenar(lista, Comparator.naturalOrder());
    }

    @Override
    public long ordenar(ListaEnlazadaSimple<T> lista, Comparator<T> comparador) {
        Objects.requireNonNull(lista, "La lista a ordenar no puede ser null.");
        if (lista.getTamanno() <= 1) return 0;
        this.comp = comparador;
        this.iteraciones = 0;
        Nodo<T> cabeza = lista.getCabeza();
        quickSortRecursivo(cabeza, encontrarCola(cabeza));
        lista.setCabeza(cabeza);
        return iteraciones;
    }

    private Nodo<T> encontrarCola(Nodo<T> nodo) {
        while (nodo != null && nodo.getSiguiente() != null) nodo = nodo.getSiguiente();
        return nodo;
    }

    private void quickSortRecursivo(Nodo<T> cabeza, Nodo<T> cola) {
        if (cabeza == null || cola == null || cabeza == cola || cabeza == cola.getSiguiente()) return;
        Nodo<T>[] res       = particionar(cabeza, cola);
        Nodo<T> pivote      = res[0];
        Nodo<T> antesPivote = res[1];
        if (antesPivote != null && pivote != cabeza) quickSortRecursivo(cabeza, antesPivote);
        if (pivote != null && pivote != cola)         quickSortRecursivo(pivote.getSiguiente(), cola);
    }

    @SuppressWarnings("unchecked")
    private Nodo<T>[] particionar(Nodo<T> cabeza, Nodo<T> cola) {
        T valorPivote = cola.getDato();
        Nodo<T> i     = null;
        Nodo<T> actual = cabeza;

        while (actual != cola) {
            iteraciones++;
            if (comp.compare(actual.getDato(), valorPivote) < 0) {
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

        Nodo<T> antesPivote = null;
        if (i != cabeza) {
            Nodo<T> b = cabeza;
            while (b != null && b.getSiguiente() != i) b = b.getSiguiente();
            antesPivote = b;
        }

        Nodo<T>[] resultado = (Nodo<T>[]) new Nodo<?>[2];
        resultado[0] = i;
        resultado[1] = antesPivote;
        return resultado;
    }
}
