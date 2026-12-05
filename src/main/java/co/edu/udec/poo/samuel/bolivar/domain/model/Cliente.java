package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cliente del banco (clase abstracta). Puede ser {@link PersonaFisica} u {@link Organizacion}.
 * Un cliente tiene 1..* cuentas y cada cuenta pertenece a un único cliente.
 */
public abstract class Cliente {

    private final String codigoIdentificacion;
    private String nombre;
    private String direccion;
    private final List<Cuenta> cuentas = new ArrayList<>();
    private final List<SolicitudApertura> solicitudes = new ArrayList<>();

    protected Cliente(String codigoIdentificacion, String nombre, String direccion) {
        this.codigoIdentificacion = Validar.texto(codigoIdentificacion, "código de identificación");
        this.nombre = Validar.texto(nombre, "nombre");
        this.direccion = Validar.texto(direccion, "dirección");
    }

    /** Valida nombre, dirección, código y tipo de cliente. */
    public boolean validarDatos() {
        return Validar.hayTexto(codigoIdentificacion)
                && Validar.hayTexto(nombre)
                && Validar.hayTexto(direccion)
                && getTipoCliente() != null;
    }

    /** Crea una solicitud de apertura de cuenta con fecha de hoy. */
    public SolicitudApertura solicitarApertura(TipoCuenta tipoCuenta, double montoDeposito,
                                               Sucursal sucursal, Empleado empleadoQueAtiende) {
        return solicitarApertura(tipoCuenta, montoDeposito, sucursal, empleadoQueAtiende, LocalDate.now());
    }

    /** Crea una solicitud de apertura de cuenta con una fecha dada. */
    public SolicitudApertura solicitarApertura(TipoCuenta tipoCuenta, double montoDeposito,
                                               Sucursal sucursal, Empleado empleadoQueAtiende,
                                               LocalDate fecha) {
        return new SolicitudApertura(this, tipoCuenta, montoDeposito, sucursal, empleadoQueAtiende, fecha);
    }

    public abstract TipoCliente getTipoCliente();

    public String getCodigoIdentificacion() {
        return codigoIdentificacion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validar.texto(nombre, "nombre");
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = Validar.texto(direccion, "dirección");
    }

    public List<Cuenta> getCuentas() {
        return Collections.unmodifiableList(cuentas);
    }

    public List<SolicitudApertura> getSolicitudes() {
        return Collections.unmodifiableList(solicitudes);
    }

    public boolean tieneCuentas() {
        return !cuentas.isEmpty();
    }

    void agregarCuenta(Cuenta cuenta) {
        cuentas.add(cuenta);
    }

    void agregarSolicitud(SolicitudApertura solicitud) {
        solicitudes.add(solicitud);
    }

    @Override
    public String toString() {
        return codigoIdentificacion + " - " + nombre;
    }
}
