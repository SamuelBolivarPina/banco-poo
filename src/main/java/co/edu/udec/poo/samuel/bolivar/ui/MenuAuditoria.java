package co.edu.udec.poo.samuel.bolivar.ui;

import co.edu.udec.poo.samuel.bolivar.domain.model.AmbitoNormativa;
import co.edu.udec.poo.samuel.bolivar.domain.model.Auditoria;
import co.edu.udec.poo.samuel.bolivar.domain.model.Normativa;
import co.edu.udec.poo.samuel.bolivar.domain.model.TipoAuditoria;

/** Auditorías (internas y externas) y normativas que verifican. */
final class MenuAuditoria extends MenuBase {

    MenuAuditoria(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected String titulo() {
        return "Auditorías y normativas";
    }

    @Override
    protected String[] opciones() {
        return new String[]{
                "Registrar normativa",
                "Listar normativas",
                "Registrar auditoría",
                "Listar auditorías"
        };
    }

    @Override
    protected void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> registrarNormativa();
            case 2 -> listarNormativas();
            case 3 -> registrarAuditoria();
            case 4 -> listarAuditorias();
            default -> throw new IllegalStateException("Opción no válida.");
        }
    }

    private void registrarNormativa() {
        Normativa normativa = new Normativa(
                Consola.leerTexto("Código"),
                Consola.leerTexto("Nombre"),
                Consola.leerEnum("Ámbito", AmbitoNormativa.class));
        ctx.agregarNormativa(normativa);
        Consola.println("Normativa registrada: " + normativa);
    }

    private void listarNormativas() {
        if (ctx.normativas().isEmpty()) {
            Consola.println("(no hay normativas)");
            return;
        }
        for (Normativa n : ctx.normativas()) {
            Consola.println(" - " + n + " | auditorías que la verifican: " + n.getAuditorias().size());
        }
    }

    private void registrarAuditoria() {
        Auditoria auditoria = ctx.banco().registrarAuditoria(
                Consola.leerFecha("Fecha"),
                Consola.leerEnum("Tipo de auditoría", TipoAuditoria.class),
                Consola.leerTexto("Auditor"),
                Consola.leerTexto("Hallazgo"));
        while (!ctx.normativas().isEmpty() && Consola.confirmar("¿Agregar una normativa verificada?")) {
            auditoria.agregarNormativa(Consola.elegir("Normativa", ctx.normativas(), Normativa::toString));
        }
        Consola.println("Auditoría registrada: " + auditoria);
    }

    private void listarAuditorias() {
        if (ctx.banco().getAuditorias().isEmpty()) {
            Consola.println("(no hay auditorías)");
            return;
        }
        for (Auditoria a : ctx.banco().getAuditorias()) {
            Consola.println(" - " + a);
            a.getNormativas().forEach(n -> Consola.println("      verifica: " + n));
        }
    }
}
