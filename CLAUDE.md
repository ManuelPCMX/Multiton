# Reglas del proyecto «Reino de Patrones — Multiton»

Este archivo lo lee Claude Code automáticamente. Define las convenciones que
**todos los agentes** del flujo agéntico deben respetar.

## Objetivo
Caso de uso en Java que pone en práctica el patrón **Multiton**
(Instancia por clave) dentro de la temática de un **videojuego de rol (RPG)**
original llamado «Reino de Patrones».

Caso de uso actual: **La red de portales** (viajar por la red de portales del reino).

## Convenciones obligatorias
1. **Todo en español**: nombres de clases, métodos, variables, comentarios,
   mensajes de consola y documentación. Se permiten el nombre en inglés del
   patrón (Multiton) y las palabras clave de Java.
2. **Identificadores sin tildes ni ñ** (por ejemplo `obtenerDanio`) para evitar
   problemas de codificación. Los textos (`String`) y comentarios sí llevan tildes.
3. **Cada clase y cada método público lleva Javadoc** explicando qué hace y qué
   rol cumple en el patrón.
4. **Código del patrón** en `codigo-fuente/src/rpg/patrones/multiton/`, con la
   clase `DemostracionMultiton` que ejecuta el caso de uso paso a paso desde `rpg.Principal`.
5. **Reglas del patrón**:
   - `Portal` tiene **constructor privado**; la única forma de obtener uno es `Portal.obtenerInstancia(clave)`.
   - **Misma clave → mismo objeto; claves distintas → objetos distintos.** El registro es un `ConcurrentHashMap` y se crea con `computeIfAbsent`.
   - Clave inválida → `IllegalArgumentException`; clave inexistente → `NoSuchElementException`. Nunca se devuelve `null`.
6. **Pruebas sin dependencias externas** en `pruebas/src/rpg/pruebas/`
   (`PruebasMultiton`, registrada en `EjecutorDePruebas`).
7. **Documentación del patrón**:
   - Diagramas UML: `docs/uml/diagrama-clases.svg` y `docs/uml/diagrama-secuencia.svg` (**solo SVG**).
   - Infografía: `docs/infografia_patron.png` (fuente: `docs/fuentes/infografia_patron.svg`).
     Debe tener **íconos e ilustraciones**, no solo texto.
   - Documento: `docs/multiton.md` y flujo agéntico: `docs/flujo_agentico.md`.
   - Especificación: `docs/flujo_agentico/especificaciones/multiton.md`.
8. Las imágenes se escriben en **SVG**; solo la infografía y el diagrama del flujo se exportan a PNG con
   `scripts/generar-imagenes.ps1`.

## Comandos
| Acción | Windows (PowerShell) | Linux / macOS / Git Bash |
|---|---|---|
| Compilar | `.\scripts\compilar.ps1` | `./scripts/compilar.sh` |
| Ejecutar | `.\scripts\ejecutar.ps1` | `./scripts/ejecutar.sh` |
| Probar | `.\scripts\probar.ps1` | `./scripts/probar.sh` |
| Imágenes PNG | `.\scripts\generar-imagenes.ps1` | — |

## Definición de «terminado»
- `probar` termina con **0 pruebas fallidas** y el compilador no muestra avisos.
- La demostración se ejecuta sin errores y muestra la reutilización por clave, el rechazo de claves inválidas e inexistentes y el ciclo de vida.
- Existen el código, las pruebas, los diagramas, la infografía, la documentación
  y la especificación del patrón, y el `README.md` está actualizado.
