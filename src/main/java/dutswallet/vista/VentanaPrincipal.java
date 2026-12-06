package dutswallet.vista;

import dutswallet.Plataforma;
import dutswallet.modelo.Usuario;
import dutswallet.persistencia.RepositorioPreferencias;
import dutswallet.vista.Tema;
import dutswallet.vista.UI;
import dutswallet.vista.VentanaBase;
import dutswallet.vista.VentanaInicio;
import dutswallet.vista.componentes.BotonMenu;
import dutswallet.vista.componentes.Logo;
import dutswallet.vista.componentes.PanelDegradado;
import dutswallet.vista.paneles.PanelAdminDuts;
import dutswallet.vista.paneles.PanelAdminNovedades;
import dutswallet.vista.paneles.PanelAdminUsuarios;
import dutswallet.vista.paneles.PanelCalculadoraNotas;
import dutswallet.vista.paneles.PanelCalendario;
import dutswallet.vista.paneles.PanelEstadisticas;
import dutswallet.vista.paneles.PanelMantenimiento;
import dutswallet.vista.paneles.PanelMovimientos;
import dutswallet.vista.paneles.PanelNovedades;
import dutswallet.vista.paneles.PanelPerfil;
import dutswallet.vista.paneles.PanelRanking;
import dutswallet.vista.paneles.PanelResumen;
import dutswallet.vista.paneles.PanelResumenAdmin;
import dutswallet.vista.paneles.PanelSeccion;
import dutswallet.vista.paneles.PanelTransferir;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class VentanaPrincipal
extends VentanaBase {
    private static final Color TEXTO_CLARO = new Color(0xCFCFCF);
    private final CardLayout cartas = new CardLayout();
    private final JPanel contenido = new JPanel(this.cartas);
    private final Map<String, PanelSeccion> secciones = new LinkedHashMap<String, PanelSeccion>();
    private final JPanel menu = new JPanel(new GridLayout(0, 1, 0, 6));
    private final ButtonGroup grupoMenu = new ButtonGroup();
    private final JLabel nombreUsuario = new JLabel();
    private final JLabel descripcionUsuario = new JLabel();
    private String seccionActual;

    public VentanaPrincipal(Plataforma plataforma) {
        this(plataforma, null);
    }

    public VentanaPrincipal(Plataforma plataforma, String seccionInicial) {
        super(plataforma, "Panel principal");
        this.menu.setOpaque(false);
        this.registrarSecciones(plataforma.getSesion());
        JPanel jPanel = new JPanel(new BorderLayout());
        jPanel.add((Component)this.crearLateral(), "West");
        jPanel.add((Component)this.contenido, "Center");
        this.setContentPane(jPanel);
        this.setMinimumSize(new Dimension(1120, 680));
        this.ajustarTamano(1280, 780);
        this.actualizarEncabezado();
        this.mostrar(seccionInicial != null && this.secciones.containsKey(seccionInicial) ? seccionInicial : this.secciones.keySet().iterator().next());
    }

    private void registrarSecciones(Usuario usuario) {
        if (usuario.puedeAdministrar()) {
            this.registrar("Dashboard", new PanelResumenAdmin(this.plataforma));
            this.registrar("Novedades", new PanelAdminNovedades(this.plataforma));
            this.registrar("Gesti\u00f3n de DUTS", new PanelAdminDuts(this.plataforma));
            this.registrar("Usuarios", new PanelAdminUsuarios(this.plataforma));
            this.registrar("Mantenimiento", new PanelMantenimiento(this.plataforma, this::cerrarSesion));
        } else {
            this.registrar("Dashboard", new PanelResumen(this.plataforma));
            this.registrar("Movimientos", new PanelMovimientos(this.plataforma));
            this.registrar("Transferir", new PanelTransferir(this.plataforma));
            this.registrar("Calendario", new PanelCalendario(this.plataforma));
            this.registrar("Estad\u00edsticas", new PanelEstadisticas(this.plataforma));
            this.registrar("Novedades UTS", new PanelNovedades(this.plataforma));
            this.registrar("Ranking", new PanelRanking(this.plataforma));
            this.registrar("Calculadora de notas", new PanelCalculadoraNotas(this.plataforma));
        }
        this.registrar("Mi perfil", new PanelPerfil(this.plataforma, this::actualizarEncabezado));
    }

    private void registrar(String string, PanelSeccion panelSeccion) {
        this.secciones.put(string, panelSeccion);
        this.contenido.add((Component)panelSeccion, string);
        BotonMenu botonMenu = new BotonMenu(string);
        botonMenu.setActionCommand(string);
        botonMenu.addActionListener(actionEvent -> this.mostrar(string));
        this.grupoMenu.add(botonMenu);
        this.menu.add(botonMenu);
    }

    private void mostrar(String string) {
        this.seccionActual = string;
        PanelSeccion panelSeccion = this.secciones.get(string);
        if (UI.ejecutar(this, panelSeccion::refrescar)) {
            this.cartas.show(this.contenido, string);
        }
        Enumeration<AbstractButton> enumeration = this.grupoMenu.getElements();
        while (enumeration.hasMoreElements()) {
            AbstractButton abstractButton = enumeration.nextElement();
            if (!string.equals(abstractButton.getActionCommand())) continue;
            abstractButton.setSelected(true);
        }
    }

    private JPanel crearLateral() {
        JLabel jLabel = new JLabel("DUTS Wallet");
        jLabel.setFont(Tema.FUENTE_SUBTITULO.deriveFont(19.0f));
        jLabel.setForeground(Color.WHITE);
        JPanel jPanel = new JPanel(new BorderLayout(12, 0));
        jPanel.setOpaque(false);
        jPanel.add((Component)new Logo(38), "West");
        jPanel.add((Component)jLabel, "Center");
        this.nombreUsuario.setFont(Tema.FUENTE_NEGRITA);
        this.nombreUsuario.setForeground(Color.WHITE);
        this.descripcionUsuario.setFont(Tema.FUENTE_PEQUENA);
        this.descripcionUsuario.setForeground(TEXTO_CLARO);
        JPanel jPanel2 = new JPanel(new GridLayout(0, 1, 0, 2));
        jPanel2.setOpaque(false);
        jPanel2.setBorder(BorderFactory.createEmptyBorder(22, 4, 18, 4));
        jPanel2.add(this.nombreUsuario);
        jPanel2.add(this.descripcionUsuario);
        JPanel jPanel3 = new JPanel(new BorderLayout());
        jPanel3.setOpaque(false);
        jPanel3.add((Component)jPanel, "North");
        jPanel3.add((Component)jPanel2, "Center");
        jPanel3.add((Component)this.menu, "South");
        BotonMenu botonMenu = new BotonMenu("Cerrar sesi\u00f3n");
        botonMenu.addActionListener(actionEvent -> {
            botonMenu.setSelected(false);
            if (UI.confirmar(this, "\u00bfDeseas cerrar la sesi\u00f3n?")) {
                this.cerrarSesion();
            }
        });
        BotonMenu botonTema = new BotonMenu(Tema.esOscuro() ? "Modo claro" : "Modo oscuro");
        botonTema.addActionListener(actionEvent -> this.cambiarTema());
        JPanel pie = new JPanel(new GridLayout(0, 1, 0, 6));
        pie.setOpaque(false);
        pie.add(botonTema);
        pie.add(botonMenu);
        PanelDegradado panelDegradado = new PanelDegradado(new BorderLayout(), Tema.PRIMARIO_OSCURO, Tema.PRIMARIO);
        panelDegradado.setPreferredSize(new Dimension(250, 0));
        panelDegradado.setBorder(BorderFactory.createEmptyBorder(22, 16, 18, 16));
        panelDegradado.add((Component)jPanel3, "North");
        panelDegradado.add((Component)pie, "South");
        return panelDegradado;
    }

    private void actualizarEncabezado() {
        Usuario usuario = this.plataforma.getSesion();
        this.nombreUsuario.setText(usuario.getNombre());
        this.descripcionUsuario.setText(usuario.getDescripcion());
        this.descripcionUsuario.setToolTipText(usuario.getDescripcion());
    }

    /** Funcionalidad 10: cambia entre modo claro y oscuro y guarda la preferencia en la base de datos. */
    private void cambiarTema() {
        boolean oscuro = !Tema.esOscuro();
        if (UI.ejecutar(this, () -> this.plataforma.preferencias().guardar(RepositorioPreferencias.TEMA, oscuro ? "oscuro" : "claro"))) {
            Tema.aplicar(oscuro);
            this.navegarA(new VentanaPrincipal(this.plataforma, this.seccionActual));
        }
    }

    private void cerrarSesion() {
        this.plataforma.cerrarSesion();
        this.navegarA(new VentanaInicio(this.plataforma));
    }
}

