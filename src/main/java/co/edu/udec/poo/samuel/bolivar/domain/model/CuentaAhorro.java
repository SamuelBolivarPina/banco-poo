package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.time.LocalDate;

/**
 * Cuenta de ahorro: tiene asociado un {@link TipoAmortizacion} y un saldo mínimo
 * para activar ciertos beneficios.
 */
public class CuentaAhorro extends Cuenta {

    /** Saldo mínimo por defecto para activar beneficios (en pesos). */
    public static final double SALDO_MINIMO_DEFECTO = 50_000;

    private final double saldoMinimoInicial;
    private TipoAmortizacion tipoAmortizacion;

    CuentaAhorro(CCC ccc, LocalDate fechaApertura, double saldoInicial, Cliente cliente,
                 Sucursal sucursal, double saldoMinimoInicial, TipoAmortizacion tipoAmortizacion) {
        super(ccc, fechaApertura, saldoInicial, cliente, sucursal);
        this.saldoMinimoInicial = Validar.noNegativo(saldoMinimoInicial, "saldo mínimo inicial");
        this.tipoAmortizacion = Validar.noNulo(tipoAmortizacion, "tipo de amortización");
    }

    @Override
    public TipoCuenta getTipo() {
        return TipoCuenta.AHORRO;
    }

    /** Intereses calculados sobre el saldo medio según el tipo de amortización. */
    public double calcularIntereses() {
        return tipoAmortizacion.calcularInteres(getSaldoMedio());
    }

    /** Los beneficios se activan si el saldo actual alcanza el saldo mínimo. */
    public boolean tieneBeneficios() {
        return getSaldoActual() >= saldoMinimoInicial;
    }

    public double getSaldoMinimoInicial() {
        return saldoMinimoInicial;
    }

    public TipoAmortizacion getTipoAmortizacion() {
        return tipoAmortizacion;
    }

    public void setTipoAmortizacion(TipoAmortizacion tipoAmortizacion) {
        this.tipoAmortizacion = Validar.noNulo(tipoAmortizacion, "tipo de amortización");
    }
}
