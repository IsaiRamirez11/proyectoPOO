import aplicacion.PuntoVentaApp;

import javax.swing.SwingUtilities;

/** Punto de entrada del sistema de punto de venta. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PuntoVentaApp().iniciar());
    }
}
