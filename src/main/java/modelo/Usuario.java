package modelo;

/** Datos de la sesión activa en la aplicación. */
public class Usuario {

    private String nombre;
    private RolUsuario rol;

    public Usuario() {
    }

    public Usuario(String nombre, RolUsuario rol) {
        this.nombre = nombre;
        this.rol = rol;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }
}
