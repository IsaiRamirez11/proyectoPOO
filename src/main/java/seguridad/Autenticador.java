package seguridad;

import modelo.RolUsuario;
import modelo.Usuario;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Valida el acceso local de Administrador o Caja. */
public class Autenticador {

    private final Properties credenciales;

    public Autenticador() {
        credenciales = cargarCredenciales();
    }

    public Usuario autenticar(String nombre, String contrasena, RolUsuario rol) {
        String prefijo = rol == RolUsuario.ADMINISTRADOR ? "app.admin" : "app.caja";
        String usuarioConfigurado = credenciales.getProperty(prefijo + ".usuario");
        String contrasenaConfigurada = credenciales.getProperty(prefijo + ".contrasena");

        if (nombre.equals(usuarioConfigurado) && contrasena.equals(contrasenaConfigurada)) {
            return new Usuario(nombre, rol);
        }
        return null;
    }

    private Properties cargarCredenciales() {
        Properties propiedades = new Properties();
        Path archivo = Path.of("config", "database.properties");
        try (InputStream entrada = Files.newInputStream(archivo)) {
            propiedades.load(entrada);
        } catch (IOException excepcion) {
            System.err.println("No se pudo leer config/database.properties: " + excepcion.getMessage());
        }
        return propiedades;
    }
}
