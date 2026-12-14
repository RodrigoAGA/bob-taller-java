# Lab 01 — Fundamentos: entender, explicar, documentar y generar código con Bob

**Sesión 1 · 2 horas**

Llegas a un equipo nuevo y te asignan la **API de Cuentas de Ahorro**. Nadie te la explicó, tiene una
clase heredada del sistema anterior que nadie se atreve a tocar y te piden un endpoint nuevo. En este lab
haces todo eso conversando con Bob: primero entiendes el código, después lo documentas, después generas
código nuevo y, al final, le dejas a Bob las reglas del equipo para que las siga siempre.

> **Los prompts son referenciales.** Puedes copiarlos o escribir el pedido con tus propias palabras. Bob
> no responde siempre igual, así que tu resultado puede ser distinto al de tu compañero: lo que importa es
> cumplir el **criterio de éxito** de cada paso.

## Agenda

| Bloque | Tiempo | Qué se ve |
|---|---|---|
| 01 · Conocer Bob | 15 min | Panel, modos, menciones con `@`, aprobaciones y rollback |
| 02 · Entender un proyecto que no conoces | 20 min | Modo Ask, visión general, diagrama y flujo de un caso |
| 03 · Explicar código heredado | 20 min | Reglas de negocio escondidas e inconsistencias |
| 04 · Documentar | 15 min | Javadoc y documentación de la API, revisión del cambio |
| 05 · Prompt engineering y generación de código | 30 min | Prompt vago vs. prompt estructurado, modo Plan → Agent |
| 06 · Estandarizar a Bob | 15 min | `/init`, `AGENTS.md` y reglas de proyecto |
| Cierre | 5 min | Resumen y qué viene en la sesión 2 |

Antes de empezar, completa el [Lab 00](../lab-00-preparacion/README.md).

---

## 01 · Conocer Bob (15 min)

### 1.1 Los tres modos

El selector de modos está a la izquierda de la caja de chat. También se cambia con `Ctrl + .`
(Windows) o `Command + .` (macOS).

| Modo | Para qué | ¿Modifica archivos? |
|---|---|---|
| **Ask** | Preguntar, entender y analizar código | No |
| **Plan** | Diseñar antes de implementar: analiza y arma un plan | Solo el plan |
| **Agent** | Escribir, modificar y refactorizar código, ejecutar comandos | Sí, con tu aprobación |

Regla práctica: **Ask para entender, Plan para pensar, Agent para hacer.**

### 1.2 Darle contexto con `@`

En la caja de chat escribe `@` y aparece una lista. Puedes mencionar:

| Mención | Ejemplo | Para qué |
|---|---|---|
| Archivo | `@/app/pom.xml` | Que Bob lea un archivo puntual (la ruta empieza con `/` desde la raíz) |
| Carpeta | `@/app/src/main/java/pe/demo/ahorros/service` | Los archivos de esa carpeta (no incluye subcarpetas) |
| Problemas | `@problems` | Los errores del panel de problemas |
| Terminal | `@terminal` | La salida reciente de la terminal |
| Git | `@git-changes` | Tus cambios sin confirmar |

Cuanto más preciso el `@`, menos contexto de más recibe Bob y más enfocada es la respuesta.

### 1.3 Primera tarea

Selecciona el modo **Ask** y envía:

```text
Describe en 5 líneas qué es este proyecto, con qué tecnologías está hecho y cómo se ejecuta.
Usa @/README.md y @/app/pom.xml.
```

**Criterio de éxito:** Bob menciona Java 17, Spring Boot, H2 y Maven Wrapper, sin inventar tecnologías
que no están.

### 1.4 Tú tienes el control

- Cuando Bob quiere editar un archivo o ejecutar un comando, **te pide aprobación**. Lee lo que propone
  antes de aprobar.
- Cada cambio queda en la vista **Archivos modificados** del chat, donde puedes ver las diferencias.
- Con el botón de **rollback** (al pasar el cursor sobre un mensaje tuyo) vuelves los archivos al
  estado anterior a ese mensaje.
- Usa **una tarea nueva por tema** (botón `+`). Una conversación larga mezcla contextos y gasta más.

---

## 02 · Entender un proyecto que no conoces (20 min)

Modo **Ask** en todo el bloque.

### 2.1 Visión general con diagrama

```text
Eres un desarrollador senior que recibe este proyecto por primera vez.
Analiza el código Java de la carpeta app/src/main/java (incluidas sus subcarpetas) y explícame:
1. Qué capas tiene y qué responsabilidad cumple cada clase.
2. Qué endpoints expone, con método HTTP y ruta.
3. Un diagrama Mermaid de componentes con las dependencias entre clases.
No propongas cambios todavía.
```

**Criterio de éxito:** aparecen las 4 capas (controller, service, repository, legacy), los 8 endpoints y
un diagrama que se dibuja en el chat.

### 2.2 Seguir un caso de punta a punta

