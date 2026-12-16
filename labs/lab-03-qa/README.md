# Lab 03 — QA: casos de prueba, pruebas de API y revisión de seguridad con Bob

**Sesión 3 · 2 horas**

Hasta ahora las pruebas de la maqueta se hacían a mano en la interfaz web. Hoy las automatizas: partes de
una historia de usuario, Bob diseña los casos de prueba, los convierte en pruebas de API con JUnit, y el
código se corrige hasta que todas pasan. Después revisas la seguridad de la búsqueda, revisas tu rama con
`/review` antes de integrarla y dejas el estándar de pruebas del equipo guardado como un *skill* de Bob.

Vas a trabajar con ramas, como en un flujo GitFlow: `master`, `develop` y una rama `feature/` por cada
cambio.

> **Los prompts son referenciales.** Puedes copiarlos o escribir el pedido con tus propias palabras. Bob
> no responde siempre igual: lo que importa es cumplir el **criterio de éxito** de cada paso.

## Agenda

| Bloque | Tiempo | Qué se ve |
|---|---|---|
| 00 · Preparar el proyecto | 10 min | Carpeta nueva, Git con ramas `master`, `develop` y `feature/`, reglas nuevas |
| 01 · Casos de prueba desde una historia de usuario | 10 min | Bob como analista QA: criterios de aceptación → tabla de casos |
| 02 · Pruebas de API con JUnit | 20 min | Los casos se vuelven pruebas automatizadas y encuentran los defectos |
| 03 · Que el código cumpla | 10 min | Corregir el código sin tocar las pruebas |
| 04 · Revisar e integrar la rama | 10 min | `/review` antes del *merge*, como un *pull request* |
| 05 · Revisión de seguridad | 15 min | La búsqueda por titular: encontrar, demostrar con una prueba y corregir |
| 06 · El estándar de pruebas como skill | 10 min | Un skill de proyecto y un modo QA |
| 07 · Cobertura y paquete de Java Modernization | 10 min | JaCoCo y el flujo de pruebas unitarias del paquete |
| Cierre | 5 min | Resumen y qué viene en la sesión 4 |
| Consultas y soporte | 20 min | Resolver problemas y revisar resultados de los participantes |

Los pasos marcados como **Demostración del instructor** los ves en la pantalla compartida. Los
**Desafíos** son opcionales, para quien termine antes.

**Hoy necesitas Java 17 o 21, Git y la maqueta compilando** (ver [Lab 00](../lab-00-preparacion/README.md)).
Las líneas **Dónde:** funcionan igual que en el [Lab 01](../lab-01-fundamentos/README.md).

**Consumo:** al final de cada tarea, anota los Bobcoins que muestra el chat de Bob. En el cierre los
comparamos.

---

## 00 · Preparar el proyecto (10 min)

### 0.1 Carpeta nueva con el material de hoy

Descomprime el ZIP del taller de hoy en una carpeta **nueva**, por ejemplo `taller-bob-3`, y ábrela en
Bob (**File → Open Folder**). Hoy partimos del material base: los cambios que hiciste en el Lab 02 se
quedan en tu carpeta anterior.

**Criterio de éxito:** en el explorador de Bob ves `labs/lab-03-qa`, las reglas de `.bob/rules/` (de la
`00` a la `03`) y el archivo `.bobignore`.

### 0.2 Git con ramas, como en su flujo de trabajo

**Dónde:** Terminal de Bob (**Terminal → New Terminal**), en la raíz de la carpeta

```powershell
git --version
git init -b master
git add .
git commit -m "Material base del taller (sesion 3)"
git checkout -b develop
git checkout -b feature/pruebas-retiros
```

Así quedan las tres ramas de un flujo GitFlow: `master` (lo que está en producción), `develop` (lo que se
integra) y `feature/pruebas-retiros` (el cambio de hoy). Bob trabaja con Git y con cualquier servidor
de repositorios: lo que hacemos aquí con ramas locales es lo mismo que harías con Bitbucket.

**Criterio de éxito:** `git branch` muestra las tres ramas y estás en `feature/pruebas-retiros`.

