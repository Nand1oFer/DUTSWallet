import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Genera los diagramas de clases UML de DUTS Wallet (PNG) leyendo las clases
 * compiladas por reflexion, de modo que el diagrama siempre coincide con el codigo.
 * Uso: java -cp DUTSWallet.jar;. DiagramaClases carpetaSalida
 */
public class DiagramaClases {
    static final Color VERDE = new Color(0x161616), LIMA = new Color(0xC4D600), TEXTO = new Color(0x1C2B24);
    static final Color FONDO_CAJA = Color.WHITE, CABECERA = new Color(0xEDEDEA), CABECERA_ABS = new Color(0xF1F6D2), CABECERA_INT = new Color(0xE6ECF7);
    static final Font F_TITULO = new Font("Segoe UI", Font.BOLD, 15), F_ESTEREO = new Font("Segoe UI", Font.ITALIC, 12), F_MIEMBRO = new Font("Consolas", Font.PLAIN, 12.5f > 0 ? 13 : 13);
    static final int PAD = 10, LINEA = 17, SEP_FILA = 90, SEP_COL = 34;

    static class Caja {
        Class<?> clase;
        String nombre, estereotipo;
        List<String> atributos = new ArrayList<>(), metodos = new ArrayList<>();
        int x, y, w, h, filaFondo;
        boolean abstracta, interfaz, enumeracion;
        int cx() { return x + w / 2; }
    }

    record Arista(Caja desde, Caja hasta, String tipo, String etiqueta, int dx) {
        Arista(Caja desde, Caja hasta, String tipo, String etiqueta) {
            this(desde, hasta, tipo, etiqueta, 0);
        }
    }

