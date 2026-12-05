package co.edu.udec.poo.samuel.bolivar.ui;

import co.edu.udec.poo.samuel.bolivar.domain.model.Cliente;
import co.edu.udec.poo.samuel.bolivar.domain.model.Cuenta;
import co.edu.udec.poo.samuel.bolivar.domain.model.CuentaAhorro;
import co.edu.udec.poo.samuel.bolivar.domain.model.Empleado;
import co.edu.udec.poo.samuel.bolivar.domain.model.Organizacion;
import co.edu.udec.poo.samuel.bolivar.domain.model.PersonaFisica;
import co.edu.udec.poo.samuel.bolivar.domain.model.ServicioConsultas;
import co.edu.udec.poo.samuel.bolivar.domain.model.Sucursal;
import co.edu.udec.poo.samuel.bolivar.domain.model.TipoAmortizacion;
import co.edu.udec.poo.samuel.bolivar.domain.model.TipoCliente;
import co.edu.udec.poo.samuel.bolivar.domain.model.TipoCuenta;

import java.time.LocalDate;
import java.util.List;

/** Consultas y reportes de negocio (usa {@link ServicioConsultas}). */
final class MenuConsultas extends MenuBase {

    private final ServicioConsultas servicio;

    MenuConsultas(Contexto ctx) {
        super(ctx);
        this.servicio = ctx.consultas();
    }

    @Override
    protected String titulo() {
        return "Consultas y reportes";
    }

    @Override
    protected String[] opciones() {
        return new String[]{
                "Las 4 consultas del diagrama (empresas, directores, titulares-empleados, antigüedad)",
                "Cuentas corrientes y su saldo actual",
                "Clientes individuales (nombre, dirección, sexo, fecha de nacimiento)",
                "Organizaciones (tipo, empleados, representantes)",
                "Sucursales con su dirección y empleados con su sucursal",
                "Directores de sucursal",
                "Conteos generales de cuentas",
                "Saldos medios (ahorro, saldo inferior a un valor, ciudad)",
                "Cuentas por fecha de apertura (antes, después, entre fechas)",
                "Cuentas y clientes de una sucursal",
                "Cuentas de un cliente (por código)",
                "Cuentas por saldo (saldo actual o medio mayor a un valor)",
                "Comparar saldo medio vs saldo actual",
                "Cuentas de ahorro por tipo de amortización",
                "Clientes con cuentas de ahorro / corrientes",
                "Cuentas de empresas con más de N empleados"
        };
    }

