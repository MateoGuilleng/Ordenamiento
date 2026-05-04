package co.udistrital.control;

import co.udistrital.modelo.*;
import co.udistrital.modelo.estrategia.*;
import co.udistrital.vista.JuegoVista;

import java.util.*;

public class ControlPrincipal {

    private final JuegoVista vista;

    // Dimensiones del auditorio
    private static final int FILAS    = 4;
    private static final int COLUMNAS = 5;  // 4×5 = 20 hampones

    private List<Paso> pasos = new ArrayList<>();
    private int pasoActual   = -1;
    private long iteraciones = 0;

    private static final String[] NOMBRES_ALGO    = {"Burbuja", "Inserción", "Merge Sort", "Quick Sort"};
    private static final String[] COMPLEJIDADES   = {"O(n²)", "O(n²)", "O(n log n)", "O(n log n) avg"};
    private static final String[] DETALLES_COMPLEJIDAD = {
        "Mejor: O(n)  |  Promedio: O(n²)  |  Peor: O(n²)  —  Simple pero lento en listas grandes.",
        "Mejor: O(n)  |  Promedio: O(n²)  |  Peor: O(n²)  —  Eficiente para listas pequeñas o casi ordenadas.",
        "Mejor: O(n log n)  |  Promedio: O(n log n)  |  Peor: O(n log n)  —  Estable, ideal para listas enlazadas.",
        "Mejor: O(n log n)  |  Promedio: O(n log n)  |  Peor: O(n²)  —  Rápido en promedio, inestable."
    };

    // Semilla para aleatorizar
    private long semilla = 42;

    public ControlPrincipal() {
        vista = new JuegoVista();
        vista.btnPlay.addActionListener(e -> iniciar());
        vista.btnSiguiente.addActionListener(e -> avanzar());
        vista.btnAnterior.addActionListener(e -> retroceder());
        vista.btnSkip.addActionListener(e -> saltarAlFinal());
        vista.btnSaltarEdad.addActionListener(e -> saltarAlAuditorio());
        vista.btnAleatorizar.addActionListener(e -> aleatorizar());
        // Mostrar/ocultar boton auditorio segun entidad seleccionada
        vista.cbEntidad.addActionListener(e ->
            vista.mostrarBotonAuditorio(vista.cbEntidad.getSelectedIndex() == 0 && !pasos.isEmpty()));
        setBotonesNavegacion(false);
        vista.setVisible(true);
    }

    // ── Iniciar ──────────────────────────────────────────────────────────────
    private void iniciar() {
        int entidad = vista.cbEntidad.getSelectedIndex();
        int algoIdx = vista.cbAlgoritmo.getSelectedIndex();

        pasos        = new ArrayList<>();
        iteraciones  = 0;
        pasoActual   = 0;

        if (entidad == 0) {
            iniciarHampones(algoIdx);
        } else {
            iniciarPoliticos(algoIdx);
        }

        vista.ocultarResultadoFinal();
        setBotonesNavegacion(true);
        // Mostrar boton "Ver auditorio" solo para hampones
        vista.mostrarBotonAuditorio(entidad == 0);
        mostrarPasoActual();
    }

