package rpg;

import rpg.patrones.multiton.DemostracionMultiton;

/**
 * Punto de entrada del proyecto <b>"Reino de Patrones - Multiton"</b>.
 *
 * <p>Ejecuta paso a paso el caso de uso del patrón <b>Multiton</b>:
 * <i>La red de portales</i>.</p>
 *
 * <p>Uso: {@code java rpg.Principal}</p>
 */
public final class Principal {

    /** Clase de arranque: no se instancia. */
    private Principal() {
    }

    /**
     * Método principal: ejecuta la demostración del patrón.
     *
     * @param argumentos no se usan
     */
    public static void main(String[] argumentos) {
        DemostracionMultiton.ejecutar();

        System.out.println();
        System.out.println("Fin de la aventura. ¡Gracias por jugar en el Reino de Patrones!");
    }
}
