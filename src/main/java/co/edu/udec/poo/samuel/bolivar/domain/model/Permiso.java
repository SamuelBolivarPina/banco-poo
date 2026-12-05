package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.util.Locale;
import java.util.Objects;

/**
 * Permiso: una acción permitida sobre un recurso (por ejemplo, "cuentas" + "consultar").
 * Dos permisos son iguales si coinciden recurso y acción (sin distinguir mayúsculas).
 */
public class Permiso {

    private final String recurso;
    private final String accion;

    public Permiso(String recurso, String accion) {
        this.recurso = Validar.texto(recurso, "recurso");
        this.accion = Validar.texto(accion, "acción");
    }

    public String getRecurso() {
        return recurso;
    }

    public String getAccion() {
        return accion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Permiso)) {
            return false;
        }
        Permiso otro = (Permiso) o;
        return recurso.equalsIgnoreCase(otro.recurso) && accion.equalsIgnoreCase(otro.accion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recurso.toLowerCase(Locale.ROOT), accion.toLowerCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return recurso + ":" + accion;
    }
}
