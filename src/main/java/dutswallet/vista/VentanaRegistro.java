package dutswallet.vista;

import dutswallet.Plataforma;
import dutswallet.modelo.Estudiante;
import dutswallet.servicio.ServicioUsuarios;
import dutswallet.util.Formato;
import dutswallet.vista.Tema;
import dutswallet.vista.UI;
import dutswallet.vista.VentanaBase;
import dutswallet.vista.VentanaInicio;
import dutswallet.vista.VentanaLogin;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.Formulario;
import dutswallet.vista.componentes.PanelMarca;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.util.Arrays;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class VentanaRegistro
extends VentanaBase {
    private final JTextField campoNombre = UI.campoTexto();
    private final JTextField campoDocumento = UI.campoTexto();
    private final JTextField campoTelefono = UI.campoTexto();
    private final JTextField campoCorreo = UI.campoTexto();
    private final JTextField campoCodigo = UI.campoTexto();
    private final JComboBox<String> comboPrograma = UI.combo(ServicioUsuarios.PROGRAMAS);
    private final JComboBox<Integer> comboSemestre = UI.comboNumeros(1, ServicioUsuarios.SEMESTRE_MAXIMO);
    private final JPasswordField campoClave = UI.campoClave();
    private final JPasswordField campoConfirmacion = UI.campoClave();

    public VentanaRegistro(Plataforma plataforma) {
        super(plataforma, "Registro de usuarios");
        JPanel jPanel = new JPanel(new BorderLayout());
        jPanel.add((Component)new PanelMarca(400), "West");
        jPanel.add((Component)this.crearFormulario(), "Center");
        this.setContentPane(jPanel);
        this.ajustarTamano(1040, 660);
        this.setResizable(false);
    }

    private JPanel crearFormulario() {
        Formulario formulario = new Formulario(2, 250);
        formulario.agregar("Nombre completo", this.campoNombre, 2);
        formulario.agregar("Documento de identidad", this.campoDocumento);
        formulario.agregar("Tel\u00e9fono celular", this.campoTelefono);
        formulario.agregar("Correo institucional (@uts.edu.co)", this.campoCorreo, 2);
        formulario.agregar("Programa acad\u00e9mico", this.comboPrograma, 2);
        formulario.agregar("Semestre", this.comboSemestre);
        formulario.agregar("Código estudiantil", this.campoCodigo);
        formulario.agregar("Contrase\u00f1a", this.campoClave);
        formulario.agregar("Confirmar contrase\u00f1a", this.campoConfirmacion);
        Boton boton = UI.botonPrimario("Crear mi cuenta");
        Boton boton2 = UI.botonEnlace("Iniciar sesi\u00f3n");
        Boton boton3 = UI.botonEnlace("Volver al men\u00fa inicial");
        boton.addActionListener(actionEvent -> this.registrar());
        boton2.addActionListener(actionEvent -> this.navegarA(new VentanaLogin(this.plataforma)));
        boton3.addActionListener(actionEvent -> this.navegarA(new VentanaInicio(this.plataforma)));
        JPanel jPanel = UI.apilar(514, UI.titulo("Crear una cuenta"), UI.espacio(4), UI.textoSuave("Reg\u00edstrate y recibe un bono de bienvenida de " + Formato.duts(1000L)), UI.espacio(14), formulario, UI.textoPequeno("La contrase\u00f1a debe tener m\u00ednimo 8 caracteres y combinar letras y n\u00fameros."), UI.espacio(14), boton, UI.espacio(10), UI.fila(UI.textoSuave("\u00bfYa tienes cuenta?"), boton2, UI.textoSuave("  \u00b7"), boton3));
        JPanel jPanel2 = new JPanel(new GridBagLayout());
        jPanel2.setBackground(Tema.SUPERFICIE);
        jPanel2.add(jPanel);
        this.getRootPane().setDefaultButton(boton);
        return jPanel2;
    }

    private void registrar() {
        char[] cArray = this.campoClave.getPassword();
        char[] cArray2 = this.campoConfirmacion.getPassword();
        Estudiante[] estudianteArray = new Estudiante[1];
        boolean bl = UI.ejecutar(this, () -> {
            estudianteArray[0] = this.plataforma.usuarios().registrarEstudiante(this.campoNombre.getText(), this.campoDocumento.getText(), this.campoCodigo.getText(), this.campoCorreo.getText(), this.campoTelefono.getText(), (String)this.comboPrograma.getSelectedItem(), (Integer)this.comboSemestre.getSelectedItem(), cArray, cArray2);
        });
        Arrays.fill(cArray, '\u0000');
        Arrays.fill(cArray2, '\u0000');
        if (bl) {
            UI.informar(this, "\u00a1Cuenta creada, " + estudianteArray[0].getNombre() + "!\nRecibiste un bono de bienvenida de " + Formato.duts(1000L) + ".\nAhora puedes iniciar sesi\u00f3n.");
            this.navegarA(new VentanaLogin(this.plataforma, estudianteArray[0].getCorreo()));
        }
    }
}

