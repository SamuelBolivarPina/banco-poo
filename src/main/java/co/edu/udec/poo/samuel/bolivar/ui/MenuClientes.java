package co.edu.udec.poo.samuel.bolivar.ui;

import co.edu.udec.poo.samuel.bolivar.domain.model.Cliente;
import co.edu.udec.poo.samuel.bolivar.domain.model.Empleado;
import co.edu.udec.poo.samuel.bolivar.domain.model.Organizacion;
import co.edu.udec.poo.samuel.bolivar.domain.model.PersonaFisica;
import co.edu.udec.poo.samuel.bolivar.domain.model.Representante;
import co.edu.udec.poo.samuel.bolivar.domain.model.Sexo;
import co.edu.udec.poo.samuel.bolivar.domain.model.TipoOrganizacion;

import java.util.List;

/** Gestión de clientes: personas físicas y organizaciones (con sus representantes). */
final class MenuClientes extends MenuBase {

    MenuClientes(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected String titulo() {
        return "Gestión de clientes";
    }

    @Override
    protected String[] opciones() {
        return new String[]{
                "Registrar persona física",
                "Registrar organización",
                "Agregar representante a una organización",
                "Listar clientes",
                "Ver detalle de un cliente"
        };
    }

    @Override
    protected void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> registrarPersona();
            case 2 -> registrarOrganizacion();
            case 3 -> agregarRepresentante();
            case 4 -> listar();
            case 5 -> detalle();
            default -> throw new IllegalStateException("Opción no válida.");
        }
    }

    private void registrarPersona() {
        PersonaFisica persona = new PersonaFisica(
                Consola.leerTexto("Código de identificación"),
                Consola.leerTexto("Nombre"),
                Consola.leerTexto("Dirección"),
                Consola.leerFecha("Fecha de nacimiento"),
                Consola.leerEnum("Sexo", Sexo.class));
        ctx.banco().registrarCliente(persona);

        List<Empleado> libres = ctx.banco().getEmpleados().stream()
                .filter(e -> e.getPersonaFisica() == null).toList();
        if (!libres.isEmpty() && Consola.confirmar("¿Es empleado del banco?")) {
            Empleado empleado = Consola.elegir("Empleado", libres, Empleado::toString);
            empleado.vincularPersonaFisica(persona);
        }
        Consola.println("Persona física registrada: " + persona);
    }

    private void registrarOrganizacion() {
        Organizacion org = new Organizacion(
                Consola.leerTexto("Código de identificación"),
                Consola.leerTexto("Nombre"),
                Consola.leerTexto("Dirección"),
                Consola.leerEnum("Tipo de organización", TipoOrganizacion.class),
                Consola.leerEntero("Cantidad de empleados", 0, 10_000_000));
        Consola.println("Datos del representante principal:");
        org.agregarRepresentante(new Representante(
                Consola.leerTexto("Documento de identidad"),
                Consola.leerTexto("Nombre del representante"),
                true));
        ctx.banco().registrarCliente(org);
        Consola.println("Organización registrada: " + org);
    }

    private void agregarRepresentante() {
        List<Organizacion> organizaciones = ctx.consultas().organizaciones();
        Organizacion org = Consola.elegir("Organización", organizaciones, Organizacion::toString);
        boolean principal = org.getRepresentantes().isEmpty()
                || Consola.confirmar("¿Será el representante principal?");
        org.agregarRepresentante(new Representante(
                Consola.leerTexto("Documento de identidad"),
                Consola.leerTexto("Nombre del representante"),
                principal));
        Consola.println("Representante agregado. Total: " + org.getRepresentantes().size());
    }

    private void listar() {
        List<Cliente> clientes = ctx.banco().getClientes();
        if (clientes.isEmpty()) {
            Consola.println("(no hay clientes registrados)");
            return;
        }
        for (Cliente c : clientes) {
            Consola.println(" - [" + c.getTipoCliente() + "] " + c + " | " + c.getCuentas().size() + " cuenta(s)");
        }
    }

    private void detalle() {
        String codigo = Consola.leerTexto("Código del cliente");
        Cliente cliente = ctx.banco().buscarCliente(codigo)
                .orElseThrow(() -> new IllegalArgumentException("No existe el cliente " + codigo + "."));
        Presentacion.detalleCliente(cliente);
    }
}
