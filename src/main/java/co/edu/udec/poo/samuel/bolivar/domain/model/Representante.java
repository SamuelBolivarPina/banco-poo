package co.edu.udec.poo.samuel.bolivar.domain.model;

/**
 * Representante de una {@link Organizacion}.
 */
public class Representante {

    private final String documentoIdentidad;
    private final String nombre;
    private final boolean esPrincipal;

    public Representante(String documentoIdentidad, String nombre, boolean esPrincipal) {
        this.documentoIdentidad = Validar.texto(documentoIdentidad, "documento de identidad");
        this.nombre = Validar.texto(nombre, "nombre");
        this.esPrincipal = esPrincipal;
    }

    public String getDocumentoIdentidad() {
        return documentoIdentidad;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isEsPrincipal() {
        return esPrincipal;
    }

    @Override
    public String toString() {
        return nombre + " (" + documentoIdentidad + ")" + (esPrincipal ? " [principal]" : "");
    }
}
