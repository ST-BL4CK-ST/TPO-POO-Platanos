package ar.edu.uade.patitas.gui.dialogos;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import ar.edu.uade.patitas.mascotas.Mascota;
import ar.edu.uade.patitas.personas.Duenio;
import ar.edu.uade.patitas.personas.Recepcionista;
import ar.edu.uade.patitas.tiempo.Fecha;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DialogoTransferirMascota extends DialogoMascotasBase {
    private final JTextField idMascota = new JTextField();
    private final JTextField documentoNuevo = new JTextField();
    private final JTextField fecha = new JTextField();

    public DialogoTransferirMascota(Frame padre, SistemaPatitas sistema, Recepcionista recepcionista,
            RepositorioSistema repositorio, Runnable alGuardar) {
        super(padre, "Transferir mascota", sistema, recepcionista, repositorio, alGuardar);
        setSize(490, 475);
        agregarCampo("ID de mascota", idMascota);
        agregarCampo("Documento del nuevo dueño", documentoNuevo);
        fecha.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        agregarCampo("Fecha de transferencia (dd/mm/aaaa)", fecha);
    }

    @Override protected String realizarOperacion() throws Exception {
        Mascota mascota = sistema.buscarMascota(idMascota.getText().trim());
        if (mascota == null) throw new IllegalArgumentException("La mascota indicada no existe.");
        Duenio nuevo = sistema.buscarDuenio(documentoNuevo.getText().trim());
        if (nuevo == null) throw new IllegalArgumentException("El nuevo dueño no existe.");
        Fecha fechaTransferencia = Fecha.desdeTexto(fecha.getText().trim());
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Transferir a " + mascota.getNombre() + " a " + nuevo.getNombreCompleto()
                        + "?\nSe conservará su historia clínica.", "Confirmar transferencia",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) throw new OperacionCanceladaException();
        mascota.transferir(nuevo, fechaTransferencia);
        return "Transferencia registrada. Historia clínica conservada.";
    }
    private static class OperacionCanceladaException extends Exception {
        @Override public String getMessage() { return "Operación cancelada. No se realizaron cambios."; }
    }
}
