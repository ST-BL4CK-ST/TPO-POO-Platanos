
package ar.edu.uade.patitas.app;

import ar.edu.uade.patitas.personas.PersonalClinica;
import ar.edu.uade.patitas.persistencia.RepositorioUsuarios;
import java.io.IOException;

public class ServicioAutenticacion {

    public enum Estado {
        CREDENCIALES_INVALIDAS,
        PERSONAL_NO_ENCONTRADO,
        AUTENTICADO
    }

    public static class Resultado {
        private final Estado estado;
        private final PersonalClinica personal;

        public Resultado(Estado estado, PersonalClinica personal) {
            this.estado = estado;
            this.personal = personal;
        }

        public Estado getEstado() {
            return estado;
        }

        public PersonalClinica getPersonal() {
            return personal;
        }
    }

    private final RepositorioUsuarios repositorioUsuarios;
    private final SistemaPatitas sistema;

    public ServicioAutenticacion(
            RepositorioUsuarios repositorioUsuarios,
            SistemaPatitas sistema) {

        this.repositorioUsuarios = repositorioUsuarios;
        this.sistema = sistema;
    }

    public Resultado autenticar(String legajo, String contrasenia)
            throws IOException {

        if (!repositorioUsuarios.validarCredenciales(legajo, contrasenia)) {
            return new Resultado(Estado.CREDENCIALES_INVALIDAS, null);
        }

        PersonalClinica personal = sistema.buscarPersonalPorLegajo(
                legajo.trim());

        if (personal == null) {
            return new Resultado(Estado.PERSONAL_NO_ENCONTRADO, null);
        }

        return new Resultado(Estado.AUTENTICADO, personal);
    }
}