    // ── Hampones: ordenar por dinero → distribuir k×m → ordenar filas por edad ─
    private void iniciarHampones(int algoIdx) {
        Hampon[] hampones = generarHampones(FILAS * COLUMNAS);

        // FASE 1: ordenar toda la lista por dinero robado (↑)
        // Esta es la fase que se visualiza paso a paso
        Comparator<Hampon> porDinero = Comparator.comparingDouble(Hampon::getDineroRobado);

        pasos.add(new Paso(etiquetas(hampones), subetiquetas(hampones),
            null, null, null,
            "FASE 1 - Ordenar " + hampones.length + " hampones por dinero robado (menor a mayor)"));

        switch (algoIdx) {
            case 0 -> generarPasosBurbuja(hampones, porDinero);
            case 1 -> generarPasosInsercion(hampones, porDinero);
            case 2 -> generarPasosMerge(hampones, porDinero, 0, hampones.length - 1, new boolean[hampones.length]);
            case 3 -> generarPasosQuick(hampones, porDinero, 0, hampones.length - 1, new boolean[hampones.length]);
        }

        // Confirmación: lista ordenada por dinero
        int[] todosFijos = rango(0, hampones.length);
        pasos.add(new Paso(etiquetas(hampones), subetiquetas(hampones),
            null, null, todosFijos,
            "FASE 1 completa - lista ordenada por dinero robado (menor a mayor)"));

        // FASE 2: distribuir en k×m y ordenar cada fila por edad paso a paso
        // El primer paso de esta fase lleva el marcador esFase2=true
        Hampon[][] matriz = new Hampon[FILAS][COLUMNAS];
        for (int f = 0; f < FILAS; f++)
            matriz[f] = Arrays.copyOfRange(hampones, f * COLUMNAS, (f + 1) * COLUMNAS);

        // Snapshot del estado inicial de la matriz (antes de ordenar por edad)
        Hampon[] snapshotInicial = aplanar(matriz);
        pasos.add(new Paso(etiquetas(snapshotInicial), subetiquetasEdad(snapshotInicial),
            null, null, null,
            "FASE 2 - Distribuir en auditorio " + FILAS + "x" + COLUMNAS +
            " y ordenar cada fila por edad (menor a mayor)",
            true));   // <-- marcador esFase2

        // Ordenar cada fila por edad con burbuja, generando pasos visuales
        for (int f = 0; f < FILAS; f++) {
            Hampon[] fila = matriz[f];
            int offset = f * COLUMNAS;   // desplazamiento para resaltar las celdas correctas en la vista plana

            boolean intercambiado;
            for (int i = 0; i < fila.length - 1; i++) {
                intercambiado = false;
                for (int j = 0; j < fila.length - i - 1; j++) {
                    int idxA = offset + j;
                    int idxB = offset + j + 1;
                    int[] par = {idxA, idxB};
                    Hampon[] snap = aplanar(matriz);

                    if (fila[j].getEdad() > fila[j + 1].getEdad()) {
                        pasos.add(new Paso(etiquetas(snap), subetiquetasEdad(snap),
                            par, par, null,
                            "Fila " + (f+1) + " - Intercambiar " + fila[j].getNombre() +
                            " (edad " + fila[j].getEdad() + ") con " + fila[j+1].getNombre() +
                            " (edad " + fila[j+1].getEdad() + ")"));
                        Hampon tmp = fila[j]; fila[j] = fila[j+1]; fila[j+1] = tmp;
                        intercambiado = true;
                    } else {
                        pasos.add(new Paso(etiquetas(snap), subetiquetasEdad(snap),
                            par, null, null,
                            "Fila " + (f+1) + " - " + fila[j].getNombre() +
                            " y " + fila[j+1].getNombre() + " ya en orden por edad"));
                    }
                }
                if (!intercambiado) break;
            }

            // Marcar la fila como ordenada
            int[] filaFija = rango(offset, offset + COLUMNAS);
            Hampon[] snapFila = aplanar(matriz);
            pasos.add(new Paso(etiquetas(snapFila), subetiquetasEdad(snapFila),
                null, null, filaFija,
                "Fila " + (f+1) + " ordenada por edad"));
        }

        // Paso final: auditorio completo
        Hampon[] ordenadoFinal = aplanar(matriz);
        pasos.add(new Paso(ordenadoFinal, FILAS, COLUMNAS,
            "Auditorio " + FILAS + "x" + COLUMNAS +
            " - Filas por dinero robado | Dentro de cada fila, por edad (menor a mayor)"));
    }

    // ── Políticos: lista lineal simple ───────────────────────────────────────
    private void iniciarPoliticos(int algoIdx) {
        Politico[] politicos = generarPoliticos(10);
        Comparator<Politico> comp = Comparator.comparingDouble(Politico::getSobornoPretendido);

        String[] etiq = new String[politicos.length];
        String[] sub  = new String[politicos.length];
        for (int i = 0; i < politicos.length; i++) {
            etiq[i] = politicos[i].getNombre();
            sub[i]  = "$" + (int) politicos[i].getSobornoPretendido();
        }

        pasos.add(new Paso(etiq, sub, null, null, null,
            "Lista inicial - " + politicos.length + " politicos sin ordenar"));

        switch (algoIdx) {
            case 0 -> generarPasosBurbujaP(politicos, comp, etiq, sub);
            case 1 -> generarPasosInsercionP(politicos, comp, etiq, sub);
            case 2 -> generarPasosMergeP(politicos, comp, 0, politicos.length - 1, new boolean[politicos.length], etiq, sub);
            case 3 -> generarPasosQuickP(politicos, comp, 0, politicos.length - 1, new boolean[politicos.length], etiq, sub);
        }

        int[] todosFijos = rango(0, politicos.length);
        pasos.add(new Paso(etiquetasP(politicos), subetiquetasP(politicos),
            null, null, todosFijos,
            "Politicos ordenados por soborno (menor a mayor) con " + NOMBRES_ALGO[algoIdx]));
    }

