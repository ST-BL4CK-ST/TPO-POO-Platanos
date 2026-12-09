
package ar.edu.uade.patitas.gui;

import ar.edu.uade.patitas.app.ServicioAutenticacion;
import ar.edu.uade.patitas.personas.Recepcionista;
import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.Arrays;

public class VentanaLogin extends JFrame {

    private static final Color VERDE = new Color(49, 88, 68);
    private static final Color VERDE_HOVER = new Color(70, 115, 85);
    private static final Color CREMA = new Color(245, 241, 231);
    private static final Color TEXTO = new Color(38, 62, 49);
    private static final Color ROJO_CREMA = new Color(255, 240, 233);
    private static final Color ROJO_TEXTO = new Color(150, 55, 45);

    private final JTextField campoUsuario;
    private final JPasswordField campoContrasenia;
    private final ServicioAutenticacion autenticacion;
    private final SistemaPatitas sistema;
    private final RepositorioSistema repositorio;

    private final JPanel panelError;
    private final JTextArea textoError;

    public VentanaLogin(
            ServicioAutenticacion autenticacion,
            SistemaPatitas sistema,
            RepositorioSistema repositorio
    ) {
        this.autenticacion = autenticacion;
        this.sistema = sistema;
        this.repositorio = repositorio;

        setTitle("Patitas 2.0 | Iniciar sesión");
        setSize(480, 520);
        setMinimumSize(new Dimension(420, 480));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Fondo general
        JPanel fondo = new JPanel(new GridBagLayout());
        fondo.setBackground(CREMA);

        // Tarjeta blanca del login
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(new EmptyBorder(30, 35, 30, 35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        // Título
        JLabel titulo = new JLabel(
                "Bienvenido a Patitas",
                SwingConstants.CENTER
        );
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(VERDE);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 8, 0);
        formulario.add(titulo, gbc);

        // Subtítulo
        JLabel subtitulo = new JLabel(
                "Iniciá sesión para continuar",
                SwingConstants.CENTER
        );
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setForeground(Color.GRAY);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 25, 0);
        formulario.add(subtitulo, gbc);

        // Usuario
        JLabel etiquetaUsuario = new JLabel("Usuario (legajo)");
        etiquetaUsuario.setForeground(TEXTO);
        etiquetaUsuario.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 7, 0);
        formulario.add(etiquetaUsuario, gbc);

        campoUsuario = new JTextField();
        campoUsuario.setPreferredSize(new Dimension(270, 36));
        campoUsuario.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 18, 0);
        formulario.add(campoUsuario, gbc);

        // Contraseña
        JLabel etiquetaContrasenia = new JLabel("Contraseña");
        etiquetaContrasenia.setForeground(TEXTO);
        etiquetaContrasenia.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 7, 0);
        formulario.add(etiquetaContrasenia, gbc);

        campoContrasenia = new JPasswordField();
        campoContrasenia.setPreferredSize(new Dimension(270, 36));
        campoContrasenia.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 25, 0);
        formulario.add(campoContrasenia, gbc);

        // Botón de ingreso
        JButton botonIngresar = new JButton("Iniciar sesión");
        botonIngresar.setPreferredSize(new Dimension(270, 40));
        botonIngresar.setBackground(VERDE);
        botonIngresar.setForeground(Color.WHITE);
        botonIngresar.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );
        botonIngresar.setFocusPainted(false);
        botonIngresar.setOpaque(true);
        botonIngresar.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        // Efecto hover
        botonIngresar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                botonIngresar.setBackground(VERDE_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                botonIngresar.setBackground(VERDE);
            }
        });

        botonIngresar.addActionListener(e -> iniciarSesion());

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 0, 0);
        formulario.add(botonIngresar, gbc);

        // Panel de error rojo crema
        textoError = new JTextArea();
        textoError.setEditable(false);
        textoError.setFocusable(false);
        textoError.setLineWrap(true);
        textoError.setWrapStyleWord(true);
        textoError.setOpaque(false);
        textoError.setForeground(ROJO_TEXTO);
        textoError.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );
        textoError.setColumns(24);

        panelError = new JPanel(new BorderLayout());
        panelError.setBackground(ROJO_CREMA);
        panelError.setBorder(new EmptyBorder(10, 12, 10, 12));
        panelError.add(textoError, BorderLayout.CENTER);
        panelError.setVisible(false);

        gbc.gridy = 7;
        gbc.insets = new Insets(12, 0, 0, 0);
        formulario.add(panelError, gbc);

        // Centrar la tarjeta
        fondo.add(formulario);
        add(fondo);

        // Permite ingresar presionando Enter
        getRootPane().setDefaultButton(botonIngresar);
    }

    private void iniciarSesion() {
        panelError.setVisible(false);

        String legajo = campoUsuario.getText().trim();

        char[] caracteres = campoContrasenia.getPassword();
        String contrasenia = new String(caracteres);
        Arrays.fill(caracteres, '\0');

        try {
            ServicioAutenticacion.Resultado resultado =
                    autenticacion.autenticar(legajo, contrasenia);

            switch (resultado.getEstado()) {
                case CREDENCIALES_INVALIDAS:
                    mostrarError("Usuario o contraseña incorrectos.");
                    break;

                case PERSONAL_NO_ENCONTRADO:
                    mostrarError(
                            "El usuario existe, pero no tiene personal asociado."
                    );
                    break;

                case AUTENTICADO:
                    if (resultado.getPersonal() instanceof Recepcionista) {
                        VentanaRecepcion recepcion = new VentanaRecepcion(
                                sistema,
                                (Recepcionista) resultado.getPersonal(),
                                repositorio,
                                () -> new VentanaLogin(autenticacion, sistema, repositorio).setVisible(true)
                        );
                        recepcion.setVisible(true);
                        dispose();
                    } else {
                        mostrarError(
                                "Esta interfaz está disponible solo para Recepción."
                        );
                    }
                    break;
            }

        } catch (IOException e) {
            mostrarError(
                    "No se pudieron leer los usuarios: " + e.getMessage()
            );
        }
    }

    private void mostrarError(String mensaje) {
        textoError.setText(mensaje);
        panelError.setVisible(true);

        // Conservamos el usuario, pero limpiamos la contraseña
        campoContrasenia.setText("");
        campoContrasenia.requestFocusInWindow();

        revalidate();
        repaint();
    }
}
