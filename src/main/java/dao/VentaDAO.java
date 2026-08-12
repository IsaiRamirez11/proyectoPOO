package dao;

import conexion.ConexionBD;
import modelo.DetalleVenta;
import modelo.Venta;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Guarda ventas y descuenta existencias de manera atómica. */
public class VentaDAO {

    public void registrar(Venta venta) throws SQLException {
        if (venta.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un producto a la venta.");
        }

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                actualizarPreciosYValidarStock(conexion, venta.getDetalles());
                venta.recalcularTotal();
                insertarVenta(conexion, venta);
                insertarDetallesYDescontarStock(conexion, venta);
                conexion.commit();
            } catch (SQLException | RuntimeException excepcion) {
                conexion.rollback();
                throw excepcion;
            }
        }
    }

    public List<Venta> listar() throws SQLException {
        String sql = "SELECT id, fecha, nombre_cliente, total FROM ventas ORDER BY fecha DESC, id DESC";
        List<Venta> ventas = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Timestamp fecha = resultado.getTimestamp("fecha");
                ventas.add(new Venta(resultado.getInt("id"),
                        fecha == null ? null : fecha.toLocalDateTime(), resultado.getString("nombre_cliente"),
                        resultado.getBigDecimal("total")));
            }
        }
        return ventas;
    }

    private void actualizarPreciosYValidarStock(Connection conexion, List<DetalleVenta> detalles) throws SQLException {
        String sql = "SELECT codigo, nombre, precio, stock FROM productos WHERE id = ? FOR UPDATE";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            for (DetalleVenta detalle : detalles) {
                sentencia.setInt(1, detalle.getIdProducto());
                try (ResultSet resultado = sentencia.executeQuery()) {
                    if (!resultado.next()) {
                        throw new IllegalArgumentException("Un producto del carrito ya no existe.");
                    }
                    int stockDisponible = resultado.getInt("stock");
                    if (detalle.getCantidad() > stockDisponible) {
                        throw new IllegalArgumentException("Stock insuficiente para: " + resultado.getString("nombre")
                                + ". Disponible: " + stockDisponible);
                    }
                    detalle.setCodigoProducto(resultado.getString("codigo"));
                    detalle.setNombreProducto(resultado.getString("nombre"));
                    detalle.setPrecioUnitario(resultado.getBigDecimal("precio"));
                }
            }
        }
    }

    private void insertarVenta(Connection conexion, Venta venta) throws SQLException {
        String sql = "INSERT INTO ventas (fecha, nombre_cliente, total) VALUES (?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            venta.setFecha(LocalDateTime.now());
            sentencia.setTimestamp(1, Timestamp.valueOf(venta.getFecha()));
            sentencia.setString(2, venta.getNombreCliente());
            sentencia.setBigDecimal(3, venta.getTotal());
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    venta.setId(claves.getInt(1));
                }
            }
        }
    }

    private void insertarDetallesYDescontarStock(Connection conexion, Venta venta) throws SQLException {
        String insertarDetalle = "INSERT INTO detalle_ventas "
                + "(id_venta, id_producto, codigo_producto, nombre_producto, precio_unitario, cantidad, subtotal) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String descontarStock = "UPDATE productos SET stock = stock - ? WHERE id = ?";
        try (PreparedStatement detalleSql = conexion.prepareStatement(insertarDetalle);
             PreparedStatement productoSql = conexion.prepareStatement(descontarStock)) {
            for (DetalleVenta detalle : venta.getDetalles()) {
                detalleSql.setInt(1, venta.getId());
                detalleSql.setInt(2, detalle.getIdProducto());
                detalleSql.setString(3, detalle.getCodigoProducto());
                detalleSql.setString(4, detalle.getNombreProducto());
                detalleSql.setBigDecimal(5, detalle.getPrecioUnitario());
                detalleSql.setInt(6, detalle.getCantidad());
                detalleSql.setBigDecimal(7, detalle.getSubtotal());
                detalleSql.addBatch();

                productoSql.setInt(1, detalle.getCantidad());
                productoSql.setInt(2, detalle.getIdProducto());
                productoSql.addBatch();
            }
            detalleSql.executeBatch();
            productoSql.executeBatch();
        }
    }
}
