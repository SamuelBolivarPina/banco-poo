package co.edu.udec.poo.samuel.bolivar.ui;

import co.edu.udec.poo.samuel.bolivar.domain.model.Empleado;
import co.edu.udec.poo.samuel.bolivar.domain.model.Permiso;
import co.edu.udec.poo.samuel.bolivar.domain.model.Rol;
import co.edu.udec.poo.samuel.bolivar.domain.model.Usuario;

import java.util.List;

/** Seguridad: permisos, roles y usuarios del sistema. */
final class MenuSeguridad extends MenuBase {

    MenuSeguridad(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected String titulo() {
        return "Seguridad y privacidad (usuarios, roles, permisos)";
    }

    @Override
    protected String[] opciones() {
        return new String[]{
                "Crear permiso",
                "Crear rol",
                "Agregar permiso a un rol",
                "Crear usuario para un empleado",
                "Asignar rol a un usuario",
                "Listar permisos, roles y usuarios",
                "Probar autenticación y permisos de un usuario"
        };
    }

    @Override
    protected void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> crearPermiso();
            case 2 -> crearRol();
            case 3 -> agregarPermisoARol();
            case 4 -> crearUsuario();
            case 5 -> asignarRol();
            case 6 -> listar();
            case 7 -> probar();
            default -> throw new IllegalStateException("Opción no válida.");
        }
    }

    private void crearPermiso() {
        Permiso permiso = new Permiso(Consola.leerTexto("Recurso (ej. cuentas)"),
                Consola.leerTexto("Acción (ej. consultar)"));
        ctx.agregarPermiso(permiso);
        Consola.println("Permiso creado: " + permiso);
    }

    private void crearRol() {
        Rol rol = new Rol(Consola.leerTexto("Nombre del rol"));
        ctx.agregarRol(rol);
        Consola.println("Rol creado: " + rol + ". Agréguele permisos con la opción 3.");
    }

    private void agregarPermisoARol() {
        Rol rol = Consola.elegir("Rol", ctx.roles(), Rol::toString);
        Permiso permiso = Consola.elegir("Permiso", ctx.permisos(), Permiso::toString);
        rol.agregarPermiso(permiso);
        Consola.println("Rol actualizado: " + rol);
    }

    private void crearUsuario() {
        List<Empleado> sinUsuario = ctx.banco().getEmpleados().stream()
                .filter(e -> e.getUsuario() == null).toList();
        Empleado empleado = Consola.elegir("Empleado", sinUsuario, Empleado::toString);
        String login = Consola.leerTexto("Login");
        if (ctx.banco().getUsuarios().stream().anyMatch(u -> u.getLogin().equalsIgnoreCase(login))) {
            throw new IllegalArgumentException("Ya existe un usuario con login " + login + ".");
        }
        Usuario usuario = empleado.crearUsuario(login, Consola.leerTexto("Clave"));
        Consola.println("Usuario creado: " + usuario + ". Asígnele al menos un rol con la opción 5.");
    }

    private void asignarRol() {
        Usuario usuario = Consola.elegir("Usuario", ctx.banco().getUsuarios(), Usuario::toString);
        Rol rol = Consola.elegir("Rol", ctx.roles(), Rol::toString);
        usuario.agregarRol(rol);
        Consola.println("Roles de " + usuario.getLogin() + ": " + usuario.getRoles());
    }

    private void listar() {
        Consola.println("Permisos:");
        ctx.permisos().forEach(p -> Consola.println("  - " + p));
        Consola.println("Roles:");
        for (Rol r : ctx.roles()) {
            Consola.println("  - " + r + " -> " + r.getPermisos());
        }
        Consola.println("Usuarios:");
        for (Usuario u : ctx.banco().getUsuarios()) {
            Consola.println("  - " + u + " roles=" + u.getRoles().stream().map(Rol::getNombre).toList());
        }
    }

    private void probar() {
        Usuario usuario = Consola.elegir("Usuario", ctx.banco().getUsuarios(), Usuario::toString);
        boolean ok = usuario.autenticar(Consola.leerTexto("Clave"));
        Consola.println("Autenticación: " + (ok ? "CORRECTA" : "INCORRECTA"));
        if (ok && Consola.confirmar("¿Probar un permiso?")) {
            String recurso = Consola.leerTexto("Recurso");
            String accion = Consola.leerTexto("Acción");
            Consola.println("¿Tiene permiso " + recurso + ":" + accion + "? "
                    + (usuario.tienePermiso(recurso, accion) ? "SÍ" : "NO"));
        }
    }
}
