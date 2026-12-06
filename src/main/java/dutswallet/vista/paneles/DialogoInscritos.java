package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.modelo.Inscripcion;
import dutswallet.modelo.Novedad;
import dutswallet.modelo.Usuario;
import dutswallet.util.Formato;
import dutswallet.vista.Tema;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.ModeloTabla;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTable;

public class DialogoInscritos
extends JDialog {
    private final Plataforma plataforma;
    private final Novedad novedad;
    private final ModeloTabla<Inscripcion> modelo;
    private final JTable tabla;

    public DialogoInscritos(Window window, Plataforma plataforma, Novedad novedad) {
        super(window, "Inscritos \u00b7 " + novedad.getTitulo(), Dialog.ModalityType.APPLICATION_MODAL);
        this.plataforma = plataforma;
        this.novedad = novedad;
        this.modelo = new ModeloTabla<Inscripcion>().columna("Estudiante", inscripcion -> plataforma.duts().nombreDe(inscripcion.getEstudianteId())).columna("Documento", inscripcion -> plataforma.usuarios().buscarPorId(inscripcion.getEstudianteId()).map(Usuario::getDocumento).orElse("")).columna("Inscrito el", inscripcion -> Formato.fechaHora(inscripcion.getFecha())).columna("Estado", inscripcion -> inscripcion.getEstado().getEtiqueta());
        this.tabla = new JTable(this.modelo);
        Boton boton = UI.botonPrimario("Confirmar asistencia");
        Boton boton2 = UI.botonSecundario("Cerrar");
        boton.addActionListener(actionEvent -> this.confirmarAsistencia());
        boton2.addActionListener(actionEvent -> this.dispose());
        String string = novedad.otorgaDuts() ? "Al confirmar la asistencia se acreditan " + Formato.duts(novedad.getRecompensaDuts()) + " al estudiante." : "Esta novedad es informativa: confirmar la asistencia no acredita DUTS.";
        JPanel jPanel = new JPanel(new BorderLayout(0, 14));
        jPanel.setBackground(Tema.FONDO);
        jPanel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        jPanel.add((Component)UI.textoSuave(string), "North");
        jPanel.add((Component)UI.tabla(this.tabla), "Center");
        jPanel.add((Component)UI.fila(boton, boton2), "South");
        UI.anchos(this.tabla, 0, 120, 150, 170);
        this.setContentPane(jPanel);
        this.setSize(760, 430);
        this.setLocationRelativeTo(window);
        this.setDefaultCloseOperation(2);
        this.cargar();
    }

    private void cargar() {
        this.modelo.setFilas(this.plataforma.novedades().inscripcionesEn(this.novedad.getId()));
    }

    private void confirmarAsistencia() {
        boolean bl = UI.ejecutar(this, () -> {
            Inscripcion inscripcion = this.modelo.seleccionRequerida(this.tabla, "Selecciona un estudiante de la tabla.");
            this.plataforma.novedades().confirmarAsistencia(inscripcion.getId());
        });
        if (bl) {
            this.cargar();
        }
    }
}

