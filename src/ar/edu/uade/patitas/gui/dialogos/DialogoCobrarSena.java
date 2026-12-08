package ar.edu.uade.patitas.gui.dialogos;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.personas.Duenio;
import ar.edu.uade.patitas.personas.Recepcionista;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;

import javax.swing.*;
import java.awt.*;

public class DialogoCobrarSena extends DialogoCobroBase {
    private final JTextField documento = new JTextField();

    public DialogoCobrarSena(Frame padre, SistemaPatitas sistema, Recepcionista recepcionista,
            RepositorioSistema repositorio) {
        super(padre, "Cobrar seña", sistema, recepcionista, repositorio);
        setSize(510, 450);
        agregarCampo("DNI del propietario", documento);
        agregarNota("La seña se marca como abonada, habilitando la solicitud de turnos. "
                + "El sistema actual no define un importe de seña.");
    }

    @Override protected String realizarOperacion() throws Exception {
        Duenio duenio = sistema.buscarDuenio(documento.getText().trim());
        if (duenio == null) throw new IllegalArgumentException("El propietario no existe.");
        if (!duenio.requiereSena())
            throw new IllegalArgumentException("El propietario no tiene una seña pendiente.");
        if (!confirmarOperacion("¿Confirmar el cobro de seña de " + duenio.getNombreCompleto()
                + "?\nSe eliminará la restricción para solicitar nuevos turnos.")) return null;
        sistema.getControladorTurnos().registrarPagoSena(recepcionista, duenio);
        return "Seña registrada correctamente para " + duenio.getNombreCompleto()
                + ".\nYa puede solicitar turnos nuevamente.";
    }
}
