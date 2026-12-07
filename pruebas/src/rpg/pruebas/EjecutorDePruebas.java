package rpg.pruebas;

/**
 * Punto de entrada de las pruebas automáticas del patrón <b>Multiton</b>.
 *
 * <p>Ejecuta las pruebas y termina con código de salida {@code 0} si todo
 * pasó o {@code 1} si alguna prueba falló (útil para scripts e integración
 * continua).</p>
 */
public final class EjecutorDePruebas {

    /** Clase de arranque: no se instancia. */
    private EjecutorDePruebas() {
    }

    /**
     * Ejecuta todas las pruebas del patrón.
     *
     * @param argumentos no se usan
     */
    public static void main(String[] argumentos) {
        System.out.println("PRUEBAS AUTOMÁTICAS - PATRÓN MULTITON");

        Verificador verificador = new Verificador();
        PruebasMultiton.ejecutar(verificador);

        boolean todoCorrecto = verificador.imprimirResumen();
        System.exit(todoCorrecto ? 0 : 1);
    }
}
