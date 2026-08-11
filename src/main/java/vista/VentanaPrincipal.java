package vista;

import interfaces.MenuListener;
import modelo.Usuario;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;

/** Ventana contenedora de los módulos del punto de venta. */
public class VentanaPrincipal extends JFrame implements MenuListener {

    private CardLayout cardLayout;
    private JPanel panelContenido;
    private PanelMenu panelMenu;

    public VentanaPrincipal() {
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setTitle("DROS | Punto de venta");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 650));
        setSize(1180, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        panelMenu = new PanelMenu();
        panelMenu.setMenuListener(this);
        panelMenu.setVisible(false);
        add(panelMenu, BorderLayout.WEST);

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.add(new PanelLogin(this::iniciarSesion), "LOGIN");
        panelContenido.add(new PanelInicio(), "INICIO");
        panelContenido.add(new PanelProductos(), "PRODUCTOS");
        panelContenido.add(new PanelEnConstruccion("Módulo de clientes"), "CLIENTES");
        panelContenido.add(new PanelEnConstruccion("Módulo de ventas"), "VENTAS");
        add(panelContenido, BorderLayout.CENTER);

        mostrarVista("LOGIN");
    }

    public void agregarVista(String nombre, JPanel panel) {
        panelContenido.add(panel, nombre);
    }

    public void mostrarVista(String nombre) {
        cardLayout.show(panelContenido, nombre);
    }

    @Override
    public void opcionSeleccionada(String opcion) {
        if ("CERRAR_SESION".equals(opcion)) {
            panelMenu.setVisible(false);
            setTitle("DROS | Punto de venta");
            mostrarVista("LOGIN");
            revalidate();
            return;
        }
        mostrarVista(opcion);
    }

    private void iniciarSesion(Usuario usuario) {
        panelMenu.mostrarSesion(usuario);
        panelMenu.setVisible(true);
        setTitle("DROS | Punto de venta - " + usuario.getRol().getNombreVisible());
        mostrarVista("INICIO");
        revalidate();
    }
}
