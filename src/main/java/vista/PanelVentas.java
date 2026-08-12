package vista;

import dao.ProductoDAO;
import dao.VentaDAO;
import modelo.DetalleVenta;
import modelo.Producto;
import modelo.Venta;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Módulo de ventas: carrito, cobro, historial y actualización de inventario. */
public class PanelVentas extends JPanel {

    private final ProductoDAO productoDAO;
    private final VentaDAO ventaDAO;
    private final List<DetalleVenta> carrito;
    private final DefaultTableModel modeloCarrito;
    private JComboBox<Producto> cmbProductos;
    private JSpinner spnCantidad;
    private JTable tablaCarrito;
    private JTextField txtCliente;
    private JLabel lblTotal;
    private JLabel lblDisponibles;

    public PanelVentas() {
        this(new ProductoDAO(), new VentaDAO());
    }

    public PanelVentas(ProductoDAO productoDAO, VentaDAO ventaDAO) {
        this.productoDAO = productoDAO;
        this.ventaDAO = ventaDAO;
        carrito = new ArrayList<>();
        modeloCarrito = new DefaultTableModel(
                new String[]{"Código", "Producto", "Precio unitario", "Cantidad", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        inicializarComponentes();
        cargarProductos();
    }

    private void inicializarComponentes() {
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));
        setLayout(new BorderLayout(16, 16));

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearCarrito(), BorderLayout.CENTER);
        add(crearPanelCobro(), BorderLayout.EAST);
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        JLabel titulo = new JLabel("Nueva venta");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        titulo.setForeground(new Color(35, 53, 74));
        encabezado.add(titulo, BorderLayout.WEST);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        JButton historial = new JButton("Historial");
        historial.addActionListener(e -> mostrarHistorial());
        JButton recargar = new JButton("Recargar productos");
        recargar.addActionListener(e -> cargarProductos());
        acciones.add(historial);
        acciones.add(recargar);
        encabezado.add(acciones, BorderLayout.EAST);
        return encabezado;
    }

    private JPanel crearCarrito() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 14));
        contenedor.setOpaque(false);

        JPanel seleccion = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        seleccion.setOpaque(false);
        seleccion.add(new JLabel("Cliente:"));
        txtCliente = new JTextField();
        txtCliente.setPreferredSize(new Dimension(180, 30));
        seleccion.add(txtCliente);
        seleccion.add(new JLabel("Producto:"));
        cmbProductos = new JComboBox<>();
        cmbProductos.setPreferredSize(new Dimension(300, 30));
        cmbProductos.setRenderer(new ProductoRenderer());
        cmbProductos.addActionListener(e -> actualizarDisponibles());
        seleccion.add(cmbProductos);
        seleccion.add(new JLabel("Cantidad:"));
        spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        spnCantidad.setPreferredSize(new Dimension(70, 30));
        seleccion.add(spnCantidad);
        JButton agregar = new JButton("Agregar al carrito");
        agregar.addActionListener(e -> agregarAlCarrito());
        seleccion.add(agregar);
        lblDisponibles = new JLabel("Stock disponible: -");
        lblDisponibles.setForeground(Color.DARK_GRAY);
        seleccion.add(lblDisponibles);
        contenedor.add(seleccion, BorderLayout.NORTH);

        tablaCarrito = new JTable(modeloCarrito);
        tablaCarrito.setRowHeight(27);
        tablaCarrito.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        contenedor.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);
        return contenedor;
    }

    private JPanel crearPanelCobro() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setPreferredSize(new Dimension(260, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));

        JLabel titulo = new JLabel("Resumen");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        panel.add(titulo, BorderLayout.NORTH);

        JPanel total = new JPanel(new GridLayout(2, 1, 0, 5));
        total.setOpaque(false);
        JLabel textoTotal = new JLabel("TOTAL A COBRAR");
        textoTotal.setForeground(Color.GRAY);
        lblTotal = new JLabel("$0.00");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 27));
        lblTotal.setForeground(new Color(25, 112, 73));
        total.add(textoTotal);
        total.add(lblTotal);
        panel.add(total, BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(3, 1, 0, 9));
        botones.setOpaque(false);
        JButton eliminar = new JButton("Quitar seleccionado");
        eliminar.addActionListener(e -> quitarDelCarrito());
        JButton cancelar = new JButton("Cancelar venta");
        cancelar.addActionListener(e -> limpiarVenta());
        JButton cobrar = new JButton("Cobrar venta");
        cobrar.setBackground(new Color(25, 112, 73));
        cobrar.setForeground(Color.WHITE);
        cobrar.setFocusPainted(false);
        cobrar.addActionListener(e -> cobrarVenta());
        botones.add(eliminar);
        botones.add(cancelar);
        botones.add(cobrar);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private void cargarProductos() {
        try {
            List<Producto> productos = productoDAO.listar();
            cmbProductos.removeAllItems();
            for (Producto producto : productos) {
                if (producto.getStock() > 0) {
                    cmbProductos.addItem(producto);
                }
            }
            actualizarDisponibles();
        } catch (SQLException excepcion) {
            mostrarErrorBD(excepcion);
        }
    }

    private void actualizarDisponibles() {
        Producto producto = (Producto) cmbProductos.getSelectedItem();
        lblDisponibles.setText(producto == null ? "Stock disponible: -" : "Stock disponible: " + producto.getStock());
    }

    private void agregarAlCarrito() {
        Producto producto = (Producto) cmbProductos.getSelectedItem();
        if (producto == null) {
            JOptionPane.showMessageDialog(this, "No hay productos con existencias disponibles.", "Ventas", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int cantidad = (int) spnCantidad.getValue();
        DetalleVenta detalleExistente = buscarDetalle(producto.getId());
        int cantidadActual = detalleExistente == null ? 0 : detalleExistente.getCantidad();
        if (cantidad + cantidadActual > producto.getStock()) {
            JOptionPane.showMessageDialog(this, "La cantidad supera las existencias del producto.", "Stock insuficiente", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (detalleExistente == null) {
            carrito.add(new DetalleVenta(producto.getId(), producto.getCodigo(), producto.getNombre(), producto.getPrecio(), cantidad));
        } else {
            detalleExistente.setCantidad(cantidadActual + cantidad);
        }
        actualizarCarrito();
    }

    private DetalleVenta buscarDetalle(int idProducto) {
        return carrito.stream().filter(detalle -> detalle.getIdProducto() == idProducto).findFirst().orElse(null);
    }

    private void quitarDelCarrito() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto del carrito.", "Ventas", JOptionPane.WARNING_MESSAGE);
            return;
        }
        carrito.remove(fila);
        actualizarCarrito();
    }

    private void actualizarCarrito() {
        modeloCarrito.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleVenta detalle : carrito) {
            modeloCarrito.addRow(new Object[]{detalle.getCodigoProducto(), detalle.getNombreProducto(),
                    detalle.getPrecioUnitario(), detalle.getCantidad(), detalle.getSubtotal()});
            total = total.add(detalle.getSubtotal());
        }
        lblTotal.setText("$" + total.setScale(2));
    }

    private void cobrarVenta() {
        if (carrito.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agrega productos antes de cobrar.", "Ventas", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nombreCliente = txtCliente.getText().trim();
        if (nombreCliente.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe el nombre del cliente para continuar.",
                    "Cliente requerido", JOptionPane.WARNING_MESSAGE);
            txtCliente.requestFocusInWindow();
            return;
        }
        Venta venta = new Venta(nombreCliente, carrito);
        int respuesta = JOptionPane.showConfirmDialog(this,
                "Cliente: " + nombreCliente + "\n¿Confirmar cobro por $" + venta.getTotal().setScale(2) + "?",
                "Confirmar venta", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            ventaDAO.registrar(venta);
            mostrarTicket(venta);
            limpiarVenta();
            cargarProductos();
        } catch (IllegalArgumentException excepcion) {
            JOptionPane.showMessageDialog(this, excepcion.getMessage(), "No se pudo completar la venta", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException excepcion) {
            mostrarErrorBD(excepcion);
        }
    }

    private void limpiarVenta() {
        carrito.clear();
        txtCliente.setText("");
        actualizarCarrito();
    }

    private void mostrarTicket(Venta venta) {
        StringBuilder ticket = new StringBuilder();
        ticket.append("DROS - PUNTO DE VENTA\n");
        ticket.append("================================\n");
        ticket.append("Ticket: #").append(venta.getId()).append('\n');
        ticket.append("Fecha: ").append(venta.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append('\n');
        ticket.append("Cliente: ").append(venta.getNombreCliente()).append("\n\n");
        for (DetalleVenta detalle : venta.getDetalles()) {
            ticket.append(detalle.getNombreProducto()).append('\n');
            ticket.append("  ").append(detalle.getCantidad()).append(" x $")
                    .append(detalle.getPrecioUnitario().setScale(2)).append(" = $")
                    .append(detalle.getSubtotal().setScale(2)).append('\n');
        }
        ticket.append("================================\n");
        ticket.append("TOTAL PAGADO: $").append(venta.getTotal().setScale(2)).append('\n');
        ticket.append("Gracias por su compra.");

        javax.swing.JTextArea areaTicket = new javax.swing.JTextArea(ticket.toString());
        areaTicket.setEditable(false);
        areaTicket.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane panel = new JScrollPane(areaTicket);
        panel.setPreferredSize(new Dimension(390, 360));
        JOptionPane.showMessageDialog(this, panel, "Ticket de venta", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarHistorial() {
        try {
            List<Venta> ventas = ventaDAO.listar();
            DefaultTableModel modelo = new DefaultTableModel(new String[]{"Folio", "Fecha", "Cliente", "Total"}, 0) {
                @Override
                public boolean isCellEditable(int fila, int columna) { return false; }
            };
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            for (Venta venta : ventas) {
                modelo.addRow(new Object[]{venta.getId(), venta.getFecha().format(formato), venta.getNombreCliente(),
                        "$" + venta.getTotal().setScale(2)});
            }
            JTable tabla = new JTable(modelo);
            JScrollPane panel = new JScrollPane(tabla);
            panel.setPreferredSize(new Dimension(460, 270));
            JOptionPane.showMessageDialog(this, panel, "Historial de ventas", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException excepcion) {
            mostrarErrorBD(excepcion);
        }
    }

    private void mostrarErrorBD(SQLException excepcion) {
        JOptionPane.showMessageDialog(this, "No se pudo procesar la información de ventas.\n" + excepcion.getMessage()
                + "\n\nConfirma que ejecutaste sql/dros.sql en Workbench.", "Error de base de datos", JOptionPane.ERROR_MESSAGE);
    }

    private static class ProductoRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(javax.swing.JList<?> lista, Object valor, int indice,
                                                       boolean seleccionado, boolean enfocado) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, enfocado);
            if (valor instanceof Producto producto) {
                setText(producto.getCodigo() + " - " + producto.getNombre() + " | $" + producto.getPrecio());
            }
            return this;
        }
    }
}
