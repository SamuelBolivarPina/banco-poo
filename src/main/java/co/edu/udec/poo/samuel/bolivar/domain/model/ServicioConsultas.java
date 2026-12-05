package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;

/**
 * Clase de control (&lt;&lt;control&gt;&gt;) con las consultas de negocio sobre el {@link Banco}.
 * Incluye las cuatro consultas del diagrama y las consultas derivadas que pide el enunciado.
 */
public class ServicioConsultas {

    private final Banco banco;

    public ServicioConsultas(Banco banco) {
        this.banco = Validar.noNulo(banco, "banco");
    }

    // =====================================================================================
    // Las cuatro consultas del diagrama
    // =====================================================================================

    /** Saldo medio de las cuentas de las empresas con más de {@code minEmpleados} empleados. */
    public double saldoMedioEmpresas(int minEmpleados) {
        return promedioSaldoMedio(cuentasDeEmpresasConMasDe(minEmpleados));
    }

    /** Número de directores de sucursal que tienen (como clientes) una cuenta de ahorro. */
    public int directoresAhorro() {
        return (int) banco.getEmpleados().stream()
                .filter(Empleado::esDirector)
                .filter(e -> e.getPersonaFisica() != null
                        && e.getPersonaFisica().getCuentas().stream().anyMatch(c -> c instanceof CuentaAhorro))
                .count();
    }

    /** Número de titulares de cuentas corrientes que son empleados del banco. */
    public int titularesCorrienteEmpleado() {
        return (int) banco.getClientes().stream()
                .filter(c -> c instanceof PersonaFisica)
                .map(c -> (PersonaFisica) c)
                .filter(PersonaFisica::esEmpleadoDelBanco)
                .filter(p -> p.getCuentas().stream().anyMatch(c -> c instanceof CuentaCorriente))
                .count();
    }

    /** Antigüedad media (en días) de las cuentas con saldo actual mayor a {@code saldoMinimo}. */
    public double antiguedadMedia(double saldoMinimo) {
        return cuentas(c -> c.getSaldoActual() > saldoMinimo).stream()
                .mapToInt(Cuenta::calcularAntiguedad)
                .average()
                .orElse(0);
    }

    // =====================================================================================
    // Consultas generales sobre cuentas
    // =====================================================================================

    /** Cuentas del banco que cumplen el filtro. */
    public List<Cuenta> cuentas(Predicate<Cuenta> filtro) {
        return banco.getCuentas().stream().filter(filtro).toList();
    }

    public List<Cuenta> cuentasDeTipo(TipoCuenta tipo) {
        return cuentas(deTipo(tipo));
    }

    public long contarCuentas(TipoCuenta tipo) {
        return cuentasDeTipo(tipo).size();
    }

    public double saldoMedioDeCuentasDeTipo(TipoCuenta tipo) {
        return promedioSaldoMedio(cuentasDeTipo(tipo));
    }

    public double saldoMedioConSaldoActualInferiorA(double valor) {
        return promedioSaldoMedio(cuentas(c -> c.getSaldoActual() < valor));
    }

    public double saldoMedioEnCiudad(String ciudad) {
        return promedioSaldoMedio(cuentasEnCiudad(ciudad));
    }

    public List<Cuenta> cuentasEnCiudad(String ciudad) {
        return cuentas(c -> c.getSucursal().getCiudad().equalsIgnoreCase(ciudad.trim()));
    }

    public List<Cuenta> cuentasAbiertasAntesDe(LocalDate fecha, TipoCuenta tipo) {
        return cuentas(deTipo(tipo).and(c -> c.getFechaApertura().isBefore(fecha)));
    }

    public List<Cuenta> cuentasAbiertasDespuesDe(LocalDate fecha, TipoCuenta tipo) {
        return cuentas(deTipo(tipo).and(c -> c.getFechaApertura().isAfter(fecha)));
    }

    /** Cuentas abiertas en el periodo [inicio, fin] (ambos inclusive). */
    public List<Cuenta> cuentasAbiertasEntre(LocalDate inicio, LocalDate fin, TipoCuenta tipo) {
        return cuentas(deTipo(tipo).and(c -> !c.getFechaApertura().isBefore(inicio)
                && !c.getFechaApertura().isAfter(fin)));
    }

    public List<Cuenta> cuentasDeSucursal(String idSucursal, TipoCuenta tipo) {
        return cuentas(deTipo(tipo).and(c -> c.getSucursal().getIdSucursal().equalsIgnoreCase(idSucursal.trim())));
    }