    // ── Navegación ───────────────────────────────────────────────────────────
    private void avanzar() {
        if (pasoActual < pasos.size() - 1) { pasoActual++; mostrarPasoActual(); }
    }

    private void retroceder() {
        if (pasoActual > 0) { pasoActual--; vista.ocultarResultadoFinal(); mostrarPasoActual(); }
    }

    /** Salta directamente al ultimo paso (resultado final + auditorio si aplica) */
    private void saltarAlFinal() {
        if (pasos.isEmpty()) return;
        pasoActual = pasos.size() - 1;
        mostrarPasoActual();
    }

    /** Salta al primer paso de la FASE 2 (ordenamiento por edad en filas) */
    private void saltarAlAuditorio() {
        if (pasos.isEmpty()) return;
        for (int i = 0; i < pasos.size(); i++) {
            if (pasos.get(i).esFase2) {
                pasoActual = i;
                vista.ocultarResultadoFinal();
                mostrarPasoActual();
                return;
            }
        }
    }

    /** Genera nueva semilla, muestra los datos desordenados y espera que el usuario presione Iniciar */
    private void aleatorizar() {
        semilla = System.currentTimeMillis();
        pasos.clear();
        iteraciones = 0;

        int entidad = vista.cbEntidad.getSelectedIndex();

        // Generar datos con la nueva semilla y mostrarlos SIN ordenar
        if (entidad == 0) {
            Hampon[] h = generarHampones(FILAS * COLUMNAS);
            vista.renderizarLista(etiquetas(h), subetiquetas(h), null, null, null, COLUMNAS);
            vista.setDescripcion("Datos aleatorizados (" + h.length + " hampones) — presiona Iniciar para ordenar");
        } else {
            Politico[] p = generarPoliticos(10);
            String[] etiq = new String[p.length];
            String[] sub  = new String[p.length];
            for (int i = 0; i < p.length; i++) { etiq[i] = p[i].getNombre(); sub[i] = "$" + (int)p[i].getSobornoPretendido(); }
            vista.renderizarLista(etiq, sub, null, null, null, 0);
            vista.setDescripcion("Datos aleatorizados (" + p.length + " politicos) — presiona Iniciar para ordenar");
        }

        pasoActual = -1;
        vista.ocultarResultadoFinal();
        vista.setPaso(0, 0);
        vista.mostrarBotonAuditorio(false);
        setBotonesNavegacion(false);
    }

    private void mostrarPasoActual() {
        Paso p = pasos.get(pasoActual);

        if (p.esAuditorio()) {
            vista.renderizarMatriz(p.hampones, p.filas, p.columnas);
        } else {
            int cols = (vista.cbEntidad.getSelectedIndex() == 0) ? COLUMNAS : 0;
            vista.renderizarLista(p.etiquetas, p.subetiquetas, p.activos, p.intercambiados, p.fijos, cols);
        }

        vista.setDescripcion(p.descripcion);
        vista.setPaso(pasoActual, pasos.size() - 1);

        boolean esUltimo = pasoActual == pasos.size() - 1;
        vista.btnSiguiente.setEnabled(!esUltimo);
        vista.btnAnterior.setEnabled(pasoActual > 0);
        vista.btnSkip.setEnabled(!esUltimo);

        if (esUltimo) {
            int algoIdx = vista.cbAlgoritmo.getSelectedIndex();
            vista.mostrarResultadoFinal(iteraciones, COMPLEJIDADES[algoIdx], DETALLES_COMPLEJIDAD[algoIdx]);
        }
    }

