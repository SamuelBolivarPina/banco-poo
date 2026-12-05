package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Sucursal del banco. Pertenece a un único {@link Banco} (composición), tiene un
 * director, empleados asignados, cuentas abiertas, solicitudes recibidas e informes.
 */
public class Sucursal {

    private final Banco banco;
    private final String idSucursal;
    private String nombre;
    private String direccion;
    private String codigoPostal;
    private String ciudad;
    private int contadorCuentas = 0;

    private Empleado director;
    private final List<Empleado> empleados = new ArrayList<>();
    private final List<Cuenta> cuentas = new ArrayList<>();
    private final List<SolicitudApertura> solicitudes = new ArrayList<>();
    private final List<InformeSucursal> informes = new ArrayList<>();

    Sucursal(Banco banco, String idSucursal, String nombre, String direccion,
             String codigoPostal, String ciudad) {
        this.banco = Validar.noNulo(banco, "banco");
        this.idSucursal = Validar.texto(idSucursal, "número de sucursal");
        this.nombre = Validar.texto(nombre, "nombre");
        this.direccion = Validar.texto(direccion, "dirección");
        this.codigoPostal = Validar.texto(codigoPostal, "código postal");
        this.ciudad = Validar.texto(ciudad, "ciudad");
    }

    /** Genera el siguiente número de cuenta disponible dentro de la sucursal (10 dígitos). */
    public String generarNumeroCuenta() {
        contadorCuentas++;
        return String.format("%010d", contadorCuentas);
    }

    /**
     * Genera un informe de desempeño del periodo [inicio, fin]: cuentas abiertas en el
     * periodo, saldo medio de las cuentas existentes al cierre y beneficios generados
     * (suma de intereses calculados de las cuentas de ahorro existentes).
     */
    public InformeSucursal generarInforme(LocalDate inicio, LocalDate fin) {
        Validar.noNulo(inicio, "inicio");
        Validar.noNulo(fin, "fin");
        if (fin.isBefore(inicio)) {
            throw new IllegalArgumentException("La fecha final no puede ser anterior a la inicial.");
        }
        int abiertas = (int) cuentas.stream()
                .filter(c -> !c.getFechaApertura().isBefore(inicio) && !c.getFechaApertura().isAfter(fin))
                .count();
        List<Cuenta> existentes = cuentas.stream().filter(c -> !c.getFechaApertura().isAfter(fin)).toList();
        double saldoMedio = existentes.stream().mapToDouble(Cuenta::getSaldoMedio).average().orElse(0);
        double beneficios = existentes.stream()
                .filter(c -> c instanceof CuentaAhorro)
                .mapToDouble(c -> ((CuentaAhorro) c).calcularIntereses())
                .sum();
        InformeSucursal informe = new InformeSucursal(this, inicio, fin, abiertas, saldoMedio, beneficios);
        informes.add(informe);
        return informe;
    }

    /**
     * Asigna el director de la sucursal. El empleado debe trabajar en esta sucursal
     * (si no tiene sucursal, se le asigna esta) y no puede dirigir otra.
     */
    public void asignarDirector(Empleado nuevo) {
        Validar.noNulo(nuevo, "director");
        if (nuevo == director) {
            return;
        }
        if (nuevo.getSucursalQueDirige() != null) {
            throw new IllegalArgumentException("El empleado ya es director de la sucursal "
                    + nuevo.getSucursalQueDirige().getIdSucursal() + ".");
        }
        if (nuevo.getSucursal() == null) {
            nuevo.asignarASucursal(this);
        } else if (nuevo.getSucursal() != this) {
            throw new IllegalArgumentException("El empleado trabaja en otra sucursal ("
                    + nuevo.getSucursal().getIdSucursal() + ").");
        }
        if (director != null) {
            director.setSucursalQueDirige(null);
        }
        director = nuevo;
        nuevo.setSucursalQueDirige(this);
    }

    /** Clientes que tienen al menos una cuenta abierta en esta sucursal. */
    public List<Cliente> getClientes() {
        return cuentas.stream().map(Cuenta::getCliente).distinct().toList();
    }

    void agregarEmpleado(Empleado empleado) {
        empleados.add(empleado);
    }

    void quitarEmpleado(Empleado empleado) {
        empleados.remove(empleado);
    }

    void agregarCuenta(Cuenta cuenta) {
        cuentas.add(cuenta);
    }

    void agregarSolicitud(SolicitudApertura solicitud) {
        solicitudes.add(solicitud);
    }

    public Banco getBanco() {
        return banco;
    }

    public String getIdSucursal() {
        return idSucursal;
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

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = Validar.texto(codigoPostal, "código postal");
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = Validar.texto(ciudad, "ciudad");
    }

    public Empleado getDirector() {
        return director;
    }

    public List<Empleado> getEmpleados() {
        return Collections.unmodifiableList(empleados);
    }

    public List<Cuenta> getCuentas() {
        return Collections.unmodifiableList(cuentas);
    }

    public List<SolicitudApertura> getSolicitudes() {
        return Collections.unmodifiableList(solicitudes);
    }

    public List<InformeSucursal> getInformes() {
        return Collections.unmodifiableList(informes);
    }

    @Override
    public String toString() {
        return idSucursal + " - " + nombre + " (" + ciudad + ")";
    }
}
