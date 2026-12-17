# Lab 04 — Delegar, integrar y escalar: Bob en el equipo

**Sesión 4 · 2 horas (incluye la evaluación práctica)**

En tres sesiones, la API de Cuentas de Ahorro pasó por todo el ciclo de un desarrollador:

| Sesión | Qué hicimos con la maqueta | La idea que queda |
|---|---|---|
| 1 · Entender | Bob explicó el proyecto, descifró `CalcIntLeg` y documentó el código heredado | Antes de tocar código heredado, entenderlo |
| 2 · Cambiar con seguridad | Red de pruebas de caracterización, refactorización con `BigDecimal`, validaciones de retiros y VB6 a Java | Primero la red, después el cambio |
| 3 · Probar y asegurar | Casos de prueba desde una historia de usuario, pruebas de API, inyección SQL corregida, skill de pruebas, modo QA y cobertura | La prueba es el contrato |

Al final de la sesión 3 le **delegamos** a Bob una tarea completa: el flujo de pruebas unitarias del
paquete de Java Modernization. Bob armó una estrategia, escribió las pruebas y llevó la cobertura mucho
más lejos que nuestro taller. Hoy partimos de ese resultado y respondemos tres preguntas:

1. **Delegación:** ¿cómo se le delega a Bob una tarea grande sin perder el control?
2. **DevOps con Git:** ¿cómo entra ese trabajo al flujo del equipo (revisión, *pull request*, *pipeline*)?
3. **Escalabilidad:** ¿cómo se lleva esto de una persona a 20, y de una maqueta a sus proyectos reales?

Cierras con la **evaluación práctica**.

> **Los prompts son referenciales.** Puedes copiarlos o escribir el pedido con tus propias palabras. Bob
> no responde siempre igual: lo que importa es cumplir el **criterio de éxito** de cada paso.

## Agenda

| Bloque | Tiempo | Qué se ve |
|---|---|---|
| 00 · Retomar y la comparativa de ayer | 10 min | Tu carpeta del Lab 03, prueba de Maven y el antes y después de la cobertura |
| 01 · Delegación | 25 min | Un flujo del paquete de Java (actualización de versión) y el modo Plan para tus propias tareas |
| 02 · DevOps con Git | 25 min | `/review`, mensaje de commit, *pipeline* de integración continua y *pull request* (demostración) |
| 03 · Escalabilidad | 15 min | El estándar del equipo en el repositorio, proyectos grandes, Bob en el *pipeline* y gobierno |
| Cierre del taller | 5 min | Qué se llevan y cómo sigue el acompañamiento |
| **Evaluación práctica** | **30 min** | Ejercicio individual en Bob + preguntas |
| Consultas | 10 min | Dudas finales |

Los pasos marcados como **Demostración del instructor** los ves en la pantalla compartida. Los
**Desafíos** son opcionales, para quien termine antes.

**Hoy necesitas Java 17 o 21, Git y el ZIP de hoy** (`taller-bob-4`).

**Consumo:** al final de cada tarea, anota los Bobcoins que muestra el chat de Bob.

---

## 00 · Retomar y la comparativa de ayer (10 min)

### 0.1 El proyecto de hoy: todos desde el mismo punto

Descomprime el ZIP de hoy en una carpeta **nueva** (`taller-bob-4`) y ábrela en Bob (**File → Open Folder**).
Trae el proyecto con Git ya armado y **el estado final de la sesión 3**, igual para todos:

| Rama | Qué tiene |
|---|---|
| `master` y `develop` | El material base del taller |
| `feature/pruebas-retiros` | Lo que construimos en la sesión 3: pruebas de API de retiros, validaciones con un manejador global de errores, búsqueda con consulta parametrizada, el skill `pruebas-api` y el modo QA |

Tu carpeta de la sesión 3 no se toca: queda como estaba, con tu propio trabajo.

> **Si prefieres seguir con tu propia carpeta** (`taller-bob-3`), copia en ella solo `labs/lab-04-devops` y
> continúa desde el 0.2. Para la evaluación, usa la carpeta de hoy: así todos parten igual.

### 0.2 Dónde estás

**Dónde:** Terminal de Bob, en la raíz de la carpeta