    // ── Generadores de pasos — Hampones ──────────────────────────────────────

    private void generarPasosBurbuja(Hampon[] a, Comparator<Hampon> comp) {
        int n = a.length;
        int[] fijos = new int[0];
        boolean intercambiado;
        for (int i = 0; i < n - 1; i++) {
            intercambiado = false;
            for (int j = 0; j < n - i - 1; j++) {
                iteraciones++;
                int[] par = {j, j + 1};
                if (comp.compare(a[j], a[j + 1]) > 0) {
                    pasos.add(new Paso(etiquetas(a), subetiquetas(a), par, par, fijos,
                        "Pasada " + (i+1) + " — Intercambiar " + a[j].getNombre() + " ↔ " + a[j+1].getNombre()));
                    swap(a, j, j + 1);
                    intercambiado = true;
                } else {
                    pasos.add(new Paso(etiquetas(a), subetiquetas(a), par, null, fijos,
                        "Pasada " + (i+1) + " — " + a[j].getNombre() + " y " + a[j+1].getNombre() + " → en orden"));
                }
            }
            fijos = append(fijos, n - 1 - i);
            pasos.add(new Paso(etiquetas(a), subetiquetas(a), null, null, fijos,
                "Pasada " + (i+1) + " completa — " + a[n-1-i].getNombre() + " queda fijo"));
            if (!intercambiado) break;
        }
    }

    private void generarPasosInsercion(Hampon[] a, Comparator<Hampon> comp) {
        int n = a.length;
        int[] fijos = {0};
        pasos.add(new Paso(etiquetas(a), subetiquetas(a), null, null, fijos,
            "Inserción — el primer elemento ya está 'ordenado'"));
        for (int i = 1; i < n; i++) {
            Hampon clave = a[i];
            int j = i - 1;
            pasos.add(new Paso(etiquetas(a), subetiquetas(a), new int[]{i}, null, fijos,
                "Tomar " + clave.getNombre() + " ($" + (int)clave.getDineroRobado() + ")"));
            while (j >= 0 && comp.compare(a[j], clave) > 0) {
                iteraciones++;
                a[j + 1] = a[j];
                pasos.add(new Paso(etiquetas(a), subetiquetas(a), new int[]{j, j+1}, new int[]{j+1}, fijos,
                    "Mover " + a[j].getNombre() + " → posición " + (j+1)));
                j--;
            }
            iteraciones++;
            a[j + 1] = clave;
            fijos = append(fijos, j + 1);
            pasos.add(new Paso(etiquetas(a), subetiquetas(a), null, null, fijos,
                "Insertar " + clave.getNombre() + " en posición " + (j+1)));
        }
    }

    private void generarPasosMerge(Hampon[] a, Comparator<Hampon> comp, int l, int r, boolean[] fijosArr) {
        if (l >= r) return;
        int m = (l + r) / 2;
        pasos.add(new Paso(etiquetas(a), subetiquetas(a), rango(l, r+1), null, toFijosArr(fijosArr),
            "Dividir [" + l + ".." + r + "] → [" + l + ".." + m + "] y [" + (m+1) + ".." + r + "]"));
        generarPasosMerge(a, comp, l, m, fijosArr);
        generarPasosMerge(a, comp, m + 1, r, fijosArr);

        Hampon[] L = Arrays.copyOfRange(a, l, m + 1);
        Hampon[] R = Arrays.copyOfRange(a, m + 1, r + 1);
        int i = 0, j = 0, k = l;
        while (i < L.length && j < R.length) {
            iteraciones++;
            a[k] = comp.compare(L[i], R[j]) <= 0 ? L[i++] : R[j++];
            pasos.add(new Paso(etiquetas(a), subetiquetas(a), rango(l, r+1), new int[]{k}, toFijosArr(fijosArr),
                "Fusionar — colocar " + a[k].getNombre() + " en posición " + k));
            k++;
        }
        while (i < L.length) a[k++] = L[i++];
        while (j < R.length)  a[k++] = R[j++];
        for (int x = l; x <= r; x++) fijosArr[x] = true;
        pasos.add(new Paso(etiquetas(a), subetiquetas(a), null, null, toFijosArr(fijosArr),
            "Segmento [" + l + ".." + r + "] fusionado"));
    }

