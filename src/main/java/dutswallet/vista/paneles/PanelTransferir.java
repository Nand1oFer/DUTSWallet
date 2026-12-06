package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.modelo.Estudiante;
import dutswallet.modelo.Movimiento;
import dutswallet.modelo.Transferencia;
import dutswallet.modelo.Usuario;
import dutswallet.servicio.ServicioDuts;
import dutswallet.util.Formato;
import dutswallet.util.Validador;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.Formulario;
import dutswallet.vista.componentes.ModeloTabla;
import dutswallet.vista.componentes.Tarjeta;
import dutswallet.vista.componentes.TarjetaIndicador;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

public class PanelTransferir
extends PanelSeccion {
    private final JTextField campoDestino = UI.campoTexto();
    private final JTextField campoMonto = UI.campoTexto();
    private final JTextField campoConcepto = UI.campoTexto();
    private final JLabel fichaDestino = UI.textoPequeno(" ");
    private final TarjetaIndicador tarjetaSaldo = new TarjetaIndicador("Saldo disponible");
    private final ModeloTabla<Movimiento> transferencias = new ModeloTabla<Movimiento>().columna("Fecha", movimiento -> Formato.fecha(movimiento.getFecha().toLocalDate())).columna("Movimiento", movimiento -> this.plataforma.duts().detalleDe(movimiento, this.usuario().getId())).columna("Valor", movimiento -> movimiento.efectoPara(this.usuario().getId()));

    public PanelTransferir(Plataforma plataforma) {
        super(plataforma, "Transferir DUTS", "Envía DUTS a otro estudiante: búscalo por código estudiantil o por nombre");
        Boton botonBuscar = UI.botonSecundario("Buscar compañero...");
        botonBuscar.addActionListener(actionEvent -> this.buscar());
        this.fichaDestino.setPreferredSize(new java.awt.Dimension(330, 40));
        this.fichaDestino.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        Formulario formulario = new Formulario(1, 330);
        formulario.agregar("Destinatario (código, correo o documento)", this.campoDestino);
        formulario.agregar(null, UI.fila(botonBuscar));
        formulario.agregar(null, this.fichaDestino);
        formulario.agregar("Cantidad de DUTS", this.campoMonto);
        formulario.agregar("Concepto (opcional)", this.campoConcepto);
        Boton boton = UI.botonPrimario("Transferir");
        Boton boton2 = UI.botonEnlace("Limpiar");
        boton.addActionListener(actionEvent -> this.transferir());
        boton2.addActionListener(actionEvent -> this.limpiar());
        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.add((Component)UI.apilar(330, UI.subtitulo("Nueva transferencia"), UI.espacio(16), formulario, UI.espacio(8), boton, UI.espacio(10), UI.fila(boton2), UI.espacio(18), UI.textoPequeno("La transferencia es inmediata y no tiene costo."), UI.textoPequeno("Se genera un comprobante en datos/comprobantes.")), "North");
        JTable jTable = new JTable(this.transferencias);
        Tarjeta tarjeta2 = Tarjeta.conTitulo("Mis transferencias", UI.tabla(jTable));
        UI.columnaMonto(jTable, 2);
        UI.anchos(jTable, 105, 0, 90);
        JPanel jPanel = PanelTransferir.contenedor(new BorderLayout(0, 18));
        jPanel.add((Component)this.tarjetaSaldo, "North");
        jPanel.add((Component)tarjeta2, "Center");
        JPanel jPanel2 = PanelTransferir.contenedor(new BorderLayout(18, 0));
        jPanel2.add((Component)tarjeta, "West");
        jPanel2.add((Component)jPanel, "Center");
        this.setCuerpo(jPanel2);
    }

    @Override
    public void refrescar() {
        String string = this.usuario().getId();
        ServicioDuts servicioDuts = this.plataforma.duts();
        this.tarjetaSaldo.mostrar(Formato.duts(servicioDuts.saldoDe(string)), "Te faltan " + Formato.duts(servicioDuts.faltanteMeta(string)) + " para la meta de graduación");
        this.transferencias.setFilas(servicioDuts.movimientosDe(string).stream().filter(movimiento -> movimiento instanceof Transferencia).toList());
    }

    private void buscar() {
        DialogoBuscarEstudiante.elegir(this, this.plataforma).ifPresent(estudiante -> {
            this.campoDestino.setText(estudiante.getCodigo());
            this.fichaDestino.setText(PanelTransferir.ficha(estudiante));
            this.campoMonto.requestFocusInWindow();
        });
    }

    private static String ficha(Estudiante estudiante) {
        return "<html><b>" + estudiante.getNombre() + "</b><br>Código " + estudiante.getCodigo() + " · " + estudiante.getPrograma() + " · Semestre " + estudiante.getSemestre() + "</html>";
    }

    private void transferir() {
        Transferencia[] transferenciaArray = new Transferencia[1];
        boolean bl = UI.ejecutar(this, () -> {
            String string = Validador.requerido(this.campoDestino.getText(), "Destinatario");
            long l = Validador.monto(this.campoMonto.getText(), "Cantidad de DUTS");
            Usuario destino = this.plataforma.usuarios().buscarEstudiantes(string, this.usuario()).stream().filter(e -> string.equals(e.getCodigo()) || string.equalsIgnoreCase(e.getCorreo()) || string.equals(e.getDocumento())).findFirst().orElse(null);
            String datos = destino instanceof Estudiante e ? "\n\nDestinatario:  " + e.getNombre() + "\nCódigo:  " + e.getCodigo() + "\nPrograma:  " + e.getPrograma() + "\nCorreo:  " + e.getCorreo() : "";
            if (destino instanceof Estudiante e) {
                this.fichaDestino.setText(PanelTransferir.ficha(e));
            }
            if (UI.confirmar(this, "¿Confirmas la transferencia de " + Formato.duts(l) + "?" + datos)) {
                transferenciaArray[0] = this.plataforma.duts().transferir(this.usuario(), string, l, this.campoConcepto.getText());
            }
        });
        if (bl && transferenciaArray[0] != null) {
            Transferencia transferencia = transferenciaArray[0];
            Path[] comprobante = new Path[1];
            UI.ejecutar(this, () -> comprobante[0] = this.plataforma.duts().generarComprobante(transferencia));
            this.limpiar();
            this.refrescar();
            String mensaje = "Transferencia realizada\n\nComprobante:   " + transferencia.getId() + "\nFecha:   " + Formato.fechaHora(transferencia.getFecha()) + "\nDestinatario:   " + this.plataforma.duts().nombreDe(transferencia.getDestinoId()) + "\nValor:   " + Formato.duts(transferencia.getMonto()) + "\nConcepto:   " + transferencia.getConcepto() + "\nNuevo saldo:   " + Formato.duts(this.plataforma.duts().saldoDe(this.usuario().getId()));
            if (comprobante[0] == null) {
                UI.informar(this, mensaje);
                return;
            }
            mensaje += "\n\nEl comprobante se guardó en:\ndatos/comprobantes/" + comprobante[0].getFileName();
            Object[] opciones = {"Abrir comprobante", "Cerrar"};
            int opcion = JOptionPane.showOptionDialog(this, mensaje, "DUTS Wallet", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opciones, opciones[0]);
            if (opcion == 0) {
                PanelTransferir.abrir(this, comprobante[0]);
            }
        }
    }

    static void abrir(Component origen, Path archivo) {
        try {
            Desktop.getDesktop().open(archivo.toFile());
        } catch (IOException | UnsupportedOperationException | IllegalArgumentException e) {
            UI.advertir(origen, "No fue posible abrir el archivo automáticamente.\nBúscalo en: " + archivo);
        }
    }

    private void limpiar() {
        this.campoDestino.setText("");
        this.campoMonto.setText("");
        this.campoConcepto.setText("");
        this.fichaDestino.setText(" ");
        this.campoDestino.requestFocusInWindow();
    }
}
