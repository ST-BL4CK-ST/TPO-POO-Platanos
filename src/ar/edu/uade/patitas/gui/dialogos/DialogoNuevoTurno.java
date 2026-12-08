
package ar.edu.uade.patitas.gui.dialogos;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.excepciones.ReglaNegocioException;
import ar.edu.uade.patitas.mascotas.Mascota;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import ar.edu.uade.patitas.personas.Recepcionista;
import ar.edu.uade.patitas.personas.Veterinario;
import ar.edu.uade.patitas.tiempo.Fecha;
import ar.edu.uade.patitas.tiempo.FechaHora;
import ar.edu.uade.patitas.tiempo.Hora;
import ar.edu.uade.patitas.turnos.Atencion;
import ar.edu.uade.patitas.turnos.Cirugia;
import ar.edu.uade.patitas.turnos.ConsultaGeneral;
import ar.edu.uade.patitas.turnos.Turno;
import ar.edu.uade.patitas.turnos.Vacunacion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DialogoNuevoTurno extends JDialog {

    private static final Color VERDE = new Color(49, 88, 68);
    private static final Color VERDE_HOVER = new Color(70, 115, 85);
    private static final Color CREMA = new Color(245, 241, 231);
    private static final Color TEXTO = new Color(38, 62, 49);

    private final SistemaPatitas sistema;
    private final Recepcionista recepcionista;
    private final RepositorioSistema repositorio;
    private final Runnable alGuardar;

    private final JTextField campoMascota = new JTextField();
    private final JTextField campoVeterinario = new JTextField();
    private final JTextField campoFecha = new JTextField();
    private final JTextField campoHora = new JTextField();
    private final JTextField campoArancel = new JTextField();

    private final JComboBox<String> comboAtencion =
            new JComboBox<>(new String[]{
                    "Consulta general",
                    "Vacunación",
                    "Cirugía"
            });

    private final JLabel mensajeError = new JLabel();
    private JButton botonConfirmar;

    public DialogoNuevoTurno(
            Frame propietario,
            SistemaPatitas sistema,
            Recepcionista recepcionista,
            RepositorioSistema repositorio,
            Runnable alGuardar
    ) {
        super(propietario, "Patitas 2.0 | Nuevo turno", true);

        this.sistema = sistema;
        this.recepcionista = recepcionista;
        this.repositorio = repositorio;
        this.alGuardar = alGuardar;

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(480, 610);
        setMinimumSize(new Dimension(440, 560));
        setLocationRelativeTo(propietario);

        construirFormulario();
    }

    private void construirFormulario() {
        JPanel fondo = new JPanel(new BorderLayout());
        fondo.setBackground(CREMA);
        fondo.setBorder(new EmptyBorder(20, 25, 20, 25));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(new EmptyBorder(22, 25, 22, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("Nuevo turno");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 23));
        titulo.setForeground(VERDE);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 7, 0);
        formulario.add(titulo, gbc);

        JLabel subtitulo = new JLabel(
                "Completá los datos para registrar una cita."
        );
        subtitulo.setForeground(Color.GRAY);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        formulario.add(subtitulo, gbc);

        gbc.gridy = 2;
        formulario.add(crearCampo("ID de mascota", campoMascota), gbc);

        gbc.gridy = 3;
        formulario.add(
                crearCampo("Matrícula del veterinario", campoVeterinario),
                gbc
        );

        campoFecha.setText(
                LocalDate.now().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy")
                )
        );

        gbc.gridy = 4;
        formulario.add(
                crearCampo("Fecha (dd/mm/aaaa)", campoFecha),
                gbc
        );

        gbc.gridy = 5;
        formulario.add(
                crearCampo("Hora (HH:mm)", campoHora),
                gbc
        );

        comboAtencion.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        gbc.gridy = 6;
        formulario.add(
                crearCampo("Tipo de atención", comboAtencion),
                gbc
        );

        gbc.gridy = 7;
        formulario.add(
                crearCampo("Arancel ($)", campoArancel),
                gbc
        );

        mensajeError.setOpaque(true);
        mensajeError.setBackground(new Color(255, 240, 233));
        mensajeError.setForeground(new Color(150, 55, 45));
        mensajeError.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );
        mensajeError.setBorder(
                new EmptyBorder(10, 10, 10, 10)
        );
        mensajeError.setVisible(false);

        gbc.gridy = 8;
        gbc.insets = new Insets(4, 0, 12, 0);
        formulario.add(mensajeError, gbc);

        JPanel acciones = new JPanel(new GridLayout(1, 2, 12, 0));
        acciones.setOpaque(false);

        JButton botonCancelar = new JButton("Cancelar");
        botonCancelar.addActionListener(e -> dispose());

        botonConfirmar = new JButton("Confirmar");
        botonConfirmar.setBackground(VERDE);
        botonConfirmar.setForeground(Color.WHITE);
        botonConfirmar.setOpaque(true);
        botonConfirmar.setFocusPainted(false);
        botonConfirmar.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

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

        botonConfirmar.addActionListener(e -> confirmarTurno());

        acciones.add(botonCancelar);
        acciones.add(botonConfirmar);

        gbc.gridy = 9;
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

    private void confirmarTurno() {
        mensajeError.setVisible(false);

        try {
            String idMascota = campoMascota.getText().trim();
            String matricula = campoVeterinario.getText().trim();

            Mascota mascota = sistema.buscarMascota(idMascota);
            Veterinario veterinario =
                    sistema.buscarVeterinario(matricula);

            if (mascota == null) {
                mostrarError("La mascota indicada no existe.");
                return;
            }

            if (veterinario == null) {
                mostrarError("El veterinario indicado no existe.");
                return;
            }

            FechaHora fechaHora = FechaHora.desdeTexto(
                    campoFecha.getText().trim(),
                    campoHora.getText().trim()
            );

            double arancel = Double.parseDouble(
                    campoArancel.getText().trim()
            );

            if (!Double.isFinite(arancel) || arancel <= 0) {
                mostrarError("El arancel debe ser mayor a cero.");
                return;
            }

            Atencion atencion = crearAtencion(arancel);

            // Momento real en que se solicita el turno.
            LocalDateTime ahora = LocalDateTime.now();

            Fecha fechaActual = new Fecha(
                    ahora.getDayOfMonth(),
                    ahora.getMonthValue(),
                    ahora.getYear()
            );

            Hora horaActual = new Hora(
                    ahora.getHour(),
                    ahora.getMinute()
            );

            FechaHora momentoSolicitud =
                    new FechaHora(fechaActual, horaActual);

            Turno turno = sistema.getControladorTurnos()
                    .asignarTurno(
                            recepcionista,
                            mascota,
                            veterinario,
                            fechaHora,
                            atencion,
                            momentoSolicitud
                    );

            // El turno ya se creó en memoria.
            // Si falla el guardado, no debemos crearlo otra vez.
            try {
                repositorio.guardar(sistema);
            } catch (IOException e) {
                botonConfirmar.setEnabled(false);
                mostrarError(
                        "Turno " + turno.getId()
                                + " creado, pero no se pudo guardar."
                );
                return;
            }

            if (alGuardar != null) {
                alGuardar.run();
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Turno " + turno.getId()
                            + " registrado correctamente.",
                    "Patitas 2.0",
                    JOptionPane.INFORMATION_MESSAGE
            );

            dispose();

        } catch (ReglaNegocioException e) {
            mostrarError(e.getMessage());

        } catch (IllegalArgumentException e) {
            mostrarError(
                    "Revisá la fecha, hora, arancel y demás datos."
            );
        }
    }

    private Atencion crearAtencion(double arancel) {
        int seleccion = comboAtencion.getSelectedIndex();

        switch (seleccion) {
            case 1:
                return new Vacunacion(arancel);
            case 2:
                return new Cirugia(arancel);
            default:
                return new ConsultaGeneral(arancel);
        }
    }

    private void mostrarError(String mensaje) {
        mensajeError.setText(
                "<html><body style='width:300px'>"
                        + escaparHtml(mensaje)
                        + "</body></html>"
        );

        mensajeError.setVisible(true);
        revalidate();
        repaint();
    }

    private String escaparHtml(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
