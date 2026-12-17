# Taller IBM Bob para Java

Material del taller de **IBM Bob** para los equipos de Desarrollo, QA y DevOps. El taller trabaja sobre
una maqueta propia, la **API de Cuentas de Ahorro** (`app/`): una aplicación Java Spring Boot pequeña,
con datos ficticios y algunas fallas puestas a propósito para que Bob las encuentre. No usa código ni
datos reales de la institución.

## Agenda

| Sesión | Tema | Lab |
|---|---|---|
| 1 | **Fundamentos:** entorno de Bob, explicar, documentar y generar código, prompt engineering | [Lab 00](labs/lab-00-preparacion/README.md) · [Lab 01](labs/lab-01-fundamentos/README.md) |
| 2 | **Refactorización y traducción:** pruebas de caracterización, refactorizar código heredado, corregir la maqueta y traducir VB6 a Java | [Lab 02](labs/lab-02-refactorizacion/README.md) |
| 3 | **QA:** casos de prueba, pruebas de API con JUnit, revisión de seguridad, `/review`, skills y cobertura | [Lab 03](labs/lab-03-qa/README.md) |
| 4 | **Delegación, DevOps y escalabilidad:** flujos del paquete de Java, modo Plan, `/review`, *pull requests*, pipeline básico, estándar del equipo y gobierno del consumo + evaluación | [Lab 04](labs/lab-04-devops/README.md) |

## Estructura del repositorio

| Carpeta | Contenido |
|---|---|
| `app/` | Maqueta: aplicación de cuentas de ahorro con API REST e interfaz web (Java 17, Spring Boot 4, H2 en memoria, Maven Wrapper). |
| `labs/` | Guías paso a paso de cada sesión, con los prompts listos para copiar. |
| `legacy-vb/` | Módulo de Visual Basic 6 del "sistema anterior", para el ejercicio de traducción de la sesión 2. |

### La maqueta en 1 minuto

![Pantalla de resumen](docs/img/pantalla-resumen.png)

![Detalle de una cuenta](docs/img/pantalla-detalle-cuenta.png)

```mermaid
flowchart LR
    U[Navegador] -->|"HTTP · localhost:8080"| W["Interfaz web<br/>resources/static"]
    W -->|"REST /api/cuentas"| C[CuentaController]
    C --> S[CuentaService]
    C --> D["ReporteCuentasDao<br/>(JDBC)"]
    S --> L["CalcIntLeg<br/>(legacy)"]
    S --> R["CuentaRepository<br/>MovimientoRepository<br/>(Spring Data JPA)"]
    R --> H[("H2 en memoria<br/>data.sql")]
    D --> H
```

| Clase | Qué hace |
|---|---|
| `controller/CuentaController` | Endpoints `/api/cuentas` (consulta, movimientos, depósitos, retiros, interés del mes, búsqueda y reporte). |
| `service/CuentaService` | Reglas de depósito, retiro con ITF e interés del mes. |
| `legacy/CalcIntLeg` | Cálculo de intereses "heredado del sistema anterior": nombres crípticos, números mágicos y sin documentar. |
| `repository/` | Acceso a datos con Spring Data JPA y una consulta con JDBC. |
| `resources/static/` | Interfaz web: resumen de saldos, búsqueda de cuentas y detalle con depósitos, retiros y movimientos. |
| `resources/data.sql` | 6 cuentas de prueba (ahorro simple `AHO`, ahorro programado `AHP` y CTS). |

## Requisitos

- **IBM Bob IDE** instalado, con sesión iniciada y el asiento asignado (ver el manual de acceso).
- **Git**: necesario desde el Lab 03, que trabaja con ramas (`master`, `develop` y `feature/`).
- **Java 17 o 21** (JDK). No hace falta instalar Maven: viene Maven Wrapper (`mvnw`).

## Cómo ejecutar la maqueta

Abrir la carpeta raíz del repositorio en Bob (**File → Open Folder**).

```powershell
# Windows (PowerShell), desde la raíz del repositorio
cd app
.\mvnw.cmd spring-boot:run
```

```bash
# Linux / macOS
cd app
./mvnw spring-boot:run
```

La interfaz web queda en `http://localhost:8080` y la API en `http://localhost:8080/api/cuentas`. La consola de la base H2 está en
`http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:ahorros`, usuario `sa`, sin clave).

> La primera ejecución descarga Maven y las dependencias. Si tu red no tiene salida directa a internet,
> Maven tiene que salir por el proxy configurado en tu `settings.xml`: la regla `.bob/rules/03-maven-red.md`
> le explica a Bob cómo manejarlo. Si aun así falla, avisa al instructor.
