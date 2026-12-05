package co.edu.udec.poo.samuel.bolivar.ui;

import co.edu.udec.poo.samuel.bolivar.domain.model.Empleado;
import co.edu.udec.poo.samuel.bolivar.domain.model.InformeSucursal;
import co.edu.udec.poo.samuel.bolivar.domain.model.Sucursal;

import java.time.LocalDate;
import java.util.List;

/** Gestión de sucursales: alta, director e informes de desempeño. */
final class MenuSucursales extends MenuBase {

    MenuSucursales(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected String titulo() {
        return "Gestión de sucursales";
    }

    @Override
    protected String[] opciones() {
        return new String[]{
                "Crear sucursal",
                "Listar sucursales",
                "Ver detalle de una sucursal",
                "Asignar director",
                "Generar informe de desempeño",
                "Ver informes generados"
        };
    }

    @Override
    protected void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> crear();
            case 2 -> listar();
            case 3 -> Presentacion.detalleSucursal(elegir());
            case 4 -> asignarDirector();
            case 5 -> generarInforme();
            case 6 -> verInformes();
            default -> throw new IllegalStateException("Opción no válida.");
        }
    }

    private void crear() {
        Sucursal s = ctx.banco().crearSucursal(
                Consola.leerTexto("Número de sucursal"),
                Consola.leerTexto("Nombre"),
                Consola.leerTexto("Dirección"),
                Consola.leerTexto("Código postal"),
                Consola.leerTexto("Ciudad"));
        Consola.println("Sucursal creada: " + s);
    }

    private void listar() {
        List<Sucursal> sucursales = ctx.banco().getSucursales();
        if (sucursales.isEmpty()) {
            Consola.println("(no hay sucursales)");
            return;
        }
        for (Sucursal s : sucursales) {
            Consola.println(" - " + s + " | " + s.getDireccion() + " | CP " + s.getCodigoPostal()
                    + " | director: " + (s.getDirector() == null ? "(sin asignar)" : s.getDirector().getNombre()));
        }
    }

    private void asignarDirector() {
        Sucursal sucursal = elegir();
        List<Empleado> candidatos = ctx.banco().getEmpleados().stream()
                .filter(e -> !e.esDirector())
                .filter(e -> e.getSucursal() == null || e.getSucursal() == sucursal)
                .toList();
        Empleado director = Consola.elegir("Empleado que será director", candidatos, Empleado::toString);
        sucursal.asignarDirector(director);
        Consola.println(director.getNombre() + " es ahora director de " + sucursal + ".");
    }

    private void generarInforme() {
        Sucursal sucursal = elegir();
        LocalDate inicio = Consola.leerFecha("Inicio del periodo");
        LocalDate fin = Consola.leerFecha("Fin del periodo");
        Presentacion.detalleInforme(sucursal.generarInforme(inicio, fin));
    }

    private void verInformes() {
        Sucursal sucursal = elegir();
        if (sucursal.getInformes().isEmpty()) {
            Consola.println("(la sucursal no tiene informes generados)");
            return;
        }
        for (InformeSucursal i : sucursal.getInformes()) {
            Consola.println("----");
            Presentacion.detalleInforme(i);
        }
    }

    private Sucursal elegir() {
        return Consola.elegir("Sucursal", ctx.banco().getSucursales(), Sucursal::toString);
    }
}
