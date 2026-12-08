
package ar.edu.uade.patitas.gui;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class VentanaRecepcion extends JFrame {

    public VentanaRecepcion() {
        setTitle("Patitas 2.0 | Recepcion");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel bienvenida = new JLabel(
                "Bienvenido a Patitas 2.0",
                SwingConstants.CENTER
        );

        add(bienvenida);
    }

}
