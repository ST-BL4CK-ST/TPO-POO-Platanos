
package ar.edu.uade.patitas.reportes;

import ar.edu.uade.patitas.historia.Consulta;
import ar.edu.uade.patitas.historia.NotaRectificatoria;
import ar.edu.uade.patitas.historia.Tratamiento;
import ar.edu.uade.patitas.historia.VacunaAplicada;
import ar.edu.uade.patitas.mascotas.Mascota;
import ar.edu.uade.patitas.personas.Duenio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class ExportadorFichaMascotaTXT {

    private static final String LINEA =
            "------------------------------------------------";
    private static final String SEPARADOR =
            "================================================";

    public String generarContenido(Mascota mascota) {
        if (mascota == null) {
            throw new IllegalArgumentException(
                    "La mascota es obligatoria");
        }

        StringBuilder texto = new StringBuilder();

        texto.append(SEPARADOR).append("\n");
        texto.append("             VETERINARIA PATITAS\n");
        texto.append("          FICHA E HISTORIA CLINICA\n");
        texto.append(SEPARADOR).append("\n\n");

        agregarTitulo(texto, "DATOS DE LA MASCOTA");
        agregarCampo(texto, "ID", mascota.getId());
        agregarCampo(texto, "Nombre", mascota.getNombre());
        agregarCampo(texto, "Especie", mascota.getEspecie());
        agregarCampo(texto, "Raza", mascota.getRaza());
        agregarCampo(texto, "Sexo", mascota.getSexo());
        agregarCampo(texto, "Nacimiento",
                mascota.getFechaNacimiento());
        agregarCampo(texto, "Peso actual",
                mascota.getPesoActual() + " kg");

        for (Map.Entry<String, Object> dato
                : mascota.getDatosEspecie().entrySet()) {
            agregarCampo(texto, nombreCampo(dato.getKey()),
                    valorCampo(dato.getValue()));
        }

        Duenio duenio = mascota.getDuenio();

        texto.append("\n");
        agregarTitulo(texto, "DATOS DEL PROPIETARIO");
        agregarCampo(texto, "Nombre",
                duenio.getNombreCompleto());
        agregarCampo(texto, "Documento",
                duenio.getDocumento());
        agregarCampo(texto, "Telefono",
                duenio.getTelefono());
        agregarCampo(texto, "Correo",
                duenio.getCorreoElectronico());

        texto.append("\n");
        texto.append("HISTORIA CLINICA\n");
        texto.append(SEPARADOR).append("\n\n");

        List<Consulta> consultas = mascota.getHistoriaClinica();

        if (consultas.isEmpty()) {
            texto.append("No se registran consultas clinicas.\n");
        } else {
            int numero = 1;

            for (Consulta consulta : consultas) {
                agregarConsulta(texto, consulta, numero);
                numero++;
            }
        }

        texto.append(LINEA).append("\n");
        agregarCampo(texto, "Total de consultas",
                consultas.size());

        texto.append("\n");
        texto.append(SEPARADOR).append("\n");
        texto.append("       Generado por Veterinaria Patitas\n");
        texto.append(SEPARADOR).append("\n");

        return texto.toString();
    }

    public void exportar(Mascota mascota, Path destino)
            throws IOException {

        if (destino == null) {
            throw new IllegalArgumentException(
                    "El destino es obligatorio");
        }

        String contenido = generarContenido(mascota);

        Files.writeString(
                destino,
                contenido,
                StandardCharsets.UTF_8
        );
    }

    private void agregarConsulta(
            StringBuilder texto, Consulta consulta, int numero) {

        texto.append(String.format(
                "CONSULTA %02d - %s%n",
                numero, consulta.getTurno().getFechaHora()));

        texto.append(LINEA).append("\n");

        agregarCampo(texto, "Veterinario",
                consulta.getVeterinario().getNombreCompleto());
        agregarCampo(texto, "Motivo",
                consulta.getMotivo());
        agregarCampo(texto, "Peso registrado",
                consulta.getPesoDelDia() + " kg");
        agregarCampo(texto, "Diagnostico",
                consulta.getDiagnostico());
        agregarCampo(texto, "Observaciones",
                consulta.getObservaciones());

        texto.append("\nTRATAMIENTOS\n");

        if (consulta.getTratamientos().isEmpty()) {
            texto.append("  No se registraron tratamientos.\n");
        } else {
            for (Tratamiento tratamiento
                    : consulta.getTratamientos()) {

                agregarCampo(texto, "  Producto",
                        tratamiento.getProducto().getNombre());
                agregarCampo(texto, "  Dosis",
                        tratamiento.getDosis());
                agregarCampo(texto, "  Frecuencia",
                        tratamiento.getFrecuencia());
                agregarCampo(texto, "  Duracion",
                        tratamiento.getDuracion());
                agregarCampo(texto, "  Cantidad",
                        tratamiento.getCantidad());
                texto.append("\n");
            }
        }

        texto.append("\nVACUNAS APLICADAS\n");

        if (consulta.getVacunasAplicadas().isEmpty()) {
            texto.append("  No se registraron vacunas.\n");
        } else {
            for (VacunaAplicada vacuna
                    : consulta.getVacunasAplicadas()) {

                agregarCampo(texto, "  Vacuna",
                        vacuna.getDefinicion().getNombre());
                agregarCampo(texto, "  Aplicacion",
                        vacuna.getFechaAplicacion());
                agregarCampo(texto, "  Lote",
                        vacuna.getLote());
                agregarCampo(texto, "  Proximo refuerzo",
                        vacuna.getFechaProximoRefuerzo());
                texto.append("\n");
            }
        }

        texto.append("\nNOTAS RECTIFICATORIAS\n");

        if (consulta.getNotasRectificatorias().isEmpty()) {
            texto.append("  No se registraron rectificaciones.\n");
        } else {
            for (NotaRectificatoria nota
                    : consulta.getNotasRectificatorias()) {

                agregarCampo(texto, "  Fecha",
                        nota.getFecha());
                agregarCampo(texto, "  Profesional",
                        nota.getVeterinarioFirmante()
                                .getNombreCompleto());
                agregarCampo(texto, "  Nota",
                        nota.getTexto());
                texto.append("\n");
            }
        }

        texto.append("\n");
    }

    private void agregarTitulo(
            StringBuilder texto, String titulo) {
        texto.append(titulo).append("\n");
        texto.append(LINEA).append("\n");
    }

    private void agregarCampo(
            StringBuilder texto, String nombre, Object valor) {

        texto.append(String.format(
                "%-22s %s%n",
                nombre + ":",
                valor == null ? "No registrado" : valor));
    }

    private String nombreCampo(String clave) {
        switch (clave) {
            case "numeroChip": return "Numero de chip";
            case "tamano": return "Tamano";
            case "esInterior": return "Vive en interior";
            case "puedeVolar": return "Puede volar";
            default: return clave;
        }
    }

    private String valorCampo(Object valor) {
        if (valor instanceof Boolean) {
            return (Boolean) valor ? "Si" : "No";
        }
        return valor == null ? "No registrado" : valor.toString();
    }
}
