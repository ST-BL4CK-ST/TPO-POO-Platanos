package ar.edu.uade.patitas.gui.dialogos;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.excepciones.ReglaNegocioException;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import ar.edu.uade.patitas.personas.Recepcionista;
import ar.edu.uade.patitas.tiempo.Fecha;
import ar.edu.uade.patitas.tiempo.FechaHora;
import ar.edu.uade.patitas.tiempo.Hora;
import ar.edu.uade.patitas.turnos.Turno;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Formulario de recepción. La lógica de turnos permanece en ControladorTurnos. */
public class DialogoModificarTurno extends JDialog {

    private static final Color VERDE = new Color(49, 88, 68);
    private static final Color VERDE_HOVER = new Color(70, 115, 85);
    private static final Color CREMA = new Color(245, 241, 231);
    private static final Color TEXTO = new Color(38, 62, 49);
    private static final Color ROJO_CREMA = new Color(255, 240, 233);
    private static final Color ROJO = new Color(150, 55, 45);

    private final SistemaPatitas sistema;
    private final Recepcionista recepcionista;
    private final RepositorioSistema repositorio;
    private final Runnable alGuardar;

    private final JTextField campoId = new JTextField();
    private final JComboBox<String> comboOperacion = new JComboBox<>(new String[]{
            "Reprogramar", "Cancelar", "Marcar ausente"
    });
    private final JTextField campoFecha = new JTextField();
    private final JTextField campoHora = new JTextField();
    private final JPanel panelNuevaFecha = new JPanel(new GridLayout(2, 1, 0, 4));
    private final JPanel panelError = new JPanel(new BorderLayout());
    private final JTextArea textoError = new JTextArea();
    private JButton botonConfirmar;

    public DialogoModificarTurno(Frame propietario,
                                SistemaPatitas sistema,
                                Recepcionista recepcionista,
                                RepositorioSistema repositorio,
                                Runnable alGuardar) {
        super(propietario, "Patitas 2.0 | Modificar turno", true);
        this.sistema = sistema;
        this.recepcionista = recepcionista;
        this.repositorio = repositorio;
        this.alGuardar = alGuardar;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(480, 535);
        setMinimumSize(new Dimension(440, 490));
        setLocationRelativeTo(propietario);
        construirFormulario();
    }

    private void construirFormulario() {
        JPanel fondo = new JPanel(new BorderLayout());
        fondo.setBackground(CREMA);
        fondo.setBorder(new EmptyBorder(20, 25, 20, 25));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(new EmptyBorder(24, 25, 24, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("Modificar turno");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 23));
        titulo.setForeground(VERDE);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 7, 0);
        formulario.add(titulo, gbc);

        JLabel subtitulo = new JLabel("Seleccioná una operación e indicá el turno.");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setForeground(Color.GRAY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        formulario.add(subtitulo, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        formulario.add(crearCampo("ID del turno", campoId), gbc);

        gbc.gridy = 3;
        formulario.add(crearCampo("Operación", comboOperacion), gbc);

        campoFecha.setText(java.time.LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        JPanel filaFecha = crearCampo("Nueva fecha (dd/mm/aaaa)", campoFecha);
        JPanel filaHora = crearCampo("Nueva hora (HH:mm)", campoHora);
        panelNuevaFecha.setOpaque(false);
        panelNuevaFecha.add(filaFecha);
        panelNuevaFecha.add(filaHora);

        gbc.gridy = 4;
        formulario.add(panelNuevaFecha, gbc);
        comboOperacion.addActionListener(e -> actualizarCampos());

        textoError.setEditable(false);
        textoError.setFocusable(false);
        textoError.setLineWrap(true);
        textoError.setWrapStyleWord(true);
        textoError.setOpaque(false);
        textoError.setForeground(ROJO);
        textoError.setFont(new Font("SansSerif", Font.PLAIN, 12));
        textoError.setColumns(27);
        panelError.setBackground(ROJO_CREMA);
        panelError.setBorder(new EmptyBorder(10, 12, 10, 12));
        panelError.add(textoError, BorderLayout.CENTER);
        panelError.setVisible(false);
        gbc.gridy = 5;
        gbc.insets = new Insets(5, 0, 12, 0);
        formulario.add(panelError, gbc);

        JPanel acciones = new JPanel(new GridLayout(1, 2, 12, 0));
        acciones.setOpaque(false);
        JButton cancelar = new JButton("Volver");
        cancelar.addActionListener(e -> dispose());

        botonConfirmar = new JButton("Confirmar");
        botonConfirmar.setBackground(VERDE);
        botonConfirmar.setForeground(Color.WHITE);
        botonConfirmar.setOpaque(true);
        botonConfirmar.setFocusPainted(false);
        botonConfirmar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botonConfirmar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (botonConfirmar.isEnabled()) {
                    botonConfirmar.setBackground(VERDE_HOVER);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                botonConfirmar.setBackground(VERDE);
            }
        });
        botonConfirmar.addActionListener(e -> confirmarOperacion());
        acciones.add(cancelar);
        acciones.add(botonConfirmar);
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 0, 0);
        formulario.add(acciones, gbc);

