package ar.edu.uade.patitas.gui.paneles;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.gui.dialogos.DialogoNuevoTurno;
import ar.edu.uade.patitas.gui.dialogos.DialogoModificarTurno;
import ar.edu.uade.patitas.gui.dialogos.DialogoUrgencia;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import ar.edu.uade.patitas.personas.PersonalClinica;
import ar.edu.uade.patitas.personas.Recepcionista;
import ar.edu.uade.patitas.personas.Veterinario;
import ar.edu.uade.patitas.tiempo.Fecha;
import ar.edu.uade.patitas.turnos.Turno;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PanelTurnos extends JPanel {

    private static final Color VERDE = new Color(49, 88, 68);
    private static final Color VERDE_HOVER = new Color(223, 235, 221);
    private static final Color CREMA = new Color(245, 241, 231);
    private static final Color TEXTO = new Color(38, 62, 49);
    private static final Color BORDE = new Color(213, 222, 209);

    private final SistemaPatitas sistema;
    private final Recepcionista recepcionista;
    private final RepositorioSistema repositorio;

    private final JLabel tituloAgenda = new JLabel();
    private final JLabel avisoAgenda = new JLabel();
    private final JTextField campoFecha = new JTextField(10);

    private final DefaultListModel<String> modeloTurnos =
            new DefaultListModel<>();

    private final CardLayout tarjetasAgenda = new CardLayout();
    private final JPanel contenidoAgenda = new JPanel(tarjetasAgenda);

    public PanelTurnos(
            SistemaPatitas sistema,
            Recepcionista recepcionista,
            RepositorioSistema repositorio
    ) {
        this.sistema = sistema;
        this.recepcionista = recepcionista;
        this.repositorio = repositorio;

        setLayout(new BorderLayout(0, 25));
        setBackground(CREMA);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearColumnas(), BorderLayout.CENTER);

        actualizarAgenda();
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(
                new GridLayout(2, 1, 0, 5)
        );
        encabezado.setOpaque(false);

        JLabel titulo = new JLabel("Gestión de turnos");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        titulo.setForeground(TEXTO);

        JLabel subtitulo = new JLabel("Área de Recepción");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setForeground(Color.GRAY);

        encabezado.add(titulo);
        encabezado.add(subtitulo);

        return encabezado;
    }

    private JPanel crearColumnas() {
        JPanel columnas = new JPanel(new GridBagLayout());
        columnas.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;

        // Izquierda: agenda desplazable
        gbc.gridx = 0;
        gbc.weightx = 0.65;
        gbc.insets = new Insets(0, 0, 0, 15);
        columnas.add(crearPanelAgenda(), gbc);

        // Derecha: acciones fijas
        gbc.gridx = 1;
        gbc.weightx = 0.35;
        gbc.insets = new Insets(0, 0, 0, 0);
        columnas.add(crearPanelAcciones(), gbc);

        return columnas;
    }

    private JPanel crearPanelAgenda() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel cabecera = new JPanel(new BorderLayout(0, 8));
        cabecera.setOpaque(false);
        tituloAgenda.setFont(new Font("SansSerif", Font.BOLD, 18));
        tituloAgenda.setForeground(TEXTO);
        cabecera.add(tituloAgenda, BorderLayout.NORTH);

        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        filtro.setOpaque(false);
        filtro.add(new JLabel("Fecha:"));
        campoFecha.setText(fechaTexto(LocalDate.now()));
        campoFecha.setToolTipText("dd/MM/aaaa");
        filtro.add(campoFecha);
        JButton buscar = new JButton("Ver");
        buscar.addActionListener(e -> actualizarAgenda());
        campoFecha.addActionListener(e -> actualizarAgenda());
        filtro.add(buscar);
        JButton hoy = new JButton("Hoy");
        hoy.addActionListener(e -> {
            campoFecha.setText(fechaTexto(LocalDate.now()));
            actualizarAgenda();
        });
        filtro.add(hoy);
        cabecera.add(filtro, BorderLayout.CENTER);
        panel.add(cabecera, BorderLayout.NORTH);

        // Lista de turnos reales
        JList<String> listaTurnos = new JList<>(modeloTurnos);
        listaTurnos.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );
        listaTurnos.setBackground(Color.WHITE);
        listaTurnos.setFixedCellHeight(42);
        listaTurnos.setSelectionBackground(VERDE_HOVER);
        listaTurnos.setSelectionForeground(TEXTO);

        JScrollPane desplazamiento = new JScrollPane(listaTurnos);
        desplazamiento.setBorder(
                BorderFactory.createLineBorder(BORDE)
        );

        // Mensaje informativo, no seleccionable
        JLabel mensajeVacio = new JLabel(
                "No hay turnos registrados para esa fecha.",
                SwingConstants.CENTER
        );
        mensajeVacio.setForeground(Color.GRAY);
        mensajeVacio.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        // Alternar entre listado y estado vacío
        contenidoAgenda.add(desplazamiento, "LISTA");
        contenidoAgenda.add(mensajeVacio, "VACIO");

        panel.add(contenidoAgenda, BorderLayout.CENTER);

        avisoAgenda.setFont(new Font("SansSerif", Font.PLAIN, 12));
        avisoAgenda.setForeground(Color.GRAY);
        panel.add(avisoAgenda, BorderLayout.SOUTH);

        return panel;
    }

    // Recarga la agenda después de registrar un turno
    public void actualizarAgenda() {
        modeloTurnos.clear();

        Fecha fechaElegida;
        try {
            fechaElegida = Fecha.desdeTexto(campoFecha.getText().trim());
            campoFecha.setBorder(UIManager.getBorder("TextField.border"));
        } catch (RuntimeException ex) {
            campoFecha.setBorder(BorderFactory.createLineBorder(new Color(165, 55, 45)));
            avisoAgenda.setText("Fecha inválida. Usá dd/MM/aaaa.");
            tarjetasAgenda.show(contenidoAgenda, "VACIO");
            return;
        }
        tituloAgenda.setText("Turnos del " + fechaElegida);
        avisoAgenda.setText("Agenda correspondiente al " + fechaElegida + ".");

        List<Turno> turnosHoy = new ArrayList<>();

        for (PersonalClinica persona : sistema.getPersonal()) {
            if (persona instanceof Veterinario) {
                Veterinario veterinario = (Veterinario) persona;

                for (Turno turno :
                        veterinario.getAgenda().getTurnosOrdenados()) {

                    if (turno.getFechaHora()
                            .getFecha().equals(fechaElegida)) {
                        turnosHoy.add(turno);
                    }
                }
            }
        }

        Collections.sort(turnosHoy);

        for (Turno turno : turnosHoy) {
            String descripcion =
                    turno.getFechaHora().getHora()
                            + "  |  "
                            + turno.getId()
                            + "  |  "
                            + turno.getMascota().getNombre()
                            + "  |  "
                            + turno.getVeterinario().getApellido()
                            + "  |  "
                            + turno.getEstado();

            modeloTurnos.addElement(descripcion);
        }

        if (modeloTurnos.isEmpty()) {
            tarjetasAgenda.show(contenidoAgenda, "VACIO");
        } else {
            tarjetasAgenda.show(contenidoAgenda, "LISTA");
        }
    }

    private static String fechaTexto(LocalDate fecha) {
        return String.format("%02d/%02d/%04d", fecha.getDayOfMonth(),
                fecha.getMonthValue(), fecha.getYear());
    }

    private JPanel crearPanelAcciones() {
        JPanel panel = new JPanel();
        panel.setBackground(CREMA);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Acciones");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titulo);
        panel.add(Box.createVerticalStrut(20));

        JButton botonNuevo = crearBotonAccion("Nuevo turno");
        configurarHover(botonNuevo);

        botonNuevo.addActionListener(e -> abrirNuevoTurno());

        panel.add(botonNuevo);
        panel.add(Box.createVerticalStrut(15));

        JButton botonModificar =
                crearBotonAccion("Modificar turno");
        configurarHover(botonModificar);
        botonModificar.addActionListener(e -> abrirModificarTurno());

        panel.add(botonModificar);
        panel.add(Box.createVerticalStrut(15));

        JButton botonUrgencia = crearBotonAccion("Urgencia");
        configurarHover(botonUrgencia);
        botonUrgencia.addActionListener(e -> abrirUrgencia());

        panel.add(botonUrgencia);

        return panel;
    }

    private JButton crearBotonAccion(String texto) {
        JButton boton = new JButton(texto);

        boton.setFont(new Font("SansSerif", Font.BOLD, 15));
        boton.setForeground(TEXTO);
        boton.setBackground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setOpaque(true);
        boton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 65)
        );
        boton.setPreferredSize(new Dimension(200, 65));

        return boton;
    }

    private void configurarHover(JButton boton) {
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (boton.isEnabled()) {
                    boton.setBackground(VERDE_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(Color.WHITE);
            }
        });
    }

    private void abrirUrgencia() {
        Frame ventana = (Frame) SwingUtilities.getWindowAncestor(this);

        DialogoUrgencia dialogo = new DialogoUrgencia(
                ventana,
                sistema,
                recepcionista,
                repositorio,
                this::actualizarAgenda
        );

        dialogo.setVisible(true);
    }

    private void abrirModificarTurno() {
        Frame ventana = (Frame) SwingUtilities.getWindowAncestor(this);

        DialogoModificarTurno dialogo = new DialogoModificarTurno(
                ventana,
                sistema,
                recepcionista,
                repositorio,
                this::actualizarAgenda
        );

        dialogo.setVisible(true);
    }

    private void abrirNuevoTurno() {
        Frame ventana = (Frame) SwingUtilities.getWindowAncestor(this);

        DialogoNuevoTurno dialogo = new DialogoNuevoTurno(
                ventana,
                sistema,
                recepcionista,
                repositorio,
                this::actualizarAgenda
        );

        dialogo.setVisible(true);
    }
}
