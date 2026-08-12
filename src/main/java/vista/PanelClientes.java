package vista;

import dao.ClienteDAO;
import modelo.Cliente;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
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
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

/** Vista CRUD del catálogo de clientes. */
public class PanelClientes extends JPanel {

    private static final Pattern CORREO_VALIDO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final ClienteDAO clienteDAO;
    private final DefaultTableModel modeloTabla;
    private JTable tablaClientes;
    private JTextField txtNombre;
    private JTextField txtTelefono;
    private JTextField txtCorreo;
    private JTextField txtDireccion;
    private int idSeleccionado;

    public PanelClientes() {
        this(new ClienteDAO());
    }

    /** Constructor con DAO para facilitar pruebas o cambiar la fuente de datos. */
    public PanelClientes(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
        this.modeloTabla = new DefaultTableModel(
                new String[]{"ID", "Nombre", "Teléfono", "Correo", "Dirección"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        inicializarComponentes();
        cargarClientes();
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

        JLabel titulo = new JLabel("Clientes");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        titulo.setForeground(new Color(35, 53, 74));
        encabezado.add(titulo, BorderLayout.WEST);

        JButton recargar = new JButton("Recargar");
        recargar.addActionListener(e -> cargarClientes());
        encabezado.add(recargar, BorderLayout.EAST);
        return encabezado;
    }

    private JScrollPane crearTabla() {
        tablaClientes = new JTable(modeloTabla);
        tablaClientes.setRowHeight(26);
        tablaClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaClientes.getColumnModel().getColumn(0).setMaxWidth(55);
        tablaClientes.getColumnModel().getColumn(1).setPreferredWidth(160);
        tablaClientes.getColumnModel().getColumn(2).setPreferredWidth(110);
        tablaClientes.getColumnModel().getColumn(3).setPreferredWidth(170);
        tablaClientes.getColumnModel().getColumn(4).setPreferredWidth(200);
        tablaClientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccionEnFormulario();
            }
        });
        return new JScrollPane(tablaClientes);
    }

    private JPanel crearFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 12));
        contenedor.setPreferredSize(new java.awt.Dimension(315, 0));
        contenedor.setBackground(Color.WHITE);
        contenedor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JLabel titulo = new JLabel("Datos del cliente");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        contenedor.add(titulo, BorderLayout.NORTH);

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.gridx = 0;
        restricciones.weightx = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.insets = new Insets(4, 0, 4, 0);

        txtNombre = new JTextField();
        txtTelefono = new JTextField();
        txtCorreo = new JTextField();
        txtDireccion = new JTextField();

        agregarCampo(campos, restricciones, "Nombre *", txtNombre);
        agregarCampo(campos, restricciones, "Teléfono", txtTelefono);
        agregarCampo(campos, restricciones, "Correo", txtCorreo);
        agregarCampo(campos, restricciones, "Dirección", txtDireccion);
        contenedor.add(campos, BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(2, 2, 8, 8));
        botones.setOpaque(false);
        JButton guardar = new JButton("Guardar");
        guardar.addActionListener(e -> guardarCliente());
        JButton actualizar = new JButton("Actualizar");
        actualizar.addActionListener(e -> actualizarCliente());
        JButton eliminar = new JButton("Eliminar");
        eliminar.addActionListener(e -> eliminarCliente());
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

    private void cargarClientes() {
        try {
            List<Cliente> clientes = clienteDAO.listar();
            modeloTabla.setRowCount(0);
            for (Cliente cliente : clientes) {
                modeloTabla.addRow(new Object[]{
                        cliente.getId(), cliente.getNombre(), cliente.getTelefono(),
                        cliente.getCorreo(), cliente.getDireccion()});
            }
            limpiarFormulario();
        } catch (SQLException excepcion) {
            mostrarErrorBD(excepcion);
        }
    }

    private void guardarCliente() {
        Cliente cliente = leerFormulario();
        if (cliente == null) {
            return;
        }
        try {
            clienteDAO.insertar(cliente);
            cargarClientes();
            JOptionPane.showMessageDialog(this, "Cliente guardado correctamente.", "Clientes", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException excepcion) {
            mostrarErrorBD(excepcion);
        }
    }

    private void actualizarCliente() {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un cliente de la tabla para actualizarlo.", "Clientes", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Cliente cliente = leerFormulario();
        if (cliente == null) {
            return;
        }
        cliente.setId(idSeleccionado);
        try {
            if (clienteDAO.actualizar(cliente)) {
                cargarClientes();
                JOptionPane.showMessageDialog(this, "Cliente actualizado correctamente.", "Clientes", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException excepcion) {
            mostrarErrorBD(excepcion);
        }
    }

    private void eliminarCliente() {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un cliente de la tabla para eliminarlo.", "Clientes", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Eliminar el cliente seleccionado?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (clienteDAO.eliminar(idSeleccionado)) {
                cargarClientes();
                JOptionPane.showMessageDialog(this, "Cliente eliminado correctamente.", "Clientes", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException excepcion) {
            mostrarErrorBD(excepcion);
        }
    }

    private Cliente leerFormulario() {
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();
        String direccion = txtDireccion.getText().trim();
        if (nombre.isEmpty()) {
            mostrarValidacion("El nombre es obligatorio.");
            return null;
        }
        if (!correo.isEmpty() && !CORREO_VALIDO.matcher(correo).matches()) {
            mostrarValidacion("El correo no tiene un formato válido.");
            return null;
        }
        return new Cliente(nombre, telefono, correo, direccion);
    }

    private void cargarSeleccionEnFormulario() {
        int fila = tablaClientes.getSelectedRow();
        if (fila < 0) {
            return;
        }
        idSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
        txtNombre.setText(String.valueOf(modeloTabla.getValueAt(fila, 1)));
        txtTelefono.setText(valorOVacio(modeloTabla.getValueAt(fila, 2)));
        txtCorreo.setText(valorOVacio(modeloTabla.getValueAt(fila, 3)));
        txtDireccion.setText(valorOVacio(modeloTabla.getValueAt(fila, 4)));
    }

    private String valorOVacio(Object valor) {
        return valor == null ? "" : String.valueOf(valor);
    }

    private void limpiarFormulario() {
        idSeleccionado = 0;
        if (tablaClientes != null) {
            tablaClientes.clearSelection();
        }
        txtNombre.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtDireccion.setText("");
        txtNombre.requestFocusInWindow();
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