    private void generarPasosQuick(Hampon[] a, Comparator<Hampon> comp, int l, int r, boolean[] fijosArr) {
        if (r - l < 1) { if (l == r) fijosArr[l] = true; return; }

        int mid = (l + r) / 2;

        // Paso: mostrar los tres candidatos al pivote
        pasos.add(new Paso(etiquetas(a), subetiquetas(a),
            new int[]{l, mid, r}, null, toFijosArr(fijosArr),
            "Candidatos a pivote: [" + l + "]=" + a[l].getNombre() +
            "  [" + mid + "]=" + a[mid].getNombre() +
            "  [" + r + "]=" + a[r].getNombre()));

        // Ordenar los tres para encontrar la mediana
        if (comp.compare(a[l], a[mid]) > 0) swap(a, l, mid);
        if (comp.compare(a[l], a[r])   > 0) swap(a, l, r);
        if (comp.compare(a[mid], a[r]) > 0) swap(a, mid, r);

        if (r - l == 2) {
            // Solo 3 elementos, ya ordenados
            fijosArr[l] = true; fijosArr[mid] = true; fijosArr[r] = true;
            pasos.add(new Paso(etiquetas(a), subetiquetas(a),
                null, null, toFijosArr(fijosArr),
                "Segmento de 3 elementos ordenado directamente"));
            iteraciones += 3;
            return;
        }

        // Pivote = mediana, moverlo a la ultima posicion
        Hampon pivote = a[mid];
        swap(a, mid, r);
        int pivIdx = r;

        pasos.add(new Paso(etiquetas(a), subetiquetas(a),
            new int[]{pivIdx}, new int[]{pivIdx}, toFijosArr(fijosArr),
            "Pivote = " + pivote.getNombre() + " ($" + (int)pivote.getDineroRobado() +
            ") colocado en ultima posicion [" + pivIdx + "]"));

        // Particion con dos punteros: barren todo excepto la ultima posicion (pivote)
        int fl = l;
        int fr = r - 1;

        while (true) {
            iteraciones++;
            // Buscar fromLeft: primer elemento >= pivote
            while (fl <= fr && comp.compare(a[fl], pivote) < 0) {
                pasos.add(new Paso(etiquetas(a), subetiquetas(a),
                    new int[]{fl, pivIdx}, null, toFijosArr(fijosArr),
                    "fromLeft [" + fl + "]=" + a[fl].getNombre() + " < pivote, avanzar"));
                fl++; iteraciones++;
            }
            // Buscar fromRight: primer elemento <= pivote
            while (fr >= fl && comp.compare(a[fr], pivote) > 0) {
                pasos.add(new Paso(etiquetas(a), subetiquetas(a),
                    new int[]{fr, pivIdx}, null, toFijosArr(fijosArr),
                    "fromRight [" + fr + "]=" + a[fr].getNombre() + " > pivote, retroceder"));
                fr--; iteraciones++;
            }

            if (fl >= fr) break;

            pasos.add(new Paso(etiquetas(a), subetiquetas(a),
                new int[]{fl, fr, pivIdx}, new int[]{fl, fr}, toFijosArr(fijosArr),
                "Intercambiar fromLeft [" + fl + "]=" + a[fl].getNombre() +
                " con fromRight [" + fr + "]=" + a[fr].getNombre()));
            swap(a, fl, fr);
            fl++; fr--;
        }

        // Colocar pivote en su posicion final
        pasos.add(new Paso(etiquetas(a), subetiquetas(a),
            new int[]{fl, pivIdx}, new int[]{fl, pivIdx}, toFijosArr(fijosArr),
            "fromLeft >= fromRight: colocar pivote " + pivote.getNombre() +
            " en posicion final " + fl));
        swap(a, fl, pivIdx);
        int pi = fl;
        fijosArr[pi] = true;

        pasos.add(new Paso(etiquetas(a), subetiquetas(a),
            null, null, toFijosArr(fijosArr),
            "Pivote " + a[pi].getNombre() + " fijo en [" + pi + "] — izquierda menor, derecha mayor"));

        generarPasosQuick(a, comp, l, pi - 1, fijosArr);
        generarPasosQuick(a, comp, pi + 1, r, fijosArr);
    }

