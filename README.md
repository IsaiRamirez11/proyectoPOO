# DROS - Punto de venta

Proyecto Java Swing orientado a objetos, con MySQL y arquitectura por capas: modelos, DAO, conexión y paneles de interfaz.

## Módulos funcionales

- **Productos y stock:** alta, consulta, edición y eliminación de productos.
- **Clientes:** alta, consulta, edición y eliminación de clientes, con validación básica de correo.
- **Ventas:** solicita el nombre del cliente, permite crear un carrito, valida stock, registra la venta, descuenta las existencias y muestra un ticket e historial.

## Preparación

1. Inicia MySQL/XAMPP.
2. Ejecuta por completo [sql/dros.sql](sql/dros.sql) en MySQL Workbench. El script borra y vuelve a crear la base `dros` con todas las tablas necesarias.
3. Abre el proyecto como Maven para descargar `mysql-connector-j`.
4. Configura tu conexión local en `config/database.properties` y ejecuta `Main`.

El archivo de configuración local está ignorado por Git; cada integrante debe usar su propia contraseña de MySQL.
