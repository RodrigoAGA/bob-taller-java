# Lab 02 — Refactorización y traducción: modernizar código heredado con Bob

**Sesión 2 · 2 horas**

En el Lab 01 entendiste la API de Cuentas de Ahorro y encontraste las fallas de la clase heredada
`CalcIntLeg`. Hoy las corriges sin romper nada: primero le pides a Bob una red de seguridad, después
refactorizas con esa red puesta, corriges los retiros de la maqueta y, al final, traduces a Java un módulo
de Visual Basic 6 del sistema anterior.

> **Los prompts son referenciales.** Puedes copiarlos o escribir el pedido con tus propias palabras. Bob
> no responde siempre igual: lo que importa es cumplir el **criterio de éxito** de cada paso.

## Agenda

| Bloque | Tiempo | Qué se ve |
|---|---|---|
| 00 · Ponerse al día | 10 min | Repositorio actualizado, maqueta corriendo y reglas del equipo |
| 01 · Red de seguridad | 15 min | Pruebas de caracterización: fijar lo que el código hace hoy |
| 02 · Refactorizar `CalcIntLeg` | 25 min | Legibilidad primero, decisiones de negocio después, siempre con las pruebas en verde |
| 03 · Corregir los retiros de la maqueta | 15 min | Validaciones y errores claros, probados en la interfaz web |
| 04 · Traducir Visual Basic 6 a Java | 25 min | Entender, planificar y traducir respetando el comportamiento original |
| 05 · Paquete de Java Modernization | 5 min | Demostración de un workflow del paquete |
| Cierre | 5 min | Resumen y qué viene en la sesión 3 |
| Consultas y soporte | 20 min | Resolver problemas y revisar resultados de los participantes |

Los pasos marcados como **Demostración del instructor** los ves en la pantalla compartida.

**Hoy sí necesitas la maqueta corriendo y Java 17** (ver [Lab 00](../lab-00-preparacion/README.md),
paso 0.4). Las líneas **Dónde:** funcionan igual que en el [Lab 01](../lab-01-fundamentos/README.md).

---

## 00 · Ponerse al día (10 min)

### 0.1 Traer el material nuevo

**Dónde:** Terminal (una distinta a la de la aplicación)

```powershell
cd $HOME\taller-bob
git pull
```

Debe aparecer la carpeta `labs/lab-02-refactorizacion` y la carpeta `legacy-vb`.

> **Si `git pull` falla** porque tienes cambios del Lab 01: guarda tus cambios con
> `git stash` y vuelve a ejecutar `git pull`. Si descargaste el ZIP, vuelve a descargarlo en una carpeta
> nueva (por ejemplo `taller-bob-2`) y ábrela en Bob.

### 0.2 Las reglas del equipo

