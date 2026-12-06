package dutswallet.vista;

import dutswallet.excepcion.DutsException;
import dutswallet.util.Bitacora;
import dutswallet.vista.Tema;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.RenderizadorCelda;
import dutswallet.vista.componentes.RenderizadorEncabezado;
import dutswallet.vista.componentes.RenderizadorMonto;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.text.JTextComponent;

public final class UI {
    private UI() {
    }

    public static JLabel titulo(String string) {
        return UI.etiqueta(string, Tema.FUENTE_TITULO, Tema.TEXTO);
    }

    public static JLabel subtitulo(String string) {
        return UI.etiqueta(string, Tema.FUENTE_SUBTITULO, Tema.TEXTO);
    }

    public static JLabel texto(String string) {
        return UI.etiqueta(string, Tema.FUENTE, Tema.TEXTO);
    }

    public static JLabel textoSuave(String string) {
        return UI.etiqueta(string, Tema.FUENTE, Tema.TEXTO_SUAVE);
    }

    public static JLabel textoPequeno(String string) {
        return UI.etiqueta(string, Tema.FUENTE_PEQUENA, Tema.TEXTO_SUAVE);
    }

    public static JLabel etiquetaCampo(String string) {
        return UI.etiqueta(string, Tema.FUENTE_ETIQUETA, Tema.TEXTO_SUAVE);
    }

    private static JLabel etiqueta(String string, Font font, Color color) {
        JLabel jLabel = new JLabel(string);
        jLabel.setFont(font);
        jLabel.setForeground(color);
        return jLabel;
    }

    public static JTextField campoTexto() {
        JTextField jTextField = new JTextField(18);
        UI.estilizar(jTextField);
        return jTextField;
    }

    public static JPasswordField campoClave() {
        JPasswordField jPasswordField = new JPasswordField(18);
        UI.estilizar(jPasswordField);
        return jPasswordField;
    }

    public static JTextArea areaTexto(int n) {
        JTextArea jTextArea = new JTextArea(n, 18);
        jTextArea.setFont(Tema.FUENTE);
        jTextArea.setForeground(Tema.TEXTO);
        jTextArea.setBackground(Tema.SUPERFICIE);
        jTextArea.setCaretColor(Tema.TEXTO);
        jTextArea.setLineWrap(true);
        jTextArea.setWrapStyleWord(true);
        jTextArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return jTextArea;
    }

    public static <T> JComboBox<T> combo(T[] TArray) {
        JComboBox<T> jComboBox = new JComboBox<T>(TArray);
        jComboBox.setFont(Tema.FUENTE);
        if (Tema.esOscuro()) {
            // el aspecto de Windows ignora los colores del combo; el basico si los respeta
            jComboBox.setUI(new javax.swing.plaf.basic.BasicComboBoxUI());
            jComboBox.setBackground(Tema.SUPERFICIE);
            jComboBox.setForeground(Tema.TEXTO);
            jComboBox.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
            jComboBox.setFont(Tema.FUENTE);
        }
        jComboBox.setPreferredSize(new Dimension(jComboBox.getPreferredSize().width, 36));
        return jComboBox;
    }

    public static JComboBox<Integer> comboNumeros(int n, int n2) {
        Integer[] integerArray = new Integer[n2 - n + 1];
        for (int i = 0; i < integerArray.length; ++i) {
            integerArray[i] = n + i;
        }
        return UI.combo(integerArray);
    }

    public static JCheckBox casilla(String string, boolean bl) {
        JCheckBox jCheckBox = new JCheckBox(string, bl);
        jCheckBox.setFont(Tema.FUENTE);
        jCheckBox.setForeground(Tema.TEXTO);
        jCheckBox.setOpaque(false);
        jCheckBox.setFocusPainted(false);
        return jCheckBox;
    }

    public static <C extends JTextComponent> C soloLectura(C c) {
        c.setEditable(false);
        c.setFocusable(false);
        c.setBackground(Tema.FILA_ALTERNA);
        c.setForeground(Tema.TEXTO_SUAVE);
        return c;
    }

    private static void estilizar(JTextComponent jTextComponent) {
        jTextComponent.setFont(Tema.FUENTE);
        jTextComponent.setForeground(Tema.TEXTO);
        jTextComponent.setBackground(Tema.SUPERFICIE);
        jTextComponent.setCaretColor(Tema.TEXTO);
        jTextComponent.setBorder(UI.bordeCampo());
    }

