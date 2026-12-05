package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Cuenta bancaria (clase abstracta). Todas las cuentas llevan saldo actual y saldo medio.
 * Se crea únicamente a través de {@link SolicitudApertura#aprobar()}.
 */
public abstract class Cuenta {

    private final CCC ccc;
    private final LocalDate fechaApertura;
    private double saldoActual;
    private double saldoMedio;
    private int observacionesSaldo = 1;
    private final Cliente cliente;
    private final Sucursal sucursal;
    private SolicitudApertura solicitudOrigen;

    Cuenta(CCC ccc, LocalDate fechaApertura, double saldoInicial, Cliente cliente, Sucursal sucursal) {
        this.ccc = Validar.noNulo(ccc, "CCC");
        this.fechaApertura = Validar.noNulo(fechaApertura, "fecha de apertura");
        this.saldoActual = Validar.noNegativo(saldoInicial, "saldo inicial");
        this.saldoMedio = saldoInicial;
        this.cliente = Validar.noNulo(cliente, "cliente");
        this.sucursal = Validar.noNulo(sucursal, "sucursal");
    }

    public abstract TipoCuenta getTipo();

    /** Antigüedad de la cuenta en días, respecto a la fecha de hoy. */
    public int calcularAntiguedad() {
        return calcularAntiguedad(LocalDate.now());
    }

    /** Antigüedad de la cuenta en días, respecto a una fecha de referencia. */
    public int calcularAntiguedad(LocalDate referencia) {
        return (int) ChronoUnit.DAYS.between(fechaApertura, referencia);
    }

    /**
     * Incorpora el saldo actual como una nueva observación y recalcula el saldo medio
     * (promedio acumulado de las observaciones del saldo).
     */
    public void actualizarSaldoMedio() {
        observacionesSaldo++;
        saldoMedio = saldoMedio + (saldoActual - saldoMedio) / observacionesSaldo;
    }

    public void depositar(double monto) {
        if (Double.isNaN(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto a depositar debe ser mayor que cero.");
        }
        saldoActual += monto;
        actualizarSaldoMedio();
    }

    public void retirar(double monto) {
        if (Double.isNaN(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto a retirar debe ser mayor que cero.");
        }
        if (monto > saldoActual) {
            throw new IllegalStateException("Fondos insuficientes: saldo actual " + saldoActual + ".");
        }
        saldoActual -= monto;
        actualizarSaldoMedio();
    }

    public CCC getCcc() {
        return ccc;
    }

    public LocalDate getFechaApertura() {
        return fechaApertura;
    }

    public double getSaldoActual() {
        return saldoActual;
    }

    public double getSaldoMedio() {
        return saldoMedio;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Sucursal getSucursal() {
        return sucursal;
    }

    public SolicitudApertura getSolicitudOrigen() {
        return solicitudOrigen;
    }

    void setSolicitudOrigen(SolicitudApertura solicitudOrigen) {
        this.solicitudOrigen = solicitudOrigen;
    }

    @Override
    public String toString() {
        return ccc + " (" + getTipo() + ")";
    }
}
