package co.udistrital.vista;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class JuegoVista extends JFrame {

    // Paleta
    public static final Color BG_DARK      = new Color(15, 15, 25);
    public static final Color BG_PANEL     = new Color(24, 24, 40);
    public static final Color BG_CARD      = new Color(34, 34, 54);
    public static final Color ACCENT       = new Color(99, 102, 241);
    public static final Color SUCCESS      = new Color(52, 211, 153);
    public static final Color WARNING      = new Color(251, 191, 36);
    public static final Color DANGER       = new Color(248, 113, 113);
    public static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    public static final Color TEXT_MUTED   = new Color(148, 163, 184);
    public static final Color BORDER_COLOR = new Color(50, 50, 75);
    public static final Color PURPLE_BTN   = new Color(55, 48, 90);

    // Controles publicos
    public JComboBox<String> cbEntidad;
    public JComboBox<String> cbAlgoritmo;
    public JButton btnPlay;
    public JButton btnAnterior;
    public JButton btnSiguiente;
    public JButton btnSkip;
    public JButton btnSaltarEdad;   // solo visible en modo Hampones
    public JButton btnAleatorizar;

    public JPanel  panelLista;
    public JLabel  lblDescripcion;
    public JLabel  lblPaso;
    public JPanel  panelResultado;
    public JLabel  lblIterResult;
    public JLabel  lblComplejResult;
    public JLabel  lblComplejDetalle;

    // Panel de botones de navegacion (para poder agregar/quitar btnSaltarEdad)
    private JPanel panelBotones;

    public JuegoVista() {
        setTitle("APOCO - Visualizador de Ordenamiento");
        setSize(1060, 680);
        setMinimumSize(new Dimension(860, 580));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildMain(),   BorderLayout.CENTER);
        add(buildNavBar(), BorderLayout.SOUTH);
    }

    // Barra superior
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_PANEL);
        bar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
            new EmptyBorder(12, 20, 12, 20)
        ));

        JLabel title = new JLabel("APOCO - Ordenamiento Visual");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(TEXT_PRIMARY);

        JPanel selects = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        selects.setOpaque(false);

        selects.add(muted("Lista:"));
        cbEntidad = combo(new String[]{"Hampones (20 elementos)", "Politicos (10 elementos)"});
        selects.add(cbEntidad);

        selects.add(muted("Algoritmo:"));
        cbAlgoritmo = combo(new String[]{"Burbuja", "Insercion", "Merge Sort", "Quick Sort"});
        selects.add(cbAlgoritmo);

        btnAleatorizar = btn("Aleatorizar", PURPLE_BTN, 120);
        selects.add(btnAleatorizar);

        bar.add(title,   BorderLayout.WEST);
        bar.add(selects, BorderLayout.EAST);
        return bar;
    }

    // Zona central
    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(BG_DARK);
        main.setBorder(new EmptyBorder(20, 24, 10, 24));

        lblDescripcion = new JLabel("Elige una lista y un algoritmo, luego presiona Iniciar");
        lblDescripcion.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDescripcion.setForeground(TEXT_MUTED);
        lblDescripcion.setBorder(new EmptyBorder(0, 0, 14, 0));

        panelLista = new JPanel();
        panelLista.setBackground(BG_DARK);
        panelLista.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 6));

        JScrollPane scroll = new JScrollPane(panelLista);
        scroll.setBackground(BG_DARK);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        panelResultado = new JPanel(new GridLayout(1, 2, 20, 0));
        panelResultado.setOpaque(false);
        panelResultado.setBorder(new EmptyBorder(14, 0, 0, 0));
        panelResultado.setVisible(false);

        lblIterResult    = metricCard(panelResultado, "Iteraciones totales", "—", WARNING);
        lblComplejResult = metricCard(panelResultado, "Complejidad",         "—", ACCENT);

        lblComplejDetalle = new JLabel(" ");
        lblComplejDetalle.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblComplejDetalle.setForeground(TEXT_MUTED);
        lblComplejDetalle.setBorder(new EmptyBorder(6, 4, 0, 0));
        lblComplejDetalle.setVisible(false);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(panelResultado,    BorderLayout.CENTER);
        bottom.add(lblComplejDetalle, BorderLayout.SOUTH);

        main.add(lblDescripcion, BorderLayout.NORTH);
        main.add(scroll,         BorderLayout.CENTER);
        main.add(bottom,         BorderLayout.SOUTH);
        return main;
    }

    // Barra de navegacion inferior
    private JPanel buildNavBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_PANEL);
        bar.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, BORDER_COLOR),
            new EmptyBorder(10, 20, 10, 20)
        ));

        lblPaso = new JLabel("Paso 0 / 0");
        lblPaso.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPaso.setForeground(TEXT_MUTED);

        panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        panelBotones.setOpaque(false);

        btnAnterior   = btn("Anterior",          BG_CARD,    120);
        btnPlay       = btn("Iniciar",            ACCENT,     120);
        btnSiguiente  = btn("Siguiente",          BG_CARD,    120);
        btnSkip       = btn("Saltar al final",    PURPLE_BTN, 150);
        btnSaltarEdad = btn("Ver auditorio",      new Color(40, 80, 60), 150);

        panelBotones.add(btnAnterior);
        panelBotones.add(btnPlay);
        panelBotones.add(btnSiguiente);
        panelBotones.add(btnSkip);
        panelBotones.add(btnSaltarEdad);

        btnSaltarEdad.setVisible(false); // solo visible en modo Hampones activo

        bar.add(lblPaso,       BorderLayout.WEST);
        bar.add(panelBotones,  BorderLayout.CENTER);
        return bar;
    }

    // API publica

    public void mostrarBotonAuditorio(boolean visible) {
        btnSaltarEdad.setVisible(visible);
        panelBotones.revalidate();
        panelBotones.repaint();
    }

    public void renderizarLista(String[] etiquetas, String[] subetiquetas,
                                int[] activos, int[] intercambiados, int[] fijos,
                                int columnas) {
        panelLista.removeAll();

        if (columnas > 0) {
            int filas = (int) Math.ceil((double) etiquetas.length / columnas);
            panelLista.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(4, 4, 4, 4);
            gbc.fill   = GridBagConstraints.NONE;

            // Esquina vacia
            gbc.gridy = 0; gbc.gridx = 0;
            JLabel corner = new JLabel("", SwingConstants.CENTER);
            corner.setPreferredSize(new Dimension(52, 20));
            panelLista.add(corner, gbc);

            // Encabezados de columna
            for (int c = 0; c < columnas; c++) {
                JLabel hdr = new JLabel("Col " + (c + 1), SwingConstants.CENTER);
                hdr.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                hdr.setForeground(TEXT_MUTED);
                hdr.setPreferredSize(new Dimension(90, 20));
                gbc.gridx = c + 1;
                panelLista.add(hdr, gbc);
            }

            for (int f = 0; f < filas; f++) {
                gbc.gridy = f + 1;
                JLabel lblFila = new JLabel("Fila " + (f + 1), SwingConstants.RIGHT);
                lblFila.setFont(new Font("Segoe UI", Font.BOLD, 10));
                lblFila.setForeground(ACCENT);
                lblFila.setPreferredSize(new Dimension(52, 74));
                gbc.gridx = 0;
                panelLista.add(lblFila, gbc);

                for (int c = 0; c < columnas; c++) {
                    int idx = f * columnas + c;
                    if (idx < etiquetas.length) {
                        Color[] col = resolverColores(
                            contiene(activos, idx),
                            contiene(intercambiados, idx),
                            contiene(fijos, idx));
                        gbc.gridx = c + 1;
                        panelLista.add(buildCelda(
                            etiquetas[idx],
                            subetiquetas != null ? subetiquetas[idx] : null,
                            null, col[0], col[1], col[2], 90, 74), gbc);
                    }
                }
            }
        } else {
            panelLista.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 6));
            for (int i = 0; i < etiquetas.length; i++) {
                Color[] col = resolverColores(
                    contiene(activos, i), contiene(intercambiados, i), contiene(fijos, i));
                panelLista.add(buildCelda(
                    etiquetas[i],
                    subetiquetas != null ? subetiquetas[i] : null,
                    null, col[0], col[1], col[2], 90, 74));
            }
        }

        panelLista.revalidate();
        panelLista.repaint();
    }

    public void renderizarMatriz(co.udistrital.modelo.Hampon[] hampones, int filas, int columnas) {
        panelLista.setLayout(new GridBagLayout());
        panelLista.removeAll();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill   = GridBagConstraints.NONE;

        // Esquina
        gbc.gridy = 0; gbc.gridx = 0;
        JLabel corner = new JLabel("Auditorio", SwingConstants.CENTER);
        corner.setFont(new Font("Segoe UI", Font.BOLD, 10));
        corner.setForeground(ACCENT);
        corner.setPreferredSize(new Dimension(62, 22));
        panelLista.add(corner, gbc);

        // Encabezados de columna
        for (int c = 0; c < columnas; c++) {
            JLabel hdr = new JLabel("Asiento " + (c + 1), SwingConstants.CENTER);
            hdr.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            hdr.setForeground(TEXT_MUTED);
            hdr.setPreferredSize(new Dimension(92, 22));
            gbc.gridx = c + 1;
            panelLista.add(hdr, gbc);
        }

        for (int f = 0; f < filas; f++) {
            gbc.gridy = f + 1;
            JLabel lblFila = new JLabel("Fila " + (f + 1), SwingConstants.RIGHT);
            lblFila.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lblFila.setForeground(ACCENT);
            lblFila.setPreferredSize(new Dimension(62, 82));
            gbc.gridx = 0;
            panelLista.add(lblFila, gbc);

            for (int c = 0; c < columnas; c++) {
                int idx = f * columnas + c;
                gbc.gridx = c + 1;
                if (idx < hampones.length) {
                    co.udistrital.modelo.Hampon h = hampones[idx];
                    panelLista.add(buildCelda(
                        h.getNombre(),
                        h.getEdad() + " anios",
                        "$" + (int) h.getDineroRobado(),
                        new Color(20, 55, 40), SUCCESS, SUCCESS, 92, 82), gbc);
                } else {
                    JPanel v = new JPanel();
                    v.setOpaque(false);
                    v.setPreferredSize(new Dimension(92, 82));
                    panelLista.add(v, gbc);
                }
            }
        }

        panelLista.revalidate();
        panelLista.repaint();
    }

    public void setDescripcion(String texto) {
        lblDescripcion.setText(texto);
        lblDescripcion.setForeground(TEXT_PRIMARY);
    }

    public void setPaso(int actual, int total) {
        lblPaso.setText("Paso " + actual + " / " + total);
    }

    public void mostrarResultadoFinal(long iteraciones, String complejidad, String detalle) {
        lblIterResult.setText(String.format("%,d", iteraciones));
        lblComplejResult.setText(complejidad);
        lblComplejDetalle.setText(detalle);
        panelResultado.setVisible(true);
        lblComplejDetalle.setVisible(true);
    }

    public void ocultarResultadoFinal() {
        panelResultado.setVisible(false);
        lblComplejDetalle.setVisible(false);
    }

    // Helpers privados

    private JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_MUTED);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private JComboBox<String> combo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(BG_CARD);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setPreferredSize(new Dimension(210, 30));
        return cb;
    }

    private JButton btn(String text, Color bg, int width) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(TEXT_PRIMARY);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(width, 36));
        return b;
    }

    private JLabel metricCard(JPanel parent, String titulo, String valor, Color color) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            new EmptyBorder(14, 18, 14, 18)
        ));
        JLabel t = new JLabel(titulo);
        t.setForeground(TEXT_MUTED);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        JLabel v = new JLabel(valor);
        v.setForeground(color);
        v.setFont(new Font("Segoe UI", Font.BOLD, 28));
        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        parent.add(card);
        return v;
    }

    private Color[] resolverColores(boolean activo, boolean intercambio, boolean fijo) {
        if (intercambio) return new Color[]{new Color(80, 30, 30), DANGER,       DANGER};
        if (activo)      return new Color[]{new Color(70, 60, 20), WARNING,      WARNING};
        if (fijo)        return new Color[]{new Color(20, 55, 40), SUCCESS,      SUCCESS};
        return           new Color[]{BG_CARD,                      BORDER_COLOR, TEXT_PRIMARY};
    }

    private JPanel buildCelda(String main, String sub1, String sub2,
                               Color bg, Color border, Color fg, int w, int h) {
        final Color fBg = bg, fBorder = border;
        JPanel celda = new JPanel(new BorderLayout(0, 1)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(fBorder);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        celda.setOpaque(false);
        celda.setPreferredSize(new Dimension(w, h));
        celda.setBorder(new EmptyBorder(4, 4, 4, 4));

        JLabel lblMain = new JLabel(main, SwingConstants.CENTER);
        lblMain.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMain.setForeground(fg);
        celda.add(lblMain, BorderLayout.CENTER);

        if (sub1 != null || sub2 != null) {
            JPanel sub = new JPanel(new GridLayout(sub2 != null ? 2 : 1, 1, 0, 0));
            sub.setOpaque(false);
            if (sub1 != null) {
                JLabel l1 = new JLabel(sub1, SwingConstants.CENTER);
                l1.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                l1.setForeground(TEXT_MUTED);
                sub.add(l1);
            }
            if (sub2 != null) {
                JLabel l2 = new JLabel(sub2, SwingConstants.CENTER);
                l2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                l2.setForeground(TEXT_MUTED);
                sub.add(l2);
            }
            celda.add(sub, BorderLayout.SOUTH);
        }
        return celda;
    }

    private boolean contiene(int[] arr, int val) {
        if (arr == null) return false;
        for (int x : arr) if (x == val) return true;
        return false;
    }
}
