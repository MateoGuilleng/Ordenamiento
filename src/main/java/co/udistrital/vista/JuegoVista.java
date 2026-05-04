/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.udistrital.vista;
import javax.swing.*;
import java.awt.*;

public class JuegoVista extends JFrame {
    public JComboBox<String> cbEntidad, cbAlgoritmo;
    public JButton btnOrdenar;
    public JTextArea areaResultado;

    public JuegoVista() {
        setTitle("APOCO - Sistema de Gestión de Corrupción");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panelControl = new JPanel();
        cbEntidad = new JComboBox<>(new String[]{"Hampones (Auditorio)", "Políticos (Listas)"});
        cbAlgoritmo = new JComboBox<>(new String[]{"Burbuja", "Inserción", "MergeSort", "QuickSort"});
        btnOrdenar = new JButton("¡ORDENAR AHORA!");

        panelControl.add(new JLabel("Organizar:"));
        panelControl.add(cbEntidad);
        panelControl.add(new JLabel("Algoritmo:"));
        panelControl.add(cbAlgoritmo);
        panelControl.add(btnOrdenar);

        areaResultado = new JTextArea();
        areaResultado.setFont(new Font("Monospaced", Font.PLAIN, 13));

        add(panelControl, BorderLayout.NORTH);
        add(new JScrollPane(areaResultado), BorderLayout.CENTER);
    }
}