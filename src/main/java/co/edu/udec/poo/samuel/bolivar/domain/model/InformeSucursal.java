package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.time.LocalDate;

/**
 * Informe periódico de desempeño de una {@link Sucursal}. Se crea con
 * {@link Sucursal#generarInforme(LocalDate, LocalDate)}.
 */
public class InformeSucursal {

    private final Sucursal sucursal;
    private final LocalDate periodoInicio;
    private final LocalDate periodoFin;
    private final int cuentasAbiertas;
    private final double saldoMedio;
    private final double beneficiosGenerados;

    InformeSucursal(Sucursal sucursal, LocalDate periodoInicio, LocalDate periodoFin,
                    int cuentasAbiertas, double saldoMedio, double beneficiosGenerados) {
        this.sucursal = sucursal;
        this.periodoInicio = periodoInicio;
        this.periodoFin = periodoFin;
        this.cuentasAbiertas = cuentasAbiertas;
        this.saldoMedio = saldoMedio;
        this.beneficiosGenerados = beneficiosGenerados;
    }

    public Sucursal getSucursal() {
        return sucursal;
    }

    public LocalDate getPeriodoInicio() {
        return periodoInicio;
    }

    public LocalDate getPeriodoFin() {
        return periodoFin;
    }

    public int getCuentasAbiertas() {
        return cuentasAbiertas;
    }

    public double getSaldoMedio() {
        return saldoMedio;
    }

    public double getBeneficiosGenerados() {
        return beneficiosGenerados;
    }

    @Override
    public String toString() {
        return "Informe " + sucursal.getIdSucursal() + " [" + periodoInicio + " a " + periodoFin
                + "] cuentas abiertas=" + cuentasAbiertas;
    }
}
