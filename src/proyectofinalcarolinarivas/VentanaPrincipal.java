package proyectofinalcarolinarivas;

import javax.swing.*;
import java.awt.event.*;
import java.util.ArrayList;

public class VentanaPrincipal extends JFrame {
    private ArrayList<Ejercicio> ejercicios = new ArrayList<>();
    private Rutina rutina = new Rutina("Mi Rutina");

    public VentanaPrincipal() {
        setTitle("Fidness - Ejercicios");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        JButton botonAgregar = new JButton("Agregar Ejercicio");
        botonAgregar.setBounds(30, 30, 180, 30);
        add(botonAgregar);

        JButton botonVer = new JButton("Ver Ejercicios");
        botonVer.setBounds(30, 70, 180, 30);
        add(botonVer);

        JButton botonRutina = new JButton("Agregar a Rutina");
        botonRutina.setBounds(30, 110, 180, 30);
        add(botonRutina);

        JButton botonExportar = new JButton("Exportar Rutina");
        botonExportar.setBounds(30, 150, 180, 30);
        add(botonExportar);

        botonAgregar.addActionListener(e -> {
            String nombre = JOptionPane.showInputDialog("Nombre del ejercicio:");
            String tipo = JOptionPane.showInputDialog("Tipo (pierna, brazo, etc):");
            String descripcion = JOptionPane.showInputDialog("Descripción:");
            ejercicios.add(new Ejercicio(nombre, tipo, descripcion));
            JOptionPane.showMessageDialog(null, "Ejercicio agregado.");
        });

        botonVer.addActionListener(e -> {
            StringBuilder sb = new StringBuilder("Ejercicios:\n");
            for (Ejercicio ex : ejercicios) {
                sb.append("- ").append(ex.toString()).append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString());
        });

        botonRutina.addActionListener(e -> {
            String nombre = JOptionPane.showInputDialog("Nombre del ejercicio a agregar:");
            for (Ejercicio ex : ejercicios) {
                if (ex.getNombre().equalsIgnoreCase(nombre)) {
                    rutina.agregarEjercicio(ex);
                    JOptionPane.showMessageDialog(null, "Ejercicio agregado a la rutina.");
                    return;
                }
            }
            JOptionPane.showMessageDialog(null, "Ejercicio no encontrado.");
        });

        botonExportar.addActionListener(e -> {
            JOptionPane.showMessageDialog(null, rutina.exportarRutina());
        });
    }
}