Abre `.bob/rules/01-convenciones.md`. Si no lo tienes (por ejemplo, si descargaste el ZIP de nuevo),
créalo con el prompt del paso 6.2 del [Lab 01](../lab-01-fundamentos/README.md#62-una-regla-de-proyecto).

Hoy esa regla va a trabajar sola: como pide confirmación antes de tocar `legacy`, Bob te va a preguntar
antes de modificar `CalcIntLeg`. Es lo esperado: confírmalo cuando el lab lo indique.

### 0.3 La maqueta corriendo

**Dónde:** Terminal de la aplicación

```powershell
cd app
.\mvnw.cmd spring-boot:run
```

Abre `http://localhost:8080` (o el puerto que uses; ver el Lab 00 si el 8080 está ocupado).

**Criterio de éxito:** ves la pantalla **Resumen** con las 6 cuentas.

---

## 01 · Red de seguridad (15 min)

Refactorizar es cambiar cómo está escrito el código **sin cambiar lo que hace**. Para saber que no cambió,
primero hay que fijar lo que hace hoy, incluso lo que hace mal. Eso es una **prueba de caracterización**.

### 1.1 Pedir las pruebas

**Dónde:** Tarea nueva · Modo Agent (1.1 y 1.2 van en esta misma tarea)

```text
Eres un desarrollador Java senior que va a refactorizar código heredado.
Antes de tocar nada, crea pruebas de caracterización con JUnit (la versión que ya trae el pom.xml) para
@/app/src/main/java/pe/demo/ahorros/legacy/CalcIntLeg.java en
app/src/test/java/pe/demo/ahorros/legacy/CalcIntLegCaracterizacionTest.java.

Contexto:
- Las pruebas deben fijar lo que el código hace HOY, aunque parezca un error. No corrijas nada.
- Cubre calc para AHO (saldo menor a 1000, entre 1000 y 10000, mayor a 10000, con más de 4 retiros),
  AHP (sin retiros y con 1 retiro), CTS, un tipo desconocido y tipo null, con 30 días.
- Cubre itf con 100, 200, 1000 y 10000.
- Usa @ParameterizedTest con @CsvSource y compara con un margen de 0.001.
- No uses Spring: es una clase estática, la prueba no necesita levantar la aplicación.

Para obtener los valores esperados, no los calcules a mano: ejecuta el código actual.
```

Bob puede proponer un programa temporal para obtener los valores. Lee cada comando antes de aprobarlo.

### 1.2 Ejecutarlas

**Dónde:** Misma tarea · Modo Agent

```text
Ejecuta solo esta prueba con Maven Wrapper desde la carpeta app (en Windows usa mvnw.cmd):
-Dtest=CalcIntLegCaracterizacionTest. Si falla, dime por qué antes de cambiar nada.
```

**Criterio de éxito:** `Tests run: N, Failures: 0`. Entre los casos está que `itf(100)` devuelve `0.0`:
la prueba fija ese comportamiento aunque lo vayamos a revisar.

> Esta es una primera mirada a JUnit. En la sesión 3 vemos pruebas unitarias y de API en detalle.

---

## 02 · Refactorizar `CalcIntLeg` (25 min)

Dos pasos separados, a propósito: primero que se entienda (sin cambiar resultados) y después las
decisiones de negocio (que sí pueden cambiar resultados, y las pruebas te dicen cuáles).

### 2.1 Planificar la refactorización

**Dónde:** Tarea nueva · Modo Plan (2.1, 2.2 y 2.3 van en esta misma tarea)

```text
Eres un desarrollador Java senior en una entidad financiera.

Instrucción: refactoriza @/app/src/main/java/pe/demo/ahorros/legacy/CalcIntLeg.java para que se entienda,
SIN cambiar ningún resultado.

Contexto:
- Crea el paquete pe.demo.ahorros.interes con un enum TipoCuenta (AHO, AHP, CTS) y una clase
  CalculadoraInteres con nombres claros, constantes con nombre para las tasas y un método por tipo de cuenta.
- CalcIntLeg queda como fachada: sus métodos públicos delegan en la clase nueva, con la misma firma,
  para no romper a quien ya la usa (CuentaService).
- Mantén double por ahora: el cambio de tipo es el paso siguiente.
- Las pruebas de @/app/src/test/java/pe/demo/ahorros/legacy/CalcIntLegCaracterizacionTest.java
  deben seguir pasando sin cambiar ningún valor esperado.

Arma el plan con los archivos que vas a crear o modificar. No implementes hasta que lo apruebe.
```

Revisa el plan: ¿respeta la fachada? ¿toca algo fuera de `legacy` e `interes`?

### 2.2 Implementar y comprobar

**Dónde:** Misma tarea · Modo Agent

```text
Implementa el plan. Al terminar, ejecuta CalcIntLegCaracterizacionTest y muéstrame el resultado.
```

Bob te va a pedir confirmación para modificar `legacy`: es la regla del paso 0.2 funcionando. Confírmalo.

**Criterio de éxito:** las pruebas siguen en verde **sin haber cambiado ningún valor esperado**. Revisa en
**Archivos modificados** que el test no se tocó.

### 2.3 Ahora sí, las decisiones de negocio

En el Lab 01 dejaste preguntas para el área de negocio. Supón que Contabilidad respondió esto:

- La base de cálculo correcta es **360 días**: el código está bien y el comentario está mal.
- Los montos de interés se manejan con **`BigDecimal`, 2 decimales y redondeo `HALF_UP`**.
- El **ITF no se toca** en esta sesión: su regla la tiene que confirmar Contabilidad.

**Dónde:** Misma tarea · Modo Agent

```text
Contabilidad confirmó: la base es 360 días (el comentario que dice 365 está mal) y el interés se maneja
con BigDecimal, 2 decimales y redondeo HALF_UP. El ITF no se toca.
Aplica esas decisiones en pe.demo.ahorros.interes.CalculadoraInteres: el resultado del interés pasa a
BigDecimal (la tasa diaria puede seguir calculándose con double). Corrige el comentario de la base.
Mantén la fachada CalcIntLeg devolviendo double para no romper CuentaService.
Ejecuta CalcIntLegCaracterizacionTest. Si algún valor cambia, no ajustes la prueba: explícame por qué cambió.
```

**Criterio de éxito:** el interés de la clase nueva es `BigDecimal`, el comentario dice 360 y las pruebas
siguen en verde. Si alguna falló, Bob explicó la diferencia antes de proponer cambiar el valor esperado:
una prueba de caracterización solo se cambia cuando el cambio de resultado es una decisión de negocio.

---

## 03 · Corregir los retiros de la maqueta (15 min)

Prueba primero el problema. En `http://localhost:8080`, entra a la cuenta **001-0000104** (inactiva, saldo
0) y registra un retiro de 500. Se registra, y el saldo queda en negativo.

### 3.1 Validar retiros y depósitos

**Dónde:** Tarea nueva · Modo Agent

```text
Eres un desarrollador Java senior en una entidad financiera.

Instrucción: corrige las validaciones de depósitos y retiros en
@/app/src/main/java/pe/demo/ahorros/service/CuentaService.java y
@/app/src/main/java/pe/demo/ahorros/controller/CuentaController.java.

Reglas:
- Si falta "monto" en el body o es menor o igual a 0: 400 con un mensaje claro.
- Si la cuenta no existe: 404.
- Si la cuenta está inactiva (estado INA): 422, no se permite ni depositar ni retirar.
- En un retiro, si el saldo no alcanza para el monto MÁS el ITF: 422 con el saldo disponible en el mensaje.
- Las respuestas de error son JSON con los campos "codigo" y "mensaje".

Contexto:
- Si en el Lab 01 ya creaste un manejador global de errores (GlobalExceptionHandler o similar), reutilízalo.
- No cambies el cálculo del ITF ni CalcIntLeg.

Lista los archivos que vas a cambiar antes de editar. Al final, compila con Maven Wrapper.
```

### 3.2 Probarlo en la interfaz

Reinicia la aplicación (`Ctrl + C` en su terminal y otra vez `.\mvnw.cmd spring-boot:run`) y repite en
`http://localhost:8080`:

| Prueba | Resultado esperado |
|---|---|
| Retiro de 500 en **001-0000104** (inactiva) | Error, el saldo no cambia |
| Retiro de 5 000 en **001-0000101** (saldo 850) | Error, el saldo no cambia |
| Retiro de 100 en **001-0000102** | Se registra el retiro y su ITF |

**Criterio de éxito:** las tres pruebas dan lo esperado. La interfaz muestra el código HTTP del error.

> **Opcional:** pídele a Bob que la interfaz (`app/src/main/resources/static/app.js`) muestre el campo
> `mensaje` del error en vez del código HTTP.

---

## 04 · Traducir Visual Basic 6 a Java (25 min)

El sistema anterior también calculaba la comisión de mantenimiento, en un módulo de Visual Basic 6:
`legacy-vb/modComisiones.bas`. Hay que pasarla a Java **con el mismo comportamiento**, incluidas las
particularidades de VB6 que no se ven a simple vista.

### 4.1 Entender el módulo

**Dónde:** Tarea nueva · Modo Ask (4.1 y 4.2 van en esta misma tarea)

```text
Eres analista de negocio. Lee @/legacy-vb/modComisiones.bas y explica la regla de la comisión de
mantenimiento en una tabla: tipo de cuenta, condición y comisión. Incluye el cobro por operaciones en
ventanilla y el tope. Escribe para alguien de negocio.
```

**Criterio de éxito:** la tabla tiene AHO (exonerada desde 500 de saldo promedio), AHP (2,50), CTS (0),
el cobro de 1,50 por operación de ventanilla desde la cuarta y el tope del 10 % del saldo promedio.

### 4.2 Lo que no se ve: VB6 contra Java

**Dónde:** Misma tarea · Modo Plan

```text
Vamos a traducir @/legacy-vb/modComisiones.bas a Java 17 con el mismo comportamiento.
Antes de escribir código, lista las diferencias de comportamiento entre VB6 y Java que pueden cambiar el
resultado si se traducen literalmente: tipos de datos (Currency), la función Round, On Error GoTo,
UCase$/Trim$ y Select Case. Para cada una, di cómo la vas a reproducir en Java.
Después arma el plan: clase pe.demo.ahorros.comisiones.ComisionMantenimiento con un método calcular
que reciba tipo, saldo promedio (BigDecimal), operaciones en ventanilla y estado, y devuelva BigDecimal.
No implementes todavía.
```

Busca en la respuesta el punto clave: **`Round` de VB6 usa redondeo bancario** (redondea al par: 0,125
queda en 0,12), no el redondeo "hacia arriba" que usamos normalmente. En Java eso es
`RoundingMode.HALF_EVEN`. Si Bob no lo menciona, pregúntale.

### 4.3 Traducir y probar la equivalencia

**Dónde:** Misma tarea · Modo Agent

```text
Implementa el plan. Además crea
app/src/test/java/pe/demo/ahorros/comisiones/ComisionMantenimientoTest.java con un @ParameterizedTest
que use exactamente estos casos (tipo, saldo promedio, operaciones en ventanilla, estado, comisión esperada):

AHO, 800, 2, ACT, 0.00
AHO, 300, 3, ACT, 5.00
AHO, 300, 6, ACT, 9.50
AHP, 1000, 0, ACT, 2.50
CTS, 5000, 5, ACT, 3.00
AHO, 123.45, 10, ACT, 12.34
AHO, 1.25, 0, ACT, 0.12
' aho ', 300, 0, ACT, 5.00
AHO, 300, 8, INA, 0.00
XYZ, 1000, 0, ACT, 5.00
AHO, 40, 0, ACT, 4.00

Compara con compareTo, no con equals. Ejecuta solo esta prueba con Maven Wrapper (mvnw.cmd en Windows).
Si algún caso falla, explícame la diferencia contra el código VB6 antes de cambiar nada.
```

**Criterio de éxito:** los 11 casos pasan. Fíjate en dos:

- `AHO, 123.45, 10` → el tope es 12,345 y VB6 lo redondea a **12,34**, no a 12,35.
- `AHO, 1.25, 0` → el tope es 0,125 y VB6 lo redondea a **0,12**, no a 0,13.

Si esos dos fallaron, la traducción usó `HALF_UP`: una traducción "literal" que cambia el resultado. Pídele
a Bob que lo corrija y vuelve a ejecutar.

> **Para la conversación con el equipo:** ¿qué hace la versión VB6 cuando ocurre un error (`On Error GoTo`)?
> ¿Conviene reproducirlo igual en Java, o es mejor que falle de forma visible? Esa es una decisión de
> negocio, no de traducción.

---

## 05 · Paquete de Java Modernization (5 min, demostración del instructor)

El paquete agrega workflows preparados por IBM: en lugar de escribir el prompt, Bob te hace las preguntas.
El instructor muestra el inicio del workflow **Java Upgrade** sobre la maqueta (Java 17 a una versión
más nueva) hasta el plan, sin aplicarlo.

Si tu cuenta tiene el paquete, lo encuentras en la configuración de Bob (ícono de engranaje). Lo usamos
más en las sesiones 3 y 4.

---

## Al completar el lab

- [ ] Fijaste el comportamiento actual con pruebas antes de refactorizar.
- [ ] Refactorizaste código heredado sin cambiar resultados, con una fachada para no romper a quien lo usa.
- [ ] Separaste la refactorización de las decisiones de negocio.
- [ ] Corregiste validaciones de la maqueta y las probaste en la interfaz.
- [ ] Tradujiste VB6 a Java cuidando las diferencias que no se ven (`Round` bancario).

## Buenas prácticas

- **Primero la red, después el cambio:** sin pruebas, "refactorizar" es reescribir a ciegas.
- **Un cambio de comportamiento a la vez**, y explicado. Si una prueba falla, primero se entiende por qué.
- **Bob no conoce tus normas:** las reglas de negocio (tasas, redondeos, impuestos) se las das tú, con la
  fuente que corresponde.

## Próxima sesión

**QA:** casos de prueba, pruebas unitarias y de API con JUnit, y la falla de seguridad que todavía tiene la
búsqueda por titular.
