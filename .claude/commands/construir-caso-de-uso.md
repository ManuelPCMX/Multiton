---
description: Orquesta el flujo agéntico completo para construir el caso de uso del patrón Multiton (análisis, código, pruebas, documentación y revisión).
argument-hint: [temática]   ej.: rpg
---

# Orquestador del flujo agéntico · Patrón Multiton

Construye (o reconstruye) el caso de uso del patrón **Multiton**
con la temática **$ARGUMENTS** (si no se indica, usa «videojuego de rol (RPG)»)
siguiendo este flujo. Usa la herramienta Agent para delegar en cada subagente
de `.claude/agents/` y **no avances al paso siguiente hasta que el actual esté
aprobado**.

## Paso 1 · Análisis 🔍
Invoca a **analista-de-patrones** con el patrón Multiton y la temática.
La especificación debe incluir: las **claves admitidas**, qué ocurre con una clave **inválida** y
con una **inexistente**, y el **ciclo de vida** de las instancias.
Resultado esperado: `docs/flujo_agentico/especificaciones/multiton.md`.

## Paso 2 · Desarrollo 👨‍💻
Invoca a **desarrollador-java** con la ruta de la especificación.
Resultado esperado: código en `codigo-fuente/src/rpg/patrones/multiton/`,
compilado sin avisos. El constructor debe ser privado y la creación en el registro, atómica.

## Paso 3 · Pruebas 🧪
Invoca a **probador-java**. Las pruebas deben comparar identidades (`==`) y limpiar el registro antes de cada caso.
- Si el informe es ❌ **FALLOS** → vuelve al Paso 2 pasando el informe al
  desarrollador. Máximo **3 vueltas**; si siguen los fallos, detente e informa
  al usuario.

## Paso 4 · Documentación 📝
Invoca a **documentador-tecnico**: diagramas UML, infografía (con íconos e
ilustraciones), documento `.md`, PNG y README (que debe explicar la diferencia frente a Singleton).

## Paso 5 · Revisión ✅
Invoca a **revisor-de-calidad**.
- Si responde ❌ **CAMBIOS NECESARIOS** → envía cada cambio al agente
  responsable indicado y repite la revisión (máximo 2 vueltas).

## Cierre
Muestra al usuario:
1. Tabla de archivos creados por tipo (código, pruebas, diagramas, docs).
2. Resultado de las pruebas (superadas / fallidas).
3. Registra la ejecución en `docs/flujo_agentico/bitacora.md` (fecha, vueltas de
   corrección y resultado).
