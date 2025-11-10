package proyectofinalcarolinarivas;

import javax.swing.*;
import java.awt.event.*;

public class VentanaLogin extends JFrame {
    private JTextField campoUsuario;
    private JPasswordField campoContrasena;

    public VentanaLogin() {
        setTitle("Inicio de Sesión - Fidness");
        setSize(300, 200);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        JLabel etiquetaUsuario = new JLabel("Usuario:");
        etiquetaUsuario.setBounds(30, 30, 80, 25);
        add(etiquetaUsuario);

        campoUsuario = new JTextField();
        campoUsuario.setBounds(120, 30, 130, 25);
        add(campoUsuario);

        JLabel etiquetaContrasena = new JLabel("Contraseña:");
        etiquetaContrasena.setBounds(30, 70, 80, 25);
        add(etiquetaContrasena);

        campoContrasena = new JPasswordField();
        campoContrasena.setBounds(120, 70, 130, 25);
        add(campoContrasena);

        JButton botonIngresar = new JButton("Ingresar");
        botonIngresar.setBounds(90, 110, 100, 30);
        add(botonIngresar);

        botonIngresar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String usuario = campoUsuario.getText();
                String contrasena = new String(campoContrasena.getPassword());

                if (usuario.equals("admin") && contrasena.equals("1234")) {
                    dispose();
                    new VentanaPrincipal().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "Credenciales incorrectas");
                }
            }
        });
    }
}
