package ar.edu.uade.patitas.gui;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.gui.paneles.PanelTurnos;
import ar.edu.uade.patitas.gui.paneles.PanelMascotasDuenios;
import ar.edu.uade.patitas.gui.paneles.PanelListadoMascotas;
import ar.edu.uade.patitas.gui.paneles.PanelCobros;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import ar.edu.uade.patitas.personas.Recepcionista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class VentanaRecepcion extends JFrame {
    private static final Color VERDE = new Color(49, 88, 68);
    private static final Color VERDE_CLARO = new Color(100, 131, 106);
    private static final Color CREMA = new Color(245, 241, 231);

    private final CardLayout navegacion = new CardLayout();
    private final JPanel paginas = new JPanel(navegacion);
    private JPanel itemTurnos;
    private JPanel itemMascotas;
    private JPanel itemCobros;
    private final PanelListadoMascotas listado;
    private final Runnable alCerrarSesion;

    public VentanaRecepcion(SistemaPatitas sistema, Recepcionista recepcionista,
            RepositorioSistema repositorio, Runnable alCerrarSesion) {
        this.alCerrarSesion = alCerrarSesion;
        setTitle("Patitas 2.0 | Recepción");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        listado = new PanelListadoMascotas(sistema, () -> mostrar("MASCOTAS"));
        PanelMascotasDuenios mascotas = new PanelMascotasDuenios(
                sistema, recepcionista, repositorio,
                () -> { listado.recargar(); mostrar("LISTADO"); },
                listado::recargar
        );
        paginas.add(new PanelTurnos(sistema, recepcionista, repositorio), "TURNOS");
        paginas.add(mascotas, "MASCOTAS");
        paginas.add(listado, "LISTADO");
        paginas.add(new PanelCobros(sistema, recepcionista, repositorio), "COBROS");

        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(CREMA);
        principal.add(crearSidebar(), BorderLayout.WEST);
        principal.add(paginas, BorderLayout.CENTER);
        setContentPane(principal);
        mostrar("TURNOS");
    }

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

        itemTurnos = crearItemMenu("Turnos", () -> mostrar("TURNOS"));
        itemMascotas = crearItemMenu("Mascotas y dueños", () -> mostrar("MASCOTAS"));
        itemCobros = crearItemMenu("Cobros", () -> mostrar("COBROS"));
        superior.add(itemTurnos);
        superior.add(Box.createVerticalStrut(12));
        superior.add(itemMascotas);
        superior.add(Box.createVerticalStrut(12));
        superior.add(itemCobros);
        sidebar.add(superior, BorderLayout.NORTH);

        JButton cerrarSesion = new JButton("Cerrar sesión");
        cerrarSesion.setForeground(Color.WHITE);
        cerrarSesion.setBackground(VERDE);
        cerrarSesion.setBorder(BorderFactory.createEmptyBorder(12, 4, 12, 4));
        cerrarSesion.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cerrarSesion.setFocusPainted(false);
        cerrarSesion.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cerrarSesion.addActionListener(e -> {
            int respuesta = JOptionPane.showConfirmDialog(this,
                    "¿Querés cerrar la sesión actual?", "Cerrar sesión",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (respuesta == JOptionPane.YES_OPTION) {
                dispose();
                alCerrarSesion.run();
            }
        });
        sidebar.add(cerrarSesion, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel crearItemMenu(String texto, Runnable accion) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(VERDE);
        item.setBorder(new EmptyBorder(13, 12, 13, 12));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(Color.WHITE);
        etiqueta.setFont(new Font("SansSerif", Font.PLAIN, 14));
        item.add(etiqueta, BorderLayout.CENTER);
        item.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { accion.run(); }
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                if (item.getBackground().equals(VERDE)) item.setBackground(new Color(68,108,81));
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                if (!item.getBackground().equals(VERDE_CLARO)) item.setBackground(VERDE);
            }
        });
        return item;
    }

    private void mostrar(String pagina) {
        navegacion.show(paginas, pagina);
        if (itemTurnos == null) return;
        itemTurnos.setBackground("TURNOS".equals(pagina) ? VERDE_CLARO : VERDE);
        itemMascotas.setBackground(("MASCOTAS".equals(pagina) || "LISTADO".equals(pagina)) ? VERDE_CLARO : VERDE);
        itemCobros.setBackground("COBROS".equals(pagina) ? VERDE_CLARO : VERDE);
    }

}
