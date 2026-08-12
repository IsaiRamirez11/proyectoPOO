package modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Entidad que agrupa los detalles y total de una venta. */
public class Venta {

    private int id;
    private LocalDateTime fecha;
    private String nombreCliente;
    private BigDecimal total;
    private List<DetalleVenta> detalles;

    public Venta() {
        detalles = new ArrayList<>();
        total = BigDecimal.ZERO;
    }

    public Venta(String nombreCliente, List<DetalleVenta> detalles) {
        this();
        this.nombreCliente = nombreCliente;
        this.detalles = new ArrayList<>(detalles);
        recalcularTotal();
    }

    public Venta(int id, LocalDateTime fecha, String nombreCliente, BigDecimal total) {
        this();
        this.id = id;
        this.fecha = fecha;
        this.nombreCliente = nombreCliente;
        this.total = total;
    }

    public void recalcularTotal() {
        total = detalles.stream()
                .map(DetalleVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public List<DetalleVenta> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVenta> detalles) { this.detalles = new ArrayList<>(detalles); recalcularTotal(); }
}
