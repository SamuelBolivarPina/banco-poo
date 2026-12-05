package co.edu.udec.poo.samuel.bolivar.ui;

/**
 * Esqueleto común de los menús: muestra las opciones, lee la elección y la despacha.
 * Los errores de validación del dominio se muestran sin cerrar la aplicación.
 */
abstract class MenuBase {

    protected final Contexto ctx;

    protected MenuBase(Contexto ctx) {
        this.ctx = ctx;
    }

    protected abstract String titulo();

    protected abstract String[] opciones();

    protected abstract void ejecutarOpcion(int opcion);

    protected String textoSalida() {
        return "Volver";
    }

    public final void ejecutar() {
        String[] opciones = opciones();
        while (true) {
            Consola.titulo(titulo());
            for (int i = 0; i < opciones.length; i++) {
                Consola.println((i + 1) + ". " + opciones[i]);
            }
            Consola.println("0. " + textoSalida());
            int opcion = Consola.leerEntero("Opción", 0, opciones.length);
            if (opcion == 0) {
                return;
            }
            try {
                ejecutarOpcion(opcion);
            } catch (IllegalArgumentException | IllegalStateException e) {
                Consola.println("Error: " + e.getMessage());
            }
        }
    }
}