    // ── Generadores de pasos — Políticos (misma lógica, tipo diferente) ──────

    private void generarPasosBurbujaP(Politico[] a, Comparator<Politico> comp,
                                       String[] etiq, String[] sub) {
        int n = a.length;
        int[] fijos = new int[0];
        boolean intercambiado;
        for (int i = 0; i < n - 1; i++) {
            intercambiado = false;
            for (int j = 0; j < n - i - 1; j++) {
                iteraciones++;
                int[] par = {j, j + 1};
                syncEtiquetas(a, etiq, sub);
                if (comp.compare(a[j], a[j + 1]) > 0) {
                    pasos.add(new Paso(etiq.clone(), sub.clone(), par, par, fijos,
                        "Pasada " + (i+1) + " — Intercambiar " + a[j].getNombre() + " ↔ " + a[j+1].getNombre()));
                    swapP(a, j, j + 1); syncEtiquetas(a, etiq, sub);
                    intercambiado = true;
                } else {
                    pasos.add(new Paso(etiq.clone(), sub.clone(), par, null, fijos,
                        "Pasada " + (i+1) + " — " + a[j].getNombre() + " y " + a[j+1].getNombre() + " → en orden"));
                }
            }
            fijos = append(fijos, n - 1 - i);
            syncEtiquetas(a, etiq, sub);
            pasos.add(new Paso(etiq.clone(), sub.clone(), null, null, fijos,
                "Pasada " + (i+1) + " completa"));
            if (!intercambiado) break;
        }
    }

    private void generarPasosInsercionP(Politico[] a, Comparator<Politico> comp,
                                         String[] etiq, String[] sub) {
        int n = a.length;
        int[] fijos = {0};
        syncEtiquetas(a, etiq, sub);
        pasos.add(new Paso(etiq.clone(), sub.clone(), null, null, fijos, "Inserción — primer elemento ordenado"));
        for (int i = 1; i < n; i++) {
            Politico clave = a[i];
            int j = i - 1;
            syncEtiquetas(a, etiq, sub);
            pasos.add(new Paso(etiq.clone(), sub.clone(), new int[]{i}, null, fijos,
                "Tomar " + clave.getNombre()));
            while (j >= 0 && comp.compare(a[j], clave) > 0) {
                iteraciones++;
                a[j + 1] = a[j];
                syncEtiquetas(a, etiq, sub);
                pasos.add(new Paso(etiq.clone(), sub.clone(), new int[]{j, j+1}, new int[]{j+1}, fijos,
                    "Mover " + a[j].getNombre() + " → posición " + (j+1)));
                j--;
            }
            iteraciones++;
            a[j + 1] = clave;
            fijos = append(fijos, j + 1);
            syncEtiquetas(a, etiq, sub);
            pasos.add(new Paso(etiq.clone(), sub.clone(), null, null, fijos,
                "Insertar " + clave.getNombre() + " en posición " + (j+1)));
        }
    }

    private void generarPasosMergeP(Politico[] a, Comparator<Politico> comp, int l, int r,
                                     boolean[] fijosArr, String[] etiq, String[] sub) {
        if (l >= r) return;
        int m = (l + r) / 2;
        syncEtiquetas(a, etiq, sub);
        pasos.add(new Paso(etiq.clone(), sub.clone(), rango(l, r+1), null, toFijosArr(fijosArr),
            "Dividir [" + l + ".." + r + "]"));
        generarPasosMergeP(a, comp, l, m, fijosArr, etiq, sub);
        generarPasosMergeP(a, comp, m + 1, r, fijosArr, etiq, sub);
        Politico[] L = Arrays.copyOfRange(a, l, m + 1);
        Politico[] R = Arrays.copyOfRange(a, m + 1, r + 1);
        int i = 0, j = 0, k = l;
        while (i < L.length && j < R.length) {
            iteraciones++;
            a[k] = comp.compare(L[i], R[j]) <= 0 ? L[i++] : R[j++];
            syncEtiquetas(a, etiq, sub);
            pasos.add(new Paso(etiq.clone(), sub.clone(), rango(l, r+1), new int[]{k}, toFijosArr(fijosArr),
                "Fusionar — colocar " + a[k].getNombre() + " en posición " + k));
            k++;
        }
        while (i < L.length) a[k++] = L[i++];
        while (j < R.length)  a[k++] = R[j++];
        for (int x = l; x <= r; x++) fijosArr[x] = true;
        syncEtiquetas(a, etiq, sub);
        pasos.add(new Paso(etiq.clone(), sub.clone(), null, null, toFijosArr(fijosArr),
            "Segmento [" + l + ".." + r + "] fusionado"));
    }

