package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.time.LocalDate;

/**
 * Solicitud de apertura de una cuenta corriente o de ahorro. Se presenta en una
 * {@link Sucursal}, la atiende un {@link Empleado} y, al aprobarse, genera una {@link Cuenta}.
 * Se crea con {@link Cliente#solicitarApertura(TipoCuenta, double, Sucursal, Empleado)}.
 */
public class SolicitudApertura {

    private final LocalDate fecha;
    private final TipoCuenta tipoCuenta;
    private final double montoDeposito;
    private boolean identidadVerificada;
    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;
    private final String nombreSolicitante;
    private final String direccionSolicitante;
    private final TipoCliente tipoCliente;

    private final Cliente cliente;
    private final Sucursal sucursal;
    private final Empleado empleado;
    private Cuenta cuentaGenerada;

    SolicitudApertura(Cliente cliente, TipoCuenta tipoCuenta, double montoDeposito,
                      Sucursal sucursal, Empleado empleado, LocalDate fecha) {
        this.cliente = Validar.noNulo(cliente, "cliente");
        this.tipoCuenta = Validar.noNulo(tipoCuenta, "tipo de cuenta");
        this.montoDeposito = Validar.noNegativo(montoDeposito, "monto del depósito");
        this.sucursal = Validar.noNulo(sucursal, "sucursal");
        this.empleado = Validar.noNulo(empleado, "empleado que atiende");
        this.fecha = Validar.noNulo(fecha, "fecha");
        this.nombreSolicitante = cliente.getNombre();
        this.direccionSolicitante = cliente.getDireccion();
        this.tipoCliente = cliente.getTipoCliente();
        cliente.agregarSolicitud(this);
        sucursal.agregarSolicitud(this);
        empleado.agregarSolicitudAtendida(this);
    }

    /**
     * Verifica la identidad: los datos del cliente deben ser válidos y el cliente debe estar
     * registrado en el banco de la sucursal.
     */
    public boolean verificarIdentidad() {
        identidadVerificada = cliente != null
                && cliente.validarDatos()
                && sucursal.getBanco().getClientes().contains(cliente);
        return identidadVerificada;
    }

    /** Aprueba una solicitud de cuenta corriente con fecha de apertura de hoy. */
    public Cuenta aprobar() {
        return aprobar(null, LocalDate.now());
    }

    /** Aprueba la solicitud (obligatorio el tipo de amortización si es cuenta de ahorro). */
    public Cuenta aprobar(TipoAmortizacion tipoAmortizacion) {
        return aprobar(tipoAmortizacion, LocalDate.now());
    }

    /**
     * Aprueba la solicitud: verifica identidad, valida los requisitos de depósito,
     * genera el CCC (banco + sucursal + número) y crea la cuenta asociada al cliente.
     */
    public Cuenta aprobar(TipoAmortizacion tipoAmortizacion, LocalDate fechaApertura) {
        if (estado != EstadoSolicitud.PENDIENTE) {
            throw new IllegalStateException("La solicitud ya está " + estado + ".");
        }
        if (!verificarIdentidad()) {
            estado = EstadoSolicitud.RECHAZADA;
            throw new IllegalStateException(
                    "No se pudo verificar la identidad del cliente: la solicitud fue rechazada.");
        }
        LocalDate apertura = fechaApertura == null ? LocalDate.now() : fechaApertura;
        Cuenta cuenta;
        if (tipoCuenta == TipoCuenta.CORRIENTE) {
            if (montoDeposito < CuentaCorriente.DEPOSITO_MINIMO_DEFECTO) {
                throw new IllegalStateException("Las cuentas corrientes exigen un depósito inicial mínimo de "
                        + CuentaCorriente.DEPOSITO_MINIMO_DEFECTO + ".");
            }
            cuenta = new CuentaCorriente(nuevoCcc(), apertura, montoDeposito, cliente, sucursal,
                    CuentaCorriente.DEPOSITO_MINIMO_DEFECTO);
        } else {
            if (tipoAmortizacion == null) {
                throw new IllegalStateException("Las cuentas de ahorro requieren un tipo de amortización.");
            }
            cuenta = new CuentaAhorro(nuevoCcc(), apertura, montoDeposito, cliente, sucursal,
                    CuentaAhorro.SALDO_MINIMO_DEFECTO, tipoAmortizacion);
        }
        cliente.agregarCuenta(cuenta);
        sucursal.agregarCuenta(cuenta);
        cuenta.setSolicitudOrigen(this);
        cuentaGenerada = cuenta;
        estado = EstadoSolicitud.APROBADA;
        return cuenta;
    }

    public void rechazar() {
        if (estado != EstadoSolicitud.PENDIENTE) {
            throw new IllegalStateException("La solicitud ya está " + estado + ".");
        }
        estado = EstadoSolicitud.RECHAZADA;
    }

    private CCC nuevoCcc() {
        return new CCC(sucursal.getBanco().getIdBanco(), sucursal.getIdSucursal(), sucursal.generarNumeroCuenta());
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public TipoCuenta getTipoCuenta() {
        return tipoCuenta;
    }

    public double getMontoDeposito() {
        return montoDeposito;
    }

    public boolean isIdentidadVerificada() {
        return identidadVerificada;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public String getNombreSolicitante() {
        return nombreSolicitante;
    }

    public String getDireccionSolicitante() {
        return direccionSolicitante;
    }

    public TipoCliente getTipoCliente() {
        return tipoCliente;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Sucursal getSucursal() {
        return sucursal;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public Cuenta getCuentaGenerada() {
        return cuentaGenerada;
    }

    @Override
    public String toString() {
        return "[" + estado + "] " + fecha + " " + tipoCuenta + " $" + String.format("%.2f", montoDeposito)
                + " - " + nombreSolicitante + " - sucursal " + sucursal.getIdSucursal();
    }
}
