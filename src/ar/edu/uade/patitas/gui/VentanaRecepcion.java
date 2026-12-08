
package ar.edu.uade.patitas.gui;

import ar.edu.uade.patitas.personas.Recepcionista;
import ar.edu.uade.patitas.gui.paneles.PanelTurnos;
import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class VentanaRecepcion extends JFrame {

    private static final Color VERDE = new Color(49, 88, 68);
    private static final Color VERDE_CLARO = new Color(100, 131, 106);
    private static final Color CREMA = new Color(245, 241, 231);
    private static final Color TEXTO = new Color(38, 62, 49);
    private static final Color BORDE = new Color(213, 222, 209);

    public VentanaRecepcion(
            SistemaPatitas sistema,
            Recepcionista recepcionista,
            RepositorioSistema repositorio
    ) {
        setTitle("Patitas 2.0 | Recepción");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(CREMA);

        principal.add(crearSidebar(), BorderLayout.WEST);
        principal.add(
                new PanelTurnos(sistema, recepcionista, repositorio),
                BorderLayout.CENTER
        );

        setContentPane(principal);
    }

    // Barra lateral que permanecerá fija
    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(205, 0));
        sidebar.setBackground(VERDE);
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JPanel superior = new JPanel();
        superior.setBackground(VERDE);
        superior.setLayout(new BoxLayout(superior, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("PATITAS");
        logo.setFont(new Font("SansSerif", Font.BOLD, 24));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel rol = new JLabel("RECEPCIÓN");
        rol.setFont(new Font("SansSerif", Font.PLAIN, 12));
        rol.setForeground(new Color(207, 223, 209));
        rol.setAlignmentX(Component.CENTER_ALIGNMENT);

        superior.add(logo);
        superior.add(Box.createVerticalStrut(5));
        superior.add(rol);
        superior.add(Box.createVerticalStrut(35));

        superior.add(crearItemMenu("Turnos", true));
        superior.add(Box.createVerticalStrut(12));
        superior.add(crearItemMenu("Mascotas y dueños", false));
        superior.add(Box.createVerticalStrut(12));
        superior.add(crearItemMenu("Cobros", false));

        sidebar.add(superior, BorderLayout.NORTH);

        JLabel cerrarSesion = new JLabel(
                "Cerrar sesión", SwingConstants.CENTER
        );
        cerrarSesion.setForeground(Color.WHITE);
        cerrarSesion.setFont(new Font("SansSerif", Font.PLAIN, 14));

        // Se conectará cuando implementemos la navegación.
        sidebar.add(cerrarSesion, BorderLayout.SOUTH);

        return sidebar;
    }

    // Por ahora los elementos del menú son visuales
    private JPanel crearItemMenu(String texto, boolean seleccionado) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(seleccionado ? VERDE_CLARO : VERDE);
        item.setBorder(new EmptyBorder(13, 12, 13, 12));

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(Color.WHITE);
        etiqueta.setFont(new Font(
                "SansSerif",
                seleccionado ? Font.BOLD : Font.PLAIN,
                14
        ));

        item.add(etiqueta, BorderLayout.CENTER);
        return item;
    }
}