    private void generarPasosQuickP(Politico[] a, Comparator<Politico> comp, int l, int r,
                                     boolean[] fijosArr, String[] etiq, String[] sub) {
        if (r - l < 1) { if (l == r) fijosArr[l] = true; return; }

        int mid = (l + r) / 2;

        syncEtiquetas(a, etiq, sub);
        pasos.add(new Paso(etiq.clone(), sub.clone(),
            new int[]{l, mid, r}, null, toFijosArr(fijosArr),
            "Candidatos a pivote: [" + l + "]=" + a[l].getNombre() +
            "  [" + mid + "]=" + a[mid].getNombre() +
            "  [" + r + "]=" + a[r].getNombre()));

        if (comp.compare(a[l], a[mid]) > 0) swapP(a, l, mid);
        if (comp.compare(a[l], a[r])   > 0) swapP(a, l, r);
        if (comp.compare(a[mid], a[r]) > 0) swapP(a, mid, r);

        if (r - l == 2) {
            fijosArr[l] = true; fijosArr[mid] = true; fijosArr[r] = true;
            syncEtiquetas(a, etiq, sub);
            pasos.add(new Paso(etiq.clone(), sub.clone(),
                null, null, toFijosArr(fijosArr),
                "Segmento de 3 elementos ordenado directamente"));
            iteraciones += 3;
            return;
        }

        Politico pivote = a[mid];
        swapP(a, mid, r);
        int pivIdx = r;

        syncEtiquetas(a, etiq, sub);
        pasos.add(new Paso(etiq.clone(), sub.clone(),
            new int[]{pivIdx}, new int[]{pivIdx}, toFijosArr(fijosArr),
            "Pivote = " + pivote.getNombre() + " ($" + (int)pivote.getSobornoPretendido() +
            ") colocado en ultima posicion [" + pivIdx + "]"));

        int fl = l;
        int fr = r - 1;

        while (true) {
            iteraciones++;
            while (fl <= fr && comp.compare(a[fl], pivote) < 0) {
                syncEtiquetas(a, etiq, sub);
                pasos.add(new Paso(etiq.clone(), sub.clone(),
                    new int[]{fl, pivIdx}, null, toFijosArr(fijosArr),
                    "fromLeft [" + fl + "]=" + a[fl].getNombre() + " < pivote, avanzar"));
                fl++; iteraciones++;
            }
            while (fr >= fl && comp.compare(a[fr], pivote) > 0) {
                syncEtiquetas(a, etiq, sub);
                pasos.add(new Paso(etiq.clone(), sub.clone(),
                    new int[]{fr, pivIdx}, null, toFijosArr(fijosArr),
                    "fromRight [" + fr + "]=" + a[fr].getNombre() + " > pivote, retroceder"));
                fr--; iteraciones++;
            }

            if (fl >= fr) break;

            syncEtiquetas(a, etiq, sub);
            pasos.add(new Paso(etiq.clone(), sub.clone(),
                new int[]{fl, fr, pivIdx}, new int[]{fl, fr}, toFijosArr(fijosArr),
                "Intercambiar fromLeft [" + fl + "]=" + a[fl].getNombre() +
                " con fromRight [" + fr + "]=" + a[fr].getNombre()));
            swapP(a, fl, fr);
            fl++; fr--;
        }

        syncEtiquetas(a, etiq, sub);
        pasos.add(new Paso(etiq.clone(), sub.clone(),
            new int[]{fl, pivIdx}, new int[]{fl, pivIdx}, toFijosArr(fijosArr),
            "fromLeft >= fromRight: colocar pivote " + pivote.getNombre() + " en posicion final " + fl));
        swapP(a, fl, pivIdx);
        int pi = fl;
        fijosArr[pi] = true;

        syncEtiquetas(a, etiq, sub);
        pasos.add(new Paso(etiq.clone(), sub.clone(),
            null, null, toFijosArr(fijosArr),
            "Pivote " + a[pi].getNombre() + " fijo en [" + pi + "] — izquierda menor, derecha mayor"));

        generarPasosQuickP(a, comp, l, pi - 1, fijosArr, etiq, sub);
        generarPasosQuickP(a, comp, pi + 1, r, fijosArr, etiq, sub);
    }

