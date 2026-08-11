package vista;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/** Vista temporal que conserva el espacio de los módulos de otros integrantes. */
public class PanelEnConstruccion extends JPanel {

    public PanelEnConstruccion(String nombreModulo) {
        setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout());

        JLabel mensaje = new JLabel(nombreModulo + " - próximamente", SwingConstants.CENTER);
        mensaje.setFont(new Font("SansSerif", Font.BOLD, 24));
        mensaje.setForeground(new Color(90, 100, 110));
        add(mensaje, BorderLayout.CENTER);
    }
}
