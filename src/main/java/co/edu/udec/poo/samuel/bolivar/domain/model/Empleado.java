package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Empleado del banco, identificado por su DNI. Puede no estar adscrito a ninguna
 * sucursal, puede dirigir una sucursal, puede ser también cliente (persona física)
 * y puede tener un usuario del sistema.
 */
public class Empleado {

    private final String dni;
    private String nombre;
    private final LocalDate fechaNacimiento;
    private final Sexo sexo;

    private Sucursal sucursal;
    private Sucursal sucursalQueDirige;
    private PersonaFisica personaFisica;
    private Usuario usuario;
    private final List<SolicitudApertura> solicitudesAtendidas = new ArrayList<>();

    public Empleado(String dni, String nombre, LocalDate fechaNacimiento, Sexo sexo) {
        this.dni = Validar.texto(dni, "DNI");
        this.nombre = Validar.texto(nombre, "nombre");
        this.fechaNacimiento = Validar.noNulo(fechaNacimiento, "fecha de nacimiento");
        if (fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
        this.sexo = Validar.noNulo(sexo, "sexo");
    }

    public boolean esDirector() {
        return sucursalQueDirige != null;
    }

    /** Asigna (o reasigna) el empleado a una sucursal. */
    public void asignarASucursal(Sucursal nueva) {
        Validar.noNulo(nueva, "sucursal");
        if (nueva == sucursal) {
            return;
        }
        if (sucursalQueDirige != null) {
            throw new IllegalArgumentException("El empleado dirige la sucursal "
                    + sucursalQueDirige.getIdSucursal() + "; reasigne primero la dirección.");
        }
        if (sucursal != null) {
            sucursal.quitarEmpleado(this);
        }
        sucursal = nueva;
        nueva.agregarEmpleado(this);
    }

    /** Deja al empleado sin sucursal asignada. */
    public void desasignarSucursal() {
        if (sucursalQueDirige != null) {
            throw new IllegalArgumentException("El empleado dirige una sucursal; reasigne primero la dirección.");
        }
        if (sucursal != null) {
            sucursal.quitarEmpleado(this);
            sucursal = null;
        }
    }

    /** Vincula al empleado con su registro como cliente persona física (0..1 a 0..1). */
    public void vincularPersonaFisica(PersonaFisica persona) {
        Validar.noNulo(persona, "persona física");
        if (personaFisica != null && personaFisica != persona) {
            throw new IllegalArgumentException("El empleado ya está vinculado a otra persona física.");
        }
        if (persona.getEmpleado() != null && persona.getEmpleado() != this) {
            throw new IllegalArgumentException("La persona física ya está vinculada a otro empleado.");
        }
        personaFisica = persona;
        persona.setEmpleado(this);
    }

    /** Crea el usuario del sistema del empleado (máximo uno). */
    public Usuario crearUsuario(String login, String claveEnClaro) {
        if (usuario != null) {
            throw new IllegalArgumentException("El empleado ya tiene un usuario.");
        }
        usuario = new Usuario(login, claveEnClaro, this);
        return usuario;
    }

    public String getDni() {
        return dni;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validar.texto(nombre, "nombre");
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public Sucursal getSucursal() {
        return sucursal;
    }

    public Sucursal getSucursalQueDirige() {
        return sucursalQueDirige;
    }

    public PersonaFisica getPersonaFisica() {
        return personaFisica;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public List<SolicitudApertura> getSolicitudesAtendidas() {
        return Collections.unmodifiableList(solicitudesAtendidas);
    }

    void setSucursalQueDirige(Sucursal sucursal) {
        this.sucursalQueDirige = sucursal;
    }

    void agregarSolicitudAtendida(SolicitudApertura solicitud) {
        solicitudesAtendidas.add(solicitud);
    }

    @Override
    public String toString() {
        return dni + " - " + nombre;
    }
}
