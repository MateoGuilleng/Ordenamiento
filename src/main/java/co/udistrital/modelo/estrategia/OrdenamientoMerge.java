package co.udistrital.modelo.estrategia;

import co.udistrital.modelo.ListaEnlazadaSimple;
import co.udistrital.modelo.Nodo;
import java.util.Comparator;

/**
 * Merge Sort: divide y vencerás, re-enlaza nodos sin intercambiar datos.
 * Complejidad: O(n log n) en todos los casos.
 */
public class OrdenamientoMerge<T> implements EstrategiaOrdenamiento<T> {

    private long iteraciones;
    private Comparator<T> comparador;

    @Override
    public long ordenar(ListaEnlazadaSimple<T> lista, Comparator<T> comp) {
        if (lista.getTamanno() < 2) return 0;
        this.iteraciones = 0;
        this.comparador = comp;

        Nodo<T> nuevaCabeza = mergeSortRecursivo(lista.getCabeza());
        lista.setCabeza(nuevaCabeza);
        return iteraciones;
    }

    private Nodo<T> mergeSortRecursivo(Nodo<T> cabeza) {
        if (cabeza == null || cabeza.getSiguiente() == null) return cabeza;

        Nodo<T> medio = encontrarMedio(cabeza);
        Nodo<T> segundaMitad = medio.getSiguiente();
        medio.setSiguiente(null);

        Nodo<T> izquierda = mergeSortRecursivo(cabeza);
        Nodo<T> derecha = mergeSortRecursivo(segundaMitad);

        return fusionar(izquierda, derecha);
    }

    private Nodo<T> encontrarMedio(Nodo<T> cabeza) {
        Nodo<T> lento = cabeza;
        Nodo<T> rapido = cabeza.getSiguiente();
        while (rapido != null && rapido.getSiguiente() != null) {
            lento = lento.getSiguiente();
            rapido = rapido.getSiguiente().getSiguiente();
        }
        return lento;
    }

    private Nodo<T> fusionar(Nodo<T> izquierda, Nodo<T> derecha) {
        if (izquierda == null) return derecha;
        if (derecha == null) return izquierda;

        iteraciones++;
        if (comparador.compare(izquierda.getDato(), derecha.getDato()) <= 0) {
            izquierda.setSiguiente(fusionar(izquierda.getSiguiente(), derecha));
            return izquierda;
        } else {
            derecha.setSiguiente(fusionar(izquierda, derecha.getSiguiente()));
            return derecha;
        }
    }
}
