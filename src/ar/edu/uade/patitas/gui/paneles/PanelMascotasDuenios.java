package ar.edu.uade.patitas.gui.paneles;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.gui.dialogos.DialogoRegistrarDuenio;
import ar.edu.uade.patitas.gui.dialogos.DialogoRegistrarMascota;
import ar.edu.uade.patitas.gui.dialogos.DialogoTransferirMascota;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import ar.edu.uade.patitas.personas.Recepcionista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PanelMascotasDuenios extends JPanel {
    private static final Color VERDE = new Color(49,88,68);
    private static final Color CREMA = new Color(245,241,231);
    private final SistemaPatitas sistema;
    private final Recepcionista recepcionista;
    private final RepositorioSistema repositorio;
    private final Runnable abrirListado;
    private final Runnable alGuardar;

    public PanelMascotasDuenios(SistemaPatitas sistema, Recepcionista recepcionista,
            RepositorioSistema repositorio, Runnable abrirListado, Runnable alGuardar) {
        this.sistema=sistema; this.recepcionista=recepcionista;
        this.repositorio=repositorio; this.abrirListado=abrirListado; this.alGuardar=alGuardar;
        setBackground(CREMA);
        setLayout(new BorderLayout(0,22));
        setBorder(new EmptyBorder(30,30,30,30));
        JLabel titulo = new JLabel("Mascotas y dueños");
        titulo.setForeground(VERDE);
        titulo.setFont(new Font("SansSerif",Font.BOLD,25));
        add(titulo,BorderLayout.NORTH);
        JPanel tarjetas = new JPanel(new GridLayout(2,2,15,15));
        tarjetas.setOpaque(false);
        agregar(tarjetas,"Registrar dueño", () -> new DialogoRegistrarDuenio(ventana(),sistema,recepcionista,repositorio,alGuardar).setVisible(true));
        agregar(tarjetas,"Registrar mascota", () -> new DialogoRegistrarMascota(ventana(),sistema,recepcionista,repositorio,alGuardar).setVisible(true));
        agregar(tarjetas,"Transferir mascota", () -> new DialogoTransferirMascota(ventana(),sistema,recepcionista,repositorio,alGuardar).setVisible(true));
        agregar(tarjetas,"Ver listado de mascotas", abrirListado);
        add(tarjetas, BorderLayout.CENTER);
    }

    private Frame ventana() { return (Frame)SwingUtilities.getWindowAncestor(this); }
    private void agregar(JPanel contenedor, String texto, Runnable accion) {
        JButton boton=new JButton(texto);
        boton.setForeground(VERDE); boton.setBackground(Color.WHITE);
        boton.setFont(new Font("SansSerif",Font.BOLD,15));
        boton.setFocusPainted(false); boton.setOpaque(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { boton.setBackground(new Color(223,235,221)); }
            public void mouseExited(MouseEvent e) { boton.setBackground(Color.WHITE); }
        });
        boton.addActionListener(e -> accion.run());
        contenedor.add(boton);
    }
}
