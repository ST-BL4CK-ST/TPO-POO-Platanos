package ar.edu.uade.patitas.gui.dialogos;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.personas.Duenio;
import ar.edu.uade.patitas.personas.Recepcionista;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;

import javax.swing.*;
import java.awt.*;

public class DialogoCobrarCancelacion extends DialogoCobroBase {
    private final JTextField documento = new JTextField();
    private final JTextField monto = new JTextField();

    public DialogoCobrarCancelacion(Frame padre, SistemaPatitas sistema, Recepcionista recepcionista,
            RepositorioSistema repositorio) {
        super(padre, "Cobrar cancelación", sistema, recepcionista, repositorio);
        agregarCampo("DNI del propietario", documento);
        agregarCampo("Monto a cobrar ($)", monto);
        agregarNota("Se admiten pagos parciales. No se puede cobrar más que el saldo pendiente.");
    }

    @Override protected String realizarOperacion() throws Exception {
        Duenio duenio = sistema.buscarDuenio(documento.getText().trim());
        if (duenio == null) throw new IllegalArgumentException("El propietario no existe.");
        if (!duenio.tieneCargoPendiente())
            throw new IllegalArgumentException("Este propietario no tiene cargos por cancelación pendientes.");
        double importe;
        try {
            importe = Double.parseDouble(monto.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingresá un monto numérico válido.");
        }
        if (!Double.isFinite(importe) || importe <= 0)
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        if (importe > duenio.getCargoPendiente())
            throw new IllegalArgumentException("El monto supera el saldo pendiente ($"
                    + String.format("%.2f", duenio.getCargoPendiente()) + ").");
        if (!confirmarOperacion("Propietario: " + duenio.getNombreCompleto()
                + "\nSaldo pendiente: $" + String.format("%.2f", duenio.getCargoPendiente())
                + "\n¿Cobrar $" + String.format("%.2f", importe) + "?")) return null;
        sistema.getControladorTurnos().registrarPagoCargo(recepcionista, duenio, importe);
        return "Cobro registrado para " + duenio.getNombreCompleto() + ".\n"
                + "Saldo restante: $" + String.format("%.2f", duenio.getCargoPendiente());
    }
}
