package co.edu.udec.poo.samuel.bolivar.ui;

/**
 * Menú principal de la aplicación de consola.
 */
public final class MenuPrincipal extends MenuBase {

    private final MenuClientes clientes;
    private final MenuCuentas cuentas;
    private final MenuSucursales sucursales;
    private final MenuEmpleados empleados;
    private final MenuAmortizacion amortizacion;
    private final MenuSeguridad seguridad;
    private final MenuAuditoria auditoria;
    private final MenuConsultas consultas;

    public MenuPrincipal(Contexto ctx) {
        super(ctx);
        this.clientes = new MenuClientes(ctx);
        this.cuentas = new MenuCuentas(ctx);
        this.sucursales = new MenuSucursales(ctx);
        this.empleados = new MenuEmpleados(ctx);
        this.amortizacion = new MenuAmortizacion(ctx);
        this.seguridad = new MenuSeguridad(ctx);
        this.auditoria = new MenuAuditoria(ctx);
        this.consultas = new MenuConsultas(ctx);
    }

    @Override
    protected String titulo() {
        return "SISTEMA BANCARIO - " + ctx.banco().getNombre() + " (" + ctx.banco().getIdBanco() + ")";
    }

    @Override
    protected String[] opciones() {
        return new String[]{
                "Clientes",
                "Solicitudes y cuentas",
                "Sucursales",
                "Empleados",
                "Tipos de amortización",
                "Seguridad (usuarios, roles, permisos)",
                "Auditorías y normativas",
                "Consultas y reportes",
                "Cargar datos de ejemplo",
                "Resumen del banco"
        };
    }

    @Override
    protected String textoSalida() {
        return "Salir";
    }

    @Override
    protected void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> clientes.ejecutar();
            case 2 -> cuentas.ejecutar();
            case 3 -> sucursales.ejecutar();
            case 4 -> empleados.ejecutar();
            case 5 -> amortizacion.ejecutar();
            case 6 -> seguridad.ejecutar();
            case 7 -> auditoria.ejecutar();
            case 8 -> consultas.ejecutar();
            case 9 -> {
                DatosEjemplo.cargar(ctx);
                Consola.println("Datos de ejemplo cargados.");
            }
            case 10 -> resumen();
            default -> throw new IllegalStateException("Opción no válida.");
        }
    }

    private void resumen() {
        Consola.println("Sucursales: " + ctx.banco().getSucursales().size());
        Consola.println("Empleados:  " + ctx.banco().getEmpleados().size());
        Consola.println("Clientes:   " + ctx.banco().getClientes().size());
        Consola.println("Cuentas:    " + ctx.banco().getCuentas().size()
                + " (ahorro: " + Consola.decimal(ctx.banco().porcentajeCuentaAhorro()) + " %)");
        Consola.println("Solicitudes: " + ctx.banco().getSolicitudes().size());
        Consola.println("Auditorías: " + ctx.banco().getAuditorias().size());
    }
}
