package ar.edu.uade.patitas.gui.dialogos;

import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.facturacion.EstadoFactura;
import ar.edu.uade.patitas.facturacion.Factura;
import ar.edu.uade.patitas.facturacion.MedioPago;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import ar.edu.uade.patitas.personas.Recepcionista;

import javax.swing.*;
import java.awt.*;

public class DialogoCobrarFactura extends DialogoCobroBase {
    private final JTextField numero = new JTextField();
    private final JComboBox<MedioPago> medio = new JComboBox<>(MedioPago.values());
    private final JSpinner cuotas = new JSpinner(new SpinnerNumberModel(1, 1, 120, 1));

    public DialogoCobrarFactura(Frame padre, SistemaPatitas sistema, Recepcionista recepcionista,
            RepositorioSistema repositorio) {
        super(padre, "Cobrar factura", sistema, recepcionista, repositorio);
        agregarCampo("Número de factura (ej.: F-1)", numero);
        agregarCampo("Medio de pago", medio);
        agregarCampo("Cuotas (solo crédito)", cuotas);
        agregarNota("El descuento y recargo los calcula el sistema. No se modifica el subtotal manualmente.");
        medio.addActionListener(e -> actualizarCuotas());
        actualizarCuotas();
    }

    private void actualizarCuotas() {
        boolean credito = medio.getSelectedItem() == MedioPago.CREDITO;
        cuotas.setEnabled(credito);
        if (!credito) cuotas.setValue(1);
    }

    @Override protected String realizarOperacion() throws Exception {
        String numeroFactura = numero.getText().trim();
        if (numeroFactura.isEmpty()) throw new IllegalArgumentException("Ingresá el número de factura.");
        Factura factura = sistema.getControladorFacturacion().buscarFactura(numeroFactura);
        if (factura == null) throw new IllegalArgumentException("No existe la factura " + numeroFactura + ".");
        if (factura.getEstado() != EstadoFactura.PENDIENTE)
            throw new IllegalArgumentException("La factura no está pendiente de pago.");
        MedioPago elegido = (MedioPago) medio.getSelectedItem();
        int cantidad = elegido == MedioPago.CREDITO ? (Integer) cuotas.getValue() : 1;
        if (!confirmarOperacion("¿Registrar el pago de " + numeroFactura + "?\n"
                + "Subtotal: $" + String.format("%.2f", factura.getSubtotal()) + "\n"
                + "Medio: " + elegido + (elegido == MedioPago.CREDITO ? " (" + cantidad + " cuotas)" : "")
                + "\nEl total final incluirá descuentos y recargos según las reglas del sistema.")) return null;
        sistema.getControladorFacturacion().registrarPago(recepcionista, factura, elegido, cantidad);
        return "Factura " + numeroFactura + " cobrada correctamente.\n"
                + "Descuento: $" + String.format("%.2f", factura.getDescuento()) + "\n"
                + "Recargo: $" + String.format("%.2f", factura.getRecargo()) + "\n"
                + "Total: $" + String.format("%.2f", factura.getTotal());
    }
}
