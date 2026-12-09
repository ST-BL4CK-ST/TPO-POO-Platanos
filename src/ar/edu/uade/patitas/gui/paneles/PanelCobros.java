package ar.edu.uade.patitas.gui.paneles;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.gui.dialogos.DialogoCobrarFactura;
import ar.edu.uade.patitas.gui.dialogos.DialogoCobrarCancelacion;
import ar.edu.uade.patitas.gui.dialogos.DialogoCobrarSena;
import ar.edu.uade.patitas.facturacion.Factura;
import ar.edu.uade.patitas.facturacion.EstadoFactura;
import javax.swing.table.DefaultTableModel;
import ar.edu.uade.patitas.personas.Recepcionista;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Operaciones de cobro y consulta de facturas pendientes. */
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

        JPanel tarjetas = new JPanel(new GridLayout(4, 1, 0, 12));
        tarjetas.setOpaque(false);
        agregar(tarjetas, "Cobrar factura", () ->
                new DialogoCobrarFactura(ventana(), sistema, recepcionista, repositorio).setVisible(true));
        agregar(tarjetas, "Cobrar cancelación", () ->
                new DialogoCobrarCancelacion(ventana(), sistema, recepcionista, repositorio).setVisible(true));
        agregar(tarjetas, "Cobrar seña", () ->
                new DialogoCobrarSena(ventana(), sistema, recepcionista, repositorio).setVisible(true));
        agregar(tarjetas, "Ver facturas pendientes", () -> verFacturasPendientes(sistema));
        add(tarjetas, BorderLayout.CENTER);
    }

    private void verFacturasPendientes(SistemaPatitas sistema) {
        JDialog dialogo = new JDialog(ventana(), "Patitas 2.0 | Facturas pendientes", true);
        dialogo.setSize(650, 420);
        dialogo.setMinimumSize(new Dimension(540, 340));
        dialogo.setLocationRelativeTo(ventana());
        JPanel contenido = new JPanel(new BorderLayout(0, 14));
        contenido.setBackground(CREMA);
        contenido.setBorder(new EmptyBorder(22, 22, 22, 22));
        JLabel encabezado = new JLabel("Facturas pendientes");
        encabezado.setFont(new Font("SansSerif", Font.BOLD, 22));
        encabezado.setForeground(VERDE);
        contenido.add(encabezado, BorderLayout.NORTH);

        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{"Número", "Fecha", "Mascota", "Subtotal ($)"}, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };
        for (Factura factura : sistema.getControladorFacturacion().getFacturas()) {
            if (factura.getEstado() == EstadoFactura.PENDIENTE) {
                modelo.addRow(new Object[]{factura.getNumero(), factura.getFecha(),
                        factura.getConsulta().getTurno().getMascota().getNombre(),
                        String.format("%.2f", factura.getSubtotal())});
            }
        }
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(tabla);
        contenido.add(scroll, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        JLabel cantidad = new JLabel(modelo.getRowCount() == 0
                ? "No hay facturas pendientes."
                : modelo.getRowCount() + " factura(s) pendiente(s). Seleccioná una para copiar su número.");
        pie.add(cantidad, BorderLayout.CENTER);
        JButton copiar = new JButton("Copiar número");
        copiar.setEnabled(modelo.getRowCount() > 0);
        copiar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila >= 0) {
                String numero = tabla.getValueAt(fila, 0).toString();
                java.awt.datatransfer.StringSelection seleccion =
                        new java.awt.datatransfer.StringSelection(numero);
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(seleccion, null);
                JOptionPane.showMessageDialog(dialogo, "Número copiado: " + numero);
            } else {
                JOptionPane.showMessageDialog(dialogo, "Seleccioná una factura primero.");
            }
        });
        pie.add(copiar, BorderLayout.EAST);
        contenido.add(pie, BorderLayout.SOUTH);
        dialogo.setContentPane(contenido);
        dialogo.setVisible(true);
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
