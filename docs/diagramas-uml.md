# 📐 Diagramas UML · Patrón Multiton

Diagramas necesarios para entender el caso de uso **La red de portales**. Están en
formato **SVG** (vectorial). Se entregan **únicamente en SVG** dentro de `docs/uml/`.

| Archivo | Qué muestra |
|---|---|
| [diagrama-clases.svg](uml/diagrama-clases.svg) | La clase **Multiton** con su registro estático, el cliente y un ejemplo del contenido del registro en ejecución |
| [diagrama-secuencia.svg](uml/diagrama-secuencia.svg) | El **flujo** del caso de uso: primera petición de una clave (se crea), segunda petición (se reutiliza), otra clave (otra instancia) y clave inexistente |

## Notación usada
| Símbolo | Significado |
|---|---|
| `«interface»`, `«cliente»`… | Estereotipo: tipo de elemento o rol en el patrón |
| `+` / `−` / `~` | Público / privado / visible solo en el paquete |
| Texto subrayado | Miembro `static` |
| Línea punteada con triángulo hueco ┄▷ | Realización (`implements`) |
| Línea continua con flecha abierta ──> | Asociación (una clase guarda a la otra en un campo) |
| Línea punteada con flecha abierta ┄> | Dependencia («usa», «create») |
| Flecha con punta rellena → (secuencia) | Llamada a un método |
| Flecha punteada ┄> (secuencia) | Retorno, creación («create») o excepción (en rojo) |
| Marco `alt […]` | Camino alternativo (aquí, la clave inexistente) |
| Caja «objetos en ejecución» | No es una clase: muestra qué contiene el registro durante la demostración |
| Círculos numerados | Orden de los pasos del flujo |

## Diagrama de clases
![Diagrama de clases](uml/diagrama-clases.svg)

## Diagrama de secuencia
![Diagrama de secuencia](uml/diagrama-secuencia.svg)
