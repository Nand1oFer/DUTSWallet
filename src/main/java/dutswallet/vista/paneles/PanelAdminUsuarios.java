package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.modelo.Estudiante;
import dutswallet.modelo.Usuario;
import dutswallet.util.Formato;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.ModeloTabla;
import dutswallet.vista.componentes.Tarjeta;
import dutswallet.vista.paneles.PanelSeccion;
import java.awt.BorderLayout;
import java.awt.Component;
import java.util.Map;
import javax.swing.JTable;

public class PanelAdminUsuarios
extends PanelSeccion {
    private Map<String, Long> saldos = Map.of();
    private final ModeloTabla<Usuario> modelo = new ModeloTabla<Usuario>().columna("Nombre", Usuario::getNombre).columna("Documento", Usuario::getDocumento).columna("Código", usuario -> usuario instanceof Estudiante e ? e.getCodigo() : "-").columna("Correo", Usuario::getCorreo).columna("Perfil", Usuario::getDescripcion).columna("Saldo", usuario -> usuario.puedeAdministrar() ? "No aplica" : Formato.duts(this.saldos.getOrDefault(usuario.getId(), 0L))).columna("Estado", PanelAdminUsuarios::estado);
    private final JTable tabla = new JTable(this.modelo);

    public PanelAdminUsuarios(Plataforma plataforma) {
        super(plataforma, "Usuarios", "Consulta las cuentas registradas y controla su acceso a la plataforma");
        Boton boton = UI.botonSecundario("Activar cuenta");
        Boton boton2 = UI.botonPeligro("Desactivar cuenta");
        boton.addActionListener(actionEvent -> this.cambiarEstado(true));
        boton2.addActionListener(actionEvent -> this.cambiarEstado(false));
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 14));
        tarjeta.add((Component)UI.fila(boton, boton2), "North");
        tarjeta.add((Component)UI.tabla(this.tabla), "Center");
        tarjeta.add((Component)UI.textoPequeno("Una cuenta desactivada no puede iniciar sesi\u00f3n ni recibir transferencias. Activar una cuenta tambi\u00e9n libera el bloqueo por intentos fallidos."), "South");
        UI.anchos(this.tabla, -190, 105, 105, -220, -240, 105, 95);
        this.setCuerpo(tarjeta);
    }

    @Override
    public void refrescar() {
        this.saldos = this.plataforma.duts().saldosPorCuenta();
        this.modelo.setFilas(this.plataforma.usuarios().listar());
    }

    private void cambiarEstado(boolean bl) {
        boolean bl2 = UI.ejecutar(this, () -> {
            String string;
            Usuario usuario = this.modelo.seleccionRequerida(this.tabla, "Selecciona un usuario de la tabla.");
            String string2 = string = bl ? "activar" : "desactivar";
            if (UI.confirmar(this, "\u00bfDeseas " + string + " la cuenta de " + usuario.getNombre() + "?")) {
                this.plataforma.usuarios().cambiarEstado(this.usuario(), usuario, bl);
            }
        });
        if (bl2) {
            this.refrescar();
        }
    }

    private static String estado(Usuario usuario) {
        if (!usuario.isActivo()) {
            return "Desactivada";
        }
        return usuario.estaBloqueado() ? "Bloqueada" : "Activa";
    }
}

