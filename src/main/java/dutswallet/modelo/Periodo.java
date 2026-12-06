package dutswallet.modelo;

import java.time.LocalDate;

/*
 * Uses 'sealed' constructs - enablewith --sealed true
 */
public enum Periodo {
    SEMANA("Semana"){

        @Override
        protected long indice(LocalDate localDate) {
            return Math.floorDiv(localDate.toEpochDay() + 3L, 7);
        }
    }
    ,
    MES("Mes"){

        @Override
        protected long indice(LocalDate localDate) {
            return (long)localDate.getYear() * 12L + (long)localDate.getMonthValue() - 1L;
        }
    }
    ,
    SEMESTRE("Semestre"){

        @Override
        protected long indice(LocalDate localDate) {
            return (long)localDate.getYear() * 2L + (long)((localDate.getMonthValue() - 1) / 6);
        }
    }
    ,
    ANIO("A\u00f1o"){

        @Override
        protected long indice(LocalDate localDate) {
            return localDate.getYear();
        }
    };

    private final String etiqueta;

    private Periodo(String string2) {
        this.etiqueta = string2;
    }

    protected abstract long indice(LocalDate var1);

    public long periodosEntre(LocalDate localDate, LocalDate localDate2) {
        return Math.max(1L, this.indice(localDate2) - this.indice(localDate) + 1L);
    }

    public String getEtiqueta() {
        return this.etiqueta;
    }

    public String toString() {
        return this.etiqueta;
    }
}

