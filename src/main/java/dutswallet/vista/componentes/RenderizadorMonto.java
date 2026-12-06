package dutswallet.vista.componentes;

import dutswallet.util.Formato;
import dutswallet.vista.Tema;
import dutswallet.vista.componentes.RenderizadorCelda;
import java.awt.Color;

public class RenderizadorMonto
extends RenderizadorCelda {
    public RenderizadorMonto() {
        super(4);
    }

    @Override
    protected String formatear(Object object) {
        String string;
        if (object instanceof Long) {
            Long l = (Long)object;
            string = Formato.conSigno(l);
        } else {
            string = super.formatear(object);
        }
        return string;
    }

    @Override
    protected Color colorDe(Object object) {
        Long l;
        if (object instanceof Long && (l = (Long)object) != 0L) {
            return l > 0L ? Tema.EXITO : Tema.PELIGRO;
        }
        return super.colorDe(object);
    }
}

