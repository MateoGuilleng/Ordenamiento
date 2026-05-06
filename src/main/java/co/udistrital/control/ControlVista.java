package co.udistrital.control;

import co.udistrital.modelo.*;
import co.udistrital.modelo.estrategia.*;
import co.udistrital.vista.JuegoVista;

/**
 * Conecta la vista con el controlador principal.
 * Flujo:
 *   1. "Generar"  -> genera datos aleatorios y los muestra sin ordenar
 *   2. "Ordenar"  -> aplica el algoritmo y muestra el resultado + iteraciones
 */
public class ControlVista {

    private final ControlPrincipal control;
    private final JuegoVista       vista;

    private ListaEnlazadaSimple<Hampon>   listaHampones;
    private ListaEnlazadaSimple<Politico> listaPoliticos;

    public ControlVista(ControlPrincipal control, JuegoVista vista) {
        this.control = control;
        this.vista   = vista;
        registrarEventos();
    }

    private void registrarEventos() {
        vista.btnOrdenar.addActionListener(e  -> generar());
        vista.btnEjecutar.addActionListener(e -> ejecutar());
        vista.cbEntidad.addActionListener(e   -> resetear());
        vista.cbAlgoritmo.addActionListener(e -> resetear());
    }

    // Paso 1: genera y muestra sin ordenar
    private void generar() {
        int entidad = vista.cbEntidad.getSelectedIndex();
        if (entidad == 0) {
            listaHampones  = control.generarHampones();
            listaPoliticos = null;
            vista.mostrarSinOrdenar(
                "Hampones sin ordenar (" + listaHampones.getTamanno() + " elementos)",
                listaToStrings(listaHampones));
        } else {
            listaPoliticos = control.generarPoliticos();
            listaHampones  = null;
            vista.mostrarSinOrdenar(
                "Politicos sin ordenar (" + listaPoliticos.getTamanno() + " elementos)",
                listaToStrings(listaPoliticos));
        }
        vista.btnEjecutar.setEnabled(true);
    }

    // Paso 2: ordena y muestra resultado + iteraciones
    private void ejecutar() {
        int entidad = vista.cbEntidad.getSelectedIndex();
        int algoIdx = vista.cbAlgoritmo.getSelectedIndex();

        if (entidad == 0 && listaHampones != null) {
            ordenarHampones(algoIdx);
        } else if (entidad == 1 && listaPoliticos != null) {
            ordenarPoliticos(algoIdx);
        }

        vista.btnEjecutar.setEnabled(false);
    }

    private void ordenarHampones(int algoIdx) {
        long totalIteraciones = 0;

        // Fase 1: ordenar por dinero robado
        EstrategiaOrdenamiento<Hampon> estrategia = estrategiaHampon(algoIdx);
        totalIteraciones += estrategia.ordenar(listaHampones, Hampon.POR_DINERO);

        // Distribuir en matriz k x m
        Hampon[][] matriz = control.construirAuditorio(listaHampones);
        int filas    = ControlPrincipal.FILAS;
        int columnas = ControlPrincipal.COLUMNAS;

        // Fase 2: ordenar cada fila por edad con el mismo algoritmo
        for (int f = 0; f < filas; f++) {
            ListaEnlazadaSimple<Hampon> filaLista = new ListaEnlazadaSimple<>();
            for (int c = 0; c < columnas; c++)
                filaLista.insertar(matriz[f][c]);

            totalIteraciones += estrategiaHampon(algoIdx).ordenar(filaLista, Hampon.POR_EDAD);

            Nodo<Hampon> nodo = filaLista.getCabeza();
            for (int c = 0; c < columnas; c++) {
                matriz[f][c] = nodo.getDato();
                nodo = nodo.getSiguiente();
            }
        }

        // Preparar arrays para la vista
        String[] nombres = new String[filas * columnas];
        int[]    edades  = new int[filas * columnas];
        int[]    dineros = new int[filas * columnas];

        for (int f = 0; f < filas; f++)
            for (int c = 0; c < columnas; c++) {
                int idx      = f * columnas + c;
                nombres[idx] = matriz[f][c].getNombre();
                edades[idx]  = matriz[f][c].getEdad();
                dineros[idx] = (int) matriz[f][c].getDineroRobado();
            }

        vista.mostrarAuditorio(nombres, edades, dineros, filas, columnas);
        vista.mostrarIteraciones(totalIteraciones);
    }

    private void ordenarPoliticos(int algoIdx) {
        EstrategiaOrdenamiento<Politico> estrategia = estrategiaPolitico(algoIdx);
        long iteraciones = estrategia.ordenar(listaPoliticos);

        vista.mostrarListaPoliticos(listaToStrings(listaPoliticos));
        vista.mostrarIteraciones(iteraciones);
    }

    private void resetear() {
        listaHampones  = null;
        listaPoliticos = null;
        vista.btnEjecutar.setEnabled(false);
        vista.limpiar();
    }

    // Metodos concretos por tipo — evitan el problema de inferencia generica
    private EstrategiaOrdenamiento<Hampon> estrategiaHampon(int idx) {
        return switch (idx) {
            case 1  -> new OrdenamientoInsercion<Hampon>();
            case 2  -> new OrdenamientoMerge<Hampon>();
            case 3  -> new OrdenamientoQuickSort<Hampon>();
            default -> new OrdenamientoBurbuja<Hampon>();
        };
    }

    private EstrategiaOrdenamiento<Politico> estrategiaPolitico(int idx) {
        return switch (idx) {
            case 1  -> new OrdenamientoInsercion<Politico>();
            case 2  -> new OrdenamientoMerge<Politico>();
            case 3  -> new OrdenamientoQuickSort<Politico>();
            default -> new OrdenamientoBurbuja<Politico>();
        };
    }

    private <T> String[] listaToStrings(ListaEnlazadaSimple<T> lista) {
        String[] arr = new String[lista.getTamanno()];
        Nodo<T> nodo = lista.getCabeza();
        for (int i = 0; i < arr.length; i++) {
            arr[i] = nodo.getDato().toString();
            nodo = nodo.getSiguiente();
        }
        return arr;
    }
}
