# 🌀 Patrón Multiton · Reino de Patrones

### Instancia por clave — La red de portales

> Proyecto de **Ingeniería de Software** que implementa en Java el patrón
> **Multiton** (instancia por clave) mediante un caso de uso de **«Reino de
> Patrones»**, un videojuego de rol (RPG) original. Cada ciudad del reino tiene
> **un único portal mágico**: `Portal.obtenerInstancia("capital")` devuelve
> **siempre el mismo objeto** para la misma clave y **objetos distintos** para
> claves distintas. Las claves inválidas o inexistentes se rechazan con una
> excepción y el ciclo de vida de las instancias está definido.
> El proyecto incluye un **flujo agéntico** de 5 agentes de IA y la validación
> humana del equipo.

☕ Java 17+ (probado con OpenJDK 26) · 🧪 12 pruebas, 0 fallidas · 📐 2 diagramas UML (SVG) · 🖼️ 1 infografía · 🤖 5 agentes · 🇪🇸 100 % en español

![Infografía del patrón Multiton](docs/infografia_patron.png)

---

## 📑 Contenido
1. [Problema y caso de uso](#-problema-y-caso-de-uso)
2. [Patrón aplicado](#-patrón-aplicado)
3. [Diferencia con Singleton, claves y ciclo de vida](#-diferencia-con-singleton-claves-y-ciclo-de-vida)
4. [Estructura de carpetas](#-estructura-de-carpetas)
5. [Requisitos](#-requisitos)
6. [Instrucciones para ejecutar](#-instrucciones-para-ejecutar)
7. [Diagramas UML](#-diagramas-uml)
8. [Pruebas](#-pruebas)
9. [Flujo agéntico](#-flujo-agéntico)
10. [Documentación](#-documentación)
11. [Cumplimiento de la tarea](#-cumplimiento-de-la-tarea)
12. [Tecnologías y referencias](#-tecnologías-y-referencias)

---

## 🎮 Problema y caso de uso

| | |
|---|---|
| **Problema** | Cada ciudad del reino tiene un portal mágico que cuenta los viajeros que lo cruzan. Si cada héroe creara su propio objeto `Portal` para la capital, habría varios portales «a la capital» con contadores distintos y el estado del juego sería incoherente. Tampoco sirve un Singleton, porque no hay un solo portal: hay **uno por ciudad**. |
| **Caso de uso** | **Viajar por la red de portales del reino.** Kael, Lyra y Thalia piden portales por el nombre de la ciudad. Quienes piden la misma ciudad reciben el mismo portal (y comparten su contador de viajeros); quien pide otra ciudad recibe otro portal. |
| **Actor** | Los héroes que viajan por el reino, representados por la clase cliente `DemostracionMultiton`. |
| **Variantes** | **Misma clave** (misma instancia, incluso escrita con mayúsculas o espacios), **claves distintas** (instancias distintas), **clave inválida** (`null` o vacía), **clave inexistente** (ciudad desconocida) y **ciclo de vida** (cerrar un portal y volver a pedirlo). |

---

## 💡 Patrón aplicado

> El **Multiton** generaliza el Singleton: en lugar de una única instancia en todo el programa, la clase mantiene un **registro de instancias por clave**. Para cada clave existe **como máximo una instancia**; la misma clave devuelve siempre el mismo objeto y claves distintas devuelven objetos distintos. La clase controla la creación con un **constructor privado**.

| Rol del patrón | Clase | Archivo |
|---|---|---|
| **Multiton** | `Portal` (constructor privado + `obtenerInstancia(clave)`) | [Portal.java](codigo-fuente/src/rpg/patrones/multiton/Portal.java) |
| **Registro de instancias** | `Portal.REGISTRO` (`ConcurrentHashMap<String, Portal>`) | [Portal.java](codigo-fuente/src/rpg/patrones/multiton/Portal.java) |
| Claves admitidas | `Portal.CIUDADES_CONOCIDAS` (aldea, capital, fortaleza, puerto) | [Portal.java](codigo-fuente/src/rpg/patrones/multiton/Portal.java) |
| Cliente | `DemostracionMultiton` (los héroes Kael, Lyra y Thalia) | [DemostracionMultiton.java](codigo-fuente/src/rpg/patrones/multiton/DemostracionMultiton.java) |

**El registro y el punto de acceso por clave:**
```java
public final class Portal {
    private static final List<String> CIUDADES_CONOCIDAS = List.of("aldea", "capital", "fortaleza", "puerto");
    private static final Map<String, Portal> REGISTRO = new ConcurrentHashMap<>();

    private Portal(String ciudad) { … }                 // nadie más puede crear portales

    public static Portal obtenerInstancia(String clave) {
        String ciudad = normalizar(clave);              // null o vacía -> IllegalArgumentException
        if (!CIUDADES_CONOCIDAS.contains(ciudad)) {     // inexistente  -> NoSuchElementException
            throw new NoSuchElementException("No existe ningún portal para «" + clave.trim()
                    + "». Ciudades conocidas: " + String.join(", ", CIUDADES_CONOCIDAS) + ".");
        }
        return REGISTRO.computeIfAbsent(ciudad, Portal::new);   // crea solo la primera vez
    }
}
```

**El cliente pide instancias por clave:**
```java
Portal deKael = Portal.obtenerInstancia("capital");
Portal deLyra = Portal.obtenerInstancia("capital");
Portal delPuerto = Portal.obtenerInstancia("puerto");

deKael == deLyra;       // true  -> misma clave, mismo objeto
deKael == delPuerto;    // false -> otra clave, otro objeto
```

---

## 🔑 Diferencia con Singleton, claves y ciclo de vida

### Diferencia frente a Singleton

| | Singleton | Multiton (este proyecto) |
|---|---|---|
| **¿Cuántas instancias?** | **Una** en todo el programa | **Una por clave** (aquí, una por ciudad) |
| **Punto de acceso** | `obtenerInstancia()` sin parámetros | `obtenerInstancia(clave)` |
| **Dónde se guarda** | En un único campo `static` | En un **registro** `Map<clave, instancia>` |
| **Estado compartido** | Entre **todos** los clientes | Solo entre los clientes que usan **la misma clave** |
| **Ejemplo en el RPG** | Un único `GestorDelJuego` | Un `Portal` para la capital, otro para el puerto… |
| **Constructor** | Privado | Privado |

Dicho de otro modo: **un Singleton es un Multiton con una sola clave**. En la
demostración, Kael y Lyra piden `"capital"` y reciben **el mismo** portal (su
contador llega a 2), mientras que el portal del `"puerto"` es **otro objeto**
con su propio contador.

### Comportamiento ante claves inválidas o inexistentes

| Clave recibida | Comportamiento | ¿Se crea algo? |
|---|---|---|
| `"capital"`, `"  Capital "`, `"CAPITAL"` | Se **normaliza** (sin espacios y en minúsculas): todas son la misma clave | Solo la primera vez |
| `null`, `""` o solo espacios (**inválida**) | `IllegalArgumentException`: «La clave del portal (la ciudad) no puede estar vacía.» | No |
| `"atlantida"` (**inexistente**: no es una ciudad conocida) | `NoSuchElementException`: «No existe ningún portal para «atlantida». Ciudades conocidas: aldea, capital, fortaleza, puerto.» | No |

Nunca se devuelve `null` y una clave rechazada **no deja rastro** en el registro.
Para preguntar sin provocar la creación existe `Portal.existeInstancia(clave)`.

### Ciclo de vida de las instancias

| Etapa | Qué ocurre |
|---|---|
| **Creación** | **Bajo demanda**: el portal de una ciudad se crea la primera vez que alguien pide su clave. El registro empieza vacío |
| **Vida** | Mientras esté en el registro, todas las peticiones de esa clave devuelven ese mismo objeto y comparten su estado |
| **Cierre** | `Portal.cerrar(clave)` lo **saca del registro** y lo marca como cerrado; usar una referencia antigua lanza `IllegalStateException` |
| **Reapertura** | Volver a pedir la clave crea una **instancia nueva**, con el contador en cero |
| **Fin** | `Portal.cerrarTodos()` vacía el registro (se usa al final de la partida y entre pruebas) |

**Concurrencia:** el registro es un `ConcurrentHashMap` y la creación usa
`computeIfAbsent`, que es atómico: aunque 100 hilos pidan la misma clave a la
vez, se crea **una sola** instancia (hay una prueba que lo verifica).

---

## 📁 Estructura de carpetas

```text
📦 Multiton/
│
├── 📘 README.md                          ← este documento
├── 📏 CLAUDE.md                          ← reglas comunes para los agentes de IA
├── 🙈 .gitignore / .gitattributes
│
├── 🤖 .claude/                           ← implementación del flujo agéntico
│   ├── agents/                           ← los 5 agentes especializados
│   │   ├── analista-de-patrones.md
│   │   ├── desarrollador-java.md
│   │   ├── probador-java.md
│   │   ├── documentador-tecnico.md
│   │   └── revisor-de-calidad.md
│   └── commands/
│       └── construir-caso-de-uso.md      ← orquestador: /construir-caso-de-uso
│
├── ☕ codigo-fuente/                      ← CÓDIGO JAVA
│   └── src/rpg/
│       ├── Principal.java                ← punto de entrada (main)
│       ├── utilidades/
│       │   └── Consola.java              ← formato de la salida por consola
│       └── patrones/multiton/           ← CLASES DEL PATRÓN
│           ├── Portal.java                ← «Multiton»: registro de instancias por clave
│           ├── DemostracionMultiton.java  ← «Cliente»: ejecuta el caso de uso
│
├── 🧪 pruebas/                           ← PRUEBAS AUTOMÁTICAS
│   └── src/rpg/pruebas/
│       ├── Verificador.java               ← mini marco de pruebas (sin dependencias)
│       ├── PruebasMultiton.java           ← pruebas del patrón
│       └── EjecutorDePruebas.java         ← ejecuta las pruebas
│
├── 📚 docs/                              ← DOCUMENTACIÓN Y ENTREGABLES
│   ├── flujo_agentico.md                 ← flujo de trabajo asistido (entregable 4)
│   ├── infografia_patron.png             ← infografía del patrón (entregable 6)
│   ├── uml/                              ← diagramas UML, solo SVG (entregable 5)
│   │   ├── diagrama-clases.svg
│   │   └── diagrama-secuencia.svg
│   ├── README.md                         ← índice de la documentación
│   ├── multiton.md                       ← el patrón explicado a fondo
│   ├── diagramas-uml.md                  ← notación de los diagramas
│   ├── guia-de-ejecucion.md              ← requisitos y solución de problemas
│   ├── pruebas.md                        ← estrategia y resultados
│   ├── fuentes/
│   │   └── infografia_patron.svg         ← fuente editable de la infografía
│   └── flujo_agentico/                   ← material de apoyo del flujo agéntico
│       ├── bitacora.md                   ← registro de ejecuciones y correcciones
│       ├── diagrama-flujo-agentico.svg / .png
│       ├── especificaciones/multiton.md
│       └── plantillas/especificacion-caso-de-uso.md
│
└── ⚙️ scripts/                            ← AUTOMATIZACIÓN
    ├── compilar.ps1 / compilar.sh
    ├── ejecutar.ps1 / ejecutar.sh
    ├── probar.ps1   / probar.sh
    └── generar-imagenes.ps1              ← exporta la infografía SVG a PNG
```

> La carpeta `bin/` se crea al compilar y no se sube al repositorio.

---

## 🧰 Requisitos

- **JDK 17 o superior** (probado con OpenJDK 26). `java -version` y `javac -version` deben funcionar.
- No se necesita Maven, Gradle, ninguna librería externa ni conexión a internet.
- Opcional: PowerShell (Windows) o Bash (Linux, macOS o Git Bash) para los scripts.

---

## 🚀 Instrucciones para ejecutar

Desde la carpeta raíz del proyecto:

**Windows (PowerShell)**
```powershell
.\scripts\ejecutar.ps1     # compila y ejecuta el caso de uso
.\scripts\probar.ps1       # compila y ejecuta las pruebas
```

**Linux / macOS / Git Bash**
```bash
./scripts/ejecutar.sh
./scripts/probar.sh
```

**Manual (sin scripts)**
```bash
javac -encoding UTF-8 -d bin/app $(find codigo-fuente/src -name "*.java")
java -Dstdout.encoding=UTF-8 -cp bin/app rpg.Principal
```

Si PowerShell bloquea los scripts: `powershell -ExecutionPolicy Bypass -File .\scripts\ejecutar.ps1`.
Más detalles en la [guía de ejecución](docs/guia-de-ejecucion.md).

### Salida del programa

La demostración muestra la **reutilización por clave**, las **claves distintas**, el rechazo de
claves **inválidas e inexistentes** y el **ciclo de vida** de un portal.

```text
======================================================================
  PATRÓN MULTITON  -  LA RED DE PORTALES DEL REINO
======================================================================

  El registro empieza vacío (creación diferida)
----------------------------------------------------------------------
   * Ciudades conocidas (claves admitidas): aldea, capital, fortaleza, puerto
   * Portales activos: []

  Misma clave -> misma instancia
----------------------------------------------------------------------
   [1] Kael pide "capital"      -> portal a capital, objeto #14dad5dc (se abre el portal)
   [2] Lyra pide "capital"      -> portal a capital, objeto #14dad5dc (se reutiliza)
   [3] Thalia pide "  Capital " -> portal a capital, objeto #14dad5dc (la clave se normaliza)
   * ¿Los tres recibieron el mismo portal? SÍ

  Claves distintas -> instancias distintas
----------------------------------------------------------------------
   [4] Kael pide "puerto"       -> portal a puerto, objeto #73d16e93 (se abre otro portal)
   * ¿El portal del puerto es distinto del de la capital? SÍ
   * Portales activos: [capital, puerto]

  El estado se comparte por clave
----------------------------------------------------------------------
   [5] Kael cruza el portal y llega a capital [viajeros: 1]
   [6] Lyra cruza el portal y llega a capital [viajeros: 2]
   [7] Thalia cruza el portal y llega a puerto [viajeros: 1]
   * Viajeros a la capital: 2  |  Viajeros al puerto: 1

  Claves inválidas e inexistentes
----------------------------------------------------------------------
   [8] obtenerInstancia("") -> clave inválida: La clave del portal (la ciudad) no puede estar vacía.
   [9] obtenerInstancia(null) -> clave inválida: La clave del portal (la ciudad) no puede estar vacía.
   [10] obtenerInstancia("atlantida") -> clave inexistente: No existe ningún portal para «atlantida». Ciudades conocidas: aldea, capital, fortaleza, puerto.
   * Portales activos (no se creó ninguno nuevo): [capital, puerto]

  Ciclo de vida: cerrar y volver a abrir
----------------------------------------------------------------------
   [11] Portal.cerrar("puerto") -> cerrado: SÍ | activos: [capital]
   [12] Thalia usa el portal cerrado -> rechazada: El portal de puerto está cerrado: pide uno nuevo con Portal.obtenerInstancia("puerto").
   [13] Thalia pide "puerto" otra vez -> portal a puerto, objeto #33909752 (¿instancia nueva? SÍ, viajeros: 0)
   * Thalia cruza el portal y llega a puerto [viajeros: 1]

  Resumen
----------------------------------------------------------------------
   * Portales activos: 2 -> uno por cada clave pedida [capital, puerto]
   * Un Singleton tendría UNA instancia en total; el Multiton tiene UNA POR CLAVE.
   * Fin de la partida: Portal.cerrarTodos() -> activos: []

Fin de la aventura. ¡Gracias por jugar en el Reino de Patrones!
```
Los identificadores `#…` son la identidad de cada objeto en memoria y **cambian en cada
> ejecución**; lo importante es que coinciden para la misma clave y difieren entre claves.
---

## 📐 Diagramas UML

Se entregan **únicamente en formato SVG** dentro de [`docs/uml/`](docs/uml/).

| Diagrama de clases (roles del patrón) | Diagrama de secuencia (caso de uso) |
|:-:|:-:|
| [<img src="docs/uml/diagrama-clases.svg" width="420">](docs/uml/diagrama-clases.svg) | [<img src="docs/uml/diagrama-secuencia.svg" width="420">](docs/uml/diagrama-secuencia.svg) |

Notación explicada en [docs/diagramas-uml.md](docs/diagramas-uml.md).

---

## 🧪 Pruebas

**12 pruebas superadas · 0 fallidas** · compilación con `javac -Xlint:all` sin avisos.

- ✅ No hay constructores públicos: solo se obtiene con `obtenerInstancia`.
- ✅ La **misma clave** devuelve siempre la **misma instancia**; **claves distintas**, instancias distintas.
- ✅ La clave se **normaliza** (mayúsculas y espacios).
- ✅ Clave **inválida** → `IllegalArgumentException`; clave **inexistente** → `NoSuchElementException`, sin crear nada.
- ✅ **Ciclo de vida**: cerrar, usar un portal cerrado, reabrir y cerrar todos.
- ✅ **100 hilos** piden la misma clave: se crea una sola instancia.

Detalle y resultado completo en [docs/pruebas.md](docs/pruebas.md).

---

## 🤖 Flujo agéntico

El proyecto incluye un **flujo agéntico para Claude Code**: un orquestador
(`/construir-caso-de-uso`) coordina a **5 agentes especializados** (analista,
desarrollador, probador, documentador y revisor), y el **equipo valida** cada
resultado antes de entregarlo.

![Flujo agéntico](docs/flujo_agentico/diagrama-flujo-agentico.png)

Objetivo, entradas, pasos, agentes y herramientas, archivos generados y
validación humana: **[docs/flujo_agentico.md](docs/flujo_agentico.md)**.

---

## 📚 Documentación

| Documento | Contenido |
|---|---|
| [docs/flujo_agentico.md](docs/flujo_agentico.md) | Flujo de trabajo asistido por IA y validación humana |
| [docs/uml/](docs/uml/) | Diagrama de clases y diagrama de secuencia (SVG) |
| [docs/infografia_patron.png](docs/infografia_patron.png) | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| [docs/multiton.md](docs/multiton.md) | Definición, caso de uso, participantes, código, ventajas y limitaciones |
| [docs/guia-de-ejecucion.md](docs/guia-de-ejecucion.md) | Requisitos, ejecución y solución de problemas |
| [docs/pruebas.md](docs/pruebas.md) | Estrategia de pruebas y resultados |
| [CLAUDE.md](CLAUDE.md) | Reglas comunes que respetan todos los agentes |

---

## ✅ Cumplimiento de la tarea

**Criterios de aceptación del patrón Multiton**

| Criterio | Dónde se cumple |
|---|---|
| Mantiene un registro de instancias por clave: la misma clave devuelve el mismo objeto y claves distintas devuelven objetos diferentes | `Portal.REGISTRO` + `obtenerInstancia(clave)` con `computeIfAbsent` ([Portal.java](codigo-fuente/src/rpg/patrones/multiton/Portal.java)) |
| Define y documenta el comportamiento ante claves inválidas o inexistentes y el ciclo de vida de las instancias | `IllegalArgumentException` / `NoSuchElementException`; `cerrar` y `cerrarTodos`. Ver [Diferencia con Singleton, claves y ciclo de vida](#-diferencia-con-singleton-claves-y-ciclo-de-vida) |
| Demuestra en ejecución la reutilización por clave | [Salida del programa](#salida-del-programa): pasos 1–3 (mismo objeto para «capital»), 4 (otro objeto para «puerto») y 5–7 (estado compartido por clave) |
| Explica en el README la diferencia frente a Singleton | Tabla [Diferencia frente a Singleton](#diferencia-frente-a-singleton) |

**Entregables obligatorios**

| # | Entregable | Dónde |
|:-:|---|---|
| 1 | URL del repositorio Git | <https://github.com/ManuelPCMX/Multiton> |
| 2 | Código Java ejecutable, organizado en carpetas y en español | [`codigo-fuente/`](codigo-fuente/), [`pruebas/`](pruebas/), [`scripts/`](scripts/) |
| 3 | README con problema, caso de uso, patrón, estructura, requisitos y ejecución | Este archivo |
| 4 | `docs/flujo_agentico.md` | [docs/flujo_agentico.md](docs/flujo_agentico.md) |
| 5 | UML de clases y de secuencia, solo SVG, en `docs/uml/` | [docs/uml/](docs/uml/) |
| 6 | `docs/infografia_patron.png` | [docs/infografia_patron.png](docs/infografia_patron.png) |

---

## 🔧 Tecnologías y referencias

**Tecnologías:** Java 17+ (OpenJDK 26) · PowerShell / Bash · SVG · Git · Claude Code (agentes y comandos).

**Referencias**
- Gamma, E., Helm, R., Johnson, R. y Vlissides, J. (1994). *Design Patterns: Elements of Reusable Object-Oriented Software* (Singleton, consecuencia «permite un número variable de instancias»). Addison-Wesley.
- Bloch, J. (2018). *Effective Java* (3.ª ed.), ítem 1 (clases con control de instancias). Addison-Wesley.
- Goetz, B. et al. (2006). *Java Concurrency in Practice* (`ConcurrentHashMap` y operaciones atómicas). Addison-Wesley.
- Oracle. *Documentación de `ConcurrentHashMap.computeIfAbsent`*. https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html

---

<p align="center">⚔️ Reino de Patrones · Patrón Multiton · Ingeniería de Software</p>
