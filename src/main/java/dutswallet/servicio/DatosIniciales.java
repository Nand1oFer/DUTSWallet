package dutswallet.servicio;

import dutswallet.modelo.Abono;
import dutswallet.modelo.Administrador;
import dutswallet.modelo.Descuento;
import dutswallet.modelo.EstadoInscripcion;
import dutswallet.modelo.Estudiante;
import dutswallet.modelo.Inscripcion;
import dutswallet.modelo.Movimiento;
import dutswallet.modelo.Novedad;
import dutswallet.modelo.Recompensa;
import dutswallet.modelo.Transferencia;
import dutswallet.modelo.Usuario;
import dutswallet.persistencia.RepositorioInscripciones;
import dutswallet.persistencia.RepositorioMovimientos;
import dutswallet.persistencia.RepositorioNovedades;
import dutswallet.persistencia.RepositorioUsuarios;
import dutswallet.util.Bitacora;
import dutswallet.util.Ids;
import dutswallet.util.Seguridad;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public final class DatosIniciales {
    public static final String CORREO_ADMINISTRADOR = "admin@uts.edu.co";
    public static final String CLAVE_ADMINISTRADOR = "Admin2026*";
    public static final String CORREO_ESTUDIANTE = "laura.gomez@uts.edu.co";
    public static final String CLAVE_ESTUDIANTES = "Duts2026*";
    private final LocalDateTime ahora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    private final LocalDate hoy = this.ahora.toLocalDate();
    private final List<Usuario> usuarios = new ArrayList<Usuario>();
    private final List<Movimiento> movimientos = new ArrayList<Movimiento>();
    private final List<Novedad> novedades = new ArrayList<Novedad>();
    private final List<Inscripcion> inscripciones = new ArrayList<Inscripcion>();

    private DatosIniciales() {
    }

    public static void sembrar(RepositorioUsuarios repositorioUsuarios, RepositorioMovimientos repositorioMovimientos, RepositorioNovedades repositorioNovedades, RepositorioInscripciones repositorioInscripciones) {
        DatosIniciales datosIniciales = new DatosIniciales();
        datosIniciales.construir();
        repositorioUsuarios.guardarTodos(datosIniciales.usuarios);
        repositorioMovimientos.guardarTodos(datosIniciales.movimientos);
        repositorioNovedades.guardarTodos(datosIniciales.novedades);
        repositorioInscripciones.guardarTodos(datosIniciales.inscripciones);
        Bitacora.info("Primera ejecuci\u00f3n: se crearon los datos de demostraci\u00f3n");
    }

    private void construir() {
        String string = Seguridad.generarSal();
        this.usuarios.add(new Administrador(Ids.nuevo("USR"), "Marta Luc\u00eda Rojas", "1098000001", CORREO_ADMINISTRADOR, "3005550101", string, Seguridad.hash(CLAVE_ADMINISTRADOR.toCharArray(), string), this.ahora.minusDays(320L), "Bienestar Institucional"));
        Estudiante estudiante = this.estudiante("Laura Marcela G\u00f3mez", "1098765432", "1220201045", CORREO_ESTUDIANTE, "3005550102", "Ingenier\u00eda de Sistemas", 3, 290);
        Estudiante estudiante2 = this.estudiante("Valentina P\u00e9rez Ardila", "1098765433", "1220192087", "valentina.perez@uts.edu.co", "3005550103", "Contadur\u00eda P\u00fablica", 3, 300);
        Estudiante estudiante3 = this.estudiante("Carlos Andr\u00e9s Rueda", "1098765434", "1220221132", "carlos.rueda@uts.edu.co", "3005550104", "Tecnolog\u00eda en Desarrollo de Sistemas Inform\u00e1ticos", 2, 200);
        Estudiante estudiante4 = this.estudiante("Juan David Ortiz", "1098765435", "1220241210", "juan.ortiz@uts.edu.co", "3005550105", "Ingenier\u00eda Electromec\u00e1nica", 1, 60);
        Estudiante estudiante5 = this.estudiante("Sof\u00eda Mart\u00ednez Leal", "1098765436", "1220251301", "sofia.martinez@uts.edu.co", "3005550106", "Marketing y Negocios Internacionales", 1, 15);
        Novedad novedad = this.novedad("Encuentro de Semilleros de Investigaci\u00f3n", "Muestra de los proyectos de los semilleros de investigaci\u00f3n de todas las facultades.", "Auditorio Mayor", -201, -200, 8000L, "Presentar un p\u00f3ster o una ponencia con el semillero al que pertenece.", 50);
        Novedad novedad2 = this.novedad("Hackat\u00f3n UTS", "Reto de 24 horas para construir soluciones tecnol\u00f3gicas a problemas de la regi\u00f3n.", "Edificio C, laboratorios de sistemas", -76, -75, 7000L, "Entregar un prototipo funcional y sustentarlo ante el jurado.", 30);
        Novedad novedad3 = this.novedad("Jornada de Ingenier\u00eda UTS", "Conferencias, talleres y muestra de proyectos de las ingenier\u00edas.", "Edificio B, sala m\u00faltiple", -1, 1, 5000L, "Asistir a m\u00ednimo dos ponencias y registrar la asistencia con el carn\u00e9 estudiantil.", 60);
        Novedad novedad4 = this.novedad("Inducci\u00f3n a la Biblioteca Virtual", "Capacitaci\u00f3n sobre el uso de las bases de datos acad\u00e9micas y el repositorio institucional.", "Biblioteca, sala de sistemas", 3, 3, 0L, "", 0);
        Novedad novedad5 = this.novedad("Semana de la Ciencia", "Semana de divulgaci\u00f3n cient\u00edfica con invitados nacionales e internacionales.", "Auditorio Mayor", 12, 16, 8000L, "Asistir a m\u00ednimo tres conferencias y diligenciar la encuesta de cierre.", 120);
        Novedad novedad6 = this.novedad("Torneo Interfacultades de Ajedrez", "Torneo rel\u00e1mpago entre los representantes de cada facultad.", "Coliseo UTS", 18, 18, 3000L, "Participar en todas las rondas del torneo.", 2);
        Novedad novedad7 = this.novedad("Feria Empresarial", "Encuentro con empresas de la regi\u00f3n: vacantes, pr\u00e1cticas y ruedas de negocios.", "Plazoleta central", 25, 26, 6000L, "Visitar al menos cinco estands y entregar la hoja de vida en dos de ellos.", 80);
        this.novedad("Emprendimiento Ute\u00edsta", "Concurso de ideas de negocio de los estudiantes ante un jurado de empresarios.", "Auditorio Menor", 40, 41, 10000L, "Presentar una idea de negocio en un pitch de cinco minutos.", 40);
        this.abono(estudiante, 290, 1000L, "Bono de bienvenida");
        this.abono(estudiante, 260, 6000L, "Monitor\u00eda de Programaci\u00f3n I");
        this.abono(estudiante, 230, 4500L, "Participaci\u00f3n en semillero de investigaci\u00f3n");
        this.recompensa(estudiante, 200, novedad);
        this.transferencia(estudiante, estudiante3, 185, 1500L, "Pr\u00e9stamo para la inscripci\u00f3n");
        this.abono(estudiante, 150, 5000L, "Representaci\u00f3n institucional");
        this.abono(estudiante, 120, 3500L, "Voluntariado de Bienestar Institucional");
        this.descuento(estudiante, 100, 800L, "Canje: bono de cafeter\u00eda");
        this.recompensa(estudiante, 75, novedad2);
        this.transferencia(estudiante2, estudiante, 40, 2500L, "Materiales del proyecto integrador");
        this.abono(estudiante, 20, 4000L, "Monitor\u00eda de Estructuras de Datos");
        this.transferencia(estudiante, estudiante4, 6, 1200L, "Apoyo para el taller");
        // movimientos recientes para que el calendario muestre actividad en el mes actual
        this.abono(estudiante, 9, 3000L, "Monitoría de Bases de Datos");
        this.abono(estudiante, 3, 2500L, "Apoyo logístico en eventos UTS");
        this.descuento(estudiante, 2, 600L, "Canje: bono de cafetería");
        this.abono(estudiante, 1, 1800L, "Participación en semillero de investigación");
        this.abono(estudiante2, 300, 1000L, "Bono de bienvenida");
        this.abono(estudiante2, 280, 12000L, "Beca de excelencia acad\u00e9mica");
        this.abono(estudiante2, 240, 9000L, "Monitor\u00eda de Contabilidad General");
        this.recompensa(estudiante2, 200, novedad);
        this.abono(estudiante2, 170, 15000L, "Proyecto de investigaci\u00f3n destacado");
        this.abono(estudiante2, 130, 10000L, "Representaci\u00f3n deportiva");
        this.abono(estudiante2, 90, 11000L, "Monitor\u00eda de Costos");
        this.abono(estudiante2, 30, 9500L, "Ponencia en congreso nacional");
        this.abono(estudiante3, 200, 1000L, "Bono de bienvenida");
        this.abono(estudiante3, 160, 3000L, "Participaci\u00f3n en semillero de investigaci\u00f3n");
        this.abono(estudiante3, 120, 5000L, "Monitor\u00eda de L\u00f3gica de Programaci\u00f3n");
        this.abono(estudiante3, 60, 4000L, "Voluntariado de Bienestar Institucional");
        this.descuento(estudiante3, 30, 500L, "Canje: fotocopias");
        this.abono(estudiante3, 10, 3000L, "Apoyo log\u00edstico en la Feria Empresarial");
        this.abono(estudiante4, 60, 1000L, "Bono de bienvenida");
        this.abono(estudiante4, 45, 2500L, "Taller de inducci\u00f3n");
        this.abono(estudiante4, 3, 2000L, "Monitor\u00eda de C\u00e1lculo Diferencial");
        this.abono(estudiante5, 15, 1000L, "Bono de bienvenida");
        this.masCompaneros();
        this.inscripcion(novedad, estudiante, 210, EstadoInscripcion.COMPLETADA);
        this.inscripcion(novedad, estudiante2, 208, EstadoInscripcion.COMPLETADA);
        this.inscripcion(novedad2, estudiante, 85, EstadoInscripcion.COMPLETADA);
        this.inscripcion(novedad3, estudiante, 5, EstadoInscripcion.INSCRITO);
        this.inscripcion(novedad3, estudiante3, 4, EstadoInscripcion.INSCRITO);
        this.inscripcion(novedad5, estudiante, 2, EstadoInscripcion.INSCRITO);
        this.inscripcion(novedad7, estudiante3, 2, EstadoInscripcion.INSCRITO);
        this.inscripcion(novedad7, estudiante2, 1, EstadoInscripcion.INSCRITO);
        this.inscripcion(novedad6, estudiante2, 3, EstadoInscripcion.INSCRITO);
        this.inscripcion(novedad6, estudiante4, 2, EstadoInscripcion.INSCRITO);
        this.inscripcion(novedad4, estudiante5, 1, EstadoInscripcion.INSCRITO);
    }

    /** Mas estudiantes de demostracion para que el ranking (top 16) tenga suficientes participantes. */
    private void masCompaneros() {
        String[][] datos = {
            {"Andrés Felipe Serrano", "Ingeniería de Sistemas", "3"},
            {"Mariana Ruiz Cardona", "Ingeniería Industrial", "3"},
            {"Santiago Mejía Prada", "Ingeniería Electrónica", "3"},
            {"Daniela Quintero Gil", "Administración de Empresas", "2"},
            {"Kevin Steven Arias", "Ingeniería de Sistemas", "2"},
            {"Paula Andrea Vargas", "Contaduría Pública", "3"},
            {"Jhon Alexander Duarte", "Ingeniería Ambiental", "2"},
            {"Natalia Rincón Silva", "Marketing y Negocios Internacionales", "1"},
            {"Miguel Ángel Torres", "Tecnología en Desarrollo de Sistemas Informáticos", "3"},
            {"Laura Camila Pinzón", "Profesional en Cultura Física y Deporte", "2"},
            {"Sebastián Herrera López", "Ingeniería Electromecánica", "3"},
            {"Valeria Suárez Mora", "Ingeniería Industrial", "1"},
            {"Julián David Cañas", "Ingeniería de Sistemas", "2"},
            {"Camila Andrea Ochoa", "Administración de Empresas", "3"},
        };
        String[] conceptos = {"Monitoría académica", "Participación en semillero de investigación", "Voluntariado de Bienestar Institucional", "Representación deportiva", "Apoyo logístico en eventos UTS", "Ponencia en encuentro académico"};
        for (int i = 0; i < datos.length; i++) {
            String[] partes = datos[i][0].toLowerCase(java.util.Locale.ROOT).split(" ");
            String correo = dutswallet.util.Validador.sinTildes(partes[0] + "." + partes[partes.length - 1]).replace("ñ", "n") + "@uts.edu.co";
            int dias = 40 + i * 17;
            Estudiante e = this.estudiante(datos[i][0], String.valueOf(1098770001L + i), String.valueOf(1220260001L + i * 37), correo, String.valueOf(3005551000L + i), datos[i][1], Integer.parseInt(datos[i][2]), dias);
            this.abono(e, dias, 1000L, "Bono de bienvenida");
            int cantidad = 2 + i % 5;
            for (int k = 0; k < cantidad; k++) {
                long monto = 1500L + ((i * 7 + k * 13) % 12) * 1000L;
                this.abono(e, Math.max(1, dias - 8 - k * (dias / (cantidad + 1))), monto, conceptos[(i + k) % conceptos.length]);
            }
        }
    }

    private Estudiante estudiante(String string, String string2, String codigo, String string3, String string4, String string5, int n, int n2) {
        String string6 = Seguridad.generarSal();
        Estudiante estudiante = new Estudiante(Ids.nuevo("USR"), string, string2, string3, string4, string6, Seguridad.hash(CLAVE_ESTUDIANTES.toCharArray(), string6), this.haceDias(n2), codigo, string5, n);
        this.usuarios.add(estudiante);
        return estudiante;
    }

    private Novedad novedad(String string, String string2, String string3, int n, int n2, long l, String string4, int n3) {
        Novedad novedad = new Novedad(Ids.nuevo("NOV"), string, string2, string3, this.hoy.plusDays(n), this.hoy.plusDays(n2), l, string4, n3, true);
        this.novedades.add(novedad);
        return novedad;
    }

    private void abono(Estudiante estudiante, int n, long l, String string) {
        this.movimientos.add(new Abono(Ids.nuevo("MOV"), estudiante.getId(), l, string, this.haceDias(n)));
    }

    private void descuento(Estudiante estudiante, int n, long l, String string) {
        this.movimientos.add(new Descuento(Ids.nuevo("MOV"), estudiante.getId(), l, string, this.haceDias(n)));
    }

    private void recompensa(Estudiante estudiante, int n, Novedad novedad) {
        this.movimientos.add(new Recompensa(Ids.nuevo("MOV"), estudiante.getId(), novedad.getRecompensaDuts(), "Recompensa: " + novedad.getTitulo(), this.haceDias(n), novedad.getId()));
    }

    private void transferencia(Estudiante estudiante, Estudiante estudiante2, int n, long l, String string) {
        this.movimientos.add(new Transferencia(Ids.nuevo("MOV"), estudiante.getId(), estudiante2.getId(), l, string, this.haceDias(n)));
    }

    private void inscripcion(Novedad novedad, Estudiante estudiante, int n, EstadoInscripcion estadoInscripcion) {
        this.inscripciones.add(new Inscripcion(Ids.nuevo("INS"), novedad.getId(), estudiante.getId(), this.haceDias(n), estadoInscripcion));
    }

    private LocalDateTime haceDias(int n) {
        return this.ahora.minusDays(n).withHour(8 + n % 10).withMinute(n * 7 % 60).withSecond(0);
    }
}

