package modelo;

/** Perfiles iniciales del punto de venta. */
public enum RolUsuario {
    ADMINISTRADOR("Administrador"),
    CAJA("Caja");

    private final String nombreVisible;

    RolUsuario(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    @Override
    public String toString() {
        return nombreVisible;
    }
}
