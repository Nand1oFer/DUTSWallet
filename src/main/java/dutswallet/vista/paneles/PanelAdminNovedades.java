package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.modelo.Novedad;
import dutswallet.util.Formato;
import dutswallet.util.Validador;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.Formulario;
import dutswallet.vista.componentes.ModeloTabla;
import dutswallet.vista.componentes.Tarjeta;
import dutswallet.vista.paneles.DialogoInscritos;
import dutswallet.vista.paneles.PanelSeccion;
import java.awt.BorderLayout;
import java.awt.Component;
import java.time.LocalDate;
import javax.swing.JCheckBox;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class PanelAdminNovedades
extends PanelSeccion {
    private static final String SELECCIONE = "Selecciona una novedad de la tabla.";
    private final ModeloTabla<Novedad> modelo = new ModeloTabla<Novedad>().columna("Novedad", Novedad::getTitulo).columna("Fechas", novedad -> Formato.rango(novedad.getFechaInicio(), novedad.getFechaFin())).columna("Lugar", Novedad::getLugar).columna("DUTS", novedad -> novedad.otorgaDuts() ? Formato.numero(novedad.getRecompensaDuts()) : "No otorga").columna("Inscritos", novedad -> this.plataforma.novedades().contarInscritos(novedad.getId()) + (String)(novedad.tieneCupoLimitado() ? " de " + novedad.getCupoMaximo() : "")).columna("Estado", PanelAdminNovedades::estado);
    private final JTable tabla = new JTable(this.modelo);

    public PanelAdminNovedades(Plataforma plataforma) {
        super(plataforma, "Novedades", "Administra las novedades institucionales y las inscripciones de los estudiantes");
        Boton boton = UI.botonPrimario("Nueva novedad");
        Boton boton2 = UI.botonSecundario("Editar");
        Boton boton3 = UI.botonSecundario("Ver inscritos");
        Boton boton4 = UI.botonPeligro("Eliminar");
        boton.addActionListener(actionEvent -> this.abrirFormulario(null));
        boton2.addActionListener(actionEvent -> UI.ejecutar(this, () -> this.abrirFormulario(this.modelo.seleccionRequerida(this.tabla, SELECCIONE))));
        boton3.addActionListener(actionEvent -> this.verInscritos());
        boton4.addActionListener(actionEvent -> this.eliminar());
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 14));
        tarjeta.add((Component)UI.fila(boton, boton2, boton3, boton4), "North");
        tarjeta.add((Component)UI.tabla(this.tabla), "Center");
        UI.anchos(this.tabla, -260, 200, -220, 90, 95, 100);
        this.setCuerpo(tarjeta);
    }

    @Override
    public void refrescar() {
        this.modelo.setFilas(this.plataforma.novedades().listar());
    }

    private void abrirFormulario(Novedad novedad) {
        JTextField jTextField = UI.campoTexto();
        JTextField jTextField2 = UI.campoTexto();
        JTextField jTextField3 = UI.campoTexto();
        JTextField jTextField4 = UI.campoTexto();
        JTextField jTextField5 = UI.campoTexto();
        JTextField jTextField6 = UI.campoTexto();
        JTextArea jTextArea = UI.areaTexto(3);
        JTextArea jTextArea2 = UI.areaTexto(3);
        JCheckBox jCheckBox = UI.casilla("Activa (visible para los estudiantes)", true);
        if (novedad == null) {
            jTextField5.setText("0");
            jTextField6.setText("0");
        } else {
            jTextField.setText(novedad.getTitulo());
            jTextField2.setText(novedad.getLugar());
            jTextField3.setText(Formato.fecha(novedad.getFechaInicio()));
            jTextField4.setText(Formato.fecha(novedad.getFechaFin()));
            jTextField5.setText(String.valueOf(novedad.getRecompensaDuts()));
            jTextField6.setText(String.valueOf(novedad.getCupoMaximo()));
            jTextArea.setText(novedad.getDescripcion());
            jTextArea2.setText(novedad.getCondiciones());
            jCheckBox.setSelected(novedad.isActiva());
        }
        Formulario formulario = new Formulario(2, 250);
        formulario.agregar("T\u00edtulo", jTextField, 2);
        formulario.agregar("Lugar", jTextField2, 2);
        formulario.agregar("Fecha de inicio (dd/mm/aaaa)", jTextField3);
        formulario.agregar("Fecha de finalizaci\u00f3n (dd/mm/aaaa)", jTextField4);
        formulario.agregar("DUTS que otorga (0 = no otorga)", jTextField5);
        formulario.agregar("Cupo m\u00e1ximo (0 = sin l\u00edmite)", jTextField6);
        formulario.agregar("Descripci\u00f3n", jTextArea, 2);
        formulario.agregar("Condiciones para obtener los DUTS", jTextArea2, 2);
        formulario.agregar(null, jCheckBox, 2);
        boolean bl = UI.dialogoFormulario(this, novedad == null ? "Nueva novedad" : "Editar novedad", formulario, () -> {
            LocalDate localDate = Validador.fecha(jTextField3.getText(), "Fecha de inicio");
            LocalDate localDate2 = Validador.fecha(jTextField4.getText(), "Fecha de finalizaci\u00f3n");
            long l = Validador.enteroNoNegativo(jTextField5.getText(), "DUTS que otorga");
            int n = (int)Validador.enteroNoNegativo(jTextField6.getText(), "Cupo m\u00e1ximo");
            if (novedad == null) {
                this.plataforma.novedades().crear(jTextField.getText(), jTextArea.getText(), jTextField2.getText(), localDate, localDate2, l, jTextArea2.getText(), n, jCheckBox.isSelected());
            } else {
                this.plataforma.novedades().actualizar(novedad.getId(), jTextField.getText(), jTextArea.getText(), jTextField2.getText(), localDate, localDate2, l, jTextArea2.getText(), n, jCheckBox.isSelected());
            }
        });
        if (bl) {
            this.refrescar();
        }
    }

    private void verInscritos() {
        UI.ejecutar(this, () -> {
            Novedad novedad = this.modelo.seleccionRequerida(this.tabla, SELECCIONE);
            new DialogoInscritos(SwingUtilities.getWindowAncestor(this), this.plataforma, novedad).setVisible(true);
        });
        this.refrescar();
    }

    private void eliminar() {
        boolean bl = UI.ejecutar(this, () -> {
            Novedad novedad = this.modelo.seleccionRequerida(this.tabla, SELECCIONE);
            if (UI.confirmar(this, "\u00bfEliminar la novedad \"" + novedad.getTitulo() + "\"?\nEsta acci\u00f3n no se puede deshacer.")) {
                this.plataforma.novedades().eliminar(novedad.getId());
            }
        });
        if (bl) {
            this.refrescar();
        }
    }

    private static String estado(Novedad novedad) {
        if (!novedad.isActiva()) {
            return "Inactiva";
        }
        if (novedad.haFinalizado()) {
            return "Finalizada";
        }
        return novedad.getFechaInicio().isAfter(LocalDate.now()) ? "Pr\u00f3xima" : "En curso";
    }
}