> **Si te falla:**
> - `Please tell me who you are`: Git no sabe tu nombre. Configúralo solo para esta carpeta con
>   `git config user.name "Tu Nombre"` y `git config user.email "tu.correo@empresa.com"`, y repite el
>   `git commit`.
> - `git init -b` no existe (Git muy antiguo): usa `git init` y después `git checkout -b master`.
> - `git` no se reconoce: Git no está instalado o no está en el PATH. Avisa al instructor.

### 0.3 Las reglas nuevas

Abre la carpeta `.bob/rules/`:

- `00-idioma.md` (**nueva**): Bob responde siempre en español (chat, planes, resúmenes y mensajes de
  commit), aunque el código o los errores estén en inglés.
- `01-convenciones.md`: las reglas del equipo que creaste en el Lab 01, ya incluidas en el material. Suma
  una línea: al traducir código legacy se conserva el redondeo del original (el `Round` bancario de VB6
  del Lab 02).
- `02-pruebas.md`: cómo escribir y ejecutar las pruebas del proyecto. Hoy suma lo de las pruebas de API.
- `03-maven-red.md` (**nueva**): le explica a Bob que en una red sin salida directa a internet, Maven
  descarga a través del proxy configurado en tu `settings.xml`, y qué hacer si una descarga falla en vez
  de reintentar sin fin.

Y en la raíz, `.bobignore`: los archivos que Bob no lee ni modifica (compilados, secretos). Usa la misma
sintaxis que `.gitignore`.

**Criterio de éxito:** sabes para qué sirve cada archivo. Las reglas se aplican solas en cada tarea.

### 0.4 Respuestas a las preguntas de la sesión anterior

- **Skills y modos globales** (para todos tus proyectos): no van en la carpeta de instalación de Bob,
  sino en tu carpeta de usuario: `%USERPROFILE%\.bob\skills\` para los skills y
  `%USERPROFILE%\.bob\settings\custom_modes.yaml` para los modos. Los de un solo proyecto van en
  `.bob/skills/` y `.bob/custom_modes.yaml`. Los usamos en el bloque 06.
- **Versionado y auditoría:** el historial de versiones es Git (o su servidor de repositorios), no Bob.
  Consultarlo con Git o con la pestaña de control de código de Bob no consume Bobcoins; pedírselo a Bob
  en el chat sí.

---

## 01 · Casos de prueba desde una historia de usuario (10 min)

Esta es la historia del área de Ahorros para los retiros:

> **Como** cliente de ahorros **quiero** retirar dinero de mi cuenta **para** disponer de mi saldo.
>
> **Criterios de aceptación:**
> 1. Un retiro válido descuenta el monto más el ITF y registra los movimientos.
> 2. Si falta el monto, o es 0 o negativo, se rechaza con 400.
> 3. Si la cuenta no existe, se rechaza con 404.
> 4. Si la cuenta está inactiva (estado `INA`), se rechaza con 422.
> 5. Si el saldo no alcanza para el monto **más el ITF**, se rechaza con 422 e indica el saldo disponible.
> 6. Si el retiro se rechaza, el saldo no cambia.
> 7. Los errores responden un JSON con los campos `codigo` y `mensaje`.

### 1.1 Diseñar los casos

**Dónde:** Tarea nueva · Modo Ask (01, 02 y 03 van en esta misma tarea)

```text
Eres analista QA en una entidad financiera.

Instrucción: diseña los casos de prueba de la API de retiros (POST /api/cuentas/{numero}/retiros, body
{"monto": ...}) a partir de esta historia de usuario y sus criterios de aceptación:

Como cliente de ahorros quiero retirar dinero de mi cuenta para disponer de mi saldo.
1. Un retiro válido descuenta el monto más el ITF y registra los movimientos.
2. Si falta el monto, o es 0 o negativo, se rechaza con 400.
3. Si la cuenta no existe, se rechaza con 404.
4. Si la cuenta está inactiva (estado INA), se rechaza con 422.
5. Si el saldo no alcanza para el monto más el ITF, se rechaza con 422 e indica el saldo disponible.
6. Si el retiro se rechaza, el saldo no cambia.
7. Los errores responden un JSON con los campos "codigo" y "mensaje".

Contexto:
- Usa las cuentas de @/app/src/main/resources/data.sql.
- El ITF se calcula con CalcIntLeg.itf en @/app/src/main/java/pe/demo/ahorros/legacy/CalcIntLeg.java.
- Incluye casos borde, por ejemplo un monto que alcanza el saldo pero no el monto más el ITF.

Formato: una tabla con id, criterio que cubre, cuenta, monto, código HTTP esperado y saldo esperado.
No escribas código todavía.
```

**Criterio de éxito:** la tabla cubre los 7 criterios y trae al menos un caso borde. Ejemplo: retirar 850
de la cuenta **001-0000101** (saldo 850) debe rechazarse, porque el ITF de 850 es 0,04 y el total supera el
saldo.

> **Por qué así:** el equipo de QA escribe criterios en lenguaje de negocio. Bob los traduce a casos
> concretos con los datos reales del proyecto. Revisa la tabla como revisarías la de un compañero: si
> falta un caso, pídeselo.

---

## 02 · Pruebas de API con JUnit (20 min)

### 2.1 De la tabla a pruebas automatizadas

**Dónde:** Misma tarea · Modo Agent

```text
Convierte la tabla de casos en pruebas de API con JUnit en
app/src/test/java/pe/demo/ahorros/api/RetirosApiTest.java.

Contexto:
- Usa @SpringBootTest, @AutoConfigureMockMvc y MockMvc, como indica .bob/rules/02-pruebas.md.
- Anota la clase con @Transactional para que cada prueba deje los datos como estaban.
- Un método de prueba por caso, con un nombre que diga qué valida.
- No cambies nada en app/src/main.

Ejecuta solo esta prueba con Maven Wrapper (mvnw.cmd en Windows): -Dtest=RetirosApiTest.
Es esperado que varias fallen. No corrijas nada: resume en una tabla qué casos fallan y por qué.
```

**Criterio de éxito:** la prueba compila y se ejecuta. **Pasa el retiro válido y fallan casi todos los
demás**: la maqueta acepta retiros de cuentas inactivas, montos negativos y retiros sin saldo.

Esos fallos son el objetivo. En el Lab 02 encontraste estos mismos defectos probando a mano en la
interfaz; ahora una prueba automatizada los encuentra en segundos, y los va a seguir vigilando en cada
cambio.

> **Si te falla:**
> - Error de compilación con `org.junit.Test` o con el paquete de `AutoConfigureMockMvc`: recuérdale a Bob
>   la regla `.bob/rules/02-pruebas.md`.
> - Maven se queda descargando o da `Connect timed out`: es la red. La regla `03-maven-red.md` le dice a
>   Bob que revise tu `settings.xml`; si no lo encuentra, te va a preguntar dónde está.
> - Algunos casos aparecen como **ERROR** y no como **FAILURE**: la aplicación lanzó una excepción que
>   nadie maneja (por ejemplo, la cuenta que no existe). También es un defecto: se corrige en el bloque 03.

### 2.2 Guardar el avance

**Dónde:** Terminal

```powershell
git add .
git commit -m "Pruebas de API de retiros (fallan: defectos encontrados)"
```

> **Desafío:** pídele a Bob la misma tabla y las pruebas para los **depósitos**
> (`POST /api/cuentas/{numero}/depositos`), en `DepositosApiTest.java`.

---

## 03 · Que el código cumpla (10 min)

Ahora la prueba es el contrato: el código se corrige hasta cumplirla, y la prueba no se toca.

**Dónde:** Misma tarea · Modo Agent

```text
Corrige el código de app/src/main para que pasen todas las pruebas de RetirosApiTest.

Reglas:
- No modifiques RetirosApiTest. Si crees que una prueba está mal, dímelo antes de cambiar nada.
- Los errores se responden con un manejador global de errores (@RestControllerAdvice) y un JSON con
  "codigo" y "mensaje".
- No cambies el cálculo del ITF ni CalcIntLeg.

Lista los archivos que vas a crear o modificar antes de editar. Al final ejecuta todas las pruebas del
proyecto (mvnw.cmd test), no solo esta.
```

**Criterio de éxito:** `Tests run: N, Failures: 0, Errors: 0` con **todas** las pruebas del proyecto. En
**Archivos modificados**, `RetirosApiTest.java` no aparece como modificado en este paso.

Guarda el avance:

```powershell
git add .
git commit -m "Validaciones de retiros: pasan las pruebas de API"
```

> **Desafío:** reinicia la maqueta y repite en `http://localhost:8080` el retiro de 500 de la cuenta
> **001-0000104** (inactiva). Ahora se rechaza.
>
> **Ojo:** la maqueta que ya estaba corriendo no toma los cambios de código. Detenla (`Ctrl+C` en su
> terminal) y vuelve a lanzarla con el comando del Lab 00; si no, en la interfaz verás el comportamiento
> anterior aunque las pruebas ya pasen.

---

## 04 · Revisar e integrar la rama (10 min)

En su flujo, un cambio entra a `develop` con un *pull request* que revisa otra persona. Bob puede hacer
una primera revisión antes, para que la persona que revisa reciba un cambio más limpio.

### 4.1 Revisión con `/review`

**Dónde:** Chat de Bob

1. Escribe `/review` en el chat (o abre el panel de revisión).
2. En el desplegable de ramas, elige **`develop`** para comparar contra tu rama actual.
3. Haz clic en **Iniciar revisión**.

> **No hace falta GitHub ni publicar la rama:** `/review` compara ramas locales. Si el panel de Git
> (Control de código fuente) te ofrece **Publish Branch** o iniciar sesión en GitHub, ignóralo y
> vuelve al panel de revisión de Bob. GitHub solo se pide para validar contra un *issue*, que aquí no
> usamos.

Bob revisa las diferencias entre `develop` y `feature/pruebas-retiros` y muestra lo que encuentre en el
panel **Bob Findings**. La revisión corre sola, sin pedirte aprobaciones.

**Criterio de éxito:** ves el resultado en **Bob Findings**. Para cada hallazgo, decide: si tiene
sentido, usa **Corregir con Bob**; si no aplica, **Descartar**. No todo lo que señala es un error: el
criterio final es tuyo, como en un *pull request*.

### 4.2 Integrar a `develop`

**Dónde:** Terminal

```powershell
git add .
git commit -m "Ajustes de la revision"
git checkout develop
git merge --no-ff feature/pruebas-retiros -m "Integra pruebas y validaciones de retiros"
git log --oneline --graph -8
```

Si no hubo ajustes después de la revisión, el primer `git commit` dice `nothing to commit`: es normal,
sigue con el resto.

**Criterio de éxito:** el `git log` muestra la rama integrada en `develop`.

---

## 05 · Revisión de seguridad (15 min)

La búsqueda de cuentas por titular tiene un problema de seguridad que todavía no corregimos.

### 5.1 Nueva rama y la revisión

**Dónde:** Terminal

```powershell
git checkout -b feature/busqueda-segura
```

**Dónde:** Tarea nueva · Modo Ask (5.1 y 5.2 van en esta misma tarea)

```text
Eres revisor de seguridad de aplicaciones y usas como referencia el OWASP Top 10.
Revisa @/app/src/main/java/pe/demo/ahorros/repository/ReporteCuentasDao.java y cómo lo llama
@/app/src/main/java/pe/demo/ahorros/controller/CuentaController.java.

Para cada hallazgo indica: severidad, categoría OWASP, una entrada de ejemplo que lo explote y qué
devolvería la API con esa entrada. No cambies nada.
```

**Criterio de éxito:** Bob identifica una **inyección SQL** en `buscarPorTitular`: el texto del usuario
se pega dentro de la consulta. Con una entrada como `zzz' OR '1'='1' --`, la búsqueda devuelve **todas**
las cuentas.

> **Compruébalo tú mismo:** con la maqueta corriendo, escribe `zzz' OR '1'='1' --` en el buscador de la
> pantalla **Cuentas**. Aparecen las 6 cuentas, aunque ningún titular se llama así.

### 5.2 Demostrar con una prueba y corregir

**Dónde:** Misma tarea · Modo Agent

```text
Primero demuestra el problema con una prueba de API en
app/src/test/java/pe/demo/ahorros/api/BusquedaApiTest.java (GET /api/cuentas/buscar?titular=...):
- Buscar "Quispe" devuelve 1 cuenta.
- Buscar "zzz' OR '1'='1' --" devuelve 0 cuentas.
- Buscar "O'Brien" responde 200 y devuelve 0 cuentas (un apellido con apóstrofe no debe romper nada).

Ejecuta -Dtest=BusquedaApiTest: los dos últimos casos deben fallar.
Después corrige ReporteCuentasDao con una consulta parametrizada, sin modificar la prueba, y ejecuta
todas las pruebas del proyecto.
```

**Criterio de éxito:** antes de la corrección, la búsqueda con la inyección devuelve 6 cuentas y la de
`O'Brien` da error. Después, las 3 pruebas de búsqueda pasan, junto con todas las demás.

> Para verlo también en la interfaz, reinicia la maqueta (`Ctrl+C` y el comando del Lab 00).

Integra la rama:

```powershell
git add .
git commit -m "Busqueda por titular con consulta parametrizada"
git checkout develop
git merge --no-ff feature/busqueda-segura -m "Integra correccion de inyeccion SQL"
```

> **Por qué así:** la prueba que demuestra la vulnerabilidad se queda en el proyecto. Si alguien vuelve
> a armar la consulta concatenando texto, la prueba falla y el problema no llega a producción.
>
> **Desafío:** pídele a Bob la misma revisión de seguridad para todo `app/src/main` y
> `application.properties`. ¿Qué opina de la consola de H2 habilitada?

---

## 06 · El estándar de pruebas como skill (10 min)

Hoy le explicaste a Bob varias veces cómo quieres las pruebas de API. Un **skill** guarda esas
instrucciones para que Bob las use solo cada vez que pidas una prueba de API, en esta o en cualquier
tarea.

### 6.1 Crear el skill

**Dónde:** Tarea nueva · Modo Agent

```text
Crea un skill de proyecto en .bob/skills/pruebas-api/SKILL.md con el formato de skills de Bob:
frontmatter YAML con name (pruebas-api) y description, y debajo las instrucciones.

La descripción debe decir que el skill se usa para crear pruebas de API de la aplicación con JUnit.
Las instrucciones son nuestro estándar:
1. Primero, una tabla de casos de prueba a partir de los criterios de aceptación, con casos borde.
   Esperar la aprobación del usuario antes de escribir código.
2. @SpringBootTest, @AutoConfigureMockMvc y MockMvc, como indica .bob/rules/02-pruebas.md.
3. @Transactional en la clase si la prueba modifica datos.
4. Un método por caso, con un nombre en español que diga qué valida.
5. Validar el código HTTP y, en los errores, los campos "codigo" y "mensaje" del JSON.
6. Ejecutar solo la prueba nueva (-Dtest=...) y resumir el resultado en una tabla.
7. Nunca cambiar app/src/main para que una prueba pase sin preguntar antes.
```

**Criterio de éxito:** existe `.bob/skills/pruebas-api/SKILL.md` y el skill aparece en la pestaña
**Skills** de la configuración de Bob.

> **Antes del 6.2, cierra Bob y vuelve a abrirlo.** Un skill recién creado no queda disponible en la
> misma sesión de Bob. Tus tareas y la carpeta se conservan al reabrir.

### 6.2 Usarlo

**Dónde:** Tarea nueva · Modo Agent

```text
Quiero pruebas de API para GET /api/cuentas/{numero}/interes-mes.
Criterios: devuelve el interés del mes de una cuenta existente; si la cuenta no existe, 404.
```

**Criterio de éxito:** Bob te pide permiso para activar el skill **pruebas-api** y empieza por la tabla
de casos, sin que se lo pidas. Puedes detener la tarea después de ver la tabla.

> **Revisa que de verdad use el skill.** Si Bob responde que el skill no está disponible y escribe la
> prueba igual, no lo usó: detén la tarea, reinicia Bob y repite el prompt en una tarea nueva. Si quieres
> que nunca siga sin el skill, agrégalo como regla en `.bob/rules/`.

> **Para usarlo en todos tus proyectos:** copia la carpeta `pruebas-api` a `%USERPROFILE%\.bob\skills\`.
> Si existe uno con el mismo nombre en el proyecto, gana el del proyecto. Y como el skill del proyecto
> está en el repositorio, todo el equipo recibe el mismo estándar con un `git pull`.

### 6.3 Un modo QA (Demostración del instructor)

Un **modo propio** limita lo que Bob puede hacer. Este modo QA puede leer todo y ejecutar pruebas, pero
solo puede editar archivos de prueba y documentación: no puede tocar el código de la aplicación.

`.bob/custom_modes.yaml` (o **Configuración → Modos → Editar modos de proyecto**):

```yaml
customModes:
  - slug: qa
    name: QA
    description: Diseña y escribe pruebas. No modifica el código de la aplicación.
    roleDefinition: Eres analista QA senior. Diseñas casos de prueba a partir de criterios de aceptación y los automatizas con JUnit.
    whenToUse: Usa este modo para diseñar, escribir y ejecutar pruebas.
    customInstructions: Si una prueba falla por un defecto de la aplicación, repórtalo con el caso y el resultado; no lo corrijas.
    groups:
      - read
      - - edit
        - fileRegex: "(src/test/.*\\.java|\\.md)$"
          description: Solo pruebas Java y Markdown
      - execute
      - skill
      - todo
```

Guarda el archivo y **reinicia Bob**: el modo nuevo aparece recién al volver a abrirlo.

**Criterio de éxito:** el modo **QA** aparece en el selector de modos. Si en ese modo le pides a Bob que
corrija `CuentaService`, no puede editarlo y te lo dice.

---

## 07 · Cobertura y paquete de Java Modernization (10 min)

### 7.1 ¿Cuánto código cubren las pruebas?

**Dónde:** Terminal

```powershell
cd app
.\mvnw.cmd test
start target\site\jacoco\index.html
```

El proyecto ya trae **JaCoCo**: al ejecutar las pruebas genera un reporte de cobertura que se abre en el
navegador. No consume Bobcoins.

**Criterio de éxito:** el reporte muestra la cobertura por paquete y por clase. Como referencia, el
material base tiene aprox. 7 % de cobertura; con las pruebas de los bloques 02 a 05, en la prueba del
instructor subió a aprox. 50 %. Haz clic en una
clase: lo verde se ejecutó en alguna prueba y lo rojo no.

### 7.2 Flujo de pruebas unitarias del paquete (Demostración del instructor)

El **IBM Bob Premium Package para Java Modernization** trae flujos de trabajo preparados. Uno es la
**generación de pruebas unitarias**: primero arma una estrategia de pruebas, después genera, ejecuta y
corrige las pruebas en ciclo, y mide la cobertura con JaCoCo.

Se inicia con **Iniciar flujo de trabajo → Java Modernization** en la parte superior del chat, o con
`/start-java-mod`. El flujo pide un repositorio Git sin cambios pendientes (por eso hoy trabajamos con
Git) y que el proyecto compile.

**Criterio de éxito:** ves la estrategia que propone Bob antes de generar las pruebas y la cobertura al
final, comparada con la del paso 7.1.

---

## Al completar el lab

- [ ] Trabajaste con ramas `master`, `develop` y `feature/`, e integraste tus cambios con `merge`.
- [ ] Diseñaste casos de prueba con Bob a partir de criterios de aceptación.
- [ ] Automatizaste esos casos como pruebas de API con JUnit y encontraste defectos con ellas.
- [ ] Corregiste el código sin tocar las pruebas.
- [ ] Revisaste tu rama con `/review` antes de integrarla.
- [ ] Encontraste, demostraste con una prueba y corregiste una inyección SQL.
- [ ] Guardaste el estándar de pruebas del equipo como un skill.
- [ ] Mediste la cobertura con JaCoCo.

## Buenas prácticas

- **Criterios primero, código después:** pide la tabla de casos y revísala antes de que Bob escriba
  pruebas. Corregir una tabla cuesta menos que corregir código.
- **La prueba es el contrato:** si una prueba falla, se corrige el código. Una prueba solo se cambia
  cuando cambia la regla de negocio, y eso lo decide una persona.
- **Una vulnerabilidad corregida deja una prueba:** así no vuelve.
- **Lo que repites, guárdalo:** reglas (`.bob/rules/`) para lo que aplica siempre; skills
  (`.bob/skills/`) para una forma de trabajar que se activa cuando hace falta.
- **El contexto ahorra consumo:** una regla como `03-maven-red.md` evita que Bob gaste tiempo y
  Bobcoins reintentando algo que en tu red no va a funcionar.

## Próxima sesión

**DevOps y cierre:** delegar tareas más grandes a Bob, completar el flujo GitFlow hasta `master`, un
*pipeline* básico de integración continua que ejecute estas pruebas, cómo controlar el consumo del
equipo y la **evaluación práctica** del taller.
