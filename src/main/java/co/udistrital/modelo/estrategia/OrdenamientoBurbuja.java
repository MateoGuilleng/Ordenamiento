/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.udistrital.modelo.estrategia;

import java.util.Comparator;
import java.util.Objects;

import co.udistrital.modelo.ListaEnlazadaSimple;
import co.udistrital.modelo.Nodo;

/**
 * Implementación de la {@link EstrategiaOrdenamiento} utilizando el algoritmo
 * Burbuja (Bubble Sort). Este algoritmo itera repetidamente sobre la lista,
 * comparando elementos adyacentes e intercambiándolos si están en el orden
 * incorrecto. Es simple pero ineficiente para grandes listas.
 *
 * <p>
 * <b>Nota Importante:</b> Esta implementación específica intercambia los
 * <strong>datos</strong>
 * contenidos en los nodos, no los nodos en sí. Por lo tanto, requiere que la
 * clase {@link Nodo} posea un método {@code setDato(T)}.</p>
 *
 * <p>
 * Complejidad Temporal: O(n^2) en peor y caso promedio, O(n) en mejor caso (ya
 * ordenada).</p>
 * <p>
 * Complejidad Espacial: O(1).</p>
 *
 * @param <T> El tipo de elementos en la lista, debe ser {@link Comparable}.
 * @author devapps
 * @version 1.1
 */
public class OrdenamientoBurbuja<T extends Comparable<T>> implements EstrategiaOrdenamiento<T> {

    @Override
    public long ordenar(ListaEnlazadaSimple<T> lista) {
        return ordenar(lista, Comparator.naturalOrder());
    }

    @Override
    public long ordenar(ListaEnlazadaSimple<T> lista, Comparator<T> comparador) {
        Objects.requireNonNull(lista, "La lista a ordenar no puede ser null.");
        int n = lista.getTamanno();
        if (n <= 1) return 0;

        long iteraciones = 0;
        boolean intercambiado;
        Nodo<T> cabezaActual = lista.getCabeza();

        for (int i = 0; i < n - 1; i++) {
            Nodo<T> actual   = cabezaActual;
            Nodo<T> siguiente = actual.getSiguiente();
            intercambiado = false;

            for (int j = 0; j < n - i - 1; j++) {
                if (actual == null || siguiente == null) break;
                iteraciones++;
                if (comparador.compare(actual.getDato(), siguiente.getDato()) > 0) {
                    T temp = actual.getDato();
                    actual.setDato(siguiente.getDato());
                    siguiente.setDato(temp);
                    intercambiado = true;
                }
                actual   = siguiente;
                siguiente = actual.getSiguiente();
            }

            if (!intercambiado) break;
        }

        lista.setCabeza(cabezaActual);
        return iteraciones;
    }
}
