package dutswallet.vista;

import dutswallet.Plataforma;
import dutswallet.vista.Tema;
import dutswallet.vista.UI;
import dutswallet.vista.VentanaBase;
import dutswallet.vista.VentanaInicio;
import dutswallet.vista.VentanaPrincipal;
import dutswallet.vista.VentanaRegistro;
import dutswallet.modelo.Estudiante;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.Formulario;
import dutswallet.vista.componentes.PanelMarca;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.util.Arrays;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class VentanaLogin
extends VentanaBase {
    private final JTextField campoUsuario = UI.campoTexto();
    private final JPasswordField campoClave = UI.campoClave();

    public VentanaLogin(Plataforma plataforma) {
        this(plataforma, "");
    }

    public VentanaLogin(Plataforma plataforma, String string) {
        super(plataforma, "Iniciar sesi\u00f3n");
        this.campoUsuario.setText(string);
        JPanel jPanel = new JPanel(new BorderLayout());
        jPanel.add((Component)new PanelMarca(460), "West");
        jPanel.add((Component)this.crearFormulario(), "Center");
        this.setContentPane(jPanel);
        this.ajustarTamano(960, 600);
        this.setResizable(false);
    }

    @Override
    public void abrir() {
        super.abrir();
        (this.campoUsuario.getText().isEmpty() ? this.campoUsuario : this.campoClave).requestFocusInWindow();
    }

    private JPanel crearFormulario() {
        Boton boton = UI.botonPrimario("Ingresar");
        Boton boton2 = UI.botonEnlace("Crear una cuenta");
        Boton boton3 = UI.botonEnlace("Volver al men\u00fa inicial");
        Boton botonOlvido = UI.botonEnlace("\u00bfOlvidaste tu contrase\u00f1a?");
        botonOlvido.addActionListener(actionEvent -> this.recuperarClave());
        boton.addActionListener(actionEvent -> this.ingresar());
        boton2.addActionListener(actionEvent -> this.navegarA(new VentanaRegistro(this.plataforma)));
        boton3.addActionListener(actionEvent -> this.navegarA(new VentanaInicio(this.plataforma)));
        JPanel jPanel = UI.apilar(320, UI.titulo("Iniciar sesi\u00f3n"), UI.espacio(4), UI.textoSuave("Ingresa con tu correo, documento o código"), UI.espacio(26), UI.etiquetaCampo("Correo, documento o código estudiantil"), UI.espacio(4), this.campoUsuario, UI.espacio(14), UI.etiquetaCampo("Contrase\u00f1a"), UI.espacio(4), this.campoClave, UI.espacio(6), UI.fila(botonOlvido), UI.espacio(14), boton, UI.espacio(18), UI.fila(UI.textoSuave("\u00bfA\u00fan no tienes cuenta?"), boton2), UI.espacio(6), UI.fila(boton3), UI.espacio(22), UI.textoPequeno("Las cuentas de demostraci\u00f3n est\u00e1n en el archivo LEEME.txt"));
        JPanel jPanel2 = new JPanel(new GridBagLayout());
        jPanel2.setBackground(Tema.SUPERFICIE);
        jPanel2.add(jPanel);
        this.getRootPane().setDefaultButton(boton);
        return jPanel2;
    }

    /** Funcionalidad 6: restablecer la contraseña con el código estudiantil y el documento. */
    private void recuperarClave() {
        JTextField campoCodigo = UI.campoTexto();
        JTextField campoDocumento = UI.campoTexto();
        JPasswordField campoNueva = UI.campoClave();
        JPasswordField campoConfirmacion = UI.campoClave();
        Formulario formulario = new Formulario(1, 320);
        formulario.agregar("Código estudiantil", campoCodigo);
        formulario.agregar("Documento de identidad", campoDocumento);
        formulario.agregar("Nueva contraseña", campoNueva);
        formulario.agregar("Confirmar nueva contraseña", campoConfirmacion);
        formulario.agregar(null, UI.textoPequeno("Mínimo 8 caracteres, con letras y números."));
        Estudiante[] recuperado = new Estudiante[1];
        boolean bl = UI.dialogoFormulario(this, "Recuperar contraseña", formulario, () -> {
            char[] nueva = campoNueva.getPassword();
            char[] confirmacion = campoConfirmacion.getPassword();
            try {
                recuperado[0] = this.plataforma.usuarios().recuperarContrasena(campoCodigo.getText(), campoDocumento.getText(), nueva, confirmacion);
            } finally {
                Arrays.fill(nueva, '\u0000');
                Arrays.fill(confirmacion, '\u0000');
            }
        });
        if (bl) {
            UI.informar(this, "Listo, " + recuperado[0].getNombre() + ".\nTu contraseña se restableció y la cuenta quedó desbloqueada.\nYa puedes iniciar sesión.");
            this.campoUsuario.setText(recuperado[0].getCorreo());
            this.campoClave.requestFocusInWindow();
        }
    }

    private void ingresar() {
        char[] cArray = this.campoClave.getPassword();
        boolean bl = UI.ejecutar(this, () -> this.plataforma.iniciarSesion(this.campoUsuario.getText(), cArray));
        Arrays.fill(cArray, '\u0000');
        this.campoClave.setText("");
        if (bl) {
            this.navegarA(new VentanaPrincipal(this.plataforma));
        } else {
            this.campoClave.requestFocusInWindow();
        }
    }
}

