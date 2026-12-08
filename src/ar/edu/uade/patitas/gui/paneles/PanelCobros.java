package ar.edu.uade.patitas.gui.paneles;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.gui.dialogos.DialogoCobrarFactura;
import ar.edu.uade.patitas.gui.dialogos.DialogoCobrarCancelacion;
import ar.edu.uade.patitas.gui.dialogos.DialogoCobrarSena;
import ar.edu.uade.patitas.personas.Recepcionista;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Tres operaciones de cobro existentes en recepción, sin modificar las reglas de negocio. */
public class PanelCobros extends JPanel {
    private static final Color VERDE = new Color(49, 88, 68);
    private static final Color CREMA = new Color(245, 241, 231);

    public PanelCobros(SistemaPatitas sistema, Recepcionista recepcionista, RepositorioSistema repositorio) {
        setBackground(CREMA);
        setBorder(new EmptyBorder(30, 30, 30, 30));
        setLayout(new BorderLayout(0, 22));
        JLabel titulo = new JLabel("Cobros");
        titulo.setForeground(VERDE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        add(titulo, BorderLayout.NORTH);

        JPanel tarjetas = new JPanel(new GridLayout(3, 1, 0, 15));
        tarjetas.setOpaque(false);
        agregar(tarjetas, "Cobrar factura", () ->
                new DialogoCobrarFactura(ventana(), sistema, recepcionista, repositorio).setVisible(true));
        agregar(tarjetas, "Cobrar cancelación", () ->
                new DialogoCobrarCancelacion(ventana(), sistema, recepcionista, repositorio).setVisible(true));
        agregar(tarjetas, "Cobrar seña", () ->
                new DialogoCobrarSena(ventana(), sistema, recepcionista, repositorio).setVisible(true));
        add(tarjetas, BorderLayout.CENTER);
    }

    private Frame ventana() { return (Frame) SwingUtilities.getWindowAncestor(this); }

    private void agregar(JPanel contenedor, String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.setForeground(VERDE);
        boton.setBackground(Color.WHITE);
        boton.setFont(new Font("SansSerif", Font.BOLD, 16));
        boton.setFocusPainted(false);
        boton.setOpaque(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { boton.setBackground(new Color(223, 235, 221)); }
            public void mouseExited(MouseEvent e) { boton.setBackground(Color.WHITE); }
        });
        boton.addActionListener(e -> accion.run());
        contenedor.add(boton);
    }
}
