package rpg.pruebas;

import rpg.patrones.multiton.Portal;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

import static rpg.pruebas.Verificador.esVerdadero;
import static rpg.pruebas.Verificador.lanzaExcepcion;
import static rpg.pruebas.Verificador.sonIguales;

/**
 * Pruebas del patrón <b>Multiton</b> ({@link Portal}).
 *
 * <p>El registro de portales es global, así que cada prueba empieza con
 * {@link Portal#cerrarTodos()} para no depender de las anteriores.</p>
 */
public final class PruebasMultiton {

    private PruebasMultiton() {
    }

    /**
     * Ejecuta todas las pruebas del patrón.
     *
     * @param v verificador que acumula los resultados
     */
    public static void ejecutar(Verificador v) {
        v.grupo("Multiton - Portal");

        v.prueba("no hay constructores públicos: solo se obtiene con obtenerInstancia", () -> {
            sonIguales(0, Portal.class.getConstructors().length);
            for (Constructor<?> constructor : Portal.class.getDeclaredConstructors()) {
                esVerdadero(Modifier.isPrivate(constructor.getModifiers()), "el constructor debería ser privado");
            }
        });

        v.prueba("la misma clave devuelve siempre la misma instancia", () -> {
            Portal.cerrarTodos();
            Portal primero = Portal.obtenerInstancia("capital");
            for (int i = 0; i < 20; i++) {
                esVerdadero(Portal.obtenerInstancia("capital") == primero, "debería reutilizar el portal");
            }
            sonIguales(1, Portal.clavesActivas().size());
        });

        v.prueba("claves distintas devuelven instancias distintas", () -> {
            Portal.cerrarTodos();
            Set<Portal> portales = Collections.newSetFromMap(new IdentityHashMap<>());
            for (String ciudad : Portal.ciudadesConocidas()) {
                portales.add(Portal.obtenerInstancia(ciudad));
            }
            sonIguales(4, portales.size());
            sonIguales(Set.of("aldea", "capital", "fortaleza", "puerto"), Portal.clavesActivas());
        });

        v.prueba("la clave se normaliza: mayúsculas y espacios no crean otra instancia", () -> {
            Portal.cerrarTodos();
            Portal portal = Portal.obtenerInstancia("puerto");
            esVerdadero(Portal.obtenerInstancia("  PUERTO ") == portal, "debería ser el mismo portal");
            sonIguales("puerto", portal.obtenerCiudad());
            sonIguales(1, Portal.clavesActivas().size());
        });

        v.prueba("el estado se comparte entre quienes usan la misma clave y no entre claves", () -> {
            Portal.cerrarTodos();
            Portal.obtenerInstancia("capital").transportar("Kael");
            Portal.obtenerInstancia("capital").transportar("Lyra");
            Portal.obtenerInstancia("aldea").transportar("Thalia");
            sonIguales(2, Portal.obtenerInstancia("capital").obtenerViajerosTransportados());
            sonIguales(1, Portal.obtenerInstancia("aldea").obtenerViajerosTransportados());
        });

        v.prueba("una clave inválida (null o vacía) lanza IllegalArgumentException", () -> {
            Portal.cerrarTodos();
            lanzaExcepcion(IllegalArgumentException.class, () -> Portal.obtenerInstancia(null));
            lanzaExcepcion(IllegalArgumentException.class, () -> Portal.obtenerInstancia("   "));
            lanzaExcepcion(IllegalArgumentException.class, () -> Portal.existeInstancia(""));
            lanzaExcepcion(IllegalArgumentException.class, () -> Portal.cerrar(null));
            sonIguales(0, Portal.clavesActivas().size());
        });

        v.prueba("una clave inexistente lanza NoSuchElementException y no crea nada", () -> {
            Portal.cerrarTodos();
            lanzaExcepcion(NoSuchElementException.class, () -> Portal.obtenerInstancia("atlantida"));
            esVerdadero(!Portal.existeInstancia("atlantida"), "no debería registrarse una ciudad desconocida");
            sonIguales(0, Portal.clavesActivas().size());
        });

        v.prueba("existeInstancia consulta el registro sin crear el portal", () -> {
            Portal.cerrarTodos();
            int antes = Portal.totalDePortalesAbiertos();
            esVerdadero(!Portal.existeInstancia("fortaleza"), "todavía no debería existir");
            sonIguales(antes, Portal.totalDePortalesAbiertos());
            Portal.obtenerInstancia("fortaleza");
            esVerdadero(Portal.existeInstancia("fortaleza"), "ya debería existir");
            sonIguales(antes + 1, Portal.totalDePortalesAbiertos());
        });

        v.prueba("ciclo de vida: cerrar saca la instancia del registro y la deja inutilizable", () -> {
            Portal.cerrarTodos();
            Portal viejo = Portal.obtenerInstancia("puerto");
            viejo.transportar("Kael");
            esVerdadero(Portal.cerrar("puerto"), "debería cerrarse");
            esVerdadero(!viejo.estaAbierto(), "el portal viejo debería quedar cerrado");
            esVerdadero(!Portal.existeInstancia("puerto"), "no debería seguir en el registro");
            lanzaExcepcion(IllegalStateException.class, () -> viejo.transportar("Lyra"));
            esVerdadero(!Portal.cerrar("puerto"), "cerrar dos veces devuelve false");
        });

        v.prueba("ciclo de vida: tras cerrar, la misma clave crea una instancia nueva", () -> {
            Portal.cerrarTodos();
            Portal viejo = Portal.obtenerInstancia("puerto");
            viejo.transportar("Kael");
            Portal.cerrar("puerto");
            Portal nuevo = Portal.obtenerInstancia("puerto");
            esVerdadero(nuevo != viejo, "debería ser otro objeto");
            esVerdadero(nuevo.estaAbierto(), "el nuevo debería estar abierto");
            sonIguales(0, nuevo.obtenerViajerosTransportados());
        });

        v.prueba("cerrarTodos vacía el registro", () -> {
            Portal.obtenerInstancia("aldea");
            Portal.obtenerInstancia("capital");
            Portal.cerrarTodos();
            sonIguales(0, Portal.clavesActivas().size());
        });

        v.prueba("100 hilos piden la misma clave a la vez: se crea una sola instancia", () -> {
            Portal.cerrarTodos();
            int antes = Portal.totalDePortalesAbiertos();
            Set<Portal> vistos = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
            CountDownLatch salida = new CountDownLatch(1);
            Thread[] hilos = new Thread[100];
            for (int i = 0; i < hilos.length; i++) {
                String viajero = "Viajero-" + i;
                hilos[i] = new Thread(() -> {
                    try {
                        salida.await();
                        Portal portal = Portal.obtenerInstancia("capital");
                        portal.transportar(viajero);
                        vistos.add(portal);
                    } catch (InterruptedException interrupcion) {
                        Thread.currentThread().interrupt();
                    }
                });
                hilos[i].start();
            }
            salida.countDown();
            for (Thread hilo : hilos) {
                try {
                    hilo.join();
                } catch (InterruptedException interrupcion) {
                    Thread.currentThread().interrupt();
                }
            }
            sonIguales(1, vistos.size());
            sonIguales(antes + 1, Portal.totalDePortalesAbiertos());
            sonIguales(100, Portal.obtenerInstancia("capital").obtenerViajerosTransportados());
            Portal.cerrarTodos();
        });
    }
}
