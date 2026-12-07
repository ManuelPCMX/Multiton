package rpg.patrones.multiton;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * MULTITON — <b>Instancia por clave</b>.
 *
 * <p><b>Problema:</b> cada ciudad del reino tiene un portal de teletransporte.
 * Abrir la conexión mágica con una ciudad es costoso y, si cada sistema del
 * juego abriera la suya, habría varios portales a la misma ciudad con
 * contadores de viajeros distintos.</p>
 *
 * <p><b>Solución:</b> la clase guarda un <b>registro de instancias por
 * clave</b> (el nombre de la ciudad). El constructor es privado y
 * {@link #obtenerInstancia(String)} devuelve <b>siempre el mismo portal para
 * la misma ciudad</b> y un portal distinto para cada ciudad diferente.</p>
 *
 * <p><b>Claves</b></p>
 * <ul>
 *   <li>Se normalizan: se quitan los espacios de los extremos y se pasan a
 *       minúsculas ({@code " Capital "} y {@code "capital"} son la misma clave).</li>
 *   <li><b>Clave inválida</b> ({@code null} o vacía): {@link IllegalArgumentException}.</li>
 *   <li><b>Clave inexistente</b> (una ciudad que no está en
 *       {@link #ciudadesConocidas()}): {@link NoSuchElementException}. No se
 *       crea ningún portal a ciudades desconocidas.</li>
 * </ul>
 *
 * <p><b>Ciclo de vida de las instancias</b></p>
 * <ol>
 *   <li><b>Creación diferida:</b> el portal de una ciudad se abre la primera
 *       vez que se pide.</li>
 *   <li><b>Reutilización:</b> permanece en el registro y se devuelve en cada
 *       solicitud con la misma clave.</li>
 *   <li><b>Cierre:</b> {@link #cerrar(String)} o {@link #cerrarTodos()} lo
 *       sacan del registro y lo dejan inutilizable. La siguiente solicitud de
 *       esa clave abre un portal <b>nuevo</b>.</li>
 * </ol>
 *
 * <p>El registro es un {@link ConcurrentHashMap}: aunque varios hilos pidan la
 * misma ciudad a la vez, solo se crea un portal.</p>
 */
public final class Portal {

    /** Ciudades que tienen círculo de teletransporte (claves admitidas). */
    private static final List<String> CIUDADES_CONOCIDAS = List.of("aldea", "capital", "fortaleza", "puerto");

    /** Registro de instancias: una por clave. */
    private static final Map<String, Portal> REGISTRO = new ConcurrentHashMap<>();

    /** Cuántos portales se han abierto desde que empezó el programa. */
    private static final AtomicInteger PORTALES_ABIERTOS = new AtomicInteger();

    private final String ciudad;
    private final int numeroDeApertura;
    private final AtomicInteger viajerosTransportados = new AtomicInteger();
    private volatile boolean abierto = true;

    /**
     * Constructor privado: nadie puede hacer {@code new Portal(...)}.
     *
     * @param ciudad clave ya normalizada y validada
     */
    private Portal(String ciudad) {
        this.ciudad = ciudad;
        this.numeroDeApertura = PORTALES_ABIERTOS.incrementAndGet();
    }

    // ------------------------------------------------------------------
    // Acceso a las instancias (registro por clave)
    // ------------------------------------------------------------------

    /**
     * Devuelve el portal de una ciudad. Lo abre si es la primera vez que se
     * pide; si ya existe, devuelve el mismo.
     *
     * @param clave nombre de la ciudad
     * @return el único portal activo de esa ciudad
     * @throws IllegalArgumentException si la clave es {@code null} o está vacía
     * @throws NoSuchElementException   si la ciudad no existe en el reino
     */
    public static Portal obtenerInstancia(String clave) {
        String ciudad = normalizar(clave);
        if (!CIUDADES_CONOCIDAS.contains(ciudad)) {
            throw new NoSuchElementException("No existe ningún portal para «" + clave.trim()
                    + "». Ciudades conocidas: " + String.join(", ", CIUDADES_CONOCIDAS) + ".");
        }
        // computeIfAbsent es atómico: con varios hilos solo se crea un portal por clave.
        return REGISTRO.computeIfAbsent(ciudad, Portal::new);
    }

    /**
     * Indica si ya hay un portal abierto para la clave, <b>sin crearlo</b>.
     *
     * @param clave nombre de la ciudad
     * @return {@code true} si existe una instancia activa
     * @throws IllegalArgumentException si la clave es {@code null} o está vacía
     */
    public static boolean existeInstancia(String clave) {
        return REGISTRO.containsKey(normalizar(clave));
    }

    /** @return claves que tienen una instancia activa, en orden alfabético */
    public static Set<String> clavesActivas() {
        return new TreeSet<>(REGISTRO.keySet());
    }

    /** @return ciudades para las que se puede pedir un portal (lista inmutable) */
    public static List<String> ciudadesConocidas() {
        return CIUDADES_CONOCIDAS;
    }

    /**
     * Cierra el portal de una ciudad y lo saca del registro. La siguiente
     * solicitud de esa clave abrirá un portal nuevo.
     *
     * @param clave nombre de la ciudad
     * @return {@code true} si había un portal y se cerró; {@code false} si no había ninguno
     * @throws IllegalArgumentException si la clave es {@code null} o está vacía
     */
    public static boolean cerrar(String clave) {
        Portal portal = REGISTRO.remove(normalizar(clave));
        if (portal == null) {
            return false;
        }
        portal.abierto = false;
        return true;
    }

    /** Cierra todos los portales y vacía el registro (fin de la partida). */
    public static void cerrarTodos() {
        for (String clave : List.copyOf(REGISTRO.keySet())) {
            cerrar(clave);
        }
    }

    /** @return cuántos portales se han abierto desde que empezó el programa */
    public static int totalDePortalesAbiertos() {
        return PORTALES_ABIERTOS.get();
    }

    /**
     * Valida y normaliza una clave.
     *
     * @param clave texto recibido
     * @return la clave sin espacios en los extremos y en minúsculas
     * @throws IllegalArgumentException si la clave es {@code null} o está vacía
     */
    private static String normalizar(String clave) {
        if (clave == null || clave.isBlank()) {
            throw new IllegalArgumentException("La clave del portal (la ciudad) no puede estar vacía.");
        }
        return clave.trim().toLowerCase(Locale.ROOT);
    }

    // ------------------------------------------------------------------
    // Comportamiento de cada instancia
    // ------------------------------------------------------------------

    /**
     * Teletransporta a un viajero hasta la ciudad de este portal.
     *
     * @param viajero nombre del viajero
     * @return mensaje con el resultado
     * @throws IllegalArgumentException si no se indica el viajero
     * @throws IllegalStateException    si el portal ya fue cerrado
     */
    public String transportar(String viajero) {
        if (viajero == null || viajero.isBlank()) {
            throw new IllegalArgumentException("Indica quién va a cruzar el portal.");
        }
        if (!abierto) {
            throw new IllegalStateException("El portal de " + ciudad
                    + " está cerrado: pide uno nuevo con Portal.obtenerInstancia(\"" + ciudad + "\").");
        }
        int total = viajerosTransportados.incrementAndGet();
        return viajero.trim() + " cruza el portal y llega a " + ciudad + " [viajeros: " + total + "]";
    }

    /** @return clave de este portal (la ciudad, normalizada) */
    public String obtenerCiudad() {
        return ciudad;
    }

    /** @return cuántos viajeros han cruzado este portal */
    public int obtenerViajerosTransportados() {
        return viajerosTransportados.get();
    }

    /** @return {@code true} mientras el portal no se haya cerrado */
    public boolean estaAbierto() {
        return abierto;
    }

    /** @return número de orden en que se abrió este portal (1 = el primero del programa) */
    public int obtenerNumeroDeApertura() {
        return numeroDeApertura;
    }

    /** @return descripción breve del portal */
    @Override
    public String toString() {
        return "Portal a " + ciudad + " (apertura n.º " + numeroDeApertura + ", "
                + (abierto ? "abierto" : "cerrado") + ", " + viajerosTransportados.get() + " viajeros)";
    }
}
