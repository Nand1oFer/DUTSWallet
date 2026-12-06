package dutswallet.vista;

import dutswallet.Plataforma;
import dutswallet.modelo.Novedad;
import dutswallet.util.Formato;
import dutswallet.vista.Tema;
import dutswallet.vista.UI;
import dutswallet.vista.VentanaBase;
import dutswallet.vista.VentanaLogin;
import dutswallet.vista.VentanaRegistro;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.ModeloTabla;
import dutswallet.vista.componentes.PanelMarca;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

public class VentanaInicio
extends VentanaBase {
    public VentanaInicio(Plataforma plataforma) {
        super(plataforma, "Men\u00fa inicial");
        JPanel jPanel = new JPanel(new BorderLayout());
        jPanel.add((Component)new PanelMarca(460), "West");
        jPanel.add((Component)this.crearMenu(), "Center");
        this.setContentPane(jPanel);
        this.ajustarTamano(960, 600);
        this.setResizable(false);
    }

    private JPanel crearMenu() {
        Boton boton = UI.botonPrimario("Iniciar sesi\u00f3n");
        Boton boton2 = UI.botonSecundario("Crear una cuenta");
        Boton boton3 = UI.botonSecundario("Novedades UTS");
        Boton boton4 = UI.botonSecundario("Acerca de");
        Boton boton5 = UI.botonEnlace("Salir");
        boton.addActionListener(actionEvent -> this.navegarA(new VentanaLogin(this.plataforma)));
        boton2.addActionListener(actionEvent -> this.navegarA(new VentanaRegistro(this.plataforma)));
        boton3.addActionListener(actionEvent -> this.mostrarNovedades());
        boton4.addActionListener(actionEvent -> this.mostrarAcercaDe());
        boton5.addActionListener(actionEvent -> System.exit(0));
        JPanel jPanel = UI.apilar(300, UI.titulo("Men\u00fa inicial"), UI.espacio(4), UI.textoSuave("Elige una opci\u00f3n para comenzar"), UI.espacio(28), boton, UI.espacio(12), boton2, UI.espacio(12), boton3, UI.espacio(12), boton4, UI.espacio(18), UI.fila(boton5));
        JPanel jPanel2 = new JPanel(new GridBagLayout());
        jPanel2.setBackground(Tema.SUPERFICIE);
        jPanel2.add(jPanel);
        this.getRootPane().setDefaultButton(boton);
        return jPanel2;
    }

    private void mostrarNovedades() {
        ModeloTabla<Novedad> modeloTabla = new ModeloTabla<Novedad>().columna("Novedad", Novedad::getTitulo).columna("Fechas", novedad -> Formato.rango(novedad.getFechaInicio(), novedad.getFechaFin())).columna("Lugar", Novedad::getLugar).columna("DUTS", novedad -> novedad.otorgaDuts() ? Formato.numero(novedad.getRecompensaDuts()) : "No otorga");
        modeloTabla.setFilas(this.plataforma.novedades().listarVigentes());
        JTable jTable = new JTable(modeloTabla);
        JScrollPane jScrollPane = UI.tabla(jTable);
        UI.anchos(jTable, -260, 200, -220, 90);
        jScrollPane.setPreferredSize(new Dimension(820, 260));
        JOptionPane.showMessageDialog(this, jScrollPane, "Novedades institucionales vigentes", -1);
    }

    private void mostrarAcercaDe() {
        UI.informar(this, "DUTS Wallet 3.0\nLa billetera digital de la comunidad ute\u00edsta\n\nPrototipo de plataforma financiera digital para los estudiantes de las\nUnidades Tecnol\u00f3gicas de Santander. Permite administrar los DUTS, transferirlos\na otros estudiantes y participar en las novedades institucionales.\n\nMeta de graduaci\u00f3n: " + Formato.duts(70000L) + ".\nDesarrollado en Java con Swing y programaci\u00f3n orientada a objetos.\nLa informaci\u00f3n se guarda en una base de datos relacional H2.");
    }
}