```powershell
git status
git log --oneline --graph --all
```

**Criterio de éxito:** estás en `feature/pruebas-retiros`, sin cambios pendientes, y ves los 4 commits de la
sesión 3 sobre el material base.

> **Si te falla:**
> - Bob no muestra el skill o el modo QA: reinicia Bob (**Developer: Reload Window** en la paleta de
>   comandos); los skills y modos se cargan al iniciar.
> - Al hacer tu primer commit, `Please tell me who you are`: configura tu nombre solo para esta carpeta con
>   `git config user.name "Tu Nombre"` y `git config user.email "tu.correo@empresa.com"`.

### 0.3 Prueba rápida de Maven (2 min)

Hoy y en la evaluación vas a ejecutar las pruebas. Confirma ahora que Maven funciona en tu equipo, no al
final.

**Dónde:** Terminal

```powershell
cd app
.\mvnw.cmd test
cd ..
```

**Criterio de éxito:** `BUILD SUCCESS` con `Tests run: 20, Failures: 0`. **Si se queda descargando o da `Connect timed out`, avisa al
instructor ahora:** es la salida a internet de tu red. Maven tiene que usar el proxy (Nexus) de tu
`settings.xml`; la regla `.bob/rules/03-maven-red.md` le explica a Bob cómo revisarlo. Si falla solo por
el plugin de JaCoCo (`jacoco-maven-plugin`), tu Nexus no lo tiene: quita ese plugin del `app/pom.xml`
y vuelve a ejecutar.

### 0.4 La comparativa: lo que hizo Bob cuando le delegamos (Demostración del instructor)

| | Pruebas | Cobertura (JaCoCo) |
|---|---|---|
| Taller de la sesión 3 (pruebas guiadas por nosotros, paso a paso) | 20 | aprox. 57 % |
| Flujo de pruebas unitarias del paquete de Java (delegado a Bob) | 118 | aprox. 97 % |

Lo importante no es solo el número: **antes de escribir una sola prueba, Bob armó una estrategia**
(`UNITTEST.md`: qué clases probar, en qué orden y con qué criterio), trabajó en una rama propia, hizo
commits por etapa y midió el resultado. Eso es delegar bien: **plan → aprobación → ejecución →
verificación**. Es el patrón de toda la sesión de hoy.

---

## 01 · Delegación (25 min)

### 1.1 Un flujo del paquete de Java: actualizar la versión de Java (Demostración del instructor)

El paquete de Java Modernization trae flujos de trabajo para desafíos concretos: actualización de Java,
migración a Liberty, modernización de interfaz, generación de pruebas unitarias y remediación de
vulnerabilidades en dependencias. Ayer vimos el de pruebas. Hoy, el que más se parece a su realidad:
**subir de versión de Java** (ustedes trabajan con Java 17 y tienen microservicios en versiones más
antiguas).

El instructor inicia el flujo (**Start workflow → actualización de Java**) para llevar la maqueta de
Java 17 a Java 21. Observa:

- **Bob pregunta antes de actuar:** versión de destino, rama, alcance. Funciona como un consultor que te
  guía con un formulario.
- **Analiza y planifica:** qué dependencias, plugins y código hay que cambiar, antes de tocar nada.
- **Ejecuta con ciclos de corrección:** cambia, compila, ejecuta las pruebas y, si algo falla, corrige y
  vuelve a validar.
- **La red de pruebas trabaja para ti:** las pruebas que escribimos en las sesiones 2 y 3 son las que
  le dicen a Bob si la actualización rompió algo.

> **Antes de usar un flujo del paquete en un proyecto real:** el proyecto debe compilar, Git debe estar
> limpio, conviene una rama dedicada y la versión de Java de destino instalada. El flujo necesita salida
> a la red para descargar dependencias (en su caso, a través de su Nexus).
>
> **Desafío:** si tienes Java 21 instalado y tiempo, inicia el mismo flujo en tu carpeta, en una rama
> nueva (`git checkout -b java-21`).

### 1.2 Delegar tus propias tareas: primero el plan

Los flujos del paquete ya traen el plan incorporado. Para una tarea propia, el plan lo pides tú en
**modo Plan**. Sin plan, Bob llena los vacíos con sus propias suposiciones.

