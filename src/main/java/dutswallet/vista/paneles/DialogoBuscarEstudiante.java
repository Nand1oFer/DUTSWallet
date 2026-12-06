package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.modelo.Estudiante;
import dutswallet.vista.Tema;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.ModeloTabla;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Funcionalidad 3: ventana para buscar al companero que recibira los DUTS,
 * por codigo estudiantil, nombre, documento o correo.
 */
public class DialogoBuscarEstudiante
extends JDialog {
    private final Plataforma plataforma;
    private final JTextField campoBusqueda = UI.campoTexto();
    private final ModeloTabla<Estudiante> modelo = new ModeloTabla<Estudiante>()
        .columna("Nombre", Estudiante::getNombre)
        .columna("Código", Estudiante::getCodigo)
        .columna("Programa", Estudiante::getPrograma)
        .columna("Sem.", Estudiante::getSemestre)
        .columna("Correo", Estudiante::getCorreo);
    private final JTable tabla = new JTable(this.modelo);
    private Estudiante elegido;

    private DialogoBuscarEstudiante(Window duena, Plataforma plataforma) {
        super(duena, "Buscar compañero", ModalityType.APPLICATION_MODAL);
        this.plataforma = plataforma;
        Boton seleccionar = UI.botonPrimario("Seleccionar");
        Boton cancelar = UI.botonSecundario("Cancelar");
        seleccionar.addActionListener(e -> this.seleccionar());
        cancelar.addActionListener(e -> this.dispose());
        this.campoBusqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                DialogoBuscarEstudiante.this.filtrar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                DialogoBuscarEstudiante.this.filtrar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                DialogoBuscarEstudiante.this.filtrar();
            }
        });
        this.tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    DialogoBuscarEstudiante.this.seleccionar();
                }
            }
        });
        JPanel norte = new JPanel(new BorderLayout(0, 6));
        norte.setOpaque(false);
        norte.add((Component)UI.etiquetaCampo("Escribe el código estudiantil, el nombre, el documento o el correo"), "North");
        norte.add((Component)this.campoBusqueda, "Center");
        JPanel contenido = new JPanel(new BorderLayout(0, 14));
        contenido.setBackground(Tema.FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        contenido.add((Component)norte, "North");
        contenido.add((Component)UI.tabla(this.tabla), "Center");
        contenido.add((Component)UI.fila(seleccionar, cancelar), "South");
        UI.anchos(this.tabla, 0, 110, 0, 70, 0);
        this.setContentPane(contenido);
        this.getRootPane().setDefaultButton(seleccionar);
        this.setSize(860, 460);
        this.setLocationRelativeTo(duena);
        this.filtrar();
    }

    /** Abre la busqueda y devuelve el estudiante elegido (vacio si se cancela). */
    public static Optional<Estudiante> elegir(Component origen, Plataforma plataforma) {
        DialogoBuscarEstudiante dialogo = new DialogoBuscarEstudiante(SwingUtilities.getWindowAncestor(origen), plataforma);
        dialogo.setVisible(true);
        return Optional.ofNullable(dialogo.elegido);
    }

    private void filtrar() {
        this.modelo.setFilas(this.plataforma.usuarios().buscarEstudiantes(this.campoBusqueda.getText(), this.plataforma.getSesion()));
        if (this.modelo.getRowCount() > 0) {
            this.tabla.setRowSelectionInterval(0, 0);
        }
    }

    private void seleccionar() {
        if (UI.ejecutar(this, () -> this.elegido = this.modelo.seleccionRequerida(this.tabla, "Selecciona un compañero de la lista."))) {
            this.dispose();
        }
    }
}
