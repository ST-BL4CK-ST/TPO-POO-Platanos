package ar.edu.uade.patitas.gui.dialogos;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import ar.edu.uade.patitas.personas.Recepcionista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

/** Estilo compartido y persistencia de los formularios de cobros. */
public abstract class DialogoCobroBase extends JDialog {
    protected static final Color VERDE = new Color(49, 88, 68);
    protected static final Color CREMA = new Color(245, 241, 231);
    protected final SistemaPatitas sistema;
    protected final Recepcionista recepcionista;
    private final RepositorioSistema repositorio;
    private final JPanel campos = new JPanel(new GridBagLayout());
    private final JLabel error = new JLabel(" ");
    private final JButton confirmar = new JButton("Confirmar cobro");
    private int fila = 0;

    protected DialogoCobroBase(Frame padre, String titulo, SistemaPatitas sistema,
            Recepcionista recepcionista, RepositorioSistema repositorio) {
        super(padre, "Patitas 2.0 | " + titulo, true);
        this.sistema = sistema;
        this.recepcionista = recepcionista;
        this.repositorio = repositorio;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(510, 510);
        setMinimumSize(new Dimension(450, 390));
        setLocationRelativeTo(padre);

        JPanel fondo = new JPanel(new BorderLayout());
        fondo.setBackground(CREMA);
        fondo.setBorder(new EmptyBorder(20, 23, 20, 23));

        JPanel tarjeta = new JPanel(new BorderLayout(0, 14));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(new EmptyBorder(23, 25, 23, 25));
        JLabel cabecera = new JLabel(titulo);
        cabecera.setForeground(VERDE);
        cabecera.setFont(new Font("SansSerif", Font.BOLD, 23));
        tarjeta.add(cabecera, BorderLayout.NORTH);

        campos.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(campos);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        tarjeta.add(scroll, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(0, 10));
        pie.setBackground(Color.WHITE);
        error.setOpaque(true);
        error.setBackground(new Color(255, 240, 233));
        error.setForeground(new Color(150, 55, 45));
        error.setBorder(new EmptyBorder(9, 10, 9, 10));
        error.setVisible(false);
        pie.add(error, BorderLayout.NORTH);

        JPanel botones = new JPanel(new GridLayout(1, 2, 12, 0));
        JButton cancelar = new JButton("Volver");
        cancelar.addActionListener(e -> dispose());
        confirmar.setBackground(VERDE);
        confirmar.setForeground(Color.WHITE);
        confirmar.setOpaque(true);
        confirmar.setFocusPainted(false);
        confirmar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        confirmar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { confirmar.setBackground(new Color(70,115,85)); }
            public void mouseExited(java.awt.event.MouseEvent e) { confirmar.setBackground(VERDE); }
        });
        confirmar.addActionListener(e -> ejecutar());
        botones.add(cancelar);
        botones.add(confirmar);
        pie.add(botones, BorderLayout.SOUTH);
        tarjeta.add(pie, BorderLayout.SOUTH);
        fondo.add(tarjeta);
        setContentPane(fondo);
        getRootPane().setDefaultButton(confirmar);
    }

    protected void agregarCampo(String etiqueta, JComponent componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = fila++; c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(2, 0, 11, 0);
        JPanel bloque = new JPanel(new BorderLayout(0, 5));
        bloque.setBackground(Color.WHITE);
        JLabel label = new JLabel(etiqueta);
        label.setForeground(VERDE);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        bloque.add(label, BorderLayout.NORTH);
        componente.setPreferredSize(new Dimension(320, 32));
        bloque.add(componente, BorderLayout.CENTER);
        campos.add(bloque, c);
    }

    protected void agregarNota(String texto) {
        JLabel nota = new JLabel("<html><body style='width:320px'>" + texto + "</body></html>");
        nota.setForeground(new Color(95, 104, 99));
        agregarCampo("Información", nota);
    }

    protected void mostrarError(String mensaje) {
        String seguro = mensaje == null ? "Operación rechazada" : mensaje;
        seguro = seguro.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        error.setText("<html><body style='width:340px'>" + seguro + "</body></html>");
        error.setVisible(true);
        revalidate(); repaint();
    }

    protected boolean confirmarOperacion(String descripcion) {
        return JOptionPane.showConfirmDialog(this, descripcion, "Confirmar cobro",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void ejecutar() {
        error.setVisible(false);
        try {
            // Ningún cambio se realiza hasta pasar la validación y confirmación de cada diálogo.
            String resultado = realizarOperacion();
            if (resultado == null) return; // El usuario canceló la confirmación.
            try {
                repositorio.guardar(sistema);
            } catch (IOException ex) {
                confirmar.setEnabled(false);
                mostrarError("El cobro se registró en memoria, pero no se pudo guardar. "
                        + "No vuelvas a confirmar: revisá la persistencia.");
                return;
            }
            JOptionPane.showMessageDialog(this, resultado, "Patitas 2.0", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    /** Devuelve null cuando el usuario rechazó la confirmación sin realizar cambios. */
    protected abstract String realizarOperacion() throws Exception;
}
