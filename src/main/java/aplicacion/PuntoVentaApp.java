package aplicacion;

import vista.VentanaPrincipal;

/** Coordina el arranque de la aplicación. */
public class PuntoVentaApp {

    private VentanaPrincipal ventanaPrincipal;

    public PuntoVentaApp() {
    }

    public void iniciar() {
        ventanaPrincipal = new VentanaPrincipal();
        ventanaPrincipal.setVisible(true);
    }
}
