package co.edu.udec.poo.samuel.bolivar;

import co.edu.udec.poo.samuel.bolivar.domain.model.Banco;
import co.edu.udec.poo.samuel.bolivar.ui.Contexto;
import co.edu.udec.poo.samuel.bolivar.ui.MenuPrincipal;

import java.util.NoSuchElementException;

/**
 * Clase principal: crea el banco en memoria y lanza la interfaz de consola.
 */
public class Main {

    public static void main(String[] args) {
        Contexto contexto = new Contexto(new Banco("0001", "Banco UdeC"));
        try {
            new MenuPrincipal(contexto).ejecutar();
        } catch (NoSuchElementException e) {
            // La entrada estándar se cerró (por ejemplo, Ctrl+D o entrada redirigida).
            System.out.println();
            System.out.println("Entrada finalizada. Hasta pronto.");
        }
    }
}