    static Graphics2D medidor = suave(new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB).createGraphics());

    static Graphics2D suave(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        return g;
    }

    public static void main(String[] args) throws Exception {
        File salida = new File(args.length > 0 ? args[0] : ".");
        salida.mkdirs();
        modelo(new File(salida, "Diagrama_1_Modelo.png"));
        persistencia(new File(salida, "Diagrama_2_Persistencia_y_Servicios.png"));
        vista(new File(salida, "Diagrama_3_Vista.png"));
    }

    static Caja caja(String nombre, boolean miembros) throws Exception {
        Caja c = new Caja();
        c.clase = Class.forName(nombre);
        c.nombre = c.clase.getSimpleName() + parametros(c.clase);
        c.interfaz = c.clase.isInterface();
        c.enumeracion = c.clase.isEnum();
        c.abstracta = !c.interfaz && Modifier.isAbstract(c.clase.getModifiers());
        c.estereotipo = c.interfaz ? "«interface»" : c.enumeracion ? "«enumeration»" : c.abstracta ? "«abstract»" : null;
        if (miembros) {
            if (c.enumeracion) {
                for (Object k : c.clase.getEnumConstants()) c.atributos.add(((Enum<?>) k).name());
            } else {
                for (Field f : c.clase.getDeclaredFields()) {
                    if (f.isSynthetic() || (Modifier.isStatic(f.getModifiers()) && !Modifier.isFinal(f.getModifiers()))) continue;
                    if (Modifier.isStatic(f.getModifiers()) && Modifier.isPrivate(f.getModifiers())) continue;
                    String s = vis(f.getModifiers()) + f.getName() + ": " + tipo(f.getGenericType().getTypeName());
                    if (Modifier.isStatic(f.getModifiers())) s = s.toUpperCase().equals(s) ? s : s;
                    c.atributos.add(s);
                }
            }
            int getset = 0;
            if (!c.enumeracion && !c.interfaz) {
                for (Constructor<?> k : c.clase.getDeclaredConstructors()) {
                    if (Modifier.isPrivate(k.getModifiers()) || k.isSynthetic()) continue;
                    c.metodos.add(vis(k.getModifiers()) + c.clase.getSimpleName() + "(" + (k.getParameterCount() > 3 ? "..." : params(k.getGenericParameterTypes())) + ")");
                    break;
                }
            }
            for (Method m : c.clase.getDeclaredMethods()) {
                int mod = m.getModifiers();
                if (m.isSynthetic() || m.isBridge() || Modifier.isPrivate(mod) || m.getName().contains("lambda")) continue;
                if (c.enumeracion && (m.getName().equals("values") || m.getName().equals("valueOf"))) continue;
                if (List.of("equals", "hashCode", "toString", "compareTo").contains(m.getName()) && !c.interfaz) continue;
                if ((m.getName().startsWith("get") || m.getName().startsWith("set") || m.getName().startsWith("is")) && m.getParameterCount() <= 1 && !Modifier.isAbstract(mod)) { getset++; continue; }
                String s = vis(mod) + m.getName() + "(" + params(m.getGenericParameterTypes()) + "): " + tipo(m.getGenericReturnType().getTypeName());
                if (Modifier.isAbstract(mod) && !c.interfaz) s += " {abstract}";
                if (Modifier.isStatic(mod)) s += " {static}";
                c.metodos.add(s);
            }
            if (getset > 0) c.metodos.add("+ get/set/is... (" + getset + " métodos de acceso)");
        }
        medir(c);
        return c;
    }

    static String parametros(Class<?> c) {
        var tp = c.getTypeParameters();
        if (tp.length == 0) return "";
        StringBuilder sb = new StringBuilder("<");
        for (int i = 0; i < tp.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(tp[i].getName());
            var b = tp[i].getBounds();
            if (b.length > 0 && b[0] != Object.class) sb.append(" extends ").append(tipo(b[0].getTypeName()));
        }
        return sb.append(">").toString();
    }

    static String params(java.lang.reflect.Type[] ts) {
        List<String> l = new ArrayList<>();
        for (var t : ts) l.add(tipo(t.getTypeName()));
        String s = String.join(", ", l);
        return s.length() > 46 ? s.substring(0, 43) + "..." : s;
    }

    static String tipo(String t) {
        return t.replaceAll("([a-z][a-z0-9_]*\\.)+", "").replace("$", ".");
    }

    static String vis(int m) {
        return Modifier.isPublic(m) ? "+ " : Modifier.isProtected(m) ? "# " : Modifier.isPrivate(m) ? "- " : "~ ";
    }

    static void medir(Caja c) {
        FontMetrics ft = medidor.getFontMetrics(F_TITULO), fm = medidor.getFontMetrics(F_MIEMBRO);
        int w = ft.stringWidth(c.nombre) + 2 * PAD + 10;
        for (String s : c.atributos) w = Math.max(w, fm.stringWidth(s) + 2 * PAD);
        for (String s : c.metodos) w = Math.max(w, fm.stringWidth(s) + 2 * PAD);
        c.w = Math.max(w + 14, 150);
        int cab = (c.estereotipo != null ? 16 : 0) + 30;
        boolean miembros = !c.atributos.isEmpty() || !c.metodos.isEmpty();
        c.h = cab + (miembros ? (Math.max(1, c.atributos.size()) * LINEA + 10) + (c.enumeracion ? 0 : Math.max(1, c.metodos.size()) * LINEA + 10) : 0);
    }

    /** Ubica las filas centradas y devuelve el tamano del lienzo. */
    static int[] ubicar(List<List<Caja>> filas, int margen) {
        int ancho = 0;
        for (List<Caja> f : filas) ancho = Math.max(ancho, f.stream().mapToInt(c -> c.w).sum() + SEP_COL * (f.size() - 1));
        ancho += 2 * margen;
        int y = margen + 50;
        for (List<Caja> f : filas) {
            int total = f.stream().mapToInt(c -> c.w).sum() + SEP_COL * (f.size() - 1);
            int x = (ancho - total) / 2;
            int alto = 0;
            for (Caja c : f) {
                c.x = x;
                c.y = y;
                x += c.w + SEP_COL;
                alto = Math.max(alto, c.h);
            }
            for (Caja c : f) c.filaFondo = y + alto;
            y += alto + SEP_FILA;
        }
        return new int[]{ancho, y - SEP_FILA + margen + 40};
    }

    static void dibujar(File archivo, String titulo, List<List<Caja>> filas, List<Arista> aristas, String nota) throws Exception {
        int[] t = ubicar(filas, 40);
        double escala = 1.6;
        BufferedImage img = new BufferedImage((int) (t[0] * escala), (int) (t[1] * escala), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.scale(escala, escala);
        suave(g);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, t[0], t[1]);
        g.setColor(VERDE);
        g.fillRect(0, 0, t[0], 6);
        g.setColor(LIMA);
        g.fillRect(0, 6, t[0], 3);
        g.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g.setColor(TEXTO);
        g.drawString(titulo, 40, 50);
        if (nota != null) {
            g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            g.setColor(new Color(0x5F7067));
            g.drawString(nota, 40, t[1] - 18);
        }
        for (Arista a : aristas) arista(g, a);
        for (List<Caja> f : filas) for (Caja c : f) pintar(g, c);
        g.dispose();
        ImageIO.write(img, "png", archivo);
        System.out.println("Generado: " + archivo.getName() + " (" + img.getWidth() + "x" + img.getHeight() + ")");
    }

    static void pintar(Graphics2D g, Caja c) {
        g.setColor(new Color(0, 0, 0, 22));
        g.fillRoundRect(c.x + 3, c.y + 3, c.w, c.h, 8, 8);
        g.setColor(FONDO_CAJA);
        g.fillRoundRect(c.x, c.y, c.w, c.h, 8, 8);
        int cab = (c.estereotipo != null ? 16 : 0) + 30;
        g.setColor(c.interfaz ? CABECERA_INT : c.abstracta ? CABECERA_ABS : c.enumeracion ? new Color(0xF4EFE6) : CABECERA);
        g.fillRoundRect(c.x, c.y, c.w, cab, 8, 8);
        g.fillRect(c.x, c.y + cab - 8, c.w, 8);
        g.setColor(VERDE);
        g.setStroke(new BasicStroke(1.4f));
        g.drawRoundRect(c.x, c.y, c.w, c.h, 8, 8);
        int y = c.y + 6;
        if (c.estereotipo != null) {
            g.setFont(F_ESTEREO);
            g.setColor(new Color(0x5F7067));
            centrado(g, c.estereotipo, c, y + 12);
            y += 16;
        }
        g.setFont(c.abstracta || c.interfaz ? F_TITULO.deriveFont(Font.BOLD | Font.ITALIC) : F_TITULO);
        g.setColor(TEXTO);
        centrado(g, c.nombre, c, y + 18);
        y = c.y + cab;
        if (c.atributos.isEmpty() && c.metodos.isEmpty()) return;
        g.setColor(VERDE);
        g.drawLine(c.x, y, c.x + c.w, y);
        g.setFont(F_MIEMBRO);
        g.setColor(TEXTO);
        y += 5;
        for (String s : c.atributos) {
            y += LINEA;
            g.drawString(s, c.x + PAD, y - 4);
        }
        if (c.atributos.isEmpty()) y += LINEA;
        y += 5;
        if (c.enumeracion) return;
        g.setColor(VERDE);
        g.drawLine(c.x, y, c.x + c.w, y);
        g.setColor(TEXTO);
        y += 5;
        for (String s : c.metodos) {
            y += LINEA;
            g.drawString(s, c.x + PAD, y - 4);
        }
    }

    static void centrado(Graphics2D g, String s, Caja c, int y) {
        g.drawString(s, c.x + (c.w - g.getFontMetrics().stringWidth(s)) / 2, y);
    }

    /** Linea ortogonal desde el borde inferior/superior de una caja hacia la otra. */
    static void arista(Graphics2D g, Arista a) {
        Caja d = a.desde(), h = a.hasta();
        boolean discontinua = a.tipo().equals("realiza") || a.tipo().equals("usa");
        g.setColor(a.tipo().equals("usa") ? new Color(0x7A8A82) : VERDE);
        g.setStroke(discontinua ? new BasicStroke(1.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{7, 5}, 0) : new BasicStroke(1.6f));
        int x1, y1, x2, y2;
        if (d.y > h.y + h.h) {          // la clase hija esta debajo
            x1 = d.cx() + a.dx(); y1 = d.y; x2 = h.cx(); y2 = h.y + h.h;
        } else if (d.y + d.h < h.y) {   // el destino esta debajo
            x1 = d.cx(); y1 = d.y + d.h; x2 = h.cx(); y2 = h.y;
        } else {                         // misma fila
            boolean derecha = h.x > d.x;
            x1 = derecha ? d.x + d.w : d.x; y1 = d.y + 40; x2 = derecha ? h.x : h.x + h.w; y2 = h.y + 40;
            g.drawLine(x1, y1, x2, y2);
            punta(g, a.tipo(), x2, y2, derecha ? 0 : Math.PI);
            return;
        }
        int medio = y2 + (y1 > y2 ? SEP_FILA / 2 : -SEP_FILA / 2);
        if (y1 > y2) medio = h.filaFondo + 28 + a.dx() / 6;
        else medio = y2 - 28;
        g.drawLine(x1, y1, x1, medio);
        g.drawLine(x1, medio, x2, medio);
        g.drawLine(x2, medio, x2, y2);
        g.setStroke(new BasicStroke(1.6f));
        punta(g, a.tipo(), x2, y2, y1 > y2 ? -Math.PI / 2 : Math.PI / 2);
        if (a.etiqueta() != null) {
            g.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            g.setColor(new Color(0x5F7067));
            g.drawString(a.etiqueta(), x2 + 6, (medio + y2) / 2 + 4);
        }
    }

    static void punta(Graphics2D g, String tipo, int x, int y, double ang) {
        int largo = 14, ancho = 8;
        double cos = Math.cos(ang), sin = Math.sin(ang);
        int bx = (int) (x - largo * cos), by = (int) (y - largo * sin);
        int px = (int) (-sin * ancho), py = (int) (cos * ancho);
        if (tipo.equals("hereda") || tipo.equals("realiza")) {
            Polygon p = new Polygon(new int[]{x, bx + px, bx - px}, new int[]{y, by + py, by - py}, 3);
            g.setColor(Color.WHITE);
            g.fillPolygon(p);
            g.setColor(VERDE);
            g.drawPolygon(p);
        } else {
            g.drawLine(x, y, bx + px, by + py);
            g.drawLine(x, y, bx - px, by - py);
        }
    }

    static Map<String, Caja> cajas(boolean miembros, String... nombres) throws Exception {
        Map<String, Caja> m = new LinkedHashMap<>();
        for (String n : nombres) m.put(n.substring(n.lastIndexOf('.') + 1), caja(n, miembros));
        return m;
    }

    static void modelo(File f) throws Exception {
        String p = "dutswallet.modelo.";
        var c = cajas(true, p + "Identificable", p + "Usuario", p + "Novedad", p + "Inscripcion", p + "Movimiento", p + "Estudiante", p + "Administrador", p + "Abono", p + "Descuento", p + "Recompensa", p + "Transferencia", p + "Rol", p + "EstadoInscripcion", p + "TipoMovimiento", p + "Periodo", p + "NotaMateria", p + "NotaMateria$EstadoMateria");
        List<List<Caja>> filas = List.of(
            List.of(c.get("Identificable")),
            List.of(c.get("Usuario"), c.get("NotaMateria"), c.get("Novedad"), c.get("Inscripcion"), c.get("Movimiento")),
            List.of(c.get("Estudiante"), c.get("Administrador"), c.get("Abono"), c.get("Descuento"), c.get("Recompensa"), c.get("Transferencia")),
            List.of(c.get("Rol"), c.get("EstadoInscripcion"), c.get("TipoMovimiento"), c.get("Periodo"), c.get("NotaMateria$EstadoMateria")));
        List<Arista> a = new ArrayList<>();
        for (String n : List.of("Usuario", "NotaMateria", "Novedad", "Inscripcion", "Movimiento")) a.add(new Arista(c.get(n), c.get("Identificable"), "realiza", null));
        a.add(new Arista(c.get("Estudiante"), c.get("Usuario"), "hereda", null));
        a.add(new Arista(c.get("Administrador"), c.get("Usuario"), "hereda", null));
        for (String n : List.of("Abono", "Descuento", "Recompensa", "Transferencia")) a.add(new Arista(c.get(n), c.get("Movimiento"), "hereda", null));
        dibujar(f, "DUTS Wallet · Diagrama de clases 1/3: Modelo (paquete dutswallet.modelo)", filas, a,
            "Herencia: Usuario → Estudiante/Administrador y Movimiento → Abono/Descuento/Recompensa/Transferencia (polimorfismo en efectoPara()). Interfaz: Identificable. Abstracción: Usuario y Movimiento son abstractas.");
    }

    static void persistencia(File f) throws Exception {
        String p = "dutswallet.persistencia.", s = "dutswallet.servicio.";
        var c = cajas(true, p + "Repositorio", p + "RepositorioBD", p + "BaseDatos", p + "RepositorioUsuarios", p + "RepositorioMovimientos", p + "RepositorioNovedades", p + "RepositorioInscripciones", p + "RepositorioNotas", p + "RepositorioPreferencias");
        var sv = cajas(false, "dutswallet.Plataforma", s + "ServicioUsuarios", s + "ServicioDuts", s + "ServicioNovedades", s + "ServicioMantenimiento", s + "ServicioNotas", s + "DatosIniciales");
        List<List<Caja>> filas = List.of(
            List.of(sv.get("Plataforma")),
            List.of(sv.get("ServicioUsuarios"), sv.get("ServicioDuts"), sv.get("ServicioNovedades"), sv.get("ServicioMantenimiento"), sv.get("ServicioNotas"), sv.get("DatosIniciales")),
            List.of(c.get("Repositorio"), c.get("BaseDatos"), c.get("RepositorioPreferencias")),
            List.of(c.get("RepositorioBD")),
            List.of(c.get("RepositorioUsuarios"), c.get("RepositorioMovimientos"), c.get("RepositorioNovedades"), c.get("RepositorioInscripciones"), c.get("RepositorioNotas")));
        List<Arista> a = new ArrayList<>();
        for (String n : List.of("ServicioUsuarios", "ServicioDuts", "ServicioNovedades", "ServicioMantenimiento", "ServicioNotas")) a.add(new Arista(sv.get("Plataforma"), sv.get(n), "asocia", null));
        a.add(new Arista(c.get("RepositorioBD"), c.get("Repositorio"), "realiza", null, -40));
        a.add(new Arista(c.get("RepositorioBD"), c.get("BaseDatos"), "usa", "JDBC", 40));
        a.add(new Arista(c.get("RepositorioPreferencias"), c.get("BaseDatos"), "usa", null));
        for (String n : List.of("RepositorioUsuarios", "RepositorioMovimientos", "RepositorioNovedades", "RepositorioInscripciones", "RepositorioNotas")) a.add(new Arista(c.get(n), c.get("RepositorioBD"), "hereda", null));
        dibujar(f, "DUTS Wallet · Diagrama de clases 2/3: Servicios y persistencia en base de datos H2", filas, a,
            "Cada repositorio guarda una tabla de la base de datos H2 (usuarios, movimientos, novedades, inscripciones, notas, preferencias) y usa un LinkedHashMap como estructura hash en memoria.");
    }

    static void vista(File f) throws Exception {
        String v = "dutswallet.vista.", pn = v + "paneles.";
        var c = cajas(false, v + "VentanaBase", v + "VentanaInicio", v + "VentanaLogin", v + "VentanaRegistro", v + "VentanaPrincipal", pn + "PanelSeccion",
            pn + "PanelResumen", pn + "PanelMovimientos", pn + "PanelTransferir", pn + "PanelEstadisticas", pn + "PanelNovedades", pn + "PanelRanking", pn + "PanelPerfil",
            pn + "PanelResumenAdmin", pn + "PanelAdminNovedades", pn + "PanelAdminDuts", pn + "PanelAdminUsuarios", pn + "PanelMantenimiento", pn + "PanelCalendario", pn + "PanelCalculadoraNotas", v + "Tema", v + "UI", pn + "DialogoBuscarEstudiante");
        Caja jframe = new Caja(); jframe.nombre = "javax.swing.JFrame"; medir(jframe);
        Caja jpanel = new Caja(); jpanel.nombre = "javax.swing.JPanel"; medir(jpanel);
        List<List<Caja>> filas = List.of(
            List.of(jframe, jpanel, c.get("Tema"), c.get("UI")),
            List.of(c.get("VentanaBase"), c.get("PanelSeccion"), c.get("DialogoBuscarEstudiante")),
            List.of(c.get("VentanaInicio"), c.get("VentanaLogin"), c.get("VentanaRegistro"), c.get("VentanaPrincipal")),
            List.of(c.get("PanelResumen"), c.get("PanelMovimientos"), c.get("PanelTransferir"), c.get("PanelEstadisticas"), c.get("PanelNovedades"), c.get("PanelRanking"), c.get("PanelCalendario")),
            List.of(c.get("PanelPerfil"), c.get("PanelResumenAdmin"), c.get("PanelAdminNovedades"), c.get("PanelAdminDuts"), c.get("PanelAdminUsuarios"), c.get("PanelMantenimiento"), c.get("PanelCalculadoraNotas")));
        List<Arista> a = new ArrayList<>();
        a.add(new Arista(c.get("VentanaBase"), jframe, "hereda", null));
        a.add(new Arista(c.get("PanelSeccion"), jpanel, "hereda", null));
        for (String n : List.of("VentanaInicio", "VentanaLogin", "VentanaRegistro", "VentanaPrincipal")) a.add(new Arista(c.get(n), c.get("VentanaBase"), "hereda", null));
        for (String n : List.of("PanelResumen", "PanelMovimientos", "PanelTransferir", "PanelEstadisticas", "PanelNovedades", "PanelRanking", "PanelPerfil", "PanelResumenAdmin", "PanelAdminNovedades", "PanelAdminDuts", "PanelAdminUsuarios", "PanelMantenimiento", "PanelCalendario", "PanelCalculadoraNotas")) {
            Caja p = c.get(n);
            p.estereotipo = "«extends PanelSeccion»";
            medir(p);
        }
        dibujar(f, "DUTS Wallet · Diagrama de clases 3/3: Vista (ventanas y paneles Swing)", filas, a,
            "Los 14 paneles de las dos últimas filas heredan de PanelSeccion (refrescar() es abstracto: polimorfismo). VentanaPrincipal muestra los paneles en un CardLayout.");
    }
}