    @Override
    protected void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> consultasDiagrama();
            case 2 -> Presentacion.listarCuentas(servicio.cuentasDeTipo(TipoCuenta.CORRIENTE));
            case 3 -> clientesIndividuales();
            case 4 -> organizaciones();
            case 5 -> sucursalesYEmpleados();
            case 6 -> directores();
            case 7 -> conteos();
            case 8 -> saldosMedios();
            case 9 -> porFecha();
            case 10 -> porSucursal();
            case 11 -> porCliente();
            case 12 -> porSaldo();
            case 13 -> compararSaldos();
            case 14 -> porAmortizacion();
            case 15 -> clientesConCuentas();
            case 16 -> empresasGrandes();
            default -> throw new IllegalStateException("Opción no válida.");
        }
    }

    private void consultasDiagrama() {
        int min = Consola.leerEnteroPorDefecto("Mínimo de empleados de la empresa", 500);
        double saldo = Consola.leerDecimalPorDefecto("Saldo actual mínimo para la antigüedad", 100_000);
        Consola.println("1. Saldo medio de empresas con más de " + min + " empleados: "
                + Consola.dinero(servicio.saldoMedioEmpresas(min)));
        Consola.println("2. Directores de sucursal con cuenta de ahorro: " + servicio.directoresAhorro());
        Consola.println("3. Titulares de cuenta corriente que son empleados: " + servicio.titularesCorrienteEmpleado());
        double dias = servicio.antiguedadMedia(saldo);
        Consola.println("4. Antigüedad media de cuentas con saldo > " + Consola.dinero(saldo) + ": "
                + Consola.decimal(dias) + " días (" + Consola.decimal(dias / 365.25) + " años)");
    }

    private void clientesIndividuales() {
        List<PersonaFisica> personas = servicio.clientesPersonaFisica();
        if (personas.isEmpty()) {
            Consola.println("(no hay personas físicas)");
            return;
        }
        for (PersonaFisica p : personas) {
            Consola.println(" - " + p.getNombre() + " | " + p.getDireccion() + " | " + p.getSexo()
                    + " | nació " + p.getFechaNacimiento() + " | cuentas: " + p.getCuentas().size());
        }
    }

    private void organizaciones() {
        List<Organizacion> organizaciones = servicio.organizaciones();
        if (organizaciones.isEmpty()) {
            Consola.println("(no hay organizaciones)");
            return;
        }
        for (Organizacion o : organizaciones) {
            Consola.println(" - " + o.getNombre() + " | " + o.getTipo() + " | " + o.getCantidadEmpleados()
                    + " empleados | representante principal: " + o.getRepresentantePrincipal()
                    + (o.getRepresentantes().size() > 1 ? " | VARIOS REPRESENTANTES (" + o.getRepresentantes().size() + ")" : ""));
        }
        Consola.println("Organizaciones con más de un representante: "
                + servicio.organizacionesConMasDeUnRepresentante().size());
    }

    private void sucursalesYEmpleados() {
        for (Sucursal s : ctx.banco().getSucursales()) {
            Consola.println(" - " + s + " | " + s.getDireccion());
        }
        Consola.println("Empleados y su sucursal:");
        for (Empleado e : ctx.banco().getEmpleados()) {
            Consola.println("   " + e.getNombre() + " -> "
                    + (e.getSucursal() == null ? "(sin sucursal)" : e.getSucursal().getNombre() + ", " + e.getSucursal().getDireccion()));
        }
    }

    private void directores() {
        List<Empleado> directores = servicio.directoresDeSucursal();
        if (directores.isEmpty()) {
            Consola.println("(no hay directores asignados)");
            return;
        }
        directores.forEach(d -> Consola.println(" - " + d.getNombre() + " dirige " + d.getSucursalQueDirige()));
    }

    private void conteos() {
        Consola.println("Total de cuentas:                    " + ctx.banco().getCuentas().size());
        Consola.println("Cuentas de ahorro:                   " + servicio.contarCuentas(TipoCuenta.AHORRO)
                + " (" + Consola.decimal(ctx.banco().porcentajeCuentaAhorro()) + " % del total)");
        Consola.println("Cuentas corrientes:                  " + servicio.contarCuentas(TipoCuenta.CORRIENTE));
        Consola.println("Corrientes de personas físicas:      "
                + servicio.cuentasPorTipoDeCliente(TipoCuenta.CORRIENTE, TipoCliente.PERSONA_FISICA).size());
        Consola.println("Ahorro de organizaciones:            "
                + servicio.cuentasPorTipoDeCliente(TipoCuenta.AHORRO, TipoCliente.ORGANIZACION).size());
        Consola.println("Corrientes de empresas:              "
                + servicio.cuentasDeEmpresas(TipoCuenta.CORRIENTE).size());
        Consola.println("Cuentas por cliente persona física:");
        servicio.clientesPersonaFisica().forEach(p ->
                Consola.println("   " + p.getNombre() + ": " + p.getCuentas().size()));
        Consola.println("Cuentas por sucursal (corrientes / ahorro / total):");
        for (Sucursal s : ctx.banco().getSucursales()) {
            long corrientes = servicio.cuentasDeSucursal(s.getIdSucursal(), TipoCuenta.CORRIENTE).size();
            long ahorro = servicio.cuentasDeSucursal(s.getIdSucursal(), TipoCuenta.AHORRO).size();
            Consola.println("   " + s.getIdSucursal() + " " + s.getNombre() + ": "
                    + corrientes + " / " + ahorro + " / " + (corrientes + ahorro));
        }
        Consola.println("Empleados de cada organización:");
        servicio.organizaciones().forEach(o ->
                Consola.println("   " + o.getNombre() + ": " + o.getCantidadEmpleados()));
    }

    private void saldosMedios() {
        Consola.println("Saldo medio de las cuentas de ahorro: "
                + Consola.dinero(servicio.saldoMedioDeCuentasDeTipo(TipoCuenta.AHORRO)));
        double limite = Consola.leerDecimal("Valor de saldo actual (para cuentas con saldo inferior)", 0);
        Consola.println("Saldo medio de cuentas con saldo actual < " + Consola.dinero(limite) + ": "
                + Consola.dinero(servicio.saldoMedioConSaldoActualInferiorA(limite)));
        String ciudad = Consola.leerTexto("Ciudad");
        Consola.println("Saldo medio de las cuentas abiertas en " + ciudad + ": "
                + Consola.dinero(servicio.saldoMedioEnCiudad(ciudad)));
    }

    private void porFecha() {
        TipoCuenta tipo = leerFiltroTipo();
        int modo = Consola.leerEntero("1 = antes de, 2 = después de, 3 = entre fechas", 1, 3);
        List<Cuenta> resultado;
        if (modo == 1) {
            resultado = servicio.cuentasAbiertasAntesDe(Consola.leerFecha("Fecha"), tipo);
        } else if (modo == 2) {
            resultado = servicio.cuentasAbiertasDespuesDe(Consola.leerFecha("Fecha"), tipo);
        } else {
            LocalDate inicio = Consola.leerFecha("Desde");
            LocalDate fin = Consola.leerFecha("Hasta");
            resultado = servicio.cuentasAbiertasEntre(inicio, fin, tipo);
        }
        Presentacion.listarCuentas(resultado);
    }

    private void porSucursal() {
        Sucursal sucursal = Consola.elegir("Sucursal", ctx.banco().getSucursales(), Sucursal::toString);
        TipoCuenta tipo = leerFiltroTipo();
        Presentacion.listarCuentas(servicio.cuentasDeSucursal(sucursal.getIdSucursal(), tipo));
        Consola.println("Clientes asociados a la sucursal:");
        List<Cliente> clientes = servicio.clientesDeSucursal(sucursal.getIdSucursal());
        clientes.forEach(c -> Consola.println("   " + c.getNombre() + " | " + c.getDireccion()));
    }

    private void porCliente() {
        String codigo = Consola.leerTexto("Código del cliente");
        TipoCuenta tipo = leerFiltroTipo();
        Presentacion.listarCuentas(servicio.cuentasDeCliente(codigo, tipo));
    }

    private void porSaldo() {
        double valor = Consola.leerDecimal("Valor", 0);
        TipoCuenta tipo = leerFiltroTipo();
        List<Cuenta> mayoresActual = servicio.cuentasConSaldoActualMayorA(valor, tipo);
        Consola.println("Cuentas con saldo actual > " + Consola.dinero(valor) + ": " + mayoresActual.size());
        Presentacion.listarCuentas(mayoresActual);
        Consola.println("Saldo actual de las cuentas con saldo medio > " + Consola.dinero(valor) + ":");
        servicio.cuentasConSaldoMedioMayorA(valor).forEach(c -> Consola.println(" - " + c.getCcc()
                + " saldo actual " + Consola.dinero(c.getSaldoActual())));
    }

    private void compararSaldos() {
        TipoCuenta tipo = leerFiltroTipo();
        int modo = Consola.leerEntero("1 = saldo medio > actual, 2 = saldo medio < actual, 3 = iguales", 1, 3);
        int signo = modo == 1 ? 1 : (modo == 2 ? -1 : 0);
        Presentacion.listarCuentas(servicio.cuentasComparandoSaldos(tipo, signo));
    }

    private void porAmortizacion() {
        TipoAmortizacion tipo = Consola.elegir("Tipo de amortización", ctx.tiposAmortizacion(), TipoAmortizacion::toString);
        List<CuentaAhorro> cuentas = servicio.cuentasAhorroConAmortizacion(tipo.getCodigo());
        Presentacion.listarCuentas(cuentas);
        cuentas.forEach(c -> Consola.println("   " + c.getCcc() + " -> amortización " + c.getTipoAmortizacion().getCodigo()
                + " | saldo actual " + Consola.dinero(c.getSaldoActual())));
    }

    private void clientesConCuentas() {
        TipoCuenta tipo = Consola.leerEnum("Tipo de cuenta", TipoCuenta.class);
        List<Cliente> clientes = servicio.clientesConCuentasDeTipo(tipo);
        if (clientes.isEmpty()) {
            Consola.println("(sin resultados)");
            return;
        }
        clientes.forEach(c -> Consola.println(" - " + c.getCodigoIdentificacion() + " | " + c.getNombre()));
    }

    private void empresasGrandes() {
        int min = Consola.leerEnteroPorDefecto("Mínimo de empleados", 500);
        Presentacion.listarCuentas(servicio.cuentasDeEmpresasConMasDe(min));
    }

    /** Pide el filtro de tipo de cuenta; devuelve {@code null} para "todas". */
    private TipoCuenta leerFiltroTipo() {
        int op = Consola.leerEntero("Filtrar por tipo (0 = todas, 1 = corriente, 2 = ahorro)", 0, 2);
        return op == 0 ? null : (op == 1 ? TipoCuenta.CORRIENTE : TipoCuenta.AHORRO);
    }
}
