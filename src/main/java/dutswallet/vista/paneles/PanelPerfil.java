package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.modelo.Administrador;
import dutswallet.modelo.Estudiante;
import dutswallet.modelo.Usuario;
import dutswallet.servicio.ServicioUsuarios;
import dutswallet.util.Formato;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.Formulario;
import dutswallet.vista.componentes.Tarjeta;
import dutswallet.vista.paneles.PanelSeccion;
import java.awt.BorderLayout;
import java.awt.Component;
import java.util.Arrays;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class PanelPerfil
extends PanelSeccion {
    private final Runnable alActualizar;
    private final JTextField campoNombre = UI.campoTexto();
    private final JTextField campoDocumento = UI.soloLectura(UI.campoTexto());
    private final JTextField campoTelefono = UI.campoTexto();
    private final JTextField campoCorreo = UI.campoTexto();
    private final JComboBox<String> comboPrograma = UI.combo((String[])ServicioUsuarios.PROGRAMAS.clone());
    private final JComboBox<Integer> comboSemestre = UI.comboNumeros(1, ServicioUsuarios.SEMESTRE_MAXIMO);
    private final JTextField campoSaldo = UI.soloLectura(UI.campoTexto());
    private final JTextField campoCodigo = UI.soloLectura(UI.campoTexto());
    private final JTextField campoDependencia = UI.soloLectura(UI.campoTexto());
    private final JLabel resumenCuenta = UI.textoSuave(" ");
    private final JPasswordField claveActual = UI.campoClave();
    private final JPasswordField claveNueva = UI.campoClave();
    private final JPasswordField claveConfirmacion = UI.campoClave();

    public PanelPerfil(Plataforma plataforma, Runnable runnable) {
        super(plataforma, "Mi perfil", "Consulta y actualiza la informaci\u00f3n de tu cuenta");
        this.alActualizar = runnable;
        JPanel jPanel = PanelPerfil.contenedor(new BorderLayout(18, 0));
        jPanel.add((Component)this.crearTarjetaDatos(), "Center");
        jPanel.add((Component)this.crearTarjetaClave(), "East");
        this.setCuerpo(jPanel);
    }

    private Tarjeta crearTarjetaDatos() {
        Formulario formulario = new Formulario(2, 220);
        formulario.agregar("Nombre completo", this.campoNombre, 2);
        formulario.agregar("Documento de identidad", this.campoDocumento);
        formulario.agregar("Tel\u00e9fono celular", this.campoTelefono);
        formulario.agregar("Correo institucional", this.campoCorreo, 2);
        if (this.usuario() instanceof Estudiante) {
            formulario.agregar("C\u00f3digo estudiantil", this.campoCodigo);
            formulario.agregar("Saldo disponible", this.campoSaldo);
            formulario.agregar("Programa acad\u00e9mico", this.comboPrograma, 2);
            formulario.agregar("Semestre", this.comboSemestre);
        } else {
            formulario.agregar("Dependencia", this.campoDependencia, 2);
        }
        Boton boton = UI.botonPrimario("Guardar cambios");
        boton.addActionListener(actionEvent -> this.guardar());
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.add((Component)UI.apilar(454, UI.subtitulo("Datos de la cuenta"), UI.espacio(2), this.resumenCuenta, UI.espacio(14), formulario, UI.espacio(6), UI.fila(boton)), "North");
        return tarjeta;
    }

    private Tarjeta crearTarjetaClave() {
        Formulario formulario = new Formulario(1, 260);
        formulario.agregar("Contrase\u00f1a actual", this.claveActual);
        formulario.agregar("Nueva contrase\u00f1a", this.claveNueva);
        formulario.agregar("Confirmar nueva contrase\u00f1a", this.claveConfirmacion);
        Boton boton = UI.botonSecundario("Actualizar contrase\u00f1a");
        boton.addActionListener(actionEvent -> this.cambiarClave());
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.add((Component)UI.apilar(260, UI.subtitulo("Cambiar contrase\u00f1a"), UI.espacio(16), formulario, UI.textoPequeno("M\u00ednimo 8 caracteres, con letras y n\u00fameros."), UI.espacio(16), UI.fila(boton)), "North");
        return tarjeta;
    }

    @Override
    public void refrescar() {
        Usuario usuario = this.usuario();
        this.campoNombre.setText(usuario.getNombre());
        this.campoDocumento.setText(usuario.getDocumento());
        this.campoTelefono.setText(usuario.getTelefono());
        this.campoCorreo.setText(usuario.getCorreo());
        this.resumenCuenta.setText(usuario.getRol().getEtiqueta() + "  \u00b7  Miembro desde el " + Formato.fecha(usuario.getFechaRegistro().toLocalDate()));
        if (usuario instanceof Estudiante) {
            Estudiante estudiante = (Estudiante)usuario;
            if (((DefaultComboBoxModel)this.comboPrograma.getModel()).getIndexOf(estudiante.getPrograma()) < 0) {
                this.comboPrograma.addItem(estudiante.getPrograma());
            }
            this.comboPrograma.setSelectedItem(estudiante.getPrograma());
            this.comboSemestre.setSelectedItem(estudiante.getSemestre());
            this.campoCodigo.setText(estudiante.getCodigo());
            this.campoSaldo.setText(Formato.duts(this.plataforma.duts().saldoDe(estudiante.getId())));
        } else if (usuario instanceof Administrador) {
            Administrador administrador = (Administrador)usuario;
            this.campoDependencia.setText(administrador.getDependencia());
        }
    }

    private void guardar() {
        boolean bl = UI.ejecutar(this, () -> {
            this.plataforma.usuarios().actualizarPerfil(this.usuario(), this.campoNombre.getText(), this.campoCorreo.getText(), this.campoTelefono.getText());
            Usuario usuario = this.usuario();
            if (usuario instanceof Estudiante) {
                Estudiante estudiante = (Estudiante)usuario;
                this.plataforma.usuarios().actualizarDatosAcademicos(estudiante, (String)this.comboPrograma.getSelectedItem(), (Integer)this.comboSemestre.getSelectedItem());
            }
        });
        this.refrescar();
        if (bl) {
            this.alActualizar.run();
            UI.informar(this, "Tus datos se actualizaron correctamente.");
        }
    }

    private void cambiarClave() {
        char[] cArray = this.claveActual.getPassword();
        char[] cArray2 = this.claveNueva.getPassword();
        char[] cArray3 = this.claveConfirmacion.getPassword();
        boolean bl = UI.ejecutar(this, () -> this.plataforma.usuarios().cambiarContrasena(this.usuario(), cArray, cArray2, cArray3));
        Arrays.fill(cArray, '\u0000');
        Arrays.fill(cArray2, '\u0000');
        Arrays.fill(cArray3, '\u0000');
        if (bl) {
            this.claveActual.setText("");
            this.claveNueva.setText("");
            this.claveConfirmacion.setText("");
            UI.informar(this, "Tu contrase\u00f1a se actualiz\u00f3 correctamente.");
        }
    }
}

