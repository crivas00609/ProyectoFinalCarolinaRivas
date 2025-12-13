package proyectofinalcarolinarivas;

import javax.swing.*;

public class VentanaLogin extends JFrame {
    private JTextField campoUsuario;
    private JPasswordField campoContrasena;

    public VentanaLogin() {
        setTitle("Inicio de Sesión - Fidness");
        setSize(360, 240);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        JLabel etiquetaUsuario = new JLabel("Usuario:");
        etiquetaUsuario.setBounds(30, 30, 100, 25);
        add(etiquetaUsuario);

        campoUsuario = new JTextField();
        campoUsuario.setBounds(140, 30, 170, 25);
        add(campoUsuario);

        JLabel etiquetaContrasena = new JLabel("Contraseña:");
        etiquetaContrasena.setBounds(30, 70, 100, 25);
        add(etiquetaContrasena);

        campoContrasena = new JPasswordField();
        campoContrasena.setBounds(140, 70, 170, 25);
        add(campoContrasena);

        JButton botonIngresar = new JButton("Ingresar");
        botonIngresar.setBounds(40, 120, 120, 30);
        add(botonIngresar);

        JButton botonRegistrar = new JButton("Registrarme");
        botonRegistrar.setBounds(180, 120, 130, 30);
        add(botonRegistrar);

        botonIngresar.addActionListener(e -> {
            String usuario = campoUsuario.getText().trim();
            String contrasena = new String(campoContrasena.getPassword());
            if (DBManager.validarUsuario(usuario, contrasena)) {
                dispose();
                new VentanaPrincipal(usuario).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Credenciales incorrectas o usuario no registrado.");
            }
        });

        botonRegistrar.addActionListener(e -> {
            String usuario = campoUsuario.getText().trim();
            String contrasena = new String(campoContrasena.getPassword());
            if (usuario.isEmpty() || contrasena.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Por favor, complete usuario y contraseña.");
                return;
            }
            boolean ok = DBManager.crearUsuario(usuario, contrasena);
            JOptionPane.showMessageDialog(this, ok
                                       ? "Usuario creado correctamente. Ya puedes ingresar."
                    : "No se pudo crear el usuario (posible duplicado).");
        });
    }
}


