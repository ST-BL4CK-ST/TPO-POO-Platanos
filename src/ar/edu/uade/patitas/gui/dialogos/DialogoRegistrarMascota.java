package ar.edu.uade.patitas.gui.dialogos;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.mascotas.*;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import ar.edu.uade.patitas.personas.Duenio;
import ar.edu.uade.patitas.personas.Recepcionista;
import ar.edu.uade.patitas.tiempo.Fecha;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DialogoRegistrarMascota extends DialogoMascotasBase {
    private final JTextField documento = new JTextField();
    private final JTextField id = new JTextField();
    private final JTextField nombre = new JTextField();
    private final JComboBox<String> especie = new JComboBox<>(new String[]{"Perro", "Gato", "Ave", "Conejo"});
    private final JTextField raza = new JTextField();
    private final JComboBox<Sexo> sexo = new JComboBox<>(Sexo.values());
    private final JTextField nacimiento = new JTextField();
    private final JTextField peso = new JTextField();
    private final JTextField chip = new JTextField();
    private final JComboBox<TamanoPerro> tamano = new JComboBox<>(TamanoPerro.values());
    private final JComboBox<String> siNo = new JComboBox<>(new String[]{"Sí", "No"});
    private final JComboBox<TipoPelaje> pelaje = new JComboBox<>(TipoPelaje.values());
    private final JPanel detalleEspecie = new JPanel(new BorderLayout());

    public DialogoRegistrarMascota(Frame padre, SistemaPatitas sistema, Recepcionista recepcionista,
            RepositorioSistema repositorio, Runnable alGuardar) {
        super(padre, "Registrar mascota", sistema, recepcionista, repositorio, alGuardar);
        setSize(510, 700);
        agregarCampo("Documento del dueño existente", documento);
        agregarCampo("ID de mascota", id);
        agregarCampo("Nombre", nombre);
        agregarCampo("Especie", especie);
        agregarCampo("Raza", raza);
        agregarCampo("Sexo", sexo);
        nacimiento.setText(LocalDate.now().minusYears(1).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        agregarCampo("Nacimiento (dd/mm/aaaa)", nacimiento);
        agregarCampo("Peso en kg", peso);
        detalleEspecie.setBackground(Color.WHITE);
        agregarCampo("Datos específicos de especie", detalleEspecie);
        especie.addActionListener(e -> actualizarDetalleEspecie());
        actualizarDetalleEspecie();
    }

    private void actualizarDetalleEspecie() {
        detalleEspecie.removeAll();
        int indice = especie.getSelectedIndex();
        JPanel p = new JPanel(new GridLayout(indice == 0 ? 4 : 2, 1, 0, 4));
        p.setBackground(Color.WHITE);
        if (indice == 0) {
            p.add(new JLabel("Número de chip")); p.add(chip);
            p.add(new JLabel("Tamaño")); p.add(tamano);
        } else if (indice == 3) {
            p.add(new JLabel("Tipo de pelaje")); p.add(pelaje);
        } else {
            p.add(new JLabel(indice == 1 ? "¿Vive en interior?" : "¿Puede volar?"));
            p.add(siNo);
        }
        detalleEspecie.add(p, BorderLayout.CENTER);
        detalleEspecie.setPreferredSize(new Dimension(310, indice == 0 ? 105 : 60));
        detalleEspecie.revalidate(); detalleEspecie.repaint();
    }

    @Override protected String realizarOperacion() throws Exception {
        Duenio duenio = sistema.buscarDuenio(documento.getText().trim());
        if (duenio == null) throw new IllegalArgumentException("No existe el dueño indicado.");
        Fecha fechaNacimiento = Fecha.desdeTexto(nacimiento.getText().trim());
        LocalDate hoy = LocalDate.now();
        Fecha fechaHoy = new Fecha(hoy.getDayOfMonth(), hoy.getMonthValue(), hoy.getYear());
        if (fechaNacimiento.compareTo(fechaHoy) > 0) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
        double kilos = Double.parseDouble(peso.getText().trim().replace(',', '.'));
        if (!Double.isFinite(kilos) || kilos <= 0) throw new IllegalArgumentException("El peso debe ser mayor que cero.");
        String codigo = id.getText().trim();
        if (sistema.buscarMascota(codigo) != null) {
            throw new IllegalArgumentException("Identificador de mascota duplicado.");
        }
        String mascotaNombre = nombre.getText().trim();
        String r = raza.getText().trim();
        if (r.isEmpty()) throw new IllegalArgumentException("La raza es obligatoria.");
        Sexo s = (Sexo) sexo.getSelectedItem();
        Mascota nueva;
        switch (especie.getSelectedIndex()) {
            case 0:
                if (chip.getText().isBlank()) throw new IllegalArgumentException("El número de chip es obligatorio.");
                nueva = new Perro(codigo, mascotaNombre, r, s, fechaNacimiento, kilos, duenio,
                        chip.getText().trim(), (TamanoPerro) tamano.getSelectedItem());
                break;
            case 1:
                nueva = new Gato(codigo, mascotaNombre, r, s, fechaNacimiento, kilos, duenio,
                        siNo.getSelectedIndex() == 0);
                break;
            case 2:
                nueva = new Ave(codigo, mascotaNombre, r, s, fechaNacimiento, kilos, duenio,
                        siNo.getSelectedIndex() == 0);
                break;
            default:
                nueva = new Conejo(codigo, mascotaNombre, r, s, fechaNacimiento, kilos, duenio,
                        (TipoPelaje) pelaje.getSelectedItem());
        }
        // La asociación con el dueño se realiza en el constructor del modelo.
        sistema.registrarMascota(nueva);
        return "Mascota " + nueva.getNombre() + " registrada correctamente.";
    }
}
