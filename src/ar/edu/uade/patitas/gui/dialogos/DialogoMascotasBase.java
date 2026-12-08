package ar.edu.uade.patitas.gui.dialogos;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import ar.edu.uade.patitas.personas.Recepcionista;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

/** Aspecto y gestión de errores compartidos por los formularios de mascotas. */
public abstract class DialogoMascotasBase extends JDialog {
    protected static final Color VERDE = new Color(49, 88, 68);
    protected static final Color CREMA = new Color(245, 241, 231);
    protected static final Color TEXTO = new Color(38, 62, 49);
    protected final SistemaPatitas sistema;
    protected final Recepcionista recepcionista;
    protected final RepositorioSistema repositorio;
    private final Runnable alGuardar;
    protected final JPanel campos = new JPanel(new GridBagLayout());
    protected final JLabel error = new JLabel(" ");
    private final JPanel tarjeta = new JPanel(new BorderLayout(0, 12));
    private final JButton confirmar = new JButton("Confirmar");
    private int fila = 0;

    protected DialogoMascotasBase(Frame padre, String titulo, SistemaPatitas sistema,
            Recepcionista recepcionista, RepositorioSistema repositorio, Runnable alGuardar) {
        super(padre, "Patitas 2.0 | " + titulo, true);
        this.sistema = sistema;
        this.recepcionista = recepcionista;
        this.repositorio = repositorio;
        this.alGuardar = alGuardar;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(510, 620);
        setMinimumSize(new Dimension(450, 440));
        setLocationRelativeTo(padre);
        JPanel fondo = new JPanel(new BorderLayout());
        fondo.setBackground(CREMA);
        fondo.setBorder(new EmptyBorder(20, 23, 20, 23));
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
        botones.setBackground(Color.WHITE);
        JButton cancelar = new JButton("Cancelar");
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
        confirmar.addActionListener(e -> ejecutarOperacion());
        botones.add(cancelar);
        botones.add(confirmar);
        pie.add(botones, BorderLayout.SOUTH);
        tarjeta.add(pie, BorderLayout.SOUTH);
        fondo.add(tarjeta);
        setContentPane(fondo);
        getRootPane().setDefaultButton(confirmar);
    }

    protected void agregarCampo(String nombre, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = fila++; c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(2, 0, 10, 0);
        JPanel bloque = new JPanel(new BorderLayout(0, 5));
        bloque.setBackground(Color.WHITE);
        JLabel etiqueta = new JLabel(nombre);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 12));
        etiqueta.setForeground(TEXTO);
        bloque.add(etiqueta, BorderLayout.NORTH);
        campo.setPreferredSize(new Dimension(320, 32));
        bloque.add(campo, BorderLayout.CENTER);
        campos.add(bloque, c);
    }

    protected void mostrarError(String mensaje) {
        String seguro = mensaje == null ? "Operación rechazada" : mensaje;
        seguro = seguro.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        error.setText("<html><body style='width:340px'>" + seguro + "</body></html>");
        error.setVisible(true);
        revalidate(); repaint();
    }

    private void ejecutarOperacion() {
        error.setVisible(false);
        try {
            String resultado = realizarOperacion();
            try {
                repositorio.guardar(sistema);
            } catch (IOException ex) {
                confirmar.setEnabled(false);
                mostrarError("La operación se realizó en memoria, pero falló el guardado. "
                        + "No vuelvas a confirmar; revisá la persistencia.");
                return;
            }
            if (alGuardar != null) alGuardar.run();
            JOptionPane.showMessageDialog(this, resultado, "Patitas 2.0", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    protected abstract String realizarOperacion() throws Exception;
}
