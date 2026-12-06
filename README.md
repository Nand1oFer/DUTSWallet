# DUTS Wallet

Billetera digital de DUTS para los estudiantes de las Unidades Tecnológicas de Santander (UTS).
Proyecto final de Programación Orientada a Objetos, 2026.

**Integrantes:** Andrés Felipe Bayona Ávila · Jhair Fernando Tovar Olarte · Brayan Mauricio Remolina Mendez - profe Julian Santoyo 

Aplicación de escritorio en Java 17 con interfaz gráfica Swing y base de datos relacional H2 (JDBC).

## Cómo abrirlo en NetBeans

1. En NetBeans: **File > Open Project** y seleccionar esta carpeta (es un proyecto Maven).
2. Clic derecho en el proyecto > **Run** (la clase principal es `dutswallet.Main`).
   La primera vez NetBeans descarga la librería H2 desde Maven Central.
3. La base de datos se crea sola en la carpeta `datos/`, con datos de demostración.

Para generar un JAR que se abre con doble clic: **Clean and Build**. El archivo queda en
`target/DUTSWallet-3.0-jar-with-dependencies.jar`.

## Cuentas de demostración

| Rol | Usuario | Clave |
| --- | --- | --- |
| Administrador | admin@uts.edu.co | Admin2026* |
| Estudiante | laura.gomez@uts.edu.co (código 1220201045) | Duts2026* |

Se puede iniciar sesión con el correo, el documento o el código estudiantil.

## Requisitos del proyecto y dónde se cumplen

| Requisito | Dónde está |
| --- | --- |
| Aplicación gráfica (no consola) | Ventanas y paneles Swing (`dutswallet.vista`) |
| Estructura clara y fácil de navegar | Menú lateral con dashboard para cada rol |
| Dinero digital DUTS (CRUD) | Administrador > Gestión de DUTS |
| DUTS promedio por semana, mes, semestre y año | Estudiante > Estadísticas |
| DUTS actual en la cuenta | Dashboard (saldo y barra de progreso hacia 70.000 DUTS) |
| Ver el perfil del usuario | Mi perfil |
| Login | Iniciar sesión (bloqueo de 60 s tras 3 intentos fallidos) |
| Registro en el sistema | Crear una cuenta |
| Enviar DUTS a otro estudiante | Transferir (buscador por código o nombre, comprobante en archivo) |
| Ver eventos UTS / dónde obtener DUTS | Novedades UTS |
| Registrarse y darse de baja en un evento | Novedades UTS > Inscribirme / Cancelar inscripción |
| Eventos (CRUD) | Administrador > Novedades |
| Mantenimiento regular para corregir errores | Administrador > Mantenimiento (integridad, respaldos, bitácora) |
| Persistencia | Base de datos H2: 6 tablas con llaves foráneas y restricciones CHECK |
| Clases modelo orientadas a objetos | `dutswallet.modelo` |
| Ingreso de información | Formularios con validaciones y excepciones propias |
| Herencia | `Usuario` → `Estudiante`, `Administrador`; `Movimiento` → `Abono`, `Descuento`, `Recompensa`, `Transferencia` |
| Polimorfismo | `efectoPara()` en cada movimiento; `refrescar()` en cada panel |
| Abstracción | Clases abstractas `Usuario`, `Movimiento`, `RepositorioBD`, `PanelSeccion`, `VentanaBase` |
| Interfaces | `Identificable`, `Repositorio<T>` |

### Diferencias asignadas por el docente

- **Color negro**, con modo claro y oscuro.
- **3 semestres** (validado en el formulario y en la base de datos).
- **Ranking top 16**, mostrando además el puesto propio.
- **Calculadora de notas** con cortes de 33 %, 33 % y 34 %.
- **Calendario de DUTS** con ganancias por día, semana y mes.

## Estructura del código

```
src/main/java/dutswallet
├── modelo        clases del dominio (Usuario, Movimiento, Novedad, NotaMateria…)
├── persistencia  BaseDatos (conexión H2) y repositorios por tabla
├── servicio      reglas del negocio y validaciones
├── vista         ventanas, paneles y componentes Swing
├── excepcion     excepciones propias
└── util          utilidades (seguridad, rutas, bitácora)
```

## Documentación

- `docs/diagramas/`: diagramas de clases.
- `docs/`: presentación en PDF.
- `herramientas/DiagramaClases.java`: genera los diagramas a partir del código.

## Uso de inteligencia artificial

En el desarrollo se usó Claude (Anthropic). El detalle de qué partes se hicieron con IA,
los prompts y cómo se validaron los resultados está en la presentación (`docs/`).