**Dónde:** Tarea nueva · Modo **Plan**

```text
Necesito planificar una funcionalidad nueva para la API de cuentas de ahorro:
transferencias entre dos cuentas de la institución.

Qué hace:
- POST /api/cuentas/{origen}/transferencias con body {"destino": "...", "monto": ...}.
- Debita la cuenta origen (con su ITF, igual que un retiro) y abona la cuenta destino.
- Registra los movimientos en las dos cuentas.

Qué no hace: transferencias a otros bancos, ni cambios en la interfaz web.

Restricciones:
- Reutiliza las validaciones que ya existen para retiros y depósitos; no las dupliques.
- Todo o nada: si falla el abono, no queda el débito.
- Respeta las reglas de .bob/rules/ y el skill de pruebas del proyecto.

Terminado es: pruebas de API que cubren el caso válido, saldo insuficiente, cuenta inactiva,
misma cuenta origen y destino, y monto inválido; y todas las pruebas del proyecto en verde.

Arma el plan con los archivos que vas a tocar y los pasos en orden. No escribas código todavía.
```

**Criterio de éxito:** Bob entrega un plan con alcance, archivos y pasos. **Léelo.** Si algo no te
convence (por ejemplo, duplica una validación o propone tocar la interfaz), corrígelo en el mismo chat:
cambiar un plan cuesta menos que cambiar código.

> Hoy no lo ejecutamos, para cuidar tiempo y Bobcoins. Ejecutarlo es cambiar a modo **Agent** y
> pedirle que implemente el plan.

### 1.3 Delegar con control

- **Aprobaciones:** cada edición o comando pide permiso. El botón **Permisos** permite aprobar
  automáticamente ciertos tipos de acción: leer o actualizar la lista de tareas es de bajo riesgo;
  **editar archivos y ejecutar comandos son de riesgo alto**.
- **Subtareas y subagentes:** en trabajos grandes, Bob puede abrir una subtarea (un hilo propio que ves
  en pantalla) o lanzar un subagente que explora el código aparte y le devuelve solo un resumen. Te pide
  aprobación antes de lanzarlo.
- **Rollback:** si Bob toma un camino que no querías, el botón de rollback sobre tu mensaje devuelve los
  archivos al estado anterior a ese paso.

---

## 02 · DevOps con Git (25 min)

Su flujo es GitFlow con *pull requests* sobre Bitbucket. Hoy no tienen integración continua: las pruebas
se ejecutan a mano. En este bloque, la rama de la sesión 3 (`feature/pruebas-retiros`) llega a `develop` como lo
haría en su flujo, con Bob ayudando en cada paso.

### 2.1 Revisión previa al *pull request* con `/review`

**Dónde:** Chat de Bob

1. Escribe `/review` en el chat (o abre el panel de revisión).
2. En el desplegable de ramas, elige **`develop`** para comparar contra tu rama actual.
3. Haz clic en **Iniciar revisión**.

> **No hace falta GitHub ni publicar la rama.** `/review` compara ramas locales. Si el panel de Git te
> ofrece **Publish Branch** o iniciar sesión en GitHub, ignóralo: GitHub solo se pide para validar contra
> un *issue*. Bob también compara ramas remotas.

**Criterio de éxito:** ves el resultado en **Bob Findings**. Para cada hallazgo decide: si tiene sentido,
**Corregir con Bob**; si no aplica, **Descartar**. El criterio final es tuyo.

### 2.2 Mensaje de commit con Bob

1. En el panel de Git (**Control de código fuente**), agrega los cambios (**+**).
2. Haz clic en el ícono de destello junto al cuadro del mensaje: Bob propone un mensaje a partir de tus
   cambios, tu rama y tu historial.
3. Revisa, ajusta si hace falta y haz **Commit**.

Si no hubo cambios después de la revisión, no hay nada que confirmar: sigue con el 2.3.

### 2.3 Plantilla y descripción del *pull request* (Demostración del instructor)

Si el proyecto tiene una plantilla de *pull request*, Bob la usa. Una plantilla hace que todos los PR del
equipo traigan la misma información.

