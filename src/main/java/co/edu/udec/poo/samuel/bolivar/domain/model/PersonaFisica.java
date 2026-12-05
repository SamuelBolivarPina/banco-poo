package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.time.LocalDate;
import java.time.Period;

/**
 * Cliente persona física. Opcionalmente es también {@link Empleado} del banco (0..1).
 */
public class PersonaFisica extends Cliente {

    private final LocalDate fechaNacimiento;
    private final Sexo sexo;
    private Empleado empleado;

    public PersonaFisica(String codigoIdentificacion, String nombre, String direccion,
                         LocalDate fechaNacimiento, Sexo sexo) {
        super(codigoIdentificacion, nombre, direccion);
        this.fechaNacimiento = Validar.noNulo(fechaNacimiento, "fecha de nacimiento");
        if (fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
        this.sexo = Validar.noNulo(sexo, "sexo");
    }

    @Override
    public boolean validarDatos() {
        return super.validarDatos()
                && fechaNacimiento != null
                && !fechaNacimiento.isAfter(LocalDate.now())
                && sexo != null;
    }

    @Override
    public TipoCliente getTipoCliente() {
        return TipoCliente.PERSONA_FISICA;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public int getEdad() {
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public boolean esEmpleadoDelBanco() {
        return empleado != null;
    }

    void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }
}
