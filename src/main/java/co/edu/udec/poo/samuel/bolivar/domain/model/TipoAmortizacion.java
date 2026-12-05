package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.time.LocalDate;

/**
 * Política de amortización de las cuentas de ahorro. Determina cómo se calculan los
 * intereses sobre el saldo medio. Puede ser interna del banco o gubernamental.
 */
public class TipoAmortizacion {

    private final String codigo;
    private final String nombre;
    /** Tasa de interés anual expresada en porcentaje (por ejemplo 3.5 = 3,5 %). */
    private final double tasaInteres;
    private final OrigenPolitica origen;
    private final LocalDate vigenciaDesde;
    private final LocalDate vigenciaHasta;

    public TipoAmortizacion(String codigo, String nombre, double tasaInteres, OrigenPolitica origen,
                            LocalDate vigenciaDesde, LocalDate vigenciaHasta) {
        this.codigo = Validar.texto(codigo, "código");
        this.nombre = Validar.texto(nombre, "nombre");
        this.tasaInteres = Validar.noNegativo(tasaInteres, "tasa de interés");
        this.origen = Validar.noNulo(origen, "origen de la política");
        this.vigenciaDesde = Validar.noNulo(vigenciaDesde, "vigencia desde");
        if (vigenciaHasta != null && vigenciaHasta.isBefore(vigenciaDesde)) {
            throw new IllegalArgumentException("La vigencia final no puede ser anterior a la inicial.");
        }
        this.vigenciaHasta = vigenciaHasta;
    }

    /** Interés generado por un saldo medio: saldoMedio * tasa / 100. */
    public double calcularInteres(double saldoMedio) {
        return saldoMedio * tasaInteres / 100.0;
    }

    public boolean esVigente(LocalDate fecha) {
        return !fecha.isBefore(vigenciaDesde) && (vigenciaHasta == null || !fecha.isAfter(vigenciaHasta));
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getTasaInteres() {
        return tasaInteres;
    }

    public OrigenPolitica getOrigen() {
        return origen;
    }

    public LocalDate getVigenciaDesde() {
        return vigenciaDesde;
    }

    /** Puede ser {@code null} cuando la política no tiene fecha de finalización. */
    public LocalDate getVigenciaHasta() {
        return vigenciaHasta;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + tasaInteres + "% " + origen + ")";
    }
}
