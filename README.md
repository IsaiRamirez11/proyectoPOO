# DROS - Punto de venta

Proyecto Java Swing con el mismo esquema de navegación de GameHUB: una `VentanaPrincipal`, un menú lateral y vistas intercambiables mediante `CardLayout`.

Al iniciar se muestra un acceso con los perfiles **Administrador** y **Caja**; abre la sesión de trabajo y permite cerrarla desde el menú. Las credenciales locales predeterminadas son `admin` / `admin123` y `caja` / `caja123`, editables solo en `config/database.properties`. El módulo terminado es **Productos y stock**. Permite registrar, consultar, seleccionar, actualizar y eliminar productos mediante MySQL. Las vistas de Clientes y Ventas son marcadores listos para que el resto del equipo agregue sus propios paneles y DAO.

## Estructura

```text
src/main/java/
  aplicacion/      PuntoVentaApp: arranque de la aplicación
  conexion/        ConexionBD: configuración central de MySQL
  dao/             ProductoDAO: operaciones CRUD SQL
  modelo/          Producto: entidad y constructores
  vista/           VentanaPrincipal, PanelMenu y paneles Swing
  interfaces/      MenuListener: comunicación menú-ventana
sql/dros.sql       base de datos y tabla productos
```

## Preparación

1. Inicia MySQL/XAMPP.
2. Ejecuta el archivo `sql/dros.sql` en phpMyAdmin o MySQL Workbench.
3. Abre el proyecto como Maven para que descargue `mysql-connector-j`.
4. Ejecuta la clase `Main`.

Por defecto se conecta a `jdbc:mysql://localhost:3306/dros` con usuario `root` y contraseña vacía. Para una instalación local, copia `config/database.properties.example` como `config/database.properties` y coloca tus datos. Este segundo archivo está ignorado por Git, por lo que ninguna contraseña se comparte. Si cada integrante usa otra configuración, tampoco debe modificar `ConexionBD`; puede pasar propiedades de JVM:

```text
-Ddb.url=jdbc:mysql://localhost:3306/dros -Ddb.usuario=root -Ddb.password=tu_password
```

También acepta las variables de entorno `DB_URL`, `DB_USUARIO` y `DB_PASSWORD`.

## Para integrar los demás módulos

Cada equipo puede crear, por ejemplo, `modelo.Cliente`, `dao.ClienteDAO` y `vista.PanelClientes`. Después reemplaza el `PanelEnConstruccion` correspondiente en `vista/VentanaPrincipal.java`, conservando las claves `CLIENTES` y `VENTAS` del menú.
