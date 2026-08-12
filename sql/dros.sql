-- ADVERTENCIA: este script elimina la base dros anterior y TODOS sus datos.
DROP DATABASE IF EXISTS dros;

CREATE DATABASE dros
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dros;

CREATE TABLE productos (
    id INT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255) NULL,
    precio DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_productos_codigo (codigo),
    CONSTRAINT chk_productos_precio CHECK (precio >= 0),
    CONSTRAINT chk_productos_stock CHECK (stock >= 0)
);

CREATE TABLE clientes (
    id INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    telefono VARCHAR(20) NULL,
    correo VARCHAR(120) NULL,
    direccion VARCHAR(255) NULL,
    PRIMARY KEY (id)
);

CREATE TABLE ventas (
    id INT NOT NULL AUTO_INCREMENT,
    fecha DATETIME NOT NULL,
    nombre_cliente VARCHAR(120) NOT NULL,
    total DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_ventas_total CHECK (total >= 0)
);

CREATE TABLE detalle_ventas (
    id INT NOT NULL AUTO_INCREMENT,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    codigo_producto VARCHAR(50) NOT NULL,
    nombre_producto VARCHAR(120) NOT NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    cantidad INT NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_detalle_ventas_venta
        FOREIGN KEY (id_venta) REFERENCES ventas(id),
    CONSTRAINT fk_detalle_ventas_producto
        FOREIGN KEY (id_producto) REFERENCES productos(id),
    CONSTRAINT chk_detalle_ventas_precio CHECK (precio_unitario >= 0),
    CONSTRAINT chk_detalle_ventas_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalle_ventas_subtotal CHECK (subtotal >= 0)
);
