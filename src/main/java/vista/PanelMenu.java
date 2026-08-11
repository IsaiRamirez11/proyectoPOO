package vista;

import interfaces.MenuListener;
import modelo.Usuario;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

/** Menú lateral que comunica las vistas con la ventana principal. */
public class PanelMenu extends JPanel {

    private MenuListener listener;
    private JLabel lblSesion;

    public PanelMenu() {
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setBackground(new Color(35, 53, 74));
        setPreferredSize(new Dimension(245, 650));
        setBorder(BorderFactory.createEmptyBorder(26, 18, 24, 18));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("DROS");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 30));
        titulo.setAlignmentX(CENTER_ALIGNMENT);
        add(titulo);

        JLabel subtitulo = new JLabel("Punto de venta");
        subtitulo.setForeground(new Color(190, 210, 225));
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitulo.setAlignmentX(CENTER_ALIGNMENT);
        add(subtitulo);
        lblSesion = new JLabel("Sin sesión");
        lblSesion.setForeground(new Color(190, 210, 225));
        lblSesion.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSesion.setAlignmentX(CENTER_ALIGNMENT);
        add(Box.createVerticalStrut(8));
        add(lblSesion);
        add(Box.createVerticalStrut(38));

        agregarBoton("Inicio", "INICIO");
        agregarBoton("Productos y stock", "PRODUCTOS");
        agregarBoton("Clientes (pendiente)", "CLIENTES");
        agregarBoton("Ventas (pendiente)", "VENTAS");
        add(Box.createVerticalGlue());

        JButton cerrarSesion = crearBoton("Cerrar sesión");
        cerrarSesion.addActionListener(e -> {
            if (listener != null) {
                listener.opcionSeleccionada("CERRAR_SESION");
            }
        });
        add(cerrarSesion);
        add(Box.createVerticalStrut(12));

        JButton salir = crearBoton("Salir");
        salir.addActionListener(e -> System.exit(0));
        add(salir);
    }

    private void agregarBoton(String texto, String opcion) {
        JButton boton = crearBoton(texto);
        boton.addActionListener(e -> {
            if (listener != null) {
                listener.opcionSeleccionada(opcion);
            }
        });
        add(boton);
        add(Box.createVerticalStrut(12));
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        boton.setAlignmentX(CENTER_ALIGNMENT);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setBackground(new Color(57, 80, 105));
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("SansSerif", Font.PLAIN, 15));
        return boton;
    }

    public void setMenuListener(MenuListener listener) {
        this.listener = listener;
    }

    public void mostrarSesion(Usuario usuario) {
        lblSesion.setText(usuario.getNombre() + " | " + usuario.getRol().getNombreVisible());
    }
}