    private static Border bordeCampo() {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.BORDE), BorderFactory.createEmptyBorder(8, 10, 8, 10));
    }

    public static Boton botonPrimario(String string) {
        return new Boton(string, Boton.Estilo.PRIMARIO);
    }

    public static Boton botonSecundario(String string) {
        return new Boton(string, Boton.Estilo.SECUNDARIO);
    }

    public static Boton botonPeligro(String string) {
        return new Boton(string, Boton.Estilo.PELIGRO);
    }

    public static Boton botonEnlace(String string) {
        return new Boton(string, Boton.Estilo.ENLACE);
    }

    public static JScrollPane tabla(JTable jTable) {
        jTable.setFont(Tema.FUENTE);
        jTable.setRowHeight(32);
        jTable.setShowGrid(false);
        jTable.setIntercellSpacing(new Dimension(0, 0));
        jTable.setBackground(Tema.SUPERFICIE);
        jTable.setSelectionMode(0);
        jTable.setFillsViewportHeight(true);
        jTable.setPreferredScrollableViewportSize(new Dimension(320, 150));
        jTable.setDefaultRenderer(Object.class, new RenderizadorCelda());
        JTableHeader jTableHeader = jTable.getTableHeader();
        jTableHeader.setReorderingAllowed(false);
        jTableHeader.setDefaultRenderer(new RenderizadorEncabezado());
        JScrollPane jScrollPane = new JScrollPane(jTable);
        jScrollPane.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        jScrollPane.getViewport().setBackground(Tema.SUPERFICIE);
        return jScrollPane;
    }

    public static void columnaMonto(JTable jTable, int n) {
        jTable.getColumnModel().getColumn(n).setCellRenderer(new RenderizadorMonto());
    }

    public static void anchos(JTable jTable, int ... nArray) {
        for (int i = 0; i < nArray.length && i < jTable.getColumnCount(); ++i) {
            TableColumn tableColumn = jTable.getColumnModel().getColumn(i);
            if (nArray[i] > 0) {
                tableColumn.setMinWidth(nArray[i]);
                tableColumn.setMaxWidth(nArray[i]);
                tableColumn.setPreferredWidth(nArray[i]);
                continue;
            }
            tableColumn.setMinWidth(90);
            tableColumn.setPreferredWidth(nArray[i] == 0 ? 240 : -nArray[i]);
        }
    }

    public static JScrollPane desplazable(JComponent jComponent) {
        JScrollPane jScrollPane = new JScrollPane(jComponent);
        jScrollPane.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        jScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        jScrollPane.getViewport().setBackground(Tema.SUPERFICIE);
        return jScrollPane;
    }

    public static JPanel fila(JComponent ... jComponentArray) {
        JPanel jPanel = new JPanel(new FlowLayout(0, 0, 0));
        jPanel.setOpaque(false);
        for (int i = 0; i < jComponentArray.length; ++i) {
            if (i > 0) {
                jPanel.add(Box.createHorizontalStrut(10));
            }
            jPanel.add(jComponentArray[i]);
        }
        return jPanel;
    }

    public static JPanel apilar(int n, JComponent ... jComponentArray) {
        JPanel jPanel = new JPanel(new GridBagLayout());
        jPanel.setOpaque(false);
        GridBagConstraints gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.fill = 2;
        gridBagConstraints.insets = new Insets(0, 0, 0, 0);
        for (JComponent jComponent : jComponentArray) {
            jPanel.add((Component)jComponent, gridBagConstraints);
        }
        jPanel.setPreferredSize(new Dimension(n, jPanel.getPreferredSize().height));
        return jPanel;
    }

    public static JComponent espacio(int n) {
        return (JComponent)Box.createVerticalStrut(n);
    }

    public static void informar(Component component, String string) {
        JOptionPane.showMessageDialog(component, string, "DUTS Wallet", 1);
    }

    public static void advertir(Component component, String string) {
        JOptionPane.showMessageDialog(component, string, "Revisa los datos", 2);
    }

    public static void error(Component component, String string) {
        JOptionPane.showMessageDialog(component, string, "Error", 0);
    }

    public static boolean confirmar(Component component, String string) {
        return JOptionPane.showConfirmDialog(component, string, "Confirmar", 0, 3) == 0;
    }

    public static boolean ejecutar(Component component, Runnable runnable) {
        try {
            runnable.run();
            return true;
        }
        catch (DutsException dutsException) {
            UI.advertir(component, dutsException.getMessage());
        }
        catch (RuntimeException runtimeException) {
            Bitacora.error("Error inesperado en la interfaz", runtimeException);
            UI.error(component, "Ocurri\u00f3 un error inesperado.\nEl detalle qued\u00f3 registrado en la bit\u00e1cora de mantenimiento.");
        }
        return false;
    }

    public static boolean dialogoFormulario(Component component, String string, JComponent jComponent, Runnable runnable) {
        do {
            int n;
            if ((n = JOptionPane.showConfirmDialog(component, jComponent, string, 2, -1)) == 0) continue;
            return false;
        } while (!UI.ejecutar(component, runnable));
        return true;
    }
}

