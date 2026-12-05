package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Rol de seguridad: agrupa permisos (1..*) y se asigna a usuarios (0..*).
 */
public class Rol {

    private final String nombre;
    private final Set<Permiso> permisos = new LinkedHashSet<>();
    private final List<Usuario> usuarios = new ArrayList<>();

    public Rol(String nombre) {
        this.nombre = Validar.texto(nombre, "nombre del rol");
    }

    public void agregarPermiso(Permiso permiso) {
        permisos.add(Validar.noNulo(permiso, "permiso"));
    }

    public boolean otorga(Permiso permiso) {
        return permisos.contains(permiso);
    }

    void agregarUsuario(Usuario usuario) {
        if (!usuarios.contains(usuario)) {
            usuarios.add(usuario);
        }
    }

    public String getNombre() {
        return nombre;
    }

    public Set<Permiso> getPermisos() {
        return Collections.unmodifiableSet(permisos);
    }

    public List<Usuario> getUsuarios() {
        return Collections.unmodifiableList(usuarios);
    }

    @Override
    public String toString() {
        return nombre + " (" + permisos.size() + " permisos)";
    }
}
