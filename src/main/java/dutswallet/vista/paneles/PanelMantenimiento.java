package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.util.Rutas;
import dutswallet.vista.Tema;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.Tarjeta;
import dutswallet.vista.paneles.PanelSeccion;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;

public class PanelMantenimiento
extends PanelSeccion {
    private static final int LINEAS_BITACORA = 300;
    private final Runnable alRestaurar;
    private final JTextArea resultado = UI.soloLectura(UI.areaTexto(6));
    private final JTextArea bitacora = UI.soloLectura(UI.areaTexto(10));

    public PanelMantenimiento(Plataforma plataforma, Runnable runnable) {
        super(plataforma, "Mantenimiento", "Identifica y corrige errores, respalda los datos y revisa la bit\u00e1cora");
        this.alRestaurar = runnable;
        Boton boton = UI.botonPrimario("Verificar integridad");
        Boton boton2 = UI.botonSecundario("Corregir inconsistencias");
        Boton boton3 = UI.botonSecundario("Crear copia de seguridad");
        Boton boton4 = UI.botonSecundario("Restaurar una copia");
        Boton boton5 = UI.botonPeligro("Limpiar bit\u00e1cora");
        boton.addActionListener(actionEvent -> this.verificar());
        boton2.addActionListener(actionEvent -> this.corregir());
        boton3.addActionListener(actionEvent -> this.respaldar());
        boton4.addActionListener(actionEvent -> this.restaurar());
        boton5.addActionListener(actionEvent -> this.limpiar());
        Boton botonBD = UI.botonSecundario("Ver base de datos");
        botonBD.addActionListener(actionEvent -> UI.ejecutar(this, () -> this.mostrar(this.plataforma.mantenimiento().resumenBaseDatos())));
        JLabel jLabel = UI.textoPequeno(Rutas.DATOS.getFileName().toString());
        jLabel.setToolTipText(Rutas.DATOS.toString());
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.add((Component)UI.apilar(230, UI.subtitulo("Acciones"), UI.espacio(14), botonBD, UI.espacio(10), boton, UI.espacio(10), boton2, UI.espacio(10), boton3, UI.espacio(10), boton4, UI.espacio(10), boton5, UI.espacio(16), UI.textoPequeno("Base de datos H2 en la carpeta:"), jLabel), "North");
        this.bitacora.setFont(Tema.FUENTE_CONSOLA);
        this.bitacora.setLineWrap(false);
        this.resultado.setText("Usa las acciones de la izquierda. Aqu\u00ed ver\u00e1s el resultado de cada una.");
        JPanel jPanel = PanelMantenimiento.contenedor(new GridLayout(2, 1, 0, 18));
        jPanel.add(Tarjeta.conTitulo("Resultado", UI.desplazable(this.resultado)));
        jPanel.add(Tarjeta.conTitulo("Bit\u00e1cora (operaciones y errores m\u00e1s recientes)", UI.desplazable(this.bitacora)));
        JPanel jPanel2 = PanelMantenimiento.contenedor(new BorderLayout(18, 0));
        jPanel2.add((Component)tarjeta, "West");
        jPanel2.add((Component)jPanel, "Center");
        this.setCuerpo(jPanel2);
    }

    @Override
    public void refrescar() {
        List<String> list = this.plataforma.mantenimiento().leerBitacora(300);
        this.bitacora.setText(String.join((CharSequence)"\n", list));
        this.bitacora.setCaretPosition(this.bitacora.getDocument().getLength());
    }

    private void verificar() {
        UI.ejecutar(this, () -> {
            List<String> list = this.plataforma.mantenimiento().verificarIntegridad();
            this.mostrar((String)(list.isEmpty() ? "Verificaci\u00f3n terminada: no se encontraron inconsistencias en los datos." : "Se encontraron " + list.size() + " inconsistencia(s):\n\n\u2022 " + String.join((CharSequence)"\n\u2022 ", list)));
        });
    }

    private void corregir() {
        UI.ejecutar(this, () -> {
            List<String> list = this.plataforma.mantenimiento().corregirInconsistencias();
            this.mostrar((String)(list.isEmpty() ? "No hab\u00eda nada que corregir autom\u00e1ticamente." : "Se aplicaron " + list.size() + " correcci\u00f3n(es):\n\n\u2022 " + String.join((CharSequence)"\n\u2022 ", list)));
        });
    }

    private void respaldar() {
        UI.ejecutar(this, () -> this.mostrar("Copia de seguridad creada: " + this.plataforma.mantenimiento().crearRespaldo() + "\nUbicaci\u00f3n: " + String.valueOf(Rutas.RESPALDOS)));
    }

    private void restaurar() {
        boolean bl = UI.ejecutar(this, () -> {
            List<String> list = this.plataforma.mantenimiento().listarRespaldos();
            if (list.isEmpty()) {
                this.mostrar("Todav\u00eda no hay copias de seguridad. Crea una primero.");
                return;
            }
            Object object = JOptionPane.showInputDialog(this, "Elige la copia que deseas restaurar.\nLos datos actuales se reemplazar\u00e1n (antes se guarda una copia autom\u00e1tica) y se cerrar\u00e1 la sesi\u00f3n.", "Restaurar una copia", 3, null, list.toArray(), list.get(0));
            if (object != null) {
                this.plataforma.mantenimiento().restaurarRespaldo(object.toString());
                UI.informar(this, "Se restaur\u00f3 la copia " + String.valueOf(object) + ".\nVuelve a iniciar sesi\u00f3n para continuar.");
                this.alRestaurar.run();
            }
        });
        if (bl) {
            this.refrescar();
        }
    }

    private void limpiar() {
        if (UI.confirmar(this, "\u00bfDeseas borrar todo el contenido de la bit\u00e1cora?")) {
            UI.ejecutar(this, () -> {
                this.plataforma.mantenimiento().limpiarBitacora();
                this.mostrar("La bit\u00e1cora se reinici\u00f3.");
            });
        }
    }

    private void mostrar(String string) {
        this.resultado.setText(string);
        this.resultado.setCaretPosition(0);
        this.refrescar();
    }
}

