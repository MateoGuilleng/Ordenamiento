/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.udistrital.modelo.estrategia;
import co.udistrital.modelo.ListaEnlazadaSimple;
import java.util.Comparator;

public interface EstrategiaOrdenamiento<T> {
    // Retorna iteraciones realizadas
    long ordenar(ListaEnlazadaSimple<T> lista, Comparator<T> comparador);
}