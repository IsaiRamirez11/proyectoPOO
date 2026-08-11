package vista;

import interfaces.MenuListener;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;

/** Ventana contenedora de los módulos del punto de venta. */
public class VentanaPrincipal extends JFrame implements MenuListener {

    private CardLayout cardLayout;
    private JPanel panelContenido;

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

        PanelMenu panelMenu = new PanelMenu();
        panelMenu.setMenuListener(this);
        add(panelMenu, BorderLayout.WEST);

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.add(new PanelInicio(), "INICIO");
        panelContenido.add(new PanelProductos(), "PRODUCTOS");
        panelContenido.add(new PanelEnConstruccion("Módulo de clientes"), "CLIENTES");
        panelContenido.add(new PanelEnConstruccion("Módulo de ventas"), "VENTAS");
        add(panelContenido, BorderLayout.CENTER);

        mostrarVista("INICIO");
    }

    public void agregarVista(String nombre, JPanel panel) {
        panelContenido.add(panel, nombre);
    }

    public void mostrarVista(String nombre) {
        cardLayout.show(panelContenido, nombre);
    }

    @Override
    public void opcionSeleccionada(String opcion) {
        mostrarVista(opcion);
    }
}