    // ── Generadores de datos ─────────────────────────────────────────────────

    private Hampon[] generarHampones(int n) {
        Random r = new Random(semilla);
        Hampon[] arr = new Hampon[n];
        for (int i = 0; i < n; i++)
            arr[i] = new Hampon("H" + (i+1), r.nextInt(50) + 18, r.nextInt(5000) + 100);
        return arr;
    }

    private Politico[] generarPoliticos(int n) {
        Random r = new Random(semilla);
        Politico[] arr = new Politico[n];
        for (int i = 0; i < n; i++)
            arr[i] = new Politico("Pol" + (i+1), r.nextInt(100000) + 1000);
        return arr;
    }

    // ── Helpers de etiquetas ─────────────────────────────────────────────────

    private String[] etiquetas(Hampon[] a) {
        String[] e = new String[a.length];
        for (int i = 0; i < a.length; i++) e[i] = a[i].getNombre();
        return e;
    }

    private String[] subetiquetas(Hampon[] a) {
        String[] s = new String[a.length];
        for (int i = 0; i < a.length; i++)
            s[i] = a[i].getEdad() + "a / $" + (int) a[i].getDineroRobado();
        return s;
    }

    private String[] etiquetasP(Politico[] a) {
        String[] e = new String[a.length];
        for (int i = 0; i < a.length; i++) e[i] = a[i].getNombre();
        return e;
    }

    private String[] subetiquetasP(Politico[] a) {
        String[] s = new String[a.length];
        for (int i = 0; i < a.length; i++) s[i] = "$" + (int) a[i].getSobornoPretendido();
        return s;
    }

    private void syncEtiquetas(Politico[] a, String[] etiq, String[] sub) {
        for (int i = 0; i < a.length; i++) {
            etiq[i] = a[i].getNombre();
            sub[i]  = "$" + (int) a[i].getSobornoPretendido();
        }
    }

    // ── Utilidades ───────────────────────────────────────────────────────────

    private void swap(Hampon[] a, int i, int j)   { Hampon t = a[i]; a[i] = a[j]; a[j] = t; }
    private void swapP(Politico[] a, int i, int j) { Politico t = a[i]; a[i] = a[j]; a[j] = t; }

    /** Aplana una matriz k×m a un array lineal */
    private Hampon[] aplanar(Hampon[][] matriz) {
        Hampon[] r = new Hampon[FILAS * COLUMNAS];
        for (int f = 0; f < FILAS; f++)
            System.arraycopy(matriz[f], 0, r, f * COLUMNAS, COLUMNAS);
        return r;
    }

    /** Subetiquetas mostrando edad como clave (para la fase 2) */
    private String[] subetiquetasEdad(Hampon[] a) {
        String[] s = new String[a.length];
        for (int i = 0; i < a.length; i++)
            s[i] = "edad " + a[i].getEdad() + " / $" + (int) a[i].getDineroRobado();
        return s;
    }

    private int[] rango(int desde, int hasta) {
        int[] r = new int[hasta - desde];
        for (int i = 0; i < r.length; i++) r[i] = desde + i;
        return r;
    }

    private int[] append(int[] arr, int val) {
        int[] n = Arrays.copyOf(arr, arr.length + 1);
        n[arr.length] = val;
        return n;
    }

    private int[] toFijosArr(boolean[] fijosArr) {
        int count = 0;
        for (boolean b : fijosArr) if (b) count++;
        int[] r = new int[count];
        int i = 0;
        for (int j = 0; j < fijosArr.length; j++) if (fijosArr[j]) r[i++] = j;
        return r;
    }

    private void setBotonesNavegacion(boolean enabled) {
        vista.btnAnterior.setEnabled(enabled);
        vista.btnSiguiente.setEnabled(enabled);
    }
}