```text
Explícame paso a paso qué pasa cuando un cliente hace un retiro con
POST /api/cuentas/{numero}/retiros, desde que llega la petición hasta que se guarda en la base de datos.
Usa @/app/src/main/java/pe/demo/ahorros/controller/CuentaController.java y
@/app/src/main/java/pe/demo/ahorros/service/CuentaService.java.
Al final, muéstralo como un diagrama de secuencia en Mermaid.
```

**Criterio de éxito:** el flujo menciona el cálculo del ITF y los dos movimientos que se registran
(`RET` e `ITF`).

### 2.3 Pregunta abierta

Escribe tú una pregunta sobre el proyecto, por ejemplo: *"¿Qué pasa si retiro más de lo que tengo en
la cuenta?"* o *"¿Qué pasa si la cuenta está inactiva?"*. Fíjate si Bob responde mirando el código o
suponiendo.

---

## 03 · Explicar código heredado (20 min)

La clase `legacy/CalcIntLeg.java` "viene del sistema anterior". Ábrela: nombres de una letra, números
mágicos y comentarios que quizás ya no dicen la verdad. Modo **Ask**.

### 3.1 Sacar las reglas de negocio

```text
Eres analista de negocio en una entidad financiera.
Lee @/app/src/main/java/pe/demo/ahorros/legacy/CalcIntLeg.java y extrae las reglas de negocio que
implementa, en una tabla con: tipo de cuenta, condición, tasa aplicada y ejemplo numérico.
Explica qué significan los parámetros tp, s, d y nr.
Escribe para alguien de negocio, no para un programador.
```

**Criterio de éxito:** una tabla con las reglas de `AHO`, `AHP` y `CTS`, incluida la penalización por
más de 4 retiros en el mes.

### 3.2 Encontrar inconsistencias

```text
Revisa @/app/src/main/java/pe/demo/ahorros/legacy/CalcIntLeg.java como lo haría un auditor.
Lista las inconsistencias entre lo que dicen los comentarios y lo que hace el código, y los riesgos de
precisión con dinero. Para cada punto, dime qué pregunta le harías al área de negocio antes de corregirlo.
No modifiques nada.
```

**Criterio de éxito:** Bob detecta, entre otros, que el comentario dice "base 365" y el código usa 360, y
que el dinero se maneja con `double`.

### 3.3 Preguntar sobre una selección

1. En `CalcIntLeg.java`, selecciona el método `itf`.
2. Clic derecho → opción de Bob para **agregar la selección al contexto** (o la bombilla que aparece al
   lado).
3. Pregunta:

```text
¿Cuánto ITF cobra este método por un retiro de 100 soles, de 1 000 y de 10 000? Muestra el cálculo.
¿Es correcto truncar en vez de redondear?
```

---

## 04 · Documentar (15 min)

Cambia al modo **Agent**. Ahora Bob sí va a modificar archivos.

### 4.1 Javadoc sin tocar la lógica

```text
Agrega Javadoc completo a @/app/src/main/java/pe/demo/ahorros/legacy/CalcIntLeg.java:
descripción de la clase, de cada método y de cada parámetro, en español.
Documenta lo que el código HACE hoy, no lo que dice el comentario antiguo; si hay una diferencia,
déjala señalada con una etiqueta "NOTA:".
No cambies ninguna línea de lógica ni nombres de variables.
```

Antes de aprobar, revisa la propuesta. Al terminar, abre **Archivos modificados** y verifica que solo
cambiaron comentarios.

**Criterio de éxito:** el diff solo tiene líneas de comentario.

### 4.2 Documentación de la API

```text
Crea docs/API.md con la documentación de los endpoints de
@/app/src/main/java/pe/demo/ahorros/controller/CuentaController.java:
para cada uno, método, ruta, parámetros, ejemplo de respuesta y un ejemplo de llamada con
Invoke-RestMethod de PowerShell. Usa los datos de @/app/src/main/resources/data.sql en los ejemplos.
```

**Criterio de éxito:** `docs/API.md` existe, tiene los 8 endpoints y los números de cuenta de los
ejemplos existen en `data.sql`.

### 4.3 Probar el rollback

Pasa el cursor sobre tu mensaje de 4.2 y usa el botón de **rollback**. Verifica que `docs/API.md`
desapareció. Vuelve a enviar el prompt si quieres conservarlo.

---

## 05 · Prompt engineering y generación de código (30 min)

Un buen prompt tiene cinco partes (guía oficial de IBM Bob):

| Parte | Para qué | Ejemplo |
|---|---|---|
| **Rol** | Desde qué perspectiva responde | "Eres un desarrollador Java senior en una entidad financiera" |
| **Instrucción** | Qué tarea hacer | "Crea el endpoint GET ..." |
| **Contexto** | Situación y restricciones | "No modifiques la clase legacy; usa BigDecimal" |
| **Ejemplo** | Patrón a seguir | "Sigue el estilo de `CuentaController`" |
| **Pista** | Forma de la respuesta | "Al final, lista los archivos que cambiaste" |

### 5.1 Primero, el prompt vago

Abre una **tarea nueva** (`+`), modo **Agent**, y envía:

```text
Agrega un endpoint de estado de cuenta.
```

