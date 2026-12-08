package ar.edu.uade.patitas.gui.paneles;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.mascotas.Mascota;
import ar.edu.uade.patitas.personas.Duenio;
import ar.edu.uade.patitas.reportes.ExportadorFichaMascotaTXT;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class PanelListadoMascotas extends JPanel {
    private static final Color CREMA = new Color(245,241,231);
    private static final Color VERDE = new Color(49,88,68);
    private final SistemaPatitas sistema;
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"ID", "Mascota", "Especie"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private final List<Mascota> filas = new ArrayList<>();
    private final JPanel detalle = new JPanel(new BorderLayout(0, 15));
    private final JLabel informacion = new JLabel("Seleccioná una mascota para ver su ficha.");
    private final JButton exportar = new JButton("Exportar ficha TXT");
    private final JTextField buscar = new JTextField();
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modelo);

    public PanelListadoMascotas(SistemaPatitas sistema, Runnable volver) {
        this.sistema = sistema;
        setLayout(new BorderLayout(0, 18));
        setBackground(CREMA);
        setBorder(new EmptyBorder(30,30,30,30));
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        JLabel titulo = new JLabel("Listado de mascotas");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(VERDE);
        encabezado.add(titulo, BorderLayout.CENTER);
        JButton atras = new JButton("← Volver");
        atras.addActionListener(e -> volver.run());
        encabezado.add(atras, BorderLayout.WEST);
        add(encabezado, BorderLayout.NORTH);

        JPanel columnas = new JPanel(new GridBagLayout());
        columnas.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0; c.weighty = 1; c.fill = GridBagConstraints.BOTH;

        JPanel izquierda = new JPanel(new BorderLayout(0, 12));
        izquierda.setBackground(Color.WHITE);
        izquierda.setBorder(new EmptyBorder(16,16,16,16));
        buscar.setToolTipText("Buscar por ID, nombre o dueño");
        izquierda.add(buscar, BorderLayout.NORTH);
        tabla.setRowHeight(35);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(new Color(223,235,221));
        tabla.setSelectionForeground(VERDE);
        tabla.setRowSorter(sorter);
        izquierda.add(new JScrollPane(tabla), BorderLayout.CENTER);
        c.gridx=0; c.weightx=0.6; c.insets = new Insets(0,0,0,15);
        columnas.add(izquierda,c);

        detalle.setBackground(Color.WHITE);
        detalle.setBorder(new EmptyBorder(18,18,18,18));
        JLabel encabezadoFicha = new JLabel("Ficha de mascota");
        encabezadoFicha.setFont(new Font("SansSerif", Font.BOLD, 18));
        encabezadoFicha.setForeground(VERDE);
        detalle.add(encabezadoFicha,BorderLayout.NORTH);
        informacion.setVerticalAlignment(SwingConstants.TOP);
        detalle.add(informacion,BorderLayout.CENTER);
        exportar.setBackground(VERDE); exportar.setForeground(Color.WHITE);
        exportar.setEnabled(false);
        exportar.addActionListener(e -> exportarSeleccionada());
        detalle.add(exportar,BorderLayout.SOUTH);
        c.gridx=1; c.weightx=0.4; c.insets = new Insets(0,0,0,0);
        columnas.add(detalle,c);
        add(columnas,BorderLayout.CENTER);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualizarFicha();
        });
        buscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrar(); }
            public void removeUpdate(DocumentEvent e) { filtrar(); }
            public void changedUpdate(DocumentEvent e) { filtrar(); }
        });
        recargar();
    }

    public void recargar() {
        filas.clear(); modelo.setRowCount(0);
        for (Mascota mascota : sistema.getMascotas()) {
            filas.add(mascota);
            modelo.addRow(new Object[]{mascota.getId(), mascota.getNombre(), mascota.getEspecie()});
        }
        filtrar();
        actualizarFicha();
    }

    private void filtrar() {
        String texto = buscar.getText().trim();
        if (texto.isEmpty()) sorter.setRowFilter(null);
        else sorter.setRowFilter(new RowFilter<DefaultTableModel,Integer>() {
            @Override public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                int indice = entry.getIdentifier();
                Mascota m = filas.get(indice);
                String datos = m.getId() + " " + m.getNombre() + " " + m.getEspecie() + " "
                        + m.getDuenio().getNombreCompleto();
                return datos.toLowerCase().contains(texto.toLowerCase());
            }
        });
        actualizarFicha();
    }

    private Mascota seleccionada() {
        int vista = tabla.getSelectedRow();
        if (vista < 0) return null;
        int modeloFila = tabla.convertRowIndexToModel(vista);
        return filas.get(modeloFila);
    }

    private void actualizarFicha() {
        Mascota mascota = seleccionada();
        exportar.setEnabled(mascota != null);
        if (mascota == null) {
            informacion.setText("Seleccioná una mascota para ver sus datos.");
            return;
        }
        Duenio duenio = mascota.getDuenio();
        informacion.setText("<html><body style='width:210px'>"
                + "<b>MASCOTA</b><br><br>" + escapar(mascota.getNombre())
                + "<br>ID: " + escapar(mascota.getId())
                + "<br>" + escapar(mascota.getEspecie()) + " · " + escapar(mascota.getRaza())
                + "<br>" + mascota.getSexo() + " · " + mascota.getPesoActual() + " kg"
                + "<br>Nacimiento: " + mascota.getFechaNacimiento()
                + "<br><br><b>PROPIETARIO</b><br><br>" + escapar(duenio.getNombreCompleto())
                + "<br>DNI: " + escapar(duenio.getDocumento())
                + "<br>Tel.: " + escapar(duenio.getTelefono())
                + "<br>Correo: " + escapar(duenio.getCorreoElectronico())
                + "</body></html>");
    }

    private static String escapar(String t) {
        return t == null ? "" : t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void exportarSeleccionada() {
        Mascota mascota = seleccionada();
        if (mascota == null) return;
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new java.io.File("ficha_" + mascota.getId().replaceAll("[^A-Za-z0-9_-]", "_") + ".txt"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path destino = selector.getSelectedFile().toPath();
        if (java.nio.file.Files.exists(destino)) {
            int respuesta = JOptionPane.showConfirmDialog(this, "El archivo ya existe. ¿Reemplazarlo?",
                    "Confirmar exportación", JOptionPane.YES_NO_OPTION);
            if (respuesta != JOptionPane.YES_OPTION) return;
        }
        try {
            new ExportadorFichaMascotaTXT().exportar(mascota, destino);
            JOptionPane.showMessageDialog(this, "Ficha exportada correctamente.");
        } catch (IOException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error de exportación", JOptionPane.ERROR_MESSAGE);
        }
    }
}
