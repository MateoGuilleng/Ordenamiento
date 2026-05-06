package co.udistrital.modelo.estrategia;

import co.udistrital.modelo.ListaEnlazadaSimple;
import co.udistrital.modelo.Nodo;
import java.util.Comparator;
import java.util.Objects;

public class OrdenamientoMerge<T extends Comparable<T>> implements EstrategiaOrdenamiento<T> {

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
        lista.setCabeza(mergeSortRecursivo(lista.getCabeza()));
        return iteraciones;
    }

    private Nodo<T> mergeSortRecursivo(Nodo<T> cabeza) {
        if (cabeza == null || cabeza.getSiguiente() == null) return cabeza;
        Nodo<T> medio        = encontrarMedio(cabeza);
        Nodo<T> segundaMitad = medio.getSiguiente();
        medio.setSiguiente(null);
        return fusionar(mergeSortRecursivo(cabeza), mergeSortRecursivo(segundaMitad));
    }

    private Nodo<T> encontrarMedio(Nodo<T> cabeza) {
        Nodo<T> lento  = cabeza;
        Nodo<T> rapido = cabeza.getSiguiente();
        while (rapido != null && rapido.getSiguiente() != null) {
            lento  = lento.getSiguiente();
            rapido = rapido.getSiguiente().getSiguiente();
        }
        return lento;
    }

    private Nodo<T> fusionar(Nodo<T> izquierda, Nodo<T> derecha) {
        if (izquierda == null) return derecha;
        if (derecha   == null) return izquierda;
        iteraciones++;
        if (comp.compare(izquierda.getDato(), derecha.getDato()) <= 0) {
            izquierda.setSiguiente(fusionar(izquierda.getSiguiente(), derecha));
            return izquierda;
        } else {
            derecha.setSiguiente(fusionar(izquierda, derecha.getSiguiente()));
            return derecha;
        }
    }
}
