package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Normativa que el banco debe cumplir (apertura de cuentas, datos personales,
 * prevención de blanqueo de capitales).
 */
public class Normativa {

    private final String codigo;
    private final String nombre;
    private final AmbitoNormativa ambito;
    private final List<Auditoria> auditorias = new ArrayList<>();

    public Normativa(String codigo, String nombre, AmbitoNormativa ambito) {
        this.codigo = Validar.texto(codigo, "código");
        this.nombre = Validar.texto(nombre, "nombre");
        this.ambito = Validar.noNulo(ambito, "ámbito");
    }

    void agregarAuditoria(Auditoria auditoria) {
        if (!auditorias.contains(auditoria)) {
            auditorias.add(auditoria);
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public AmbitoNormativa getAmbito() {
        return ambito;
    }

    public List<Auditoria> getAuditorias() {
        return Collections.unmodifiableList(auditorias);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + ambito + ")";
    }
}
