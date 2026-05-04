/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.udistrital.control;
import co.udistrital.modelo.*;
import co.udistrital.modelo.estrategia.*;
import co.udistrital.vista.JuegoVista;
import java.util.Comparator;
import java.util.Random;

public class ControlPrincipal {
    private JuegoVista vista;
    private Random rand = new Random();

    public ControlPrincipal() {
        vista = new JuegoVista();
        vista.btnOrdenar.addActionListener(e -> procesar());
        vista.setVisible(true);
    }

    private void procesar() {
        int seleccion = vista.cbEntidad.getSelectedIndex();
        if (seleccion == 0) ordenarHampones();
        else ordenarPoliticos();
    }

    private void ordenarHampones() {
        ListaEnlazadaSimple<Hampon> lista = new ListaEnlazadaSimple<>();
        for(int i=0; i<20; i++) lista.insertar(new Hampon("H"+i, rand.nextInt(50)+18, rand.nextInt(5000)));

        // Criterio: Menor a mayor Edad, luego Menor a mayor Dinero
        Comparator<Hampon> comp = (h1, h2) -> {
            if (h1.getEdad() != h2.getEdad()) return Integer.compare(h1.getEdad(), h2.getEdad());
            return Double.compare(h1.getDineroRobado(), h2.getDineroRobado());
        };

        EstrategiaOrdenamiento<Hampon> est = obtenerEstrategia();
        long iters = est.ordenar(lista, comp);
        
        // Mostrar como Auditorio (5x4)
        mostrarEnMatriz(lista, iters, 5, 4);
    }

    private void ordenarPoliticos() {
        ListaEnlazadaSimple<Politico> lista = new ListaEnlazadaSimple<>();
        for(int i=0; i<10; i++) lista.insertar(new Politico("Pol"+i, rand.nextInt(100000)));

        Comparator<Politico> comp = (p1, p2) -> Double.compare(p1.getSobornoPretendido(), p2.getSobornoPretendido());

        EstrategiaOrdenamiento<Politico> est = obtenerEstrategia();
        long iters = est.ordenar(lista, comp);
        imprimirListaSimple(lista, iters);
    }

    // Métodos auxiliares para obtener la estrategia de los combos y mostrar resultados...
    private <T> EstrategiaOrdenamiento<T> obtenerEstrategia() {
        int idx = vista.cbAlgoritmo.getSelectedIndex();
        return switch (idx) {
            case 0 -> new OrdenamientoBurbuja<>();
            // case 1 -> new OrdenamientoInsercion<>(); ... etc
            default -> new OrdenamientoBurbuja<>();
        };
    }

    private void mostrarEnMatriz(ListaEnlazadaSimple<Hampon> lista, long iters, int k, int m) {
        StringBuilder sb = new StringBuilder("--- AUDITORIO HAMPONES (Iteraciones: "+iters+") ---\n");
        Nodo<Hampon> actual = lista.getCabeza();
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < m; j++) {
                if (actual != null) {
                    sb.append(String.format("[%s]\t", actual.getDato()));
                    actual = actual.getSiguiente();
                }
            }
            sb.append("\n");
        }
        vista.areaResultado.setText(sb.toString());
    }
    
    private void imprimirListaSimple(ListaEnlazadaSimple<Politico> lista, long iters) {
        StringBuilder sb = new StringBuilder("--- LISTA POLÍTICOS (Iteraciones: "+iters+") ---\n");
        Nodo<Politico> actual = lista.getCabeza();
        while(actual != null) {
            sb.append(actual.getDato()).append("\n");
            actual = actual.getSiguiente();
        }
        vista.areaResultado.setText(sb.toString());
    }
}