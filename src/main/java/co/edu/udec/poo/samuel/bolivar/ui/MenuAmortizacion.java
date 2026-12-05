package co.edu.udec.poo.samuel.bolivar.ui;

import co.edu.udec.poo.samuel.bolivar.domain.model.OrigenPolitica;
import co.edu.udec.poo.samuel.bolivar.domain.model.TipoAmortizacion;

import java.time.LocalDate;

/** Políticas (tipos) de amortización de las cuentas de ahorro. */
final class MenuAmortizacion extends MenuBase {

    MenuAmortizacion(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected String titulo() {
        return "Tipos de amortización";
    }

    @Override
    protected String[] opciones() {
        return new String[]{
                "Crear tipo de amortización",
                "Listar tipos de amortización",
                "Calcular interés de un saldo con un tipo"
        };
    }

    @Override
    protected void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> crear();
            case 2 -> listar();
            case 3 -> calcular();
            default -> throw new IllegalStateException("Opción no válida.");
        }
    }

    private void crear() {
        String codigo = Consola.leerTexto("Código");
        String nombre = Consola.leerTexto("Nombre");
        double tasa = Consola.leerDecimal("Tasa de interés anual (%)", 0);
        OrigenPolitica origen = Consola.leerEnum("Origen de la política", OrigenPolitica.class);
        LocalDate desde = Consola.leerFecha("Vigente desde");
        LocalDate hasta = Consola.leerFechaOpcional("Vigente hasta");
        TipoAmortizacion tipo = new TipoAmortizacion(codigo, nombre, tasa, origen, desde, hasta);
        ctx.agregarTipoAmortizacion(tipo);
        Consola.println("Tipo de amortización creado: " + tipo);
    }

    private void listar() {
        if (ctx.tiposAmortizacion().isEmpty()) {
            Consola.println("(no hay tipos de amortización)");
            return;
        }
        for (TipoAmortizacion t : ctx.tiposAmortizacion()) {
            Consola.println(" - " + t + " | vigencia " + t.getVigenciaDesde() + " a "
                    + (t.getVigenciaHasta() == null ? "indefinida" : t.getVigenciaHasta().toString())
                    + (t.esVigente(LocalDate.now()) ? " [vigente]" : " [no vigente]"));
        }
    }

    private void calcular() {
        TipoAmortizacion tipo = Consola.elegir("Tipo de amortización", ctx.tiposAmortizacion(), TipoAmortizacion::toString);
        double saldoMedio = Consola.leerDecimal("Saldo medio", 0);
        Consola.println("Interés = " + Consola.dinero(tipo.calcularInteres(saldoMedio)));
    }
}
