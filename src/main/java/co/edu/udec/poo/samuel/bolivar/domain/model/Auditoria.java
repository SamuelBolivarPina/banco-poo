package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Auditoría (interna o externa) a la que está sujeto el banco. Verifica 0..*
 * {@link Normativa}s. Se crea con {@link Banco#registrarAuditoria}.
 */
public class Auditoria {

    private final Banco banco;
    private final LocalDate fecha;
    private final TipoAuditoria tipo;
    private final String auditor;
    private final String hallazgo;
    private final List<Normativa> normativas = new ArrayList<>();

    Auditoria(Banco banco, LocalDate fecha, TipoAuditoria tipo, String auditor, String hallazgo) {
        this.banco = Validar.noNulo(banco, "banco");
        this.fecha = Validar.noNulo(fecha, "fecha");
        this.tipo = Validar.noNulo(tipo, "tipo de auditoría");
        this.auditor = Validar.texto(auditor, "auditor");
        this.hallazgo = Validar.texto(hallazgo, "hallazgo");
    }

    public void agregarNormativa(Normativa normativa) {
        Validar.noNulo(normativa, "normativa");
        if (!normativas.contains(normativa)) {
            normativas.add(normativa);
            normativa.agregarAuditoria(this);
        }
    }

    public Banco getBanco() {
        return banco;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public TipoAuditoria getTipo() {
        return tipo;
    }

    public String getAuditor() {
        return auditor;
    }

    public String getHallazgo() {
        return hallazgo;
    }

    public List<Normativa> getNormativas() {
        return Collections.unmodifiableList(normativas);
    }

    @Override
    public String toString() {
        return fecha + " " + tipo + " - " + auditor + ": " + hallazgo;
    }
}