    public List<Cuenta> cuentasDeCliente(String codigoCliente, TipoCuenta tipo) {
        return cuentas(deTipo(tipo).and(c -> c.getCliente().getCodigoIdentificacion()
                .equalsIgnoreCase(codigoCliente.trim())));
    }

    public List<Cuenta> cuentasConSaldoActualMayorA(double valor, TipoCuenta tipo) {
        return cuentas(deTipo(tipo).and(c -> c.getSaldoActual() > valor));
    }

    public List<Cuenta> cuentasConSaldoMedioMayorA(double valor) {
        return cuentas(c -> c.getSaldoMedio() > valor);
    }

    /**
     * Compara el saldo medio con el saldo actual. {@code signo} = 1: saldo medio mayor que el
     * actual; -1: menor; 0: igual. {@code tipo} nulo = todas las cuentas.
     */
    public List<Cuenta> cuentasComparandoSaldos(TipoCuenta tipo, int signo) {
        return cuentas(deTipo(tipo).and(c -> Integer.signum(Double.compare(c.getSaldoMedio(), c.getSaldoActual()))
                == Integer.signum(signo)));
    }

    public List<CuentaAhorro> cuentasAhorroConAmortizacion(String codigoAmortizacion) {
        return banco.getCuentas().stream()
                .filter(c -> c instanceof CuentaAhorro)
                .map(c -> (CuentaAhorro) c)
                .filter(c -> c.getTipoAmortizacion().getCodigo().equalsIgnoreCase(codigoAmortizacion.trim()))
                .toList();
    }

    public List<Cuenta> cuentasDeEmpresasConMasDe(int minEmpleados) {
        return cuentas(c -> c.getCliente() instanceof Organizacion o
                && o.esEmpresa()
                && o.getCantidadEmpleados() > minEmpleados);
    }

    /** Cuentas del tipo indicado cuyo titular es una persona física u organización. */
    public List<Cuenta> cuentasPorTipoDeCliente(TipoCuenta tipoCuenta, TipoCliente tipoCliente) {
        return cuentas(deTipo(tipoCuenta).and(c -> c.getCliente().getTipoCliente() == tipoCliente));
    }

    /** Cuentas del tipo indicado cuyo titular es una organización de tipo empresa. */
    public List<Cuenta> cuentasDeEmpresas(TipoCuenta tipoCuenta) {
        return cuentas(deTipo(tipoCuenta).and(c -> c.getCliente() instanceof Organizacion o && o.esEmpresa()));
    }

    // =====================================================================================
    // Consultas sobre clientes, organizaciones, sucursales y empleados
    // =====================================================================================

    public List<PersonaFisica> clientesPersonaFisica() {
        return banco.getClientes().stream()
                .filter(c -> c instanceof PersonaFisica)
                .map(c -> (PersonaFisica) c)
                .toList();
    }

    public List<Organizacion> organizaciones() {
        return banco.getClientes().stream()
                .filter(c -> c instanceof Organizacion)
                .map(c -> (Organizacion) c)
                .toList();
    }

    public List<Organizacion> organizacionesConMasDeUnRepresentante() {
        return organizaciones().stream().filter(o -> o.getRepresentantes().size() > 1).toList();
    }

    /** Clientes con al menos una cuenta del tipo indicado. */
    public List<Cliente> clientesConCuentasDeTipo(TipoCuenta tipo) {
        return banco.getClientes().stream()
                .filter(c -> c.getCuentas().stream().anyMatch(deTipo(tipo)))
                .toList();
    }

    public List<Cliente> clientesDeSucursal(String idSucursal) {
        return banco.buscarSucursal(idSucursal)
                .map(Sucursal::getClientes)
                .orElseThrow(() -> new IllegalArgumentException("No existe la sucursal " + idSucursal + "."));
    }

    public List<Empleado> directoresDeSucursal() {
        return banco.getEmpleados().stream().filter(Empleado::esDirector).toList();
    }

    // =====================================================================================
    // Utilidades
    // =====================================================================================

    private static Predicate<Cuenta> deTipo(TipoCuenta tipo) {
        return c -> tipo == null || c.getTipo() == tipo;
    }

    private static double promedioSaldoMedio(List<? extends Cuenta> cuentas) {
        return cuentas.stream().mapToDouble(Cuenta::getSaldoMedio).average().orElse(0);
    }
}
