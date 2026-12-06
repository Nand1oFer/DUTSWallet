package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.modelo.EstadoInscripcion;
import dutswallet.modelo.Inscripcion;
import dutswallet.modelo.Novedad;
import dutswallet.util.Formato;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.ModeloTabla;
import dutswallet.vista.componentes.Tarjeta;
import dutswallet.vista.paneles.PanelSeccion;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.List;
import java.util.Optional;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;

public class PanelNovedades
extends PanelSeccion {
    private static final String SIN_SELECCION = "Selecciona una novedad de la tabla para ver su descripci\u00f3n y las condiciones para obtener DUTS.";
    private final JCheckBox soloConDuts = UI.casilla("Mostrar solo las que otorgan DUTS", false);
    private final ModeloTabla<Novedad> modelo = new ModeloTabla<Novedad>().columna("Novedad", Novedad::getTitulo).columna("Fechas", novedad -> Formato.rango(novedad.getFechaInicio(), novedad.getFechaFin())).columna("Lugar", Novedad::getLugar).columna("DUTS", novedad -> novedad.otorgaDuts() ? Formato.numero(novedad.getRecompensaDuts()) : "No otorga").columna("Cupos", novedad -> this.plataforma.novedades().describirCupos((Novedad)novedad)).columna("Mi inscripci\u00f3n", this::estadoPropio);
    private final JTable tabla = new JTable(this.modelo);
    private final JTextArea detalle = UI.soloLectura(UI.areaTexto(5));
    private final Boton inscribir = UI.botonPrimario("Inscribirme");
    private final Boton cancelar = UI.botonPeligro("Cancelar inscripci\u00f3n");

    public PanelNovedades(Plataforma plataforma) {
        super(plataforma, "Novedades UTS", "Participa en las novedades institucionales y gana DUTS");
        this.soloConDuts.addActionListener(actionEvent -> this.refrescar());
        this.inscribir.addActionListener(actionEvent -> this.inscribir());
        this.cancelar.addActionListener(actionEvent -> this.cancelar());
        this.tabla.getSelectionModel().addListSelectionListener(listSelectionEvent -> {
            if (!listSelectionEvent.getValueIsAdjusting()) {
                this.mostrarDetalle();
            }
        });
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 12));
        tarjeta.add((Component)this.soloConDuts, "North");
        tarjeta.add((Component)UI.tabla(this.tabla), "Center");
        UI.anchos(this.tabla, -260, 200, -220, 90, 95, 165);
        JScrollPane jScrollPane = UI.desplazable(this.detalle);
        jScrollPane.setPreferredSize(new Dimension(0, 118));
        Tarjeta tarjeta2 = Tarjeta.conTitulo("Detalle y condiciones", jScrollPane);
        tarjeta2.add((Component)UI.fila(this.inscribir, this.cancelar), "South");
        JPanel jPanel = PanelNovedades.contenedor(new BorderLayout(0, 18));
        jPanel.add((Component)tarjeta, "Center");
        jPanel.add((Component)tarjeta2, "South");
        this.setCuerpo(jPanel);
    }

    @Override
    public void refrescar() {
        String string = this.modelo.seleccion(this.tabla).map(Novedad::getId).orElse(null);
        List<Novedad> list = this.plataforma.novedades().listarVigentes();
        if (this.soloConDuts.isSelected()) {
            list = list.stream().filter(Novedad::otorgaDuts).toList();
        }
        this.modelo.setFilas(list);
        for (int i = 0; i < list.size(); ++i) {
            if (!list.get(i).getId().equals(string)) continue;
            this.tabla.setRowSelectionInterval(i, i);
        }
        this.mostrarDetalle();
    }

    private void mostrarDetalle() {
        Optional<Novedad> optional = this.modelo.seleccion(this.tabla);
        if (optional.isEmpty()) {
            this.detalle.setText(SIN_SELECCION);
            this.inscribir.setEnabled(false);
            this.cancelar.setEnabled(false);
            return;
        }
        Novedad novedad = optional.get();
        Optional<Inscripcion> optional2 = this.plataforma.novedades().inscripcionVigente(novedad.getId(), this.usuario().getId());
        this.detalle.setText(novedad.getTitulo() + "\n" + novedad.getDescripcion() + "\n\n" + (String)(novedad.otorgaDuts() ? "Otorga " + Formato.duts(novedad.getRecompensaDuts()) + ".\nCondiciones para obtenerlos: " + novedad.getCondiciones() : "Esta novedad es informativa: no otorga DUTS."));
        this.detalle.setCaretPosition(0);
        this.inscribir.setEnabled(optional2.isEmpty() && this.plataforma.novedades().cuposDisponibles(novedad) > 0);
        this.cancelar.setEnabled(optional2.isPresent() && optional2.get().getEstado() == EstadoInscripcion.INSCRITO);
    }

    private void inscribir() {
        boolean bl = UI.ejecutar(this, () -> {
            Novedad novedad = this.modelo.seleccionRequerida(this.tabla, "Selecciona una novedad de la tabla.");
            this.plataforma.novedades().inscribir(this.usuario(), novedad.getId());
            UI.informar(this, "Quedaste inscrito en \"" + novedad.getTitulo() + "\"." + (String)(novedad.otorgaDuts() ? "\nAl confirmarse tu asistencia recibir\u00e1s " + Formato.duts(novedad.getRecompensaDuts()) + "." : ""));
        });
        if (bl) {
            this.refrescar();
        }
    }

    private void cancelar() {
        boolean bl = UI.ejecutar(this, () -> {
            Novedad novedad = this.modelo.seleccionRequerida(this.tabla, "Selecciona una novedad de la tabla.");
            if (UI.confirmar(this, "\u00bfDeseas cancelar tu inscripci\u00f3n en \"" + novedad.getTitulo() + "\"?")) {
                this.plataforma.novedades().cancelarInscripcion(this.usuario(), novedad.getId());
            }
        });
        if (bl) {
            this.refrescar();
        }
    }

    private String estadoPropio(Novedad novedad) {
        return this.plataforma.novedades().inscripcionVigente(novedad.getId(), this.usuario().getId()).map(inscripcion -> inscripcion.getEstado().getEtiqueta()).orElse("Sin inscripci\u00f3n");
    }
}

