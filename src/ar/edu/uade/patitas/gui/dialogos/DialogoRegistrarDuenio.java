package ar.edu.uade.patitas.gui.dialogos;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import ar.edu.uade.patitas.personas.Duenio;
import ar.edu.uade.patitas.personas.Recepcionista;
import javax.swing.*;
import java.awt.*;

public class DialogoRegistrarDuenio extends DialogoMascotasBase {
    private final JTextField nombre = new JTextField();
    private final JTextField apellido = new JTextField();
    private final JTextField documento = new JTextField();
    private final JTextField telefono = new JTextField();
    private final JTextField correo = new JTextField();
    private final JCheckBox plan = new JCheckBox("Tiene plan de salud animal");

    public DialogoRegistrarDuenio(Frame padre, SistemaPatitas sistema, Recepcionista recepcionista,
            RepositorioSistema repositorio, Runnable alGuardar) {
        super(padre, "Registrar dueño", sistema, recepcionista, repositorio, alGuardar);
        agregarCampo("Nombre", nombre);
        agregarCampo("Apellido", apellido);
        agregarCampo("Documento", documento);
        agregarCampo("Teléfono", telefono);
        agregarCampo("Correo electrónico", correo);
        plan.setBackground(Color.WHITE);
        agregarCampo("Plan de salud", plan);
    }

    @Override protected String realizarOperacion() throws Exception {
        Duenio nuevo = new Duenio(nombre.getText().trim(), apellido.getText().trim(),
                documento.getText().trim(), telefono.getText().trim(), correo.getText().trim());
        nuevo.setPlanSaludAnimal(plan.isSelected());
        sistema.registrarDuenio(nuevo);
        return "Dueño " + nuevo.getNombreCompleto() + " registrado correctamente.";
    }
}
