package co.edu.udec.poo.samuel.bolivar.ui;

import co.edu.udec.poo.samuel.bolivar.domain.model.Empleado;
import co.edu.udec.poo.samuel.bolivar.domain.model.PersonaFisica;
import co.edu.udec.poo.samuel.bolivar.domain.model.Sexo;
import co.edu.udec.poo.samuel.bolivar.domain.model.Sucursal;

import java.util.List;

/** Gestión de empleados del banco. */
final class MenuEmpleados extends MenuBase {

    MenuEmpleados(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected String titulo() {
        return "Gestión de empleados";
    }

    @Override
    protected String[] opciones() {
        return new String[]{
                "Registrar empleado",
                "Listar empleados",
                "Ver detalle de un empleado",
                "Asignar empleado a una sucursal",
                "Quitar empleado de su sucursal",
                "Vincular empleado con un cliente persona física"
        };
    }

    @Override
    protected void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> registrar();
            case 2 -> listar();
            case 3 -> detalle();
            case 4 -> asignar();
            case 5 -> quitar();
            case 6 -> vincular();
            default -> throw new IllegalStateException("Opción no válida.");
        }
    }

    private void registrar() {
        Empleado empleado = new Empleado(
                Consola.leerTexto("DNI"),
                Consola.leerTexto("Nombre"),
                Consola.leerFecha("Fecha de nacimiento"),
                Consola.leerEnum("Sexo", Sexo.class));
        ctx.banco().contratarEmpleado(empleado);
        if (!ctx.banco().getSucursales().isEmpty() && Consola.confirmar("¿Asignarlo ahora a una sucursal?")) {
            empleado.asignarASucursal(Consola.elegir("Sucursal", ctx.banco().getSucursales(), Sucursal::toString));
        }
        Consola.println("Empleado registrado: " + empleado);
    }

    private void listar() {
        List<Empleado> empleados = ctx.banco().getEmpleados();
        if (empleados.isEmpty()) {
            Consola.println("(no hay empleados registrados)");
            return;
        }
        for (Empleado e : empleados) {
            Consola.println(" - " + e + " | sucursal: "
                    + (e.getSucursal() == null ? "(ninguna)" : e.getSucursal().getIdSucursal())
                    + (e.esDirector() ? " | DIRECTOR" : ""));
        }
    }

    private void detalle() {
        Presentacion.detalleEmpleado(elegirEmpleado());
    }

    private void asignar() {
        Empleado empleado = elegirEmpleado();
        Sucursal sucursal = Consola.elegir("Sucursal", ctx.banco().getSucursales(), Sucursal::toString);
        empleado.asignarASucursal(sucursal);
        Consola.println(empleado + " asignado a " + sucursal + ".");
    }

    private void quitar() {
        Empleado empleado = elegirEmpleado();
        empleado.desasignarSucursal();
        Consola.println(empleado + " quedó sin sucursal.");
    }

    private void vincular() {
        Empleado empleado = Consola.elegir("Empleado",
                ctx.banco().getEmpleados().stream().filter(e -> e.getPersonaFisica() == null).toList(),
                Empleado::toString);
        List<PersonaFisica> candidatas = ctx.consultas().clientesPersonaFisica().stream()
                .filter(p -> p.getEmpleado() == null).toList();
        PersonaFisica persona = Consola.elegir("Cliente persona física", candidatas, PersonaFisica::toString);
        empleado.vincularPersonaFisica(persona);
        Consola.println("Vinculados: " + empleado + " <-> " + persona);
    }

    private Empleado elegirEmpleado() {
        return Consola.elegir("Empleado", ctx.banco().getEmpleados(), Empleado::toString);
    }
}
