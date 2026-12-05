package co.edu.udec.poo.samuel.bolivar.domain.model;

/**
 * Utilidades internas de validación para el modelo.
 */
final class Validar {

    private Validar() {
    }

    static boolean hayTexto(String valor) {
        return valor != null && !valor.isBlank();
    }

    static String texto(String valor, String campo) {
        if (!hayTexto(valor)) {
            throw new IllegalArgumentException("El campo '" + campo + "' es obligatorio.");
        }
        return valor.trim();
    }

    static <T> T noNulo(T valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException("El campo '" + campo + "' es obligatorio.");
        }
        return valor;
    }

    static double noNegativo(double valor, String campo) {
        if (Double.isNaN(valor) || valor < 0) {
            throw new IllegalArgumentException("El campo '" + campo + "' no puede ser negativo.");
        }
        return valor;
    }
}
