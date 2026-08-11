package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Centraliza la conexión a MySQL.
 *
 * Los datos se pueden cambiar sin editar el código usando propiedades de JVM:
 * -Ddb.url=... -Ddb.usuario=... -Ddb.password=...
 */
public final class ConexionBD {

    private static final Properties CONFIGURACION_LOCAL = cargarConfiguracionLocal();
    private static final String URL = obtenerConfiguracion(
            "db.url", "DB_URL", "jdbc:mysql://localhost:3306/dros?useSSL=false&serverTimezone=America/Mexico_City");
    private static final String USUARIO = obtenerConfiguracion("db.usuario", "DB_USUARIO", "root");
    private static final String PASSWORD = obtenerConfiguracion("db.password", "DB_PASSWORD", "");

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }

    private static String obtenerConfiguracion(String propiedad, String variableEntorno, String valorPredeterminado) {
        String valor = System.getProperty(propiedad);
        if (valor == null || valor.isBlank()) {
            valor = System.getenv(variableEntorno);
        }
        if (valor == null || valor.isBlank()) {
            valor = CONFIGURACION_LOCAL.getProperty(propiedad);
        }
        return valor == null || valor.isBlank() ? valorPredeterminado : valor;
    }

    /** Lee datos personales de conexión sin incluirlos en el repositorio. */
    private static Properties cargarConfiguracionLocal() {
        Properties propiedades = new Properties();
        Path archivo = Path.of("config", "database.properties");
        if (!Files.exists(archivo)) {
            return propiedades;
        }
        try (InputStream entrada = Files.newInputStream(archivo)) {
            propiedades.load(entrada);
        } catch (IOException excepcion) {
            System.err.println("No se pudo leer config/database.properties: " + excepcion.getMessage());
        }
        return propiedades;
    }
}
