package ar.edu.uade.patitas.gui.dialogos;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.excepciones.ReglaNegocioException;
import ar.edu.uade.patitas.mascotas.Mascota;
import ar.edu.uade.patitas.notificaciones.ServicioNotificaciones;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import ar.edu.uade.patitas.personas.Recepcionista;
import ar.edu.uade.patitas.tiempo.FechaHora;
import ar.edu.uade.patitas.turnos.ConsultaGeneral;
import ar.edu.uade.patitas.turnos.Turno;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DialogoUrgencia extends JDialog {

    private static final Color VERDE = new Color(49, 88, 68);
    private static final Color VERDE_HOVER = new Color(70, 115, 85);
    private static final Color CREMA = new Color(245, 241, 231);
    private static final Color TEXTO = new Color(38, 62, 49);
    private static final Color ROJO_CREMA = new Color(255, 240, 233);
    private static final Color ROJO = new Color(150, 55, 45);
    private static final double ARANCEL_URGENCIA = 20000;

    private final SistemaPatitas sistema;
    private final Recepcionista recepcionista;
    private final RepositorioSistema repositorio;
    private final Runnable alGuardar;

    private final JTextField campoMascota = new JTextField();
    private final JTextField campoFecha = new JTextField();
    private final JTextField campoHora = new JTextField();
    private final JPanel panelError = new JPanel(new BorderLayout());
    private final JTextArea textoError = new JTextArea();
    private JButton botonConfirmar;

    public DialogoUrgencia(Frame propietario, SistemaPatitas sistema,
                          Recepcionista recepcionista, RepositorioSistema repositorio,
                          Runnable alGuardar) {
        super(propietario, "Patitas 2.0 | Urgencia", true);
        this.sistema = sistema;
        this.recepcionista = recepcionista;
        this.repositorio = repositorio;
        this.alGuardar = alGuardar;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(480, 505);
        setMinimumSize(new Dimension(440, 485));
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

        JLabel titulo = new JLabel("Turno de urgencia");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 23));
        titulo.setForeground(VERDE);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 7, 0);
        formulario.add(titulo, gbc);

        JLabel subtitulo = new JLabel("Se asignará al veterinario de guardia.");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setForeground(Color.GRAY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 15, 0);
        formulario.add(subtitulo, gbc);

        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.gridy = 2;
        formulario.add(crearCampo("ID de mascota", campoMascota), gbc);

        campoFecha.setText(LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        gbc.gridy = 3;
        formulario.add(crearCampo("Fecha (dd/mm/aaaa)", campoFecha), gbc);

        campoHora.setText(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm")));
        gbc.gridy = 4;
        formulario.add(crearCampo("Hora desde (HH:mm)", campoHora), gbc);

        JLabel detalle = new JLabel("Atención: consulta general · Arancel: $20.000");
        detalle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        detalle.setForeground(TEXTO);
        gbc.gridy = 5;
        gbc.insets = new Insets(2, 0, 10, 0);
        formulario.add(detalle, gbc);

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
        gbc.gridy = 6;
        gbc.insets = new Insets(4, 0, 12, 0);
        formulario.add(panelError, gbc);

        JPanel acciones = new JPanel(new GridLayout(1, 2, 12, 0));
        acciones.setOpaque(false);
        JButton botonVolver = new JButton("Volver");
        botonVolver.addActionListener(e -> dispose());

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
        botonConfirmar.addActionListener(e -> confirmarUrgencia());
        acciones.add(botonVolver);
        acciones.add(botonConfirmar);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 0, 0);
        formulario.add(acciones, gbc);

        fondo.add(formulario, BorderLayout.CENTER);
        setContentPane(fondo);
        getRootPane().setDefaultButton(botonConfirmar);
    }

    private JPanel crearCampo(String titulo, JComponent componente) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(0, 0, 12, 0));
        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 12));
        etiqueta.setForeground(TEXTO);
        componente.setPreferredSize(new Dimension(270, 32));
        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(componente, BorderLayout.CENTER);
        return panel;
    }

    private void confirmarUrgencia() {
        panelError.setVisible(false);

        try {
            Mascota mascota = sistema.buscarMascota(campoMascota.getText().trim());
            if (mascota == null) {
                mostrarError("La mascota indicada no existe.");
                return;
            }

            FechaHora desde = FechaHora.desdeTexto(
                    campoFecha.getText().trim(), campoHora.getText().trim());

            LocalDateTime ahora = LocalDateTime.now();
            LocalDateTime fechaSolicitada = LocalDateTime.of(
                    desde.getFecha().getAnio(), desde.getFecha().getMes(),
                    desde.getFecha().getDia(), desde.getHora().getHora(),
                    desde.getHora().getMinuto());
            if (fechaSolicitada.isBefore(ahora.withSecond(0).withNano(0))) {
                mostrarError("No se puede asignar una urgencia en el pasado.");
                return;
            }

            int opcion = JOptionPane.showConfirmDialog(this,
                    "¿Registrar urgencia para " + mascota.getNombre()
                            + " desde " + desde + "?\n"
                            + "Puede desplazar un turno existente.",
                    "Confirmar urgencia", JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (opcion != JOptionPane.YES_OPTION) {
                return;
            }

            Turno nuevo = sistema.getControladorTurnos().asignarUrgencia(
                    recepcionista, mascota, desde,
                    new ConsultaGeneral(ARANCEL_URGENCIA));
            Turno desplazado = sistema.getControladorTurnos().getUltimoTurnoDesplazado();

            // La operación ya se realizó en memoria. No permitir un segundo envío
            // si falla el guardado para evitar registrar una urgencia duplicada.
            try {
                repositorio.guardar(sistema);
            } catch (IOException e) {
                botonConfirmar.setEnabled(false);
                if (alGuardar != null) alGuardar.run();
                mostrarError("Urgencia " + nuevo.getId()
                        + " creada en memoria, pero no se pudo guardar: " + e.getMessage());
                return;
            }

            // Misma notificación al dueño desplazado que usa el menú de consola.
            if (desplazado != null) {
                new ServicioNotificaciones("data/notificaciones.log").notificar(
                        desplazado.getMascota().getDuenio(),
                        "Su turno fue reprogramado por una urgencia para "
                                + desplazado.getFechaHora());
            }

            if (alGuardar != null) alGuardar.run();

            String mensaje = "Urgencia " + nuevo.getId() + " registrada correctamente."
                    + (desplazado == null ? "" :
                    "\nTurno desplazado: " + desplazado.getId()
                            + "\nNuevo horario: " + desplazado.getFechaHora());
            JOptionPane.showMessageDialog(this, mensaje,
                    "Patitas 2.0", JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarError("Revisá la fecha, hora y demás datos ingresados.");
        }
    }

    private void mostrarError(String mensaje) {
        textoError.setText(mensaje == null ? "Ocurrió un error." : mensaje);
        panelError.setVisible(true);
        revalidate();
        repaint();
    }
}
