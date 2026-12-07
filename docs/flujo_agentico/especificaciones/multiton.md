# Especificación de caso de uso · Multiton

## 1. Datos generales
| Campo | Valor |
|---|---|
| Patrón | Multiton (Instancia por clave) |
| Temática | Videojuego de rol (RPG) «Reino de Patrones» |
| Caso de uso | Viajar por la red de portales del reino |
| Paquete Java | `rpg.patrones.multiton` |

## 2. Problema
Cada ciudad tiene un portal con su propio contador de viajeros. Si cada héroe creara su objeto
`Portal`, habría varios portales para la misma ciudad y el estado sería incoherente.

## 3. Solución con el patrón
`Portal` tiene constructor privado y un registro estático por clave. `obtenerInstancia(clave)`
devuelve la instancia registrada o la crea la primera vez. Las claves se validan y el ciclo de
vida se controla con `cerrar` y `cerrarTodos`.

## 4. Clases y roles
| Clase | Tipo | Rol en el patrón | Responsabilidad |
|---|---|---|---|
| `Portal` | clase | **Multiton** (y su registro) | Garantizar un portal por ciudad y transportar viajeros |
| `DemostracionMultiton` | clase | Cliente | Ejecutar el caso de uso con tres héroes |

## 5. Flujo del caso de uso
1. El registro empieza vacío.
2. Kael, Lyra y Thalia piden «capital» (Thalia como «  Capital »): reciben el mismo portal.
3. Kael pide «puerto»: recibe otro portal.
4. Los héroes cruzan los portales: el contador se comparte por clave.
5. Se piden una clave vacía, una nula y «atlantida»: se rechazan sin crear nada.
6. Se cierra el portal del puerto, se intenta usar y se vuelve a pedir (instancia nueva).

## 6. Casos de prueba
| # | Descripción | Resultado esperado |
|---|---|---|
| 1 | Constructores públicos | Ninguno |
| 2 | Misma clave dos veces | Mismo objeto |
| 3 | Dos claves | Objetos distintos |
| 4 | Clave con mayúsculas y espacios | Mismo objeto |
| 5 | Viajes por clave | Contadores independientes |
| 6 | Clave `null` o vacía | `IllegalArgumentException` |
| 7 | Clave «atlantida» | `NoSuchElementException` |
| 8 | `existeInstancia` | No crea el portal |
| 9 | Usar un portal cerrado | `IllegalStateException` |
| 10 | Pedir una clave cerrada | Instancia nueva |
| 11 | `cerrarTodos` | Registro vacío |
| 12 | 100 hilos, misma clave | 1 sola instancia |

## 7. Criterios de aceptación
- [x] Compila sin avisos.
- [x] Todas las pruebas pasan.
- [x] Todo el código está comentado y en español.
- [x] La misma clave devuelve el mismo objeto y claves distintas devuelven objetos diferentes.
- [x] Está definido el comportamiento ante claves inválidas e inexistentes y el ciclo de vida.
- [x] El README explica la diferencia frente a Singleton.
