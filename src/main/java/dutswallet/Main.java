package dutswallet;

import dutswallet.persistencia.BaseDatos;
import dutswallet.persistencia.RepositorioPreferencias;
import dutswallet.util.Bitacora;
import dutswallet.vista.Tema;
import dutswallet.vista.VentanaInicio;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> Bitacora.error("Error no controlado en el hilo " + thread.getName(), throwable));
        Runtime.getRuntime().addShutdownHook(new Thread(BaseDatos::cerrar));
        SwingUtilities.invokeLater(() -> {
            try {
                Plataforma plataforma = new Plataforma();
                boolean oscuro = plataforma.preferencias().obtener(RepositorioPreferencias.TEMA).map("oscuro"::equals).orElse(false);
                Tema.aplicar(oscuro);
                new VentanaInicio(plataforma).abrir();
            } catch (RuntimeException runtimeException) {
                Bitacora.error("No fue posible iniciar la aplicación", runtimeException);
                Tema.aplicar();
                JOptionPane.showMessageDialog(null, "No fue posible iniciar DUTS Wallet:\n" + runtimeException.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
