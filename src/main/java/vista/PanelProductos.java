package vista;

import dao.ProductoDAO;
import modelo.Producto;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/** Vista CRUD del catálogo y existencias de productos. */
public class PanelProductos extends JPanel {

    private final ProductoDAO productoDAO;
    private final DefaultTableModel modeloTabla;
    private JTable tablaProductos;
    private JTextField txtCodigo;
    private JTextField txtNombre;
    private JTextArea txtDescripcion;
    private JTextField txtPrecio;
    private JTextField txtStock;
    private int idSeleccionado;

    public PanelProductos() {
        this(new ProductoDAO());
    }

    /** Constructor con DAO para facilitar pruebas o cambiar la fuente de datos. */
    public PanelProductos(ProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
        this.modeloTabla = new DefaultTableModel(
                new String[]{"ID", "Código", "Nombre", "Descripción", "Precio", "Stock"}, 0) {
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
        add(crearTabla(), BorderLayout.CENTER);
        add(crearFormulario(), BorderLayout.EAST);
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JLabel titulo = new JLabel("Productos y stock");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        titulo.setForeground(new Color(35, 53, 74));
        encabezado.add(titulo, BorderLayout.WEST);

        JButton recargar = new JButton("Recargar");
        recargar.addActionListener(e -> cargarProductos());
        encabezado.add(recargar, BorderLayout.EAST);
        return encabezado;
    }

    private JScrollPane crearTabla() {
        tablaProductos = new JTable(modeloTabla);
        tablaProductos.setRowHeight(26);
        tablaProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaProductos.getColumnModel().getColumn(0).setMaxWidth(55);
        tablaProductos.getColumnModel().getColumn(1).setPreferredWidth(90);
        tablaProductos.getColumnModel().getColumn(2).setPreferredWidth(150);
        tablaProductos.getColumnModel().getColumn(3).setPreferredWidth(210);
        tablaProductos.getColumnModel().getColumn(4).setPreferredWidth(80);
        tablaProductos.getColumnModel().getColumn(5).setPreferredWidth(60);
        tablaProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccionEnFormulario();
            }
        });
        return new JScrollPane(tablaProductos);
    }

    private JPanel crearFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 12));
        contenedor.setPreferredSize(new java.awt.Dimension(315, 0));
        contenedor.setBackground(Color.WHITE);
        contenedor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JLabel titulo = new JLabel("Datos del producto");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        contenedor.add(titulo, BorderLayout.NORTH);

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.gridx = 0;
        restricciones.weightx = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.insets = new Insets(4, 0, 4, 0);

        txtCodigo = new JTextField();
        txtNombre = new JTextField();
        txtDescripcion = new JTextArea(3, 20);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        txtPrecio = new JTextField();
        txtStock = new JTextField();

        agregarCampo(campos, restricciones, "Código *", txtCodigo);
        agregarCampo(campos, restricciones, "Nombre *", txtNombre);
        agregarCampo(campos, restricciones, "Descripción", new JScrollPane(txtDescripcion));
        agregarCampo(campos, restricciones, "Precio *", txtPrecio);
        agregarCampo(campos, restricciones, "Stock *", txtStock);
        contenedor.add(campos, BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(2, 2, 8, 8));
        botones.setOpaque(false);
        JButton guardar = new JButton("Guardar");
        guardar.addActionListener(e -> guardarProducto());
        JButton actualizar = new JButton("Actualizar");
        actualizar.addActionListener(e -> actualizarProducto());
        JButton eliminar = new JButton("Eliminar");
        eliminar.addActionListener(e -> eliminarProducto());
        JButton limpiar = new JButton("Limpiar");
        limpiar.addActionListener(e -> limpiarFormulario());
        botones.add(guardar);
        botones.add(actualizar);
        botones.add(eliminar);
        botones.add(limpiar);
        contenedor.add(botones, BorderLayout.SOUTH);
        return contenedor;
    }

    private void agregarCampo(JPanel panel, GridBagConstraints restricciones, String etiqueta, java.awt.Component campo) {
        restricciones.gridy++;
        JLabel label = new JLabel(etiqueta);
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        panel.add(label, restricciones);
        restricciones.gridy++;
        panel.add(campo, restricciones);
    }

    private void cargarProductos() {
        try {
            List<Producto> productos = productoDAO.listar();
            modeloTabla.setRowCount(0);
            for (Producto producto : productos) {
                modeloTabla.addRow(new Object[]{
                        producto.getId(), producto.getCodigo(), producto.getNombre(), producto.getDescripcion(),
                        producto.getPrecio(), producto.getStock()});
            }
            limpiarFormulario();
        } catch (SQLException excepcion) {
            mostrarErrorBD(excepcion);
        }
    }

    private void guardarProducto() {
        Producto producto = leerFormulario();
        if (producto == null) {
            return;
        }
        try {
            productoDAO.insertar(producto);
            cargarProductos();
            JOptionPane.showMessageDialog(this, "Producto guardado correctamente.", "Productos", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException excepcion) {
            mostrarErrorBD(excepcion);
        }
    }

    private void actualizarProducto() {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto de la tabla para actualizarlo.", "Productos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Producto producto = leerFormulario();
        if (producto == null) {
            return;
        }
        producto.setId(idSeleccionado);
        try {
            if (productoDAO.actualizar(producto)) {
                cargarProductos();
                JOptionPane.showMessageDialog(this, "Producto actualizado correctamente.", "Productos", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException excepcion) {
            mostrarErrorBD(excepcion);
        }
    }

    private void eliminarProducto() {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto de la tabla para eliminarlo.", "Productos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Eliminar el producto seleccionado?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (productoDAO.eliminar(idSeleccionado)) {
                cargarProductos();
                JOptionPane.showMessageDialog(this, "Producto eliminado correctamente.", "Productos", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException excepcion) {
            mostrarErrorBD(excepcion);
        }
    }

    private Producto leerFormulario() {
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        if (codigo.isEmpty() || nombre.isEmpty()) {
            mostrarValidacion("El código y el nombre son obligatorios.");
            return null;
        }
        try {
            BigDecimal precio = new BigDecimal(txtPrecio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());
            if (precio.signum() < 0 || stock < 0) {
                mostrarValidacion("El precio y el stock no pueden ser negativos.");
                return null;
            }
            return new Producto(codigo, nombre, descripcion, precio, stock);
        } catch (NumberFormatException excepcion) {
            mostrarValidacion("Precio y stock deben ser valores numéricos válidos.");
            return null;
        }
    }

    private void cargarSeleccionEnFormulario() {
        int fila = tablaProductos.getSelectedRow();
        if (fila < 0) {
            return;
        }
        idSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
        txtCodigo.setText(String.valueOf(modeloTabla.getValueAt(fila, 1)));
        txtNombre.setText(String.valueOf(modeloTabla.getValueAt(fila, 2)));
        Object descripcion = modeloTabla.getValueAt(fila, 3);
        txtDescripcion.setText(descripcion == null ? "" : String.valueOf(descripcion));
        txtPrecio.setText(String.valueOf(modeloTabla.getValueAt(fila, 4)));
        txtStock.setText(String.valueOf(modeloTabla.getValueAt(fila, 5)));
    }

    private void limpiarFormulario() {
        idSeleccionado = 0;
        if (tablaProductos != null) {
            tablaProductos.clearSelection();
        }
        txtCodigo.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        txtCodigo.requestFocusInWindow();
    }

    private void mostrarValidacion(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Datos inválidos", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarErrorBD(SQLException excepcion) {
        JOptionPane.showMessageDialog(this,
                "No se pudo conectar o actualizar la base de datos.\n" + excepcion.getMessage()
                        + "\n\nVerifica que MySQL esté iniciado y ejecuta sql/dros.sql.",
                "Error de base de datos", JOptionPane.ERROR_MESSAGE);
    }
}
