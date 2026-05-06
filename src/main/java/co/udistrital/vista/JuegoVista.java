package co.udistrital.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

public class JuegoVista extends JFrame {

    // Paleta
    public static final Color BG_DARK = new Color(15, 15, 25);
    public static final Color BG_PANEL = new Color(24, 24, 40);
    public static final Color BG_CARD = new Color(34, 34, 54);
    public static final Color ACCENT = new Color(99, 102, 241);
    public static final Color SUCCESS = new Color(52, 211, 153);
    public static final Color WARNING = new Color(251, 191, 36);
    public static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    public static final Color TEXT_MUTED = new Color(148, 163, 184);
    public static final Color BORDER_COLOR = new Color(50, 50, 75);

    // Controles publicos
    public JComboBox<String> cbEntidad;
    public JComboBox<String> cbAlgoritmo;
    public JButton btnOrdenar;
    public JButton btnEjecutar;
    public JPanel panelResultado;  // se llena dinamicamente

    public JuegoVista() {
        setTitle("APOCO");
        setSize(1000, 620);
        setMinimumSize(new Dimension(800, 500));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
    }

    // Barra superior: titulo + controles
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_PANEL);
        bar.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(12, 20, 12, 20)
        ));

        JLabel title = new JLabel("APOCO - Ordenamiento");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(TEXT_PRIMARY);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        controls.setOpaque(false);

        controls.add(muted("Lista:"));
        cbEntidad = combo(new String[]{"Hampones", "Politicos"});
        controls.add(cbEntidad);

        controls.add(muted("Algoritmo:"));
        cbAlgoritmo = combo(new String[]{"Burbuja", "Insercion", "Merge Sort", "Quick Sort"});
        controls.add(cbAlgoritmo);

        btnOrdenar  = btn("Generar",  ACCENT,                  110);
        btnEjecutar = btn("Ordenar",  new Color(34, 100, 60),  110);
        btnEjecutar.setEnabled(false);
        controls.add(btnOrdenar);
        controls.add(btnEjecutar);

        bar.add(title, BorderLayout.WEST);
        bar.add(controls, BorderLayout.EAST);
        return bar;
    }

    // Centro: panel de resultado con scroll
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(BG_DARK);
        center.setBorder(new EmptyBorder(20, 24, 20, 24));

        panelResultado = new JPanel();
        panelResultado.setBackground(BG_DARK);
        panelResultado.setLayout(new BoxLayout(panelResultado, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(panelResultado);
        scroll.setBackground(BG_DARK);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        center.add(scroll, BorderLayout.CENTER);
        return center;
    }

    // API publica para el controlador
    /** Limpia el panel de resultado */
    public void limpiar() {
        panelResultado.removeAll();
        panelResultado.revalidate();
        panelResultado.repaint();
    }

    /**
     * Muestra los elementos sin ordenar como una fila de celdas.
     * @param titulo  texto descriptivo del encabezado
     * @param items   toString() de cada elemento
     */
    public void mostrarSinOrdenar(String titulo, String[] items) {
        limpiar();

        panelResultado.add(sectionLabel(titulo));
        panelResultado.add(Box.createVerticalStrut(12));

        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        fila.setOpaque(false);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (int i = 0; i < items.length; i++)
            fila.add(buildCelda(String.valueOf(i + 1), items[i], null,
                    BG_CARD, BORDER_COLOR, TEXT_PRIMARY, 140, 64));

        panelResultado.add(fila);
        panelResultado.revalidate();
        panelResultado.repaint();
    }

    /**
     * Muestra la lista de politicos ordenada como tarjetas en fila.
     *
     * @param items array de strings con el toString() de cada politico
     */
    public void mostrarListaPoliticos(String[] items) {
        limpiar();

        JLabel titulo = sectionLabel("Politicos ordenados por soborno (menor a mayor)");
        panelResultado.add(titulo);
        panelResultado.add(Box.createVerticalStrut(12));

        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        fila.setOpaque(false);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (int i = 0; i < items.length; i++) {
            fila.add(buildCelda(String.valueOf(i + 1), items[i], null,
                    BG_CARD, BORDER_COLOR, TEXT_PRIMARY, 140, 64));
        }
        panelResultado.add(fila);
        panelResultado.revalidate();
        panelResultado.repaint();
    }

    /**
     * Muestra el auditorio de hampones como matriz k x m. La lista ya viene
     * ordenada: primero por dinero, luego cada fila por edad.
     *
     * @param nombres nombre de cada hampon (orden lineal)
     * @param edades edad de cada hampon
     * @param dineros dinero robado de cada hampon
     * @param filas numero de filas del auditorio
     * @param columnas numero de columnas del auditorio
     */
    public void mostrarAuditorio(String[] nombres, int[] edades, int[] dineros,
            int filas, int columnas) {
        limpiar();

        JLabel titulo = sectionLabel(
                "Auditorio " + filas + " x " + columnas
                + "  |  Filas: menor a mayor dinero  |  Dentro de cada fila: menor a mayor edad");
        panelResultado.add(titulo);
        panelResultado.add(Box.createVerticalStrut(14));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.NONE;

        // Esquina
        gbc.gridy = 0;
        gbc.gridx = 0;
        JLabel corner = new JLabel("", SwingConstants.CENTER);
        corner.setPreferredSize(new Dimension(62, 22));
        grid.add(corner, gbc);

        // Encabezados de columna
        for (int c = 0; c < columnas; c++) {
            JLabel hdr = new JLabel("Asiento " + (c + 1), SwingConstants.CENTER);
            hdr.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            hdr.setForeground(TEXT_MUTED);
            hdr.setPreferredSize(new Dimension(100, 22));
            gbc.gridx = c + 1;
            grid.add(hdr, gbc);
        }

        // Filas
        for (int f = 0; f < filas; f++) {
            gbc.gridy = f + 1;

            JLabel lblFila = new JLabel("Fila " + (f + 1), SwingConstants.RIGHT);
            lblFila.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lblFila.setForeground(ACCENT);
            lblFila.setPreferredSize(new Dimension(62, 82));
            gbc.gridx = 0;
            grid.add(lblFila, gbc);

            for (int c = 0; c < columnas; c++) {
                int idx = f * columnas + c;
                gbc.gridx = c + 1;
                if (idx < nombres.length) {
                    grid.add(buildCelda(
                            nombres[idx],
                            edades[idx] + " anios",
                            "$" + dineros[idx],
                            new Color(20, 55, 40), SUCCESS, SUCCESS, 100, 82), gbc);
                }
            }
        }

        panelResultado.add(grid);
        panelResultado.revalidate();
        panelResultado.repaint();
    }

    /**
     * Muestra el numero de iteraciones debajo del resultado.
     */
    public void mostrarIteraciones(long total) {
        JLabel lbl = new JLabel("Iteraciones totales: " + String.format("%,d", total));
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(WARNING);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(14, 2, 0, 0));
        panelResultado.add(lbl);
        panelResultado.revalidate();
        panelResultado.repaint();
    }
    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(TEXT_PRIMARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(0, 2, 0, 0));
        return l;
    }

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
            @Override
            protected void paintComponent(Graphics g) {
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
        b.setPreferredSize(new Dimension(width, 34));
        return b;
    }

    private JPanel buildCelda(String main, String sub1, String sub2,
            Color bg, Color border, Color fg, int w, int h) {
        final Color fBg = bg, fBorder = border;
        JPanel celda = new JPanel(new BorderLayout(0, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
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
        celda.setBorder(new EmptyBorder(5, 5, 5, 5));

        JLabel lblMain = new JLabel(main, SwingConstants.CENTER);
        lblMain.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMain.setForeground(fg);
        celda.add(lblMain, BorderLayout.CENTER);

        if (sub1 != null || sub2 != null) {
            JPanel subPanel = new JPanel(new GridLayout(sub2 != null ? 2 : 1, 1, 0, 0));
            subPanel.setOpaque(false);
            if (sub1 != null) {
                JLabel l1 = new JLabel(sub1, SwingConstants.CENTER);
                l1.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                l1.setForeground(TEXT_MUTED);
                subPanel.add(l1);
            }
            if (sub2 != null) {
                JLabel l2 = new JLabel(sub2, SwingConstants.CENTER);
                l2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                l2.setForeground(TEXT_MUTED);
                subPanel.add(l2);
            }
            celda.add(subPanel, BorderLayout.SOUTH);
        }
        return celda;
    }
}
