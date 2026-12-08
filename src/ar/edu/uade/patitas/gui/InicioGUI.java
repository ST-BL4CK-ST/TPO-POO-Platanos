package ar.edu.uade.patitas.gui;

import ar.edu.uade.patitas.app.DatosDemo;
import ar.edu.uade.patitas.app.SistemaPatitas;
import ar.edu.uade.patitas.persistencia.RepositorioSistema;
import ar.edu.uade.patitas.persistencia.RepositorioUsuarios;
import ar.edu.uade.patitas.app.ServicioAutenticacion;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class InicioGUI {

    public static void main(String[] args) {
        try {
            RepositorioSistema repositorioSistema =
                    new RepositorioSistema("data/patitas.dat");

            RepositorioUsuarios repositorioUsuarios =
                    new RepositorioUsuarios("data/usuarios.txt");

            SistemaPatitas sistema = repositorioSistema.cargar();

            DatosDemo.cargarSiEstaVacio(sistema);
            repositorioUsuarios.inicializarSiNoExiste();

            ServicioAutenticacion servicioAutenticacion =
                    new ServicioAutenticacion(repositorioUsuarios, sistema);

            SwingUtilities.invokeLater(() -> {
                VentanaLogin login = new VentanaLogin(servicioAutenticacion, sistema,repositorioSistema);
                login.setVisible(true);
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo iniciar Patitas:\n" + e.getMessage(),
                    "Error de inicio",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}