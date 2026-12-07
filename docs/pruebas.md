# 🧪 Pruebas · Patrón Multiton

## Estrategia
- **Pruebas unitarias automáticas** escritas en Java puro.
- Se usa un **mini marco de pruebas propio** ([Verificador.java](../pruebas/src/rpg/pruebas/Verificador.java))
  para no depender de JUnit ni de descargas: el proyecto se prueba solo con el JDK.
- Verifican la **propiedad esencial del patrón** comparando identidades (`==`), no contenidos.
- Cada prueba empieza con `Portal.cerrarTodos()` para no depender del estado que dejó la anterior
  (el registro es estático y, por tanto, compartido).
- [EjecutorDePruebas.java](../pruebas/src/rpg/pruebas/EjecutorDePruebas.java) termina con
  código de salida `0` si todo pasa y `1` si algo falla (útil para integración continua).

## Cómo ejecutarlas
```powershell
.\scripts\probar.ps1      # Windows
./scripts/probar.sh       # Linux / macOS / Git Bash
```

## Casos de prueba ([PruebasMultiton.java](../pruebas/src/rpg/pruebas/PruebasMultiton.java))
| # | Prueba | Qué demuestra |
|---|---|---|
| 1 | No hay constructores públicos | Por reflexión: 0 constructores públicos |
| 2 | La misma clave devuelve la misma instancia | `a == b` |
| 3 | Claves distintas devuelven instancias distintas | `capital != puerto`; 2 claves activas |
| 4 | La clave se normaliza | `"  Capital "` y `"CAPITAL"` devuelven el mismo objeto |
| 5 | El estado se comparte por clave | Contadores: capital 2, puerto 1 |
| 6 | Clave inválida (`null` o vacía) | `IllegalArgumentException` |
| 7 | Clave inexistente | `NoSuchElementException`; el registro no cambia |
| 8 | `existeInstancia` no crea el portal | Consulta sin efectos |
| 9 | Cerrar saca la instancia del registro | La referencia antigua lanza `IllegalStateException` |
| 10 | Tras cerrar, la misma clave crea una instancia nueva | Objeto distinto, contador en 0 |
| 11 | `cerrarTodos` vacía el registro | 0 claves activas |
| 12 | 100 hilos piden la misma clave | 1 sola instancia creada |

## Último resultado
Ejecutado el 06/12/2026 con OpenJDK 26 en Windows 11:
```text
PRUEBAS AUTOMÁTICAS - PATRÓN MULTITON

== Multiton - Portal ==
  [OK]    no hay constructores públicos: solo se obtiene con obtenerInstancia
  [OK]    la misma clave devuelve siempre la misma instancia
  [OK]    claves distintas devuelven instancias distintas
  [OK]    la clave se normaliza: mayúsculas y espacios no crean otra instancia
  [OK]    el estado se comparte entre quienes usan la misma clave y no entre claves
  [OK]    una clave inválida (null o vacía) lanza IllegalArgumentException
  [OK]    una clave inexistente lanza NoSuchElementException y no crea nada
  [OK]    existeInstancia consulta el registro sin crear el portal
  [OK]    ciclo de vida: cerrar saca la instancia del registro y la deja inutilizable
  [OK]    ciclo de vida: tras cerrar, la misma clave crea una instancia nueva
  [OK]    cerrarTodos vacía el registro
  [OK]    100 hilos piden la misma clave a la vez: se crea una sola instancia

------------------------------------------------------------
Pruebas superadas: 12
Pruebas fallidas:  0
RESULTADO: TODAS LAS PRUEBAS PASARON
------------------------------------------------------------
```
Además, el código compila con `javac -Xlint:all` **sin ningún aviso**.