**Dónde:** Chat de Bob · Modo Agent

```text
Crea docs/pull_request_template.md, en español, con estas secciones:
qué cambia y por qué, historia de usuario o ticket, cómo se probó (pruebas agregadas y resultado de
mvnw test), riesgos y checklist (pruebas en verde, sin datos sensibles, reglas del proyecto respetadas).
Corto: que se llene en 2 minutos.
```

Después:

```text
Escribe la descripción del pull request de la rama feature/pruebas-retiros hacia develop,
usando docs/pull_request_template.md. Básate en los commits y en el diff de esa rama.
```

Resultado: una plantilla en el repositorio y una descripción de PR lista para pegar en su servidor de
repositorios. Puedes repetirlo después en tu carpeta con los mismos prompts.

> Con un repositorio remoto, `/create-pull-request` (o el ícono de PR del panel de Git) crea el PR
> directamente: Bob elige la rama base, genera título y descripción con la plantilla y te devuelve el
> enlace. Requiere acceso de *push* al repositorio remoto.

### 2.4 El *pipeline* de integración continua

**Dónde:** Chat de Bob · Modo Agent

```text
Crea un Jenkinsfile en la raíz del repositorio para integración continua de app/:
- Etapas: compilar, ejecutar todas las pruebas y publicar el reporte de cobertura de JaCoCo.
- Usa Maven Wrapper (mvnw) con modo batch; nada de instalar Maven.
- Publica los resultados de JUnit para verlos en Jenkins.
- Si una prueba falla, el pipeline falla y el cambio no se integra.
- Comentado en español, para que alguien que nunca escribió un pipeline lo entienda.
No lo ejecutes: solo créalo y explícame cada etapa en 5 líneas.
```

> Usamos Jenkins como ejemplo. Si su Bitbucket es en la nube, pídele lo mismo como
> `bitbucket-pipelines.yml`; si usan otra herramienta, nómbrala en el prompt.

Ahora ejecuta en tu máquina **lo mismo que va a ejecutar el *pipeline***:

**Dónde:** Terminal

```powershell
cd app
.\mvnw.cmd -B verify
cd ..
```

**Criterio de éxito:** `BUILD SUCCESS` y el reporte de cobertura en `app/target/site/jacoco/index.html`.
Si algo falla aquí, también fallaría en el *pipeline*: mejor enterarse antes.

### 2.5 Integrar

```powershell
git add .
git commit -m "Pipeline de integracion continua"
git checkout develop
git merge --no-ff feature/pruebas-retiros -m "Integra pruebas y validaciones de retiros"
git log --oneline --graph -8
```

**Criterio de éxito:** la rama aparece integrada en `develop`. En su flujo real, este *merge* es el
*pull request* aprobado, y el *pipeline* corre antes de aprobarlo. Después siguen `release` (QA) y
`master`, cada uno con su propio PR y el *pipeline* corriendo en cada paso.

---

## 03 · Escalabilidad (15 min)

**Demostración del instructor.** De una persona a 20, y de una maqueta a sus proyectos.

### 3.1 El estándar del equipo viaja en el repositorio

**Dónde:** Terminal

```powershell
git ls-files .bob .bobignore
```

Todo lo que configuramos en el taller es un archivo del proyecto:

| Archivo | Qué estandariza |
|---|---|
| `.bob/rules/` | Lo que Bob sigue siempre: idioma, convenciones, pruebas, la red de Maven |
| `.bob/skills/` | Formas de trabajar que se activan cuando hacen falta (el skill de pruebas de API) |
| `.bob/custom_modes.yaml` | Modos del proyecto, como el modo QA |
| `.bobignore` | Lo que Bob no debe leer |

