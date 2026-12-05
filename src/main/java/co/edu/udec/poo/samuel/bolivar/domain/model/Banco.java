package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Banco. Compone sus sucursales (composición), y agrega empleados y clientes
 * (agregación). Está sujeto a auditorías.
 */
public class Banco {

    private final String idBanco;
    private String nombre;
    private final List<Sucursal> sucursales = new ArrayList<>();
    private final List<Empleado> empleados = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Auditoria> auditorias = new ArrayList<>();

    public Banco(String idBanco, String nombre) {
        this.idBanco = Validar.texto(idBanco, "idBanco");
        this.nombre = Validar.texto(nombre, "nombre");
    }

    // ---- Composición: sucursales ------------------------------------------------------

    /** Crea una sucursal que pertenece a este banco (composición). */
    public Sucursal crearSucursal(String idSucursal, String nombre, String direccion,
                                  String codigoPostal, String ciudad) {
        if (buscarSucursal(idSucursal).isPresent()) {
            throw new IllegalArgumentException("Ya existe una sucursal con el número " + idSucursal + ".");
        }
        Sucursal sucursal = new Sucursal(this, idSucursal, nombre, direccion, codigoPostal, ciudad);
        sucursales.add(sucursal);
        return sucursal;
    }

    // ---- Agregación: empleados y clientes ---------------------------------------------

    public void contratarEmpleado(Empleado empleado) {
        Validar.noNulo(empleado, "empleado");
        if (buscarEmpleado(empleado.getDni()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un empleado con DNI " + empleado.getDni() + ".");
        }
        empleados.add(empleado);
    }

    public void registrarCliente(Cliente cliente) {
        Validar.noNulo(cliente, "cliente");
        if (!cliente.validarDatos()) {
            throw new IllegalArgumentException("Los datos del cliente no son válidos"
                    + " (una organización necesita al menos un representante).");
        }
        if (buscarCliente(cliente.getCodigoIdentificacion()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un cliente con el código "
                    + cliente.getCodigoIdentificacion() + ".");
        }
        clientes.add(cliente);
    }

    // ---- Auditorías -------------------------------------------------------------------

    public Auditoria registrarAuditoria(LocalDate fecha, TipoAuditoria tipo, String auditor, String hallazgo) {
        Auditoria auditoria = new Auditoria(this, fecha, tipo, auditor, hallazgo);
        auditorias.add(auditoria);
        return auditoria;
    }

    // ---- Búsquedas --------------------------------------------------------------------

    public Optional<Sucursal> buscarSucursal(String idSucursal) {
        return sucursales.stream().filter(s -> s.getIdSucursal().equalsIgnoreCase(idSucursal.trim())).findFirst();
    }

    public Optional<Cliente> buscarCliente(String codigo) {
        return clientes.stream()
                .filter(c -> c.getCodigoIdentificacion().equalsIgnoreCase(codigo.trim())).findFirst();
    }

    public Optional<Empleado> buscarEmpleado(String dni) {
        return empleados.stream().filter(e -> e.getDni().equalsIgnoreCase(dni.trim())).findFirst();
    }

    public Optional<Cuenta> buscarCuenta(String ccc) {
        return getCuentas().stream().filter(c -> c.getCcc().toString().equalsIgnoreCase(ccc.trim())).findFirst();
    }

    // ---- Vistas derivadas -------------------------------------------------------------

    public List<Cuenta> getCuentas() {
        return sucursales.stream().flatMap(s -> s.getCuentas().stream()).toList();
    }

    public List<SolicitudApertura> getSolicitudes() {
        return sucursales.stream().flatMap(s -> s.getSolicitudes().stream()).toList();
    }

    public List<Usuario> getUsuarios() {
        return empleados.stream().map(Empleado::getUsuario).filter(u -> u != null).toList();
    }

    /** Porcentaje (0-100) de cuentas del banco que son de ahorro. */
    public double porcentajeCuentaAhorro() {
        List<Cuenta> todas = getCuentas();
        if (todas.isEmpty()) {
            return 0;
        }
        long ahorro = todas.stream().filter(c -> c instanceof CuentaAhorro).count();
        return ahorro * 100.0 / todas.size();
    }

    public String getIdBanco() {
        return idBanco;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validar.texto(nombre, "nombre");
    }

    public List<Sucursal> getSucursales() {
        return Collections.unmodifiableList(sucursales);
    }

    public List<Empleado> getEmpleados() {
        return Collections.unmodifiableList(empleados);
    }

    public List<Cliente> getClientes() {
        return Collections.unmodifiableList(clientes);
    }

    public List<Auditoria> getAuditorias() {
        return Collections.unmodifiableList(auditorias);
    }

    @Override
    public String toString() {
        return idBanco + " - " + nombre;
    }
}
