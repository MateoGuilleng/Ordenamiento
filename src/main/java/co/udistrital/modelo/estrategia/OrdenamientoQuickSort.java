package co.udistrital.modelo.estrategia;

import co.udistrital.modelo.ListaEnlazadaSimple;
import co.udistrital.modelo.Nodo;
import java.util.Comparator;

/**
 * Quick Sort con pivote mediana-de-tres y particion con dos punteros (Hoare-style).
 *
 * Seleccion del pivote:
 *   Se comparan el primer, el del medio y el ultimo elemento del subarreglo.
 *   El que queda en el medio en valor es el pivote; se coloca en la penultima posicion.
 *
 * Particion:
 *   fromLeft  avanza de izquierda a derecha buscando el primer elemento >= pivote.
 *   fromRight retrocede de derecha a izquierda buscando el primer elemento <= pivote.
 *   Se intercambian mientras fromLeft < fromRight.
 *   Cuando se cruzan, el pivote se intercambia con fromLeft para quedar en su posicion final.
 *
 * Complejidad: O(n log n) promedio, O(n^2) peor caso.
 */
public class OrdenamientoQuickSort<T> implements EstrategiaOrdenamiento<T> {

    private long iteraciones;
    private Comparator<T> comp;

    @Override
    public long ordenar(ListaEnlazadaSimple<T> lista, Comparator<T> comparador) {
        if (lista.getTamanno() < 2) return 0;
        this.iteraciones = 0;
        this.comp = comparador;

        // Copiar a array para acceso por indice
        int n = lista.getTamanno();
        @SuppressWarnings("unchecked")
        T[] arr = (T[]) new Object[n];
        Nodo<T> cur = lista.getCabeza();
        for (int i = 0; i < n; i++) { arr[i] = cur.getDato(); cur = cur.getSiguiente(); }

        quickSort(arr, 0, n - 1);

        // Escribir de vuelta a la lista
        cur = lista.getCabeza();
        for (int i = 0; i < n; i++) { cur.setDato(arr[i]); cur = cur.getSiguiente(); }

        return iteraciones;
    }

    private void quickSort(T[] a, int l, int r) {
        if (r - l < 1) return;

        // Mediana de tres: ordenar a[l], a[mid], a[r] y colocar pivote en a[r] (ultima posicion)
        int mid = (l + r) / 2;
        ordenarTres(a, l, mid, r);
        if (r - l == 2) return; // solo 3 elementos, ya ordenados por ordenarTres

        T pivote = a[mid];
        // Mover pivote a la ultima posicion
        swap(a, mid, r);
        int pivIdx = r;

        // Particion con dos punteros: barren todo excepto la ultima posicion (pivote)
        int fl = l;
        int fr = r - 1;

        while (true) {
            iteraciones++;
            while (fl <= fr && comp.compare(a[fl], pivote) < 0) { fl++; iteraciones++; }
            while (fr >= fl && comp.compare(a[fr], pivote) > 0) { fr--; iteraciones++; }
            if (fl >= fr) break;
            swap(a, fl, fr);
            fl++;
            fr--;
        }

        // Colocar pivote en su posicion final
        swap(a, fl, pivIdx);
        int pi = fl;

        quickSort(a, l, pi - 1);
        quickSort(a, pi + 1, r);
    }

    /** Ordena a[l], a[m], a[r] en su lugar (menor, medio, mayor) */
    private void ordenarTres(T[] a, int l, int m, int r) {
        if (comp.compare(a[l], a[m]) > 0) swap(a, l, m);
        if (comp.compare(a[l], a[r]) > 0) swap(a, l, r);
        if (comp.compare(a[m], a[r]) > 0) swap(a, m, r);
    }

    private void swap(T[] a, int i, int j) {
        T t = a[i]; a[i] = a[j]; a[j] = t;
    }
}