Mira qué decide Bob solo: ¿qué ruta eligió?, ¿qué devuelve?, ¿usó `double` o `BigDecimal`?, ¿filtró por
fechas? Anota lo que no te gustó. Luego **haz rollback** de todo.

### 5.2 Ahora, el prompt estructurado (Plan → Agent)

Abre una **tarea nueva**, modo **Plan**, y envía:

```text
Eres un desarrollador Java senior en una entidad financiera.

Instrucción: crea el endpoint GET /api/cuentas/{numero}/estado-cuenta?desde=AAAA-MM-DD&hasta=AAAA-MM-DD
que devuelva: número de cuenta, titular, tipo, saldo actual, la lista de movimientos del rango y
los totales de depósitos, retiros e ITF del rango.

Contexto:
- Proyecto: carpeta app/src/main/java/pe/demo/ahorros (controller, service, repository, model).
- Los montos de la respuesta deben ser BigDecimal con 2 decimales, aunque la entidad use double.
- Si la cuenta no existe, responde 404 con un mensaje claro; si desde > hasta, responde 400.
- No modifiques la clase legacy CalcIntLeg ni las entidades.

Ejemplo: sigue el estilo de @/app/src/main/java/pe/demo/ahorros/controller/CuentaController.java y
pon la lógica en el service, no en el controller.

Arma primero el plan con los archivos que vas a crear o modificar. No implementes hasta que lo apruebe.
```

Revisa el plan. Si estás conforme, acepta pasar a **Agent** para implementarlo (o cambia el modo y pide
*"Implementa el plan"*).

**Criterio de éxito:** se creó un DTO de respuesta con `BigDecimal`, la lógica está en `CuentaService` y
el proyecto compila.

### 5.3 Verificar que compila y funciona

Pídele a Bob:

```text
Compila el proyecto con Maven Wrapper desde la carpeta app (en Windows usa mvnw.cmd) y,
si hay errores, corrígelos. No ejecutes la aplicación.
```

Si tienes Java 17 y la aplicación corriendo (Lab 00, paso 0.4), prueba en el navegador:

```
http://localhost:8080/api/cuentas/001-0000102/estado-cuenta?desde=2026-01-01&hasta=2026-12-31
```

### 5.4 Compara

Pon lado a lado el resultado de 5.1 y el de 5.2. ¿Qué parte del prompt evitó cada problema que anotaste?

---

## 06 · Estandarizar a Bob (15 min)

Hasta ahora repetiste en cada prompt "usa BigDecimal", "no toques la clase legacy", "en español". Eso se
le deja a Bob **una sola vez**, para todo el equipo.

### 6.1 `/init` y `AGENTS.md`

Tarea nueva, modo **Agent**. Escribe:

```text
/init
```

Bob analiza el proyecto y genera un `AGENTS.md` en la raíz: el resumen del proyecto que Bob lee al
empezar cada tarea. Ábrelo y revísalo.

**Criterio de éxito:** `AGENTS.md` describe la maqueta, cómo compilar y ejecutar, y la estructura de
paquetes.

### 6.2 Una regla de proyecto

```text
Crea el archivo .bob/rules/01-convenciones.md con estas reglas del equipo:
- Responde y documenta en español; el código y los identificadores van en inglés o como ya estén en el proyecto.
- Todo monto de dinero nuevo se maneja con BigDecimal y 2 decimales, con redondeo HALF_UP.
- No modifiques la carpeta legacy sin pedir confirmación explícita.
- Antes de editar, lista los archivos que vas a cambiar.
- Al terminar, resume los cambios y cómo se validaron.
```

Las reglas de `.bob/rules/` se aplican a todos los que abran este proyecto; las de `~/.bob/rules/` (tu
carpeta de usuario) se aplican a todos tus proyectos.

### 6.3 Comprobar la regla

Tarea nueva, modo **Ask**:

```text
Sin modificar archivos: si te pidiera agregar un cobro de comisión de mantenimiento a las cuentas,
¿qué convenciones de este proyecto aplicarías y qué archivos tocarías?
```

**Criterio de éxito:** Bob menciona `BigDecimal`, no tocar `legacy` sin confirmar y listar archivos,
sin que se lo digas en el prompt.

---

## Al completar el lab

- [ ] Usaste los tres modos y sabes cuándo conviene cada uno.
- [ ] Le diste contexto preciso a Bob con `@`.
- [ ] Entendiste un proyecto y una clase heredada sin leerlos línea por línea.
- [ ] Documentaste código revisando el diff antes de aceptarlo, y probaste el rollback.
- [ ] Generaste un endpoint nuevo con un prompt estructurado, pasando por el modo Plan.
- [ ] Dejaste las reglas del equipo en `AGENTS.md` y `.bob/rules/`.

## Buenas prácticas de consumo

- Una tarea nueva por tema: el contexto acumulado también consume.
- Menciona archivos puntuales con `@` en vez de carpetas enteras cuando sepas dónde mirar.
- Entiende en **Ask** y planifica en **Plan** antes de pedir cambios grandes en **Agent**.

## Próxima sesión

**Refactorización y traducción:** convertir `CalcIntLeg` en código moderno y probado sin cambiar su
comportamiento, y el taller sobre la maqueta.