Si estos archivos se suben a su Bitbucket, **cada persona que clona el repositorio trabaja con el mismo
estándar** sin configurar nada. Lo personal va en la configuración global (`%USERPROFILE%\.bob\`): sus
propios skills y modos, para todos sus proyectos.

### 3.2 Proyectos grandes

En un proyecto real, Bob no puede leer todo a la vez, y no conviene que lo intente:

- **Contexto preciso:** menciona con `@` los archivos o carpetas que importan.
- **`.bobignore`:** excluye artefactos de build, dependencias y datos que no aportan.
- **Subagentes de exploración:** Bob puede mandar un subagente a recorrer una parte del código y quedarse
  solo con el resumen.
- **Una tarea por objetivo:** tareas cortas y enfocadas rinden más que una conversación eterna.

### 3.3 Bob dentro del *pipeline*

Bob Shell se puede ejecutar sin interacción (`bob run`) dentro de un *pipeline*: por ejemplo, para revisar
cada cambio o resumir un error de build. Se le pone tope de costo y de turnos (`--max-cost`,
`--max-turns`) y usa una clave API (`BOB_API_KEY`) en lugar del inicio de sesión de una persona.

### 3.4 Gobierno: consumo y trazabilidad

- **Consumo:** el medidor del panel de Bob muestra tu consumo; **Bobalytics** (el administrador, en
  `bob.ibm.com` → **Admin**) muestra adopción por equipo, *Bob factor* (porcentaje de las líneas
  confirmadas que escribió Bob) y gasto de Bobcoins por período.
- **Trazabilidad:** el registro de lo que se cambió está en Git: commits y *pull requests* que Bob ayuda
  a redactar y una persona aprueba. En cada tarea de Bob ves los **Archivos modificados**.
- **Control:** con políticas de grupo de Windows, TI puede impedir que ciertas acciones de Bob se aprueben
  automáticamente (por ejemplo, ejecutar comandos) y controlar sus actualizaciones.

---

## Cierre del taller (5 min)

| Sesión | Lo que ya sabes hacer con Bob |
|---|---|
| 1 | Entender y documentar código que no escribiste; pedir bien (prompt engineering); fijar reglas del proyecto |
| 2 | Cambiar código heredado sin romperlo: red de pruebas, refactorización y traducción de VB6 a Java |
| 3 | Pasar de historia de usuario a pruebas automatizadas; encontrar y corregir una vulnerabilidad; estandarizar con skills y modos |
| 4 | Delegar con plan (y con los flujos del paquete de Java); llevar el cambio al flujo del equipo con revisión, PR y *pipeline*; escalar el estándar y cuidar el consumo |

**Lo que sigue: 4 semanas de acompañamiento**, para aplicar lo mismo sobre sus proyectos reales. Las
consultas se canalizan con su coordinador.

---

## Evaluación práctica (30 min)

El instructor comparte el enlace en el chat de Teams. Tiene dos partes:

1. **Ejercicio en Bob (20 min):** una regla de negocio nueva sobre la maqueta, con el mismo flujo de la
   sesión 3: casos de prueba, pruebas de API, corrección del código y pruebas en verde.
2. **Preguntas (10 min):** opción única sobre lo visto en las 4 sesiones.

Trabaja en la carpeta de hoy (`taller-bob-4`), en una rama nueva. Es individual.

---

## Al completar el lab

- [ ] Entiendes qué hizo el flujo de pruebas del paquete de Java y por qué es delegar bien.
- [ ] Viste un flujo de actualización de Java y pediste un plan antes de delegar una tarea propia.
- [ ] Revisaste tu rama con `/review`, generaste el mensaje de commit y la descripción del PR con Bob.
- [ ] Tienes un *pipeline* que ejecuta las pruebas y ejecutaste localmente lo mismo que él.
- [ ] Sabes qué archivos llevan el estándar del equipo y dónde ver el consumo.

## Buenas prácticas

- **Delegar es planificar:** cuanto más grande la tarea, más importa revisar el plan antes de ejecutar.
- **Las pruebas habilitan la delegación:** sin una red de pruebas, no hay forma de saber si lo que hizo
  Bob (o una actualización de versión) rompió algo.
- **Aprobación automática, con criterio:** lectura y lista de tareas, sí; editar y ejecutar, con cuidado.
- **El *pipeline* manda:** si una prueba falla en CI, el cambio no entra, aunque en tu máquina funcione.
- **El estándar se versiona:** reglas, skills y modos van en el repositorio, como el código.
- **Bob propone, una persona aprueba:** mensajes, descripciones de PR y revisiones de Bob ahorran tiempo,
  pero la responsabilidad del cambio es del equipo.
