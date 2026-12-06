package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.excepcion.ValidacionException;
import dutswallet.modelo.Estudiante;
import dutswallet.modelo.Movimiento;
import dutswallet.util.Formato;
import dutswallet.util.Validador;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.Formulario;
import dutswallet.vista.componentes.ModeloTabla;
import dutswallet.vista.componentes.Tarjeta;
import dutswallet.vista.paneles.PanelSeccion;
import java.awt.BorderLayout;
import java.awt.Component;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

public class PanelAdminDuts
extends PanelSeccion {
    private static final String TODOS = "Todos los estudiantes";
    private static final String SELECCIONE = "Selecciona un movimiento de la tabla.";
    private final JComboBox<Object> filtro = UI.combo(new Object[]{"Todos los estudiantes"});
    private final JLabel resumen = UI.textoSuave(" ");
    private final ModeloTabla<Movimiento> modelo = new ModeloTabla<Movimiento>().columna("Fecha", movimiento -> Formato.fechaHora(movimiento.getFecha())).columna("Tipo", movimiento -> movimiento.getTipo().getEtiqueta()).columna("Titular", movimiento -> this.plataforma.duts().nombreDe(movimiento.getUsuarioId())).columna("Destinatario", this::destinatario).columna("Concepto", Movimiento::getConcepto).columna("DUTS", movimiento -> Formato.numero(movimiento.getMonto()));
    private final JTable tabla = new JTable(this.modelo);
    private boolean actualizandoFiltro;

    public PanelAdminDuts(Plataforma plataforma) {
        super(plataforma, "Gesti\u00f3n de DUTS", "Acredita, descuenta, corrige o elimina movimientos de DUTS");
        Boton boton = UI.botonPrimario("Nuevo abono");
        Boton boton2 = UI.botonSecundario("Nuevo descuento");
        Boton boton3 = UI.botonSecundario("Editar");
        Boton boton4 = UI.botonPeligro("Eliminar");
        boton.addActionListener(actionEvent -> this.crear(true));
        boton2.addActionListener(actionEvent -> this.crear(false));
        boton3.addActionListener(actionEvent -> this.editar());
        boton4.addActionListener(actionEvent -> this.eliminar());
        this.filtro.addActionListener(actionEvent -> {
            if (!this.actualizandoFiltro) {
                this.filtrar();
            }
        });
        JPanel jPanel = PanelAdminDuts.contenedor(new BorderLayout(12, 0));
        jPanel.add((Component)UI.fila(boton, boton2, boton3, boton4), "West");
        jPanel.add((Component)UI.fila(UI.etiquetaCampo("Estudiante"), this.filtro), "East");
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 14));
        tarjeta.add((Component)jPanel, "North");
        tarjeta.add((Component)UI.tabla(this.tabla), "Center");
        tarjeta.add((Component)this.resumen, "South");
        UI.anchos(this.tabla, 145, 110, -180, -180, -240, 75);
        this.setCuerpo(tarjeta);
    }

    @Override
    public void refrescar() {
        Object object = this.filtro.getSelectedItem();
        this.actualizandoFiltro = true;
        this.filtro.removeAllItems();
        this.filtro.addItem(TODOS);
        for (Estudiante estudiante : this.plataforma.usuarios().listarEstudiantes()) {
            this.filtro.addItem(estudiante);
        }
        this.filtro.setSelectedItem(object);
        if (this.filtro.getSelectedItem() == null) {
            this.filtro.setSelectedItem(TODOS);
        }
        this.actualizandoFiltro = false;
        this.filtrar();
    }

    private void filtrar() {
        List<Movimiento> list;
        Object object = this.filtro.getSelectedItem();
        if (object instanceof Estudiante) {
            Estudiante estudiante = (Estudiante)object;
            list = this.plataforma.duts().movimientosDe(estudiante.getId());
            this.resumen.setText(list.size() + " movimiento(s)  \u00b7  Saldo de " + estudiante.getNombre() + ": " + Formato.duts(this.plataforma.duts().saldoDe(estudiante.getId())));
        } else {
            list = this.plataforma.duts().listarMovimientos();
            this.resumen.setText(list.size() + " movimiento(s) registrados en la plataforma");
        }
        this.modelo.setFilas(list);
    }

    private void crear(boolean bl) {
        JComboBox<Estudiante> jComboBox = UI.combo(this.plataforma.usuarios().listarEstudiantes().toArray(new Estudiante[0]));
        Object seleccionado = this.filtro.getSelectedItem();
        if (seleccionado instanceof Estudiante) {
            jComboBox.setSelectedItem(seleccionado);
        }
        JTextField campoMonto = UI.campoTexto();
        JTextField campoConcepto = UI.campoTexto();
        Formulario formulario = new Formulario(1, 380);
        formulario.agregar("Estudiante", jComboBox);
        formulario.agregar("Cantidad de DUTS", campoMonto);
        formulario.agregar("Concepto", campoConcepto);
        boolean bl2 = UI.dialogoFormulario(this, bl ? "Nuevo abono de DUTS" : "Nuevo descuento de DUTS", formulario, () -> this.guardarMovimiento(jComboBox, campoMonto, bl, campoConcepto));
        if (bl2) {
            this.refrescar();
        }
    }

    private void editar() {
        Movimiento[] movimientoArray = new Movimiento[1];
        if (!UI.ejecutar(this, () -> {
            movimientoArray[0] = this.modelo.seleccionRequerida(this.tabla, SELECCIONE);
        })) {
            return;
        }
        Movimiento movimiento = movimientoArray[0];
        JTextField jTextField = UI.campoTexto();
        JTextField jTextField2 = UI.campoTexto();
        jTextField.setText(String.valueOf(movimiento.getMonto()));
        jTextField2.setText(movimiento.getConcepto());
        Formulario formulario = new Formulario(1, 380);
        formulario.agregar("Movimiento", UI.soloLectura(PanelAdminDuts.campoCon(movimiento.getTipo().getEtiqueta() + " de " + this.plataforma.duts().nombreDe(movimiento.getUsuarioId()))));
        formulario.agregar("Cantidad de DUTS", jTextField);
        formulario.agregar("Concepto", jTextField2);
        boolean bl = UI.dialogoFormulario(this, "Editar movimiento", formulario, () -> this.plataforma.duts().actualizarMovimiento(movimiento.getId(), Validador.monto(jTextField.getText(), "Cantidad de DUTS"), jTextField2.getText()));
        if (bl) {
            this.refrescar();
        }
    }

    private void eliminar() {
        boolean bl = UI.ejecutar(this, () -> {
            Movimiento movimiento = this.modelo.seleccionRequerida(this.tabla, SELECCIONE);
            if (UI.confirmar(this, "\u00bfEliminar el movimiento \"" + movimiento.getConcepto() + "\" por " + Formato.duts(movimiento.getMonto()) + "?\nLos saldos se recalcular\u00e1n.")) {
                this.plataforma.duts().eliminarMovimiento(movimiento.getId());
            }
        });
        if (bl) {
            this.refrescar();
        }
    }

    private String destinatario(Movimiento movimiento) {
        String string = movimiento.getContraparteDe(movimiento.getUsuarioId());
        return string == null ? "" : this.plataforma.duts().nombreDe(string);
    }

    private static JTextField campoCon(String string) {
        JTextField jTextField = UI.campoTexto();
        jTextField.setText(string);
        return jTextField;
    }

    private void guardarMovimiento(JComboBox<Estudiante> jComboBox, JTextField jTextField, boolean bl, JTextField jTextField2) {
        Object object = jComboBox.getSelectedItem();
        if (!(object instanceof Estudiante)) {
            throw new ValidacionException("Selecciona un estudiante.");
        }
        Estudiante estudiante = (Estudiante)object;
        long l = Validador.monto(jTextField.getText(), "Cantidad de DUTS");
        if (bl) {
            this.plataforma.duts().abonar(estudiante.getId(), l, jTextField2.getText());
        } else {
            this.plataforma.duts().descontar(estudiante.getId(), l, jTextField2.getText());
        }
    }
}

