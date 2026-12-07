# 🌀 Multiton — La red de portales

> **Definición:** El **Multiton** generaliza el Singleton: en lugar de una única instancia en todo el programa, la clase mantiene un **registro de instancias por clave**. Para cada clave existe **como máximo una instancia**; la misma clave devuelve siempre el mismo objeto y claves distintas devuelven objetos distintos. La clase controla la creación con un **constructor privado**.

![Infografía Multiton](infografia_patron.png)

## 1. Caso de uso en el RPG
| | |
|---|---|
| **Problema** | Cada ciudad del reino tiene un portal mágico que cuenta los viajeros que lo cruzan. Si cada héroe creara su propio objeto `Portal` para la capital, habría varios portales «a la capital» con contadores distintos y el estado del juego sería incoherente. Tampoco sirve un Singleton, porque no hay un solo portal: hay **uno por ciudad**. |
| **Solución** | `Portal` guarda sus propias instancias en un registro estático indexado por ciudad. El constructor es privado, así que la única forma de conseguir un portal es `Portal.obtenerInstancia(clave)`, que devuelve el que ya existe para esa clave o lo crea la primera vez. |

## 2. Estructura UML
### Diagrama de clases
![Diagrama de clases Multiton](uml/diagrama-clases.svg)

### Diagrama de secuencia
![Diagrama de secuencia Multiton](uml/diagrama-secuencia.svg)

## 3. Participantes
| Clase | Rol | Archivo |
|---|---|---|
| `Portal` (constructor privado + `obtenerInstancia(clave)`) | **Multiton** | [Portal.java](../codigo-fuente/src/rpg/patrones/multiton/Portal.java) |
| `Portal.REGISTRO` (`ConcurrentHashMap<String, Portal>`) | **Registro de instancias** | [Portal.java](../codigo-fuente/src/rpg/patrones/multiton/Portal.java) |
| `Portal.CIUDADES_CONOCIDAS` (aldea, capital, fortaleza, puerto) | Claves admitidas | [Portal.java](../codigo-fuente/src/rpg/patrones/multiton/Portal.java) |
| `DemostracionMultiton` (los héroes Kael, Lyra y Thalia) | Cliente | [DemostracionMultiton.java](../codigo-fuente/src/rpg/patrones/multiton/DemostracionMultiton.java) |

## 4. Código clave
```java
private static final Map<String, Portal> REGISTRO = new ConcurrentHashMap<>();

public static Portal obtenerInstancia(String clave) {
    String ciudad = normalizar(clave);                       // inválida -> IllegalArgumentException
    if (!CIUDADES_CONOCIDAS.contains(ciudad)) {              // inexistente -> NoSuchElementException
        throw new NoSuchElementException("No existe ningún portal para «" + clave.trim() + "». …");
    }
    return REGISTRO.computeIfAbsent(ciudad, Portal::new);    // una instancia por clave
}

public static boolean cerrar(String clave) {                 // ciclo de vida
    Portal portal = REGISTRO.remove(normalizar(clave));
    if (portal == null) {
        return false;
    }
    portal.abierto = false;
    return true;
}
```

**¿Por qué `computeIfAbsent`?** Porque comprueba y crea en **una sola operación atómica**. Con un `if (!mapa.containsKey(c)) mapa.put(c, new Portal(c))` dos hilos podrían crear dos portales para la misma ciudad.

## 5. Salida de la demostración (resumen)
```text
Misma clave -> misma instancia
 [1] Kael pide "capital"      -> portal a capital, objeto #14dad5dc (se abre el portal)
 [2] Lyra pide "capital"      -> portal a capital, objeto #14dad5dc (se reutiliza)
 [3] Thalia pide "  Capital " -> portal a capital, objeto #14dad5dc (la clave se normaliza)
Claves distintas -> instancias distintas
 [4] Kael pide "puerto"       -> portal a puerto, objeto #73d16e93 (se abre otro portal)
Claves inválidas e inexistentes
 [8] obtenerInstancia("") -> clave inválida: La clave del portal (la ciudad) no puede estar vacía.
 [10] obtenerInstancia("atlantida") -> clave inexistente: No existe ningún portal para «atlantida». …
Ciclo de vida: cerrar y volver a abrir
 [13] Thalia pide "puerto" otra vez -> … (¿instancia nueva? SÍ, viajeros: 0)
```

## 6. Pruebas ([PruebasMultiton.java](../pruebas/src/rpg/pruebas/PruebasMultiton.java))
- ✅ No hay constructores públicos: solo se obtiene con `obtenerInstancia`.
- ✅ La **misma clave** devuelve siempre la **misma instancia**; **claves distintas**, instancias distintas.
- ✅ La clave se **normaliza** (mayúsculas y espacios).
- ✅ Clave **inválida** → `IllegalArgumentException`; clave **inexistente** → `NoSuchElementException`, sin crear nada.
- ✅ **Ciclo de vida**: cerrar, usar un portal cerrado, reabrir y cerrar todos.
- ✅ **100 hilos** piden la misma clave: se crea una sola instancia.

## 7. Ventajas y limitaciones
| 👍 Ventajas | 👎 Limitaciones |
|---|---|
| Garantiza una sola instancia por clave: estado coherente | Es estado global: introduce dependencias ocultas, como el Singleton |
| Punto de acceso sencillo: se pide por su clave | Si nadie cierra las instancias, el registro crece (posible fuga de memoria) |
| Crea cada instancia solo cuando alguien la pide | Complica las pruebas: hay que limpiar el registro entre una y otra |
| Centraliza la validación de las claves | Con varios hilos el registro debe ser seguro |

## 8. Relación con otros patrones y principios
- **Singleton:** es el caso particular con una sola clave (ver la tabla de diferencias).
- **Flyweight:** también usa un registro por clave, pero para compartir objetos **inmutables** y ahorrar memoria; el Multiton guarda objetos **con estado** e identidad propia.
- **Static Factory Method:** `obtenerInstancia(clave)` es un método de fábrica estático que no siempre crea un objeto nuevo.
- **Lazy Initialization:** cada instancia se crea bajo demanda, en la primera petición de su clave.
- **Service Locator:** también es un registro por clave, pero de servicios que **otro** registra; en el Multiton la propia clase crea sus instancias.