        fondo.add(formulario, BorderLayout.CENTER);
        setContentPane(fondo);
        getRootPane().setDefaultButton(botonConfirmar);
        actualizarCampos();
    }

    private JPanel crearCampo(String etiqueta, JComponent componente) {
        JPanel fila = new JPanel(new BorderLayout(0, 6));
        fila.setBackground(Color.WHITE);
        fila.setBorder(new EmptyBorder(0, 0, 14, 0));
        JLabel titulo = new JLabel(etiqueta);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 12));
        titulo.setForeground(TEXTO);
        componente.setPreferredSize(new Dimension(270, 33));
        fila.add(titulo, BorderLayout.NORTH);
        fila.add(componente, BorderLayout.CENTER);
        return fila;
    }

    private void actualizarCampos() {
        panelNuevaFecha.setVisible(comboOperacion.getSelectedIndex() == 0);
        panelError.setVisible(false);
        revalidate();
        repaint();
    }

    private FechaHora ahora() {
        LocalDateTime ahora = LocalDateTime.now();
        return new FechaHora(
                new Fecha(ahora.getDayOfMonth(), ahora.getMonthValue(), ahora.getYear()),
                new Hora(ahora.getHour(), ahora.getMinute())
        );
    }

    private boolean confirmarConUsuario(String mensaje) {
        return JOptionPane.showConfirmDialog(
                this, mensaje, "Confirmar operación", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        ) == JOptionPane.YES_OPTION;
    }

    private void confirmarOperacion() {
        panelError.setVisible(false);
        String id = campoId.getText().trim();
        if (id.isEmpty()) {
            mostrarError("Ingresá el ID del turno.");
            return;
        }
        Turno turno = sistema.buscarTurno(id);
        if (turno == null) {
            mostrarError("No existe un turno con ese ID.");
            return;
        }

        try {
            FechaHora momento = ahora();
            int operacion = comboOperacion.getSelectedIndex();
            if (operacion == 0) {
                FechaHora nuevaFecha = FechaHora.desdeTexto(
                        campoFecha.getText().trim(), campoHora.getText().trim());
                int minutos = momento.minutosHasta(turno.getFechaHora());
                if (minutos >= 0 && minutos < 120) {
                    double cargo = turno.getAtencion().getArancel() * 0.20;
                    if (!confirmarConUsuario(
                            "Reprogramar este turno genera un cargo de $" + cargo
                            + ". ¿Continuar?")) {
                        return;
                    }
                }
                sistema.getControladorTurnos().reprogramarTurno(
                        recepcionista, turno, nuevaFecha, momento);
            } else if (operacion == 1) {
                double cargo = sistema.getControladorTurnos()
                        .calcularCargoCancelacion(turno, momento);
                String mensaje = cargo > 0
                        ? "La cancelación genera un cargo de $" + cargo + ". ¿Confirmar?"
                        : "¿Confirmás la cancelación del turno " + id + "?";
                if (!confirmarConUsuario(mensaje)) return;
                sistema.getControladorTurnos().cancelarTurno(
                        recepcionista, turno, momento, true);
            } else {
                if (!confirmarConUsuario("¿Marcar el turno " + id + " como ausente?")) return;
                sistema.getControladorTurnos().marcarAusente(recepcionista, turno);
            }

            // La operación ya alteró el modelo en memoria.
            // No permitir repetirla si falla la persistencia.
            try {
                repositorio.guardar(sistema);
            } catch (IOException e) {
                botonConfirmar.setEnabled(false);
                if (alGuardar != null) alGuardar.run();
                mostrarError("La operación se aplicó en memoria, pero no pudo guardarse. "
                        + "No la repitas: revisá la persistencia.");
                return;
            }

            if (alGuardar != null) alGuardar.run();
            JOptionPane.showMessageDialog(this,
                    "Operación realizada y guardada correctamente.",
                    "Patitas 2.0", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarError("Revisá la fecha, la hora y los datos ingresados.");
        }
    }

    private void mostrarError(String mensaje) {
        textoError.setText(mensaje == null ? "Operación rechazada." : mensaje);
        panelError.setVisible(true);
        revalidate();
        repaint();
    }
}
