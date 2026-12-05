package co.edu.udec.poo.samuel.bolivar.ui;

import co.edu.udec.poo.samuel.bolivar.domain.model.Banco;
import co.edu.udec.poo.samuel.bolivar.domain.model.Normativa;
import co.edu.udec.poo.samuel.bolivar.domain.model.Permiso;
import co.edu.udec.poo.samuel.bolivar.domain.model.Rol;
import co.edu.udec.poo.samuel.bolivar.domain.model.ServicioConsultas;
import co.edu.udec.poo.samuel.bolivar.domain.model.TipoAmortizacion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Estado de la aplicación en memoria: el banco y los catálogos que no cuelgan de él
 * (tipos de amortización, roles, permisos y normativas).
 */
public final class Contexto {

    private final Banco banco;
    private final ServicioConsultas consultas;
    private final List<TipoAmortizacion> tiposAmortizacion = new ArrayList<>();
    private final List<Rol> roles = new ArrayList<>();
    private final List<Permiso> permisos = new ArrayList<>();
    private final List<Normativa> normativas = new ArrayList<>();

    public Contexto(Banco banco) {
        this.banco = banco;
        this.consultas = new ServicioConsultas(banco);
    }

    public Banco banco() {
        return banco;
    }

    public ServicioConsultas consultas() {
        return consultas;
    }

    public List<TipoAmortizacion> tiposAmortizacion() {
        return Collections.unmodifiableList(tiposAmortizacion);
    }

    public List<Rol> roles() {
        return Collections.unmodifiableList(roles);
    }

    public List<Permiso> permisos() {
        return Collections.unmodifiableList(permisos);
    }

    public List<Normativa> normativas() {
        return Collections.unmodifiableList(normativas);
    }

    public void agregarTipoAmortizacion(TipoAmortizacion tipo) {
        if (tiposAmortizacion.stream().anyMatch(t -> t.getCodigo().equalsIgnoreCase(tipo.getCodigo()))) {
            throw new IllegalArgumentException("Ya existe un tipo de amortización con código " + tipo.getCodigo() + ".");
        }
        tiposAmortizacion.add(tipo);
    }

    public void agregarRol(Rol rol) {
        if (roles.stream().anyMatch(r -> r.getNombre().equalsIgnoreCase(rol.getNombre()))) {
            throw new IllegalArgumentException("Ya existe un rol llamado " + rol.getNombre() + ".");
        }
        roles.add(rol);
    }

    public void agregarPermiso(Permiso permiso) {
        if (permisos.contains(permiso)) {
            throw new IllegalArgumentException("Ya existe el permiso " + permiso + ".");
        }
        permisos.add(permiso);
    }

    public void agregarNormativa(Normativa normativa) {
        if (normativas.stream().anyMatch(n -> n.getCodigo().equalsIgnoreCase(normativa.getCodigo()))) {
            throw new IllegalArgumentException("Ya existe una normativa con código " + normativa.getCodigo() + ".");
        }
        normativas.add(normativa);
    }
}
