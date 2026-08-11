package vista;

import interfaces.LoginListener;
import modelo.RolUsuario;
import modelo.Usuario;
import seguridad.Autenticador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

/** Pantalla inicial para seleccionar y abrir la sesión de trabajo. */
public class PanelLogin extends JPanel {

    private final LoginListener listener;
    private final Autenticador autenticador;
    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private JComboBox<RolUsuario> cmbRol;

    public PanelLogin(LoginListener listener) {
        this(listener, new Autenticador());
    }

    public PanelLogin(LoginListener listener, Autenticador autenticador) {
        this.listener = listener;
        this.autenticador = autenticador;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setBackground(new Color(245, 247, 250));
        setLayout(new GridBagLayout());

        JPanel tarjeta = new JPanel(new BorderLayout(0, 18));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setPreferredSize(new Dimension(390, 390));
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 222, 230)),
                BorderFactory.createEmptyBorder(28, 34, 28, 34)));

        JPanel encabezado = new JPanel(new GridLayout(2, 1));
        encabezado.setOpaque(false);
        JLabel titulo = new JLabel("DROS", JLabel.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 30));
        titulo.setForeground(new Color(35, 53, 74));
        JLabel subtitulo = new JLabel("Inicia sesión para abrir el punto de venta", JLabel.CENTER);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitulo.setForeground(Color.GRAY);
        encabezado.add(titulo);
        encabezado.add(subtitulo);
        tarjeta.add(encabezado, BorderLayout.NORTH);

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.gridx = 0;
        restricciones.weightx = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.insets = new Insets(5, 0, 5, 0);

        cmbRol = new JComboBox<>(RolUsuario.values());
        txtUsuario = new JTextField();
        txtContrasena = new JPasswordField();
        agregarCampo(campos, restricciones, "Acceder como", cmbRol);
        agregarCampo(campos, restricciones, "Usuario", txtUsuario);
        agregarCampo(campos, restricciones, "Contraseña", txtContrasena);
        tarjeta.add(campos, BorderLayout.CENTER);

        JButton btnAcceder = new JButton("Iniciar sesión");
        btnAcceder.setBackground(new Color(40, 111, 166));
        btnAcceder.setForeground(Color.WHITE);
        btnAcceder.setFocusPainted(false);
        btnAcceder.addActionListener(e -> iniciarSesion());
        txtContrasena.addActionListener(e -> iniciarSesion());
        tarjeta.add(btnAcceder, BorderLayout.SOUTH);

        add(tarjeta);
    }

    private void agregarCampo(JPanel panel, GridBagConstraints restricciones, String texto, java.awt.Component campo) {
        restricciones.gridy++;
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("SansSerif", Font.PLAIN, 13));
        panel.add(etiqueta, restricciones);
        restricciones.gridy++;
        panel.add(campo, restricciones);
    }

    private void iniciarSesion() {
        String nombre = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());
        if (nombre.isEmpty() || contrasena.isBlank()) {
            JOptionPane.showMessageDialog(this, "Escribe tu usuario y contraseña para continuar.",
                    "Datos requeridos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Usuario usuario = autenticador.autenticar(nombre, contrasena, (RolUsuario) cmbRol.getSelectedItem());
        if (usuario == null) {
            JOptionPane.showMessageDialog(this, "Usuario, contraseña o perfil incorrecto.",
                    "Acceso denegado", JOptionPane.ERROR_MESSAGE);
            txtContrasena.setText("");
            txtContrasena.requestFocusInWindow();
            return;
        }
        listener.sesionIniciada(usuario);
        txtContrasena.setText("");
    }
}
