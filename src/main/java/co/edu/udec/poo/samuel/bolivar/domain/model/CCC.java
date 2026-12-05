package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.util.Objects;

/**
 * Código-Cuenta-Cliente (tipo de dato inmutable). Se compone del identificador
 * del banco, el de la sucursal y el número de cuenta dentro de la sucursal.
 * Está compuesto dentro de {@link Cuenta} (relación de composición del diagrama).
 */
public final class CCC {

    private final String idBanco;
    private final String idSucursal;
    private final String numeroCuenta;

    public CCC(String idBanco, String idSucursal, String numeroCuenta) {
        this.idBanco = Validar.texto(idBanco, "idBanco");
        this.idSucursal = Validar.texto(idSucursal, "idSucursal");
        this.numeroCuenta = Validar.texto(numeroCuenta, "numeroCuenta");
    }

    public String getIdBanco() {
        return idBanco;
    }

    public String getIdSucursal() {
        return idSucursal;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CCC)) {
            return false;
        }
        CCC otro = (CCC) o;
        return idBanco.equals(otro.idBanco)
                && idSucursal.equals(otro.idSucursal)
                && numeroCuenta.equals(otro.numeroCuenta);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idBanco, idSucursal, numeroCuenta);
    }

    @Override
    public String toString() {
        return idBanco + "-" + idSucursal + "-" + numeroCuenta;
    }
}
