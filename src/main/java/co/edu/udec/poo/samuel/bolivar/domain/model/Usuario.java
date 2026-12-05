package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;

/**
 * Usuario del sistema asociado a un {@link Empleado}. La clave nunca se guarda en
 * claro: se almacena "sal:hash" (SHA-256).
 */
public class Usuario {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final String login;
    private String claveHash;
    private boolean activo = true;
    private final Empleado empleado;
    private final List<Rol> roles = new ArrayList<>();

    Usuario(String login, String claveEnClaro, Empleado empleado) {
        this.login = Validar.texto(login, "login");
        this.empleado = Validar.noNulo(empleado, "empleado");
        cambiarClave(claveEnClaro);
    }

    public void cambiarClave(String claveEnClaro) {
        Validar.texto(claveEnClaro, "clave");
        byte[] sal = new byte[16];
        ALEATORIO.nextBytes(sal);
        String salHex = HexFormat.of().formatHex(sal);
        this.claveHash = salHex + ":" + calcularHash(salHex, claveEnClaro);
    }

    /** Verifica la clave; un usuario inactivo no puede autenticarse. */
    public boolean autenticar(String claveEnClaro) {
        if (!activo || claveEnClaro == null) {
            return false;
        }
        String[] partes = claveHash.split(":");
        String esperado = partes[1];
        String calculado = calcularHash(partes[0], claveEnClaro);
        return MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8),
                calculado.getBytes(StandardCharsets.UTF_8));
    }

    /** Un usuario activo tiene el permiso si alguno de sus roles lo otorga. */
    public boolean tienePermiso(String recurso, String accion) {
        if (!activo) {
            return false;
        }
        Permiso buscado = new Permiso(recurso, accion);
        return roles.stream().anyMatch(r -> r.otorga(buscado));
    }

    public void agregarRol(Rol rol) {
        Validar.noNulo(rol, "rol");
        if (!roles.contains(rol)) {
            roles.add(rol);
            rol.agregarUsuario(this);
        }
    }

    private static String calcularHash(String sal, String clave) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest((sal + clave).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible en esta JVM.", e);
        }
    }

    public String getLogin() {
        return login;
    }

    public String getClaveHash() {
        return claveHash;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public List<Rol> getRoles() {
        return Collections.unmodifiableList(roles);
    }

    @Override
    public String toString() {
        return login + " (" + empleado.getNombre() + ")" + (activo ? "" : " [inactivo]");
    }
}
