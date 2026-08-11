package vista;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;

/** Pantalla inicial del sistema. */
public class PanelInicio extends JPanel {

    public PanelInicio() {
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(50, 60, 50, 60));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        add(Box.createVerticalGlue());

        JLabel titulo = new JLabel("Bienvenido al punto de venta DROS");
        titulo.setAlignmentX(CENTER_ALIGNMENT);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 30));
        titulo.setForeground(new Color(35, 53, 74));
        add(titulo);
        add(Box.createVerticalStrut(16));

        JLabel descripcion = new JLabel("Administra el catálogo y las existencias desde Productos y stock.");
        descripcion.setAlignmentX(CENTER_ALIGNMENT);
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 17));
        descripcion.setForeground(Color.DARK_GRAY);
        add(descripcion);
        add(Box.createVerticalStrut(8));

        JLabel nota = new JLabel("Los módulos de Clientes y Ventas quedan listos para que el equipo los implemente.");
        nota.setAlignmentX(CENTER_ALIGNMENT);
        nota.setFont(new Font("SansSerif", Font.PLAIN, 14));
        nota.setForeground(Color.GRAY);
        add(nota);

        add(Box.createVerticalGlue());
    }
}
