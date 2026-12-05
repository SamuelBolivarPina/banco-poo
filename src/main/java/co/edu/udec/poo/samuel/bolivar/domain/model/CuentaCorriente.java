package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.time.LocalDate;

/**
 * Cuenta corriente: exige un depósito mínimo inicial.
 */
public class CuentaCorriente extends Cuenta {

    /** Depósito mínimo inicial por defecto (en pesos). */
    public static final double DEPOSITO_MINIMO_DEFECTO = 100_000;

    private final double depositoMinimo;

    CuentaCorriente(CCC ccc, LocalDate fechaApertura, double saldoInicial,
                    Cliente cliente, Sucursal sucursal, double depositoMinimo) {
        super(ccc, fechaApertura, saldoInicial, cliente, sucursal);
        this.depositoMinimo = Validar.noNegativo(depositoMinimo, "depósito mínimo");
    }

    @Override
    public TipoCuenta getTipo() {
        return TipoCuenta.CORRIENTE;
    }

    public double getDepositoMinimo() {
        return depositoMinimo;
    }
}
