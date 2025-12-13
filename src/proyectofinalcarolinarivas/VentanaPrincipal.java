package proyectofinalcarolinarivas;

import javax.swing.*;
import java.util.ArrayList;

public class VentanaPrincipal extends JFrame {
    private String usuarioActual;
    private String nombreRutina = "Mi Rutina";

    public VentanaPrincipal(String usuario) {
        this.usuarioActual = usuario;

        setTitle("Fidness - Ejercicios (" + usuarioActual + ")");
        setSize(540, 440);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        JButton botonAgregar = new JButton("Agregar Ejercicio");
        botonAgregar.setBounds(30, 30, 200, 30);
        add(botonAgregar);

        JButton botonVer = new JButton("Ver Ejercicios");
        botonVer.setBounds(30, 70, 200, 30);
        add(botonVer);

        JButton botonRutina = new JButton("Agregar a Rutina");
        botonRutina.setBounds(30, 110, 200, 30);
        add(botonRutina);

        JButton botonExportar = new JButton("Exportar Rutina (BD)");
        botonExportar.setBounds(30, 150, 200, 30);
        add(botonExportar);

        JButton botonExportarRed = new JButton("Exportar Rutina (Red)");
        botonExportarRed.setBounds(30, 190, 200, 30);
        add(botonExportarRed);

        // Asegura que la rutina exista para el usuario
        DBManager.crearRutinaSiNoExiste(nombreRutina, usuarioActual);

        botonAgregar.addActionListener(e -> {
            String nombre = JOptionPane.showInputDialog(this, "Nombre del ejercicio:");
            if (nombre == null || nombre.trim().isEmpty()) return;

            String tipo = JOptionPane.showInputDialog(this, "Tipo (pierna, brazo, etc):");
            if (tipo == null || tipo.trim().isEmpty()) return;

            String descripcion = JOptionPane.showInputDialog(this, "Descripción:");
            if (descripcion == null) descripcion = "";

            Ejercicio ex = new Ejercicio(nombre.trim(), tipo.trim(), descripcion.trim());
            boolean ok = DBManager.insertarEjercicio(ex, usuarioActual);
            JOptionPane.showMessageDialog(this, ok ? "Ejercicio agregado en BD." : "No se pudo agregar.");
        });

        botonVer.addActionListener(e -> {
            ArrayList<Ejercicio> lista = DBManager.listarEjercicios(usuarioActual);
            StringBuilder sb = new StringBuilder("Ejercicios:\n");
            for (Ejercicio ex : lista) {
                sb.append("- ").append(ex.toString()).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString());
        });

        botonRutina.addActionListener(e -> {
            String nombre = JOptionPane.showInputDialog(this,
                    "Nombre del ejercicio a agregar a '" + nombreRutina + "':");
            if (nombre == null || nombre.trim().isEmpty()) return;

            DBManager.crearRutinaSiNoExiste(nombreRutina, usuarioActual);
            boolean ok = DBManager.agregarEjercicioARutina(nombreRutina, usuarioActual, nombre.trim());
            JOptionPane.showMessageDialog(this, ok ? "Ejercicio agregado a la rutina."
                                                   : "Ejercicio no encontrado.");
        });

        botonExportar.addActionListener(e -> {
            String texto = DBManager.exportarRutina(nombreRutina, usuarioActual);
            JOptionPane.showMessageDialog(this, texto);
        });

               botonExportarRed.addActionListener(e -> {
            String texto = RutinaClient.exportarPorRed(usuarioActual, nombreRutina);
            JOptionPane.showMessageDialog(this, texto);
        });
    }
}