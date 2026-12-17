# Lab 04 — DevOps: integrar, delegar y gobernar el uso de Bob

**Sesión 4 · 2 horas (incluye la evaluación práctica)**

En tres sesiones, la API de Cuentas de Ahorro pasó por todo el ciclo de un desarrollador:

| Sesión | Qué hicimos con la maqueta | La idea que queda |
|---|---|---|
| 1 · Entender | Bob explicó el proyecto, descifró `CalcIntLeg` y documentó el código heredado | Antes de tocar código heredado, entenderlo |
| 2 · Cambiar con seguridad | Red de pruebas de caracterización, refactorización con `BigDecimal`, validaciones de retiros y VB6 a Java | Primero la red, después el cambio |
| 3 · Probar y asegurar | Casos de prueba desde una historia de usuario, pruebas de API, inyección SQL corregida, skill de pruebas, modo QA y cobertura | La prueba es el contrato |

Hasta aquí, cada uno trabajó solo y en su máquina. Hoy el cambio sale de tu rama y llega a producción
**como lo hace un equipo**: se revisa, se integra con *pull request*, pasa por un *pipeline* que ejecuta
las pruebas en cada cambio y se libera a `master`. En el camino ves cómo delegarle a Bob una tarea
grande sin perder el control y cómo cuidar el consumo y la trazabilidad del equipo. Cierras con la
**evaluación práctica**.

> **Los prompts son referenciales.** Puedes copiarlos o escribir el pedido con tus propias palabras. Bob
> no responde siempre igual: lo que importa es cumplir el **criterio de éxito** de cada paso.

## Agenda

| Bloque | Tiempo | Qué se ve |
|---|---|---|
| 00 · Retomar tu proyecto | 10 min | Recorrido de las 3 sesiones, tu carpeta del Lab 03 y el lab de hoy |
| 01 · Revisar e integrar la rama de ayer | 10 min | `/review` y *merge* a `develop` (quedó pendiente en la sesión 3) |
| 02 · Delegar una tarea grande | 20 min | Modo Plan → plan revisado → modo Agent con lista de tareas |
| 03 · De `develop` a producción | 20 min | Plantilla de *pull request*, rama `release`, *pipeline* de integración continua |
| 04 · Gobierno: consumo y trazabilidad | 10 min | Bobcoins, Bobalytics, permisos y lo que queda registrado |
| Cierre del taller | 10 min | Qué se llevan y cómo sigue el acompañamiento |
| **Evaluación práctica** | **30 min** | Ejercicio individual en Bob + preguntas |
| Consultas | 10 min | Dudas finales |

Los pasos marcados como **Demostración del instructor** los ves en la pantalla compartida. Los
**Desafíos** son opcionales, para quien termine antes.

**Hoy necesitas Java 17 o 21, Git y la carpeta con la que trabajaste en el Lab 03** (`taller-bob-3`).

**Consumo:** al final de cada tarea, anota los Bobcoins que muestra el chat de Bob.

---

## 00 · Retomar tu proyecto (10 min)

### 0.1 Copia el lab de hoy en tu carpeta de la sesión 3

El material de hoy trae solo la carpeta `labs/lab-04-devops`. Cópiala dentro de `labs/` de tu carpeta
`taller-bob-3`, **sin reemplazar nada más**: así conservas tus ramas y tus cambios de ayer.

Abre `taller-bob-3` en Bob (**File → Open Folder**).

> **Si no tienes tu carpeta de la sesión 3:** descomprime de nuevo el ZIP de la sesión 3 en una carpeta
> nueva, copia ahí `labs/lab-04-devops` y haz el paso 0.2 del Lab 03 (Git con ramas). El bloque 01 te
> va a mostrar pocos cambios, y está bien: sigue con el 02.

### 0.2 Dónde quedaste

**Dónde:** Terminal de Bob, en la raíz de la carpeta

```powershell
git status
git branch
git log --oneline --graph --all -10
```

**Criterio de éxito:** ves las ramas `master`, `develop` y `feature/pruebas-retiros`, y estás en
`feature/pruebas-retiros` (si no, `git checkout feature/pruebas-retiros`). Si `git status` muestra cambios
sin guardar, guárdalos:

```powershell
git add .
git commit -m "Avance de la sesion 3"
```

> **Si te falla:** si Bob o la maqueta muestran el skill o el modo QA de ayer como inexistentes,
> reinicia Bob (**Developer: Reload Window** en la paleta de comandos): los skills y modos nuevos se
> cargan al iniciar.

### 0.3 Prueba rápida de Maven (2 min)

Hoy y en la evaluación vas a ejecutar las pruebas. Confirma ahora que Maven funciona en tu equipo, no al
final.

**Dónde:** Terminal

```powershell
cd app
.\mvnw.cmd test
cd ..
```

**Criterio de éxito:** `BUILD SUCCESS`. **Si se queda descargando o da `Connect timed out`, avisa al
instructor ahora:** es la salida a internet de tu red. Maven tiene que usar el proxy (Nexus) de tu
`settings.xml`; la regla `.bob/rules/03-maven-red.md` le explica a Bob cómo revisarlo. Si falla solo por
el plugin de JaCoCo (`jacoco-maven-plugin`), tu Nexus no lo tiene: quita ese plugin del `app/pom.xml`
y vuelve a ejecutar.

---

## 01 · Revisar e integrar la rama de ayer (10 min)

En su flujo, un cambio entra a `develop` con un *pull request* que revisa otra persona. Bob hace una
primera revisión antes, para que quien revisa reciba un cambio más limpio.

### 1.1 Revisión con `/review`

**Dónde:** Chat de Bob

1. Escribe `/review` en el chat (o abre el panel de revisión).
2. En el desplegable de ramas, elige **`develop`** para comparar contra tu rama actual.
3. Haz clic en **Iniciar revisión**.

> **No hace falta GitHub ni publicar la rama.** `/review` compara ramas locales. Si el panel de Git te
> ofrece **Publish Branch** o iniciar sesión en GitHub, ignóralo: GitHub solo se pide para validar contra
> un *issue*. Bob también trabaja con ramas remotas de GitLab o de su servidor de repositorios.

**Criterio de éxito:** ves el resultado en **Bob Findings**. Para cada hallazgo decide: si tiene sentido,
**Corregir con Bob**; si no aplica, **Descartar**. El criterio final es tuyo, como en un *pull request*.

### 1.2 Integrar a `develop`

**Dónde:** Terminal

```powershell
git add .
git commit -m "Ajustes de la revision"
git checkout develop
git merge --no-ff feature/pruebas-retiros -m "Integra pruebas y validaciones de retiros"
git log --oneline --graph -8
```

Si no hubo ajustes después de la revisión, el primer `git commit` dice `nothing to commit`: es normal.

**Criterio de éxito:** el `git log` muestra `feature/pruebas-retiros` integrada en `develop`.

---

## 02 · Delegar una tarea grande (20 min)

Hasta ahora le pedimos a Bob cambios acotados. Con una funcionalidad completa, un pedido vago hace que
Bob llene los vacíos con sus propias suposiciones. La forma segura de delegar es en dos tiempos:
**primero un plan que revisas, después la ejecución**.

### 2.1 Nueva rama para la funcionalidad

```powershell
git checkout develop
git checkout -b feature/transferencias
```

### 2.2 El plan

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

**Criterio de éxito:** Bob entrega un plan en Markdown con alcance, archivos y pasos. **Léelo antes de
seguir.** Si algo no te convence (por ejemplo, duplica una validación o propone tocar la interfaz),
corrígelo en el mismo chat: cambiar un plan cuesta menos que cambiar código.

### 2.3 La ejecución (Demostración del instructor)

El instructor aprueba el plan y deja que Bob lo implemente en **modo Agent**. Observa:

- **La lista de tareas (Todo):** Bob sigue el plan paso a paso y marca lo que va terminando.
- **Subtareas y subagentes:** para trabajo grande, Bob puede abrir una subtarea (un hilo propio que ves
  en pantalla) o lanzar un subagente que explora el código aparte y le devuelve solo un resumen. Te pide
  aprobación antes de lanzarlo.
- **Las aprobaciones:** cada edición o comando pide permiso. El botón **Permisos** permite aprobar
  automáticamente ciertos tipos de acción; leer o actualizar la lista de tareas es de bajo riesgo,
  **editar y ejecutar comandos son de riesgo alto**. En un proyecto real, aprobar todo automáticamente
  no es una buena práctica.
- **El rollback:** si Bob toma un camino que no querías, el botón de rollback sobre tu mensaje devuelve
  los archivos al estado anterior a ese paso.

> **Desafío:** si te sobran Bobcoins y tiempo, aprueba tu plan y deja que Bob lo implemente en tu
> rama. Al final pídele que ejecute todas las pruebas.

Guarda el avance (aunque solo tengas el plan):

```powershell
git add .
git commit -m "Plan de transferencias entre cuentas"
```

---

## 03 · De `develop` a producción (20 min)

Su flujo es GitFlow con *pull requests*: `feature` → `develop` → `release` (QA) → `master`. Lo que falta
para que ese flujo sea confiable es que **las pruebas se ejecuten solas en cada cambio**, no solo en la
máquina de quien programó. Eso es un *pipeline* de integración continua (CI).

### 3.1 Plantilla de *pull request*

Bob genera la descripción de un *pull request* a partir de tus cambios, y si el proyecto tiene una
plantilla, la usa. Una plantilla hace que todos los PR del equipo traigan la misma información.

**Dónde:** Chat de Bob · Modo Agent

```text
Crea docs/pull_request_template.md, en español, con estas secciones:
qué cambia y por qué, historia de usuario o ticket, cómo se probó (pruebas agregadas y resultado de
mvnw test), riesgos y checklist (pruebas en verde, sin datos sensibles, reglas del proyecto respetadas).
Corto: que se llene en 2 minutos.
```

Después pídele la descripción del PR de tu rama:

```text
Escribe la descripción del pull request de la rama feature/pruebas-retiros hacia develop,
usando docs/pull_request_template.md. Básate en los commits y en el diff de esa rama.
```

**Criterio de éxito:** tienes la plantilla y una descripción de PR lista para pegar en su servidor de
repositorios.

> En un repositorio con remoto, `/create-pull-request` (o el ícono de PR del panel de Git) crea el PR
> directamente: Bob elige la rama base, genera título y descripción con la plantilla y te devuelve el
> enlace. Requiere acceso de *push* al repositorio remoto.

### 3.2 Mensajes de commit con Bob

Guarda la plantilla con un mensaje generado por Bob:

1. En el panel de Git (**Control de código fuente**), agrega los cambios (**+**).
2. Haz clic en el ícono de destello junto al cuadro del mensaje: Bob propone un mensaje a partir de tus
   cambios, tu rama y tu historial.
3. Revisa, ajusta si hace falta y haz **Commit**.

**Criterio de éxito:** `git log --oneline -3` muestra el commit con el mensaje que propuso Bob.

### 3.3 El *pipeline*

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

> Usamos Jenkins como ejemplo porque es lo más común con Bitbucket en servidores propios. Si su
> Bitbucket es en la nube, pídele lo mismo como `bitbucket-pipelines.yml`; si usan otra herramienta,
> nómbrala en el prompt. Bob conoce los formatos más usados.

Ahora ejecuta en tu máquina **lo mismo que va a ejecutar el *pipeline***:

**Dónde:** Terminal

```powershell
cd app
.\mvnw.cmd -B verify
cd ..
```

**Criterio de éxito:** `BUILD SUCCESS` y el reporte de cobertura en `app/target/site/jacoco/index.html`.
Si algo falla aquí, también fallaría en el *pipeline*: mejor enterarse antes.

### 3.4 La liberación (GitFlow)

```powershell
git add .
git commit -m "Pipeline de integracion continua"
git checkout develop
git merge --no-ff feature/transferencias -m "Integra plantilla de PR y pipeline"
git checkout -b release/1.0
git checkout master
git merge --no-ff release/1.0 -m "Release 1.0"
git tag v1.0
git checkout develop
git merge --no-ff master -m "Sincroniza develop con la release 1.0"
git log --oneline --graph --all -12
```

**Criterio de éxito:** el gráfico muestra `feature` → `develop` → `release/1.0` → `master`, con la
etiqueta `v1.0`. En su flujo real, cada uno de esos *merge* es un *pull request* aprobado y el
*pipeline* corre en cada uno.

---

## 04 · Gobierno: consumo y trazabilidad (10 min)

**Demostración del instructor**

Cuando 20 personas usan Bob, aparecen dos preguntas: cuánto se está consumiendo y qué quedó registrado.

### 4.1 Consumo

- **Medidor:** el ícono de la esquina superior derecha del panel de Bob muestra tu consumo actual. El
  detalle está en **Configuración → General**.
- **Bobalytics** (plan Enterprise, lo ve el administrador en `bob.ibm.com` → **Admin** → **Bobalytics**):
  tasa de adopción del equipo, *Bob factor* (porcentaje de las líneas de código confirmadas que escribió
  Bob) y gasto de Bobcoins por equipo y por período.
- **Lo que ahorra consumo** (lo vieron en el taller):
  - Contexto preciso con menciones `@` en vez de "revisa todo el proyecto".
  - Reglas que evitan reintentos inútiles, como `03-maven-red.md`.
  - `.bobignore` para que Bob no lea lo que no hace falta.
  - El modo correcto para cada tarea: Ask no edita y Plan no ejecuta.
- **En automatización:** Bob Shell se puede ejecutar sin interacción (`bob run`) dentro de un *pipeline*,
  con tope de costo y de turnos (`--max-cost`, `--max-turns`). Necesita una clave API.

### 4.2 Trazabilidad y control

- **Git es el registro:** cada cambio queda en un commit con su mensaje y en un *pull request* con su
  descripción y su revisión. Por eso hoy los generamos con Bob, pero los revisa y los aprueba una persona.
- **En la tarea de Bob** ves qué archivos cambió en cada paso (**Archivos modificados**), y puedes
  volver atrás con el rollback.
- **Políticas de grupo:** el área de TI puede fijar, con directivas de grupo de Windows (GPO), qué
  acciones de Bob **no** se pueden aprobar automáticamente (por ejemplo, ejecutar comandos) y cómo se
  actualiza la herramienta.

---

## Cierre del taller (10 min)

| Sesión | Lo que ya sabes hacer con Bob |
|---|---|
| 1 | Entender y documentar código que no escribiste; pedir bien (prompt engineering); fijar reglas del proyecto |
| 2 | Cambiar código heredado sin romperlo: red de pruebas, refactorización y traducción de VB6 a Java |
| 3 | Pasar de historia de usuario a pruebas automatizadas; encontrar y corregir una vulnerabilidad; estandarizar con skills y modos |
| 4 | Integrar como equipo: revisión, *pull request*, *pipeline* y liberación; delegar con plan; cuidar consumo y trazabilidad |

**Lo que sigue: 4 semanas de acompañamiento**, para aplicar lo mismo sobre sus proyectos reales. Las
consultas se canalizan con su coordinador.

---

## Evaluación práctica (30 min)

El instructor comparte el enlace en el chat de Teams. Tiene dos partes:

1. **Ejercicio en Bob (20 min):** una regla de negocio nueva sobre la maqueta, con el mismo flujo de la
   sesión 3: casos de prueba, pruebas de API, corrección del código y todas las pruebas en verde.
2. **Preguntas (10 min):** opción múltiple sobre lo visto en las 4 sesiones.

Trabaja en tu carpeta de hoy, en una rama nueva. Es individual.

---

## Al completar el lab

- [ ] Revisaste tu rama con `/review` y la integraste a `develop`.
- [ ] Delegaste una funcionalidad con un plan que revisaste antes de ejecutar.
- [ ] Creaste una plantilla de *pull request* y generaste la descripción y el mensaje de commit con Bob.
- [ ] Tienes un *pipeline* que ejecuta las pruebas y ejecutaste localmente lo mismo que él.
- [ ] Llevaste un cambio de `feature` a `master` con GitFlow.
- [ ] Sabes dónde ver el consumo y qué queda registrado.

## Buenas prácticas

- **Delegar es planificar:** cuanto más grande la tarea, más importa revisar el plan antes de ejecutar.
- **Aprobación automática, con criterio:** lectura y lista de tareas, sí; editar y ejecutar, en local y
  con cuidado.
- **El *pipeline* manda:** si una prueba falla en CI, el cambio no entra, aunque en tu máquina funcione.
- **Bob propone, una persona aprueba:** mensajes, descripciones de PR y revisiones de Bob ahorran tiempo,
  pero la responsabilidad del cambio es del equipo.
