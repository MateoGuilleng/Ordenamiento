/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.udistrital.modelo.estrategia;
import co.udistrital.modelo.*;
import java.util.Comparator;

public class OrdenamientoBurbuja<T> implements EstrategiaOrdenamiento<T> {
    @Override
    public long ordenar(ListaEnlazadaSimple<T> lista, Comparator<T> comparador) {
        if (lista.getTamanno() < 2) return 0;
        long iteraciones = 0;
        boolean huboIntercambio;
        
        do {
            huboIntercambio = false;
            Nodo<T> actual = lista.getCabeza();
            Nodo<T> siguiente = actual.getSiguiente();
            
            while (siguiente != null) {
                iteraciones++;
                if (comparador.compare(actual.getDato(), siguiente.getDato()) > 0) {
                    T temp = actual.getDato();
                    actual.setDato(siguiente.getDato());
                    siguiente.setDato(temp);
                    huboIntercambio = true;
                }
                actual = siguiente;
                siguiente = siguiente.getSiguiente();
            }
        } while (huboIntercambio);
        
        return iteraciones;
    }
}