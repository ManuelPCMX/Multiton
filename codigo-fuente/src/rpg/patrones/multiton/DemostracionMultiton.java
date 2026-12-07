package rpg.patrones.multiton;

import rpg.utilidades.Consola;

import java.util.NoSuchElementException;

/**
 * Demostración del caso de uso de Multiton:
 * <b>"Viajar por la red de portales del reino"</b>.
 *
 * <p>Es el <b>cliente</b> del patrón. Muestra la reutilización por clave, las
 * claves distintas, las claves inválidas e inexistentes y el ciclo de vida de
 * las instancias.</p>
 */
public final class DemostracionMultiton {

    /** Clase de demostración: no se instancia. */
    private DemostracionMultiton() {
    }

    /** Ejecuta la demostración completa. */
    public static void ejecutar() {
        Portal.cerrarTodos(); // la demostración empieza con el registro vacío

        Consola.titulo("Patrón Multiton  -  La red de portales del reino");

        Consola.subtitulo("El registro empieza vacío (creación diferida)");
        Consola.info("Ciudades conocidas (claves admitidas): " + String.join(", ", Portal.ciudadesConocidas()));
        Consola.info("Portales activos: " + Portal.clavesActivas());

        Consola.subtitulo("Misma clave -> misma instancia");
        Portal deKael = Portal.obtenerInstancia("capital");
        Consola.paso(1, "Kael pide \"capital\"      -> " + identidad(deKael) + " (se abre el portal)");
        Portal deLyra = Portal.obtenerInstancia("capital");
        Consola.paso(2, "Lyra pide \"capital\"      -> " + identidad(deLyra) + " (se reutiliza)");
        Portal conEspacios = Portal.obtenerInstancia("  Capital ");
        Consola.paso(3, "Thalia pide \"  Capital \" -> " + identidad(conEspacios) + " (la clave se normaliza)");
        Consola.info("¿Los tres recibieron el mismo portal? " + siNo(deKael == deLyra && deLyra == conEspacios));

        Consola.subtitulo("Claves distintas -> instancias distintas");
        Portal alPuerto = Portal.obtenerInstancia("puerto");
        Consola.paso(4, "Kael pide \"puerto\"       -> " + identidad(alPuerto) + " (se abre otro portal)");
        Consola.info("¿El portal del puerto es distinto del de la capital? " + siNo(alPuerto != deKael));
        Consola.info("Portales activos: " + Portal.clavesActivas());

        Consola.subtitulo("El estado se comparte por clave");
        Consola.paso(5, deKael.transportar("Kael"));
        Consola.paso(6, deLyra.transportar("Lyra"));
        Consola.paso(7, alPuerto.transportar("Thalia"));
        Consola.info("Viajeros a la capital: " + Portal.obtenerInstancia("capital").obtenerViajerosTransportados()
                + "  |  Viajeros al puerto: " + Portal.obtenerInstancia("puerto").obtenerViajerosTransportados());

        Consola.subtitulo("Claves inválidas e inexistentes");
        intentar(8, "\"\"", "");
        intentar(9, "null", null);
        intentar(10, "\"atlantida\"", "atlantida");
        Consola.info("Portales activos (no se creó ninguno nuevo): " + Portal.clavesActivas());

        Consola.subtitulo("Ciclo de vida: cerrar y volver a abrir");
        Consola.paso(11, "Portal.cerrar(\"puerto\") -> cerrado: " + siNo(Portal.cerrar("puerto"))
                + " | activos: " + Portal.clavesActivas());
        try {
            alPuerto.transportar("Thalia");
            Consola.paso(12, "Thalia usa el portal cerrado -> INESPERADO: funcionó");
        } catch (IllegalStateException error) {
            Consola.paso(12, "Thalia usa el portal cerrado -> rechazada: " + error.getMessage());
        }
        Portal nuevoPuerto = Portal.obtenerInstancia("puerto");
        Consola.paso(13, "Thalia pide \"puerto\" otra vez -> " + identidad(nuevoPuerto)
                + " (¿instancia nueva? " + siNo(nuevoPuerto != alPuerto) + ", viajeros: "
                + nuevoPuerto.obtenerViajerosTransportados() + ")");
        Consola.info(nuevoPuerto.transportar("Thalia"));

        Consola.subtitulo("Resumen");
        Consola.info("Portales activos: " + Portal.clavesActivas().size() + " -> uno por cada clave pedida "
                + Portal.clavesActivas());
        Consola.info("Un Singleton tendría UNA instancia en total; el Multiton tiene UNA POR CLAVE.");
        Portal.cerrarTodos();
        Consola.info("Fin de la partida: Portal.cerrarTodos() -> activos: " + Portal.clavesActivas());
    }

    /**
     * Pide un portal con una clave problemática y muestra el error controlado.
     *
     * @param numero número del paso
     * @param texto  la clave tal como se muestra en la consola
     * @param clave  la clave que se envía
     */
    private static void intentar(int numero, String texto, String clave) {
        try {
            Portal portal = Portal.obtenerInstancia(clave);
            Consola.paso(numero, "obtenerInstancia(" + texto + ") -> INESPERADO: " + portal);
        } catch (IllegalArgumentException invalida) {
            Consola.paso(numero, "obtenerInstancia(" + texto + ") -> clave inválida: " + invalida.getMessage());
        } catch (NoSuchElementException inexistente) {
            Consola.paso(numero, "obtenerInstancia(" + texto + ") -> clave inexistente: " + inexistente.getMessage());
        }
    }

    /**
     * Texto que identifica a un objeto concreto en la consola.
     *
     * @param portal portal a identificar
     * @return por ejemplo {@code "portal a capital, objeto #1b2c3d"}
     */
    private static String identidad(Portal portal) {
        return "portal a " + portal.obtenerCiudad() + ", objeto #" + Integer.toHexString(System.identityHashCode(portal));
    }

    /**
     * Convierte un valor lógico en texto para la consola.
     *
     * @param valor condición comprobada
     * @return "SÍ" o "NO"
     */
    private static String siNo(boolean valor) {
        return valor ? "SÍ" : "NO";
    }
}
