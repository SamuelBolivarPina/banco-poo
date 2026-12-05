package co.edu.udec.poo.samuel.bolivar.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Utilidades de entrada y salida por consola.
 */
public final class Consola {

    private static final Scanner ENTRADA = new Scanner(System.in);
    private static final Locale LOCALE = Locale.forLanguageTag("es-CO");
    private static final DateTimeFormatter FECHA_ES = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Consola() {
    }

    public static void println(String texto) {
        System.out.println(texto);
    }

    public static void println() {
        System.out.println();
    }

    public static void titulo(String texto) {
        println();
        println("=== " + texto + " ===");
    }

    // ---- Lectura -------------------------------------------------------------------------

    /** Lee un texto obligatorio. */
    public static String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje + ": ");
            String linea = ENTRADA.nextLine().trim();
            if (!linea.isEmpty()) {
                return linea;
            }
            println("  (el campo es obligatorio)");
        }
    }

    /** Lee un texto que puede quedar vacío (devuelve cadena vacía). */
    public static String leerTextoOpcional(String mensaje) {
        System.out.print(mensaje + " (Enter para omitir): ");
        return ENTRADA.nextLine().trim();
    }

    public static int leerEntero(String mensaje, int min, int max) {
        while (true) {
            System.out.print(mensaje + " [" + min + "-" + max + "]: ");
            String linea = ENTRADA.nextLine().trim();
            try {
                int valor = Integer.parseInt(linea);
                if (valor >= min && valor <= max) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // se vuelve a pedir
            }
            println("  (escriba un número entre " + min + " y " + max + ")");
        }
    }

    /** Lee un entero; si se pulsa Enter devuelve el valor por defecto. */
    public static int leerEnteroPorDefecto(String mensaje, int defecto) {
        while (true) {
            System.out.print(mensaje + " (Enter = " + defecto + "): ");
            String linea = ENTRADA.nextLine().trim();
            if (linea.isEmpty()) {
                return defecto;
            }
            try {
                int valor = Integer.parseInt(linea);
                if (valor >= 0) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // se vuelve a pedir
            }
            println("  (escriba un entero mayor o igual que 0)");
        }
    }

    public static double leerDecimal(String mensaje, double min) {
        while (true) {
            System.out.print(mensaje + ": ");
            String linea = ENTRADA.nextLine().trim().replace(',', '.');
            try {
                double valor = Double.parseDouble(linea);
                if (!Double.isNaN(valor) && !Double.isInfinite(valor) && valor >= min) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // se vuelve a pedir
            }
            println("  (escriba un número mayor o igual que " + min + ", sin separador de miles)");
        }
    }

    /** Lee un decimal; si se pulsa Enter devuelve el valor por defecto. */
    public static double leerDecimalPorDefecto(String mensaje, double defecto) {
        while (true) {
            System.out.print(mensaje + " (Enter = " + (long) defecto + "): ");
            String linea = ENTRADA.nextLine().trim().replace(',', '.');
            if (linea.isEmpty()) {
                return defecto;
            }
            try {
                double valor = Double.parseDouble(linea);
                if (!Double.isNaN(valor) && !Double.isInfinite(valor)) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // se vuelve a pedir
            }
            println("  (escriba un número válido)");
        }
    }

    /** Lee una fecha en formato aaaa-mm-dd o dd/mm/aaaa. */
    public static LocalDate leerFecha(String mensaje) {
        while (true) {
            System.out.print(mensaje + " (aaaa-mm-dd o dd/mm/aaaa): ");
            LocalDate fecha = parsearFecha(ENTRADA.nextLine().trim());
            if (fecha != null) {
                return fecha;
            }
            println("  (fecha inválida)");
        }
    }

    /** Lee una fecha opcional; devuelve {@code null} si se pulsa Enter. */
    public static LocalDate leerFechaOpcional(String mensaje) {
        while (true) {
            System.out.print(mensaje + " (aaaa-mm-dd o dd/mm/aaaa, Enter para omitir): ");
            String linea = ENTRADA.nextLine().trim();
            if (linea.isEmpty()) {
                return null;
            }
            LocalDate fecha = parsearFecha(linea);
            if (fecha != null) {
                return fecha;
            }
            println("  (fecha inválida)");
        }
    }

    private static LocalDate parsearFecha(String texto) {
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            try {
                return LocalDate.parse(texto, FECHA_ES);
            } catch (DateTimeParseException e2) {
                return null;
            }
        }
    }

    public static boolean confirmar(String mensaje) {
        while (true) {
            System.out.print(mensaje + " (s/n): ");
            String linea = ENTRADA.nextLine().trim().toLowerCase(LOCALE);
            if (linea.equals("s") || linea.equals("si") || linea.equals("sí")) {
                return true;
            }
            if (linea.equals("n") || linea.equals("no")) {
                return false;
            }
            println("  (responda s o n)");
        }
    }

    /** Muestra una lista numerada y devuelve el elemento elegido. */
    public static <T> T elegir(String mensaje, List<T> elementos, Function<T, String> etiqueta) {
        if (elementos.isEmpty()) {
            throw new IllegalStateException("No hay elementos disponibles para: " + mensaje + ".");
        }
        println(mensaje + ":");
        for (int i = 0; i < elementos.size(); i++) {
            println("  " + (i + 1) + ". " + etiqueta.apply(elementos.get(i)));
        }
        return elementos.get(leerEntero("Seleccione", 1, elementos.size()) - 1);
    }

    public static <E extends Enum<E>> E leerEnum(String mensaje, Class<E> tipo) {
        return elegir(mensaje, List.of(tipo.getEnumConstants()), Enum::name);
    }

    // ---- Formato -------------------------------------------------------------------------

    public static String dinero(double valor) {
        return String.format(LOCALE, "$%,.2f", valor);
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "-" : fecha.toString();
    }

    public static String decimal(double valor) {
        return String.format(LOCALE, "%,.2f", valor);
    }
}
