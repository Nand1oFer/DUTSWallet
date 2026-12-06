package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.modelo.NotaMateria;
import dutswallet.servicio.ServicioNotas;
import dutswallet.vista.Tema;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.Formulario;
import dutswallet.vista.componentes.ModeloTabla;
import dutswallet.vista.componentes.Tarjeta;
import dutswallet.vista.componentes.TarjetaIndicador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Calculadora de notas: el estudiante registra sus materias con las notas de los
 * tres cortes (33 %, 33 %, 34 %) y la app calcula la definitiva y la nota que
 * necesita en lo que falta para aprobar con 3.0. Las materias se guardan en la tabla "notas".
 */
public class PanelCalculadoraNotas
extends PanelSeccion {
    private final JTextField campoMateria = UI.campoTexto();
    private final JTextField[] campoCorte = {UI.campoTexto(), UI.campoTexto(), UI.campoTexto()};
    private final JLabel resultado = new JLabel(" ");
    private final TarjetaIndicador tarjetaPromedio = new TarjetaIndicador("Promedio (materias cerradas)");
    private final TarjetaIndicador tarjetaAprobadas = new TarjetaIndicador("Materias aprobadas / en riesgo");
    private final ModeloTabla<NotaMateria> modelo = new ModeloTabla<NotaMateria>()
        .columna("Materia", NotaMateria::getMateria)
        .columna("Corte 1", n -> PanelCalculadoraNotas.ver(n.getCorte(0)))
        .columna("Corte 2", n -> PanelCalculadoraNotas.ver(n.getCorte(1)))
        .columna("Corte 3", n -> PanelCalculadoraNotas.ver(n.getCorte(2)))
        .columna("Acumulado", n -> ServicioNotas.formato(n.acumulado()))
        .columna("Necesita", n -> n.estaCompleta() || n.estado() == NotaMateria.EstadoMateria.APROBADA ? "—" : (n.notaNecesaria() > 5.0 ? "> 5.0" : ServicioNotas.formato(n.notaNecesaria())))
        .columna("Estado", n -> n.estado().getEtiqueta());
    private final JTable tabla = new JTable(this.modelo);
    private String editando;

    public PanelCalculadoraNotas(Plataforma plataforma) {
        super(plataforma, "Calculadora de notas", "Corte 1 = 33 %, corte 2 = 33 %, corte 3 = 34 %. Se aprueba con 3.0. Deja vacío el corte que aún no tiene nota.");
        Formulario formulario = new Formulario(6, 100);
        formulario.agregar("Materia", this.campoMateria, 3);
        formulario.agregar("Corte 1 (33 %)", this.campoCorte[0]);
        formulario.agregar("Corte 2 (33 %)", this.campoCorte[1]);
        formulario.agregar("Corte 3 (34 %)", this.campoCorte[2]);
        Boton calcular = UI.botonPrimario("Calcular");
        Boton guardar = UI.botonSecundario("Guardar materia");
        Boton nueva = UI.botonEnlace("Nueva materia");
        Boton eliminar = UI.botonEnlace("Eliminar seleccionada");
        calcular.addActionListener(e -> this.calcular());
        guardar.addActionListener(e -> this.guardar());
        nueva.addActionListener(e -> this.limpiar());
        eliminar.addActionListener(e -> this.eliminar());
        this.resultado.setFont(Tema.FUENTE);
        this.resultado.setForeground(Tema.TEXTO);
        this.resultado.setVerticalAlignment(SwingConstants.TOP);
        this.resultado.setPreferredSize(new Dimension(330, 70));
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(24, 0));
        tarjeta.add((Component)UI.apilar(650, UI.subtitulo("Calcular definitiva"), UI.espacio(12), formulario, UI.fila(calcular, guardar, nueva)), "West");
        JPanel cajaResultado = PanelCalculadoraNotas.contenedor(new BorderLayout(0, 8));
        cajaResultado.add((Component)UI.etiquetaCampo("Resultado"), "North");
        cajaResultado.add((Component)this.resultado, "Center");
        tarjeta.add((Component)cajaResultado, "Center");
        this.tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                this.modelo.seleccion(this.tabla).ifPresent(this::cargar);
            }
        });
        JPanel indicadores = PanelCalculadoraNotas.contenedor(new GridLayout(2, 1, 0, 18));
        indicadores.add(this.tarjetaPromedio);
        indicadores.add(this.tarjetaAprobadas);
        JPanel pieTabla = PanelCalculadoraNotas.contenedor(new BorderLayout());
        pieTabla.add((Component)UI.fila(eliminar), "West");
        pieTabla.add((Component)UI.textoPequeno("Selecciona una materia para editar sus notas."), "East");
        Tarjeta tarjetaTabla = new Tarjeta(new BorderLayout(0, 12));
        tarjetaTabla.add((Component)UI.subtitulo("Mis materias"), "North");
        tarjetaTabla.add((Component)UI.tabla(this.tabla), "Center");
        tarjetaTabla.add((Component)pieTabla, "South");
        UI.anchos(this.tabla, 0, 70, 70, 70, 96, 82, 118);
        JPanel lateral = PanelCalculadoraNotas.contenedor(new BorderLayout());
        lateral.setPreferredSize(new Dimension(235, 0));
        lateral.add((Component)indicadores, "North");
        JPanel abajo = PanelCalculadoraNotas.contenedor(new BorderLayout(18, 0));
        abajo.add((Component)tarjetaTabla, "Center");
        abajo.add((Component)lateral, "East");
        JPanel cuerpo = PanelCalculadoraNotas.contenedor(new BorderLayout(0, 18));
        cuerpo.add((Component)tarjeta, "North");
        cuerpo.add((Component)abajo, "Center");
        this.setCuerpo(cuerpo);
    }

    @Override
    public void refrescar() {
        List<NotaMateria> materias = this.plataforma.notas().materiasDe(this.usuario());
        this.modelo.setFilas(materias);
        long terminadas = materias.stream().filter(NotaMateria::estaCompleta).count();
        double promedio = this.plataforma.notas().promedioGeneral(this.usuario());
        this.tarjetaPromedio.mostrar(terminadas == 0 ? "—" : ServicioNotas.formato(promedio), terminadas + " de " + materias.size() + " con los 3 cortes");
        long aprobadas = materias.stream().filter(n -> n.estado() == NotaMateria.EstadoMateria.APROBADA).count();
        long riesgo = materias.stream().filter(n -> n.estado() == NotaMateria.EstadoMateria.PERDIDA || n.estado() == NotaMateria.EstadoMateria.REPROBADA || (n.estado() == NotaMateria.EstadoMateria.EN_CURSO && n.notaNecesaria() >= 4.0)).count();
        this.tarjetaAprobadas.mostrar(aprobadas + " / " + riesgo, "Riesgo: necesitan 4.0 o más");
    }

    private void calcular() {
        UI.ejecutar(this, () -> this.mostrarResultado(this.plataforma.notas().simular(this.campoMateria.getText(), this.campoCorte[0].getText(), this.campoCorte[1].getText(), this.campoCorte[2].getText())));
    }

    private void guardar() {
        NotaMateria[] guardada = new NotaMateria[1];
        if (UI.ejecutar(this, () -> guardada[0] = this.plataforma.notas().guardar(this.usuario(), this.editando, this.campoMateria.getText(), this.campoCorte[0].getText(), this.campoCorte[1].getText(), this.campoCorte[2].getText()))) {
            this.editando = guardada[0].getId();
            this.refrescar();
            this.mostrarResultado(guardada[0]);
        }
    }

    private void eliminar() {
        UI.ejecutar(this, () -> {
            NotaMateria nota = this.modelo.seleccionRequerida(this.tabla, "Selecciona en la tabla la materia que deseas eliminar.");
            if (UI.confirmar(this, "¿Eliminar la materia \"" + nota.getMateria() + "\"?")) {
                this.plataforma.notas().eliminar(nota.getId());
                this.limpiar();
                this.refrescar();
            }
        });
    }

    private void cargar(NotaMateria nota) {
        this.editando = nota.getId();
        this.campoMateria.setText(nota.getMateria());
        for (int i = 0; i < 3; i++) {
            this.campoCorte[i].setText(nota.getCorte(i) == null ? "" : ServicioNotas.formato(nota.getCorte(i)));
        }
        this.mostrarResultado(nota);
    }

    private void limpiar() {
        this.editando = null;
        this.tabla.clearSelection();
        this.campoMateria.setText("");
        for (JTextField campo : this.campoCorte) {
            campo.setText("");
        }
        this.resultado.setText(" ");
        this.campoMateria.requestFocusInWindow();
    }

    private void mostrarResultado(NotaMateria nota) {
        String acumulado = ServicioNotas.formato(nota.acumulado());
        String detalle;
        Color color;
        switch (nota.estado()) {
            case APROBADA -> {
                detalle = nota.estaCompleta() ? "Definitiva: <b>" + acumulado + "</b><br>¡Materia aprobada!" : "Acumulado: <b>" + acumulado + "</b><br>Ya tienes asegurado el 3.0.";
                color = Tema.EXITO;
            }
            case REPROBADA -> {
                detalle = "Definitiva: <b>" + acumulado + "</b><br>Materia reprobada (mínimo 3.0).";
                color = Tema.PELIGRO;
            }
            case PERDIDA -> {
                detalle = "Acumulado: <b>" + acumulado + "</b><br>Necesitarías " + ServicioNotas.formato(nota.notaNecesaria()) + " en lo que falta:<br>ya no alcanza para el 3.0.";
                color = Tema.PELIGRO;
            }
            default -> {
                int pendiente = (int)Math.round((1.0 - nota.porcentajeEvaluado()) * 100);
                detalle = "Acumulado: <b>" + acumulado + "</b> (evaluado " + (100 - pendiente) + " %)<br>Necesitas <b>" + ServicioNotas.formato(nota.notaNecesaria()) + "</b> en el " + pendiente + " % restante<br>para aprobar con 3.0.";
                color = nota.notaNecesaria() >= 4.0 ? Tema.PELIGRO : Tema.TEXTO;
            }
        }
        this.resultado.setForeground(color);
        this.resultado.setText("<html>" + detalle + "</html>");
    }

    private static String ver(Double nota) {
        return nota == null ? "—" : ServicioNotas.formato(nota);
    }
}
