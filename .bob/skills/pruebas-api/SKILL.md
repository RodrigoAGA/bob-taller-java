---
name: pruebas-api
description: Usa este skill para crear pruebas de API de la aplicación con JUnit. Actívalo cuando el usuario pida crear, agregar o escribir pruebas de endpoints REST, pruebas de controladores, o pruebas de integración con MockMvc.
---

# Pruebas de API

Sigue estos pasos en orden. No avances al siguiente sin completar el anterior.

## Paso 1 — Tabla de casos de prueba

Antes de escribir código, analiza los criterios de aceptación del endpoint a probar y genera una tabla con todos los casos:

| # | Descripción | Método | Ruta | Entrada | Código HTTP esperado | Notas |
|---|-------------|--------|------|---------|----------------------|-------|

Incluye siempre:
- El caso feliz (happy path).
- Casos borde: campos faltantes, valores inválidos, recursos inexistentes, duplicados, etc.
- Casos de error que devuelven `codigo` y `mensaje` en el cuerpo.

**Espera la aprobación explícita del usuario antes de escribir cualquier código.**

## Paso 2 — Estructura de la clase de prueba

Usa las anotaciones indicadas en `.bob/rules/02-pruebas.md`:

```java
@SpringBootTest
@AutoConfigureMockMvc
class NombreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // ...
}
```

- La clase va en `app/src/test/java/`, en el mismo paquete que la clase que prueba.
- Importa `org.junit.jupiter.api.Test` y `org.junit.jupiter.api.Assertions` (JUnit Jupiter, no JUnit 4).

## Paso 3 — @Transactional si la prueba modifica datos

Si algún método de prueba hace un `POST`, `PUT`, `PATCH` o `DELETE` que persiste o altera datos, anota **la clase completa** con `@Transactional` para que cada prueba deje la base de datos en el estado original.

## Paso 4 — Un método por caso

Cada fila de la tabla del Paso 1 es un método independiente. Nombra cada método en español, describiendo exactamente qué valida:

```java
@Test
void depositarMonto_conSaldoSuficiente_retorna200() { ... }

@Test
void depositarMonto_sinCampoMonto_retorna422ConCodigoYMensaje() { ... }
```

## Paso 5 — Validaciones en el cuerpo de la respuesta

- Siempre valida el código HTTP con `.andExpect(status().isXxx())`.
- En respuestas de error, valida además los campos `codigo` y `mensaje` del JSON:

```java
.andExpect(jsonPath("$.codigo").value("MONTO_INVALIDO"))
.andExpect(jsonPath("$.mensaje").isNotEmpty())
```

- Usa `status().isUnprocessableContent()` para HTTP 422.

## Paso 6 — Ejecutar solo la prueba nueva

Corre únicamente la clase recién creada con:

```
.\mvnw.cmd test -Dtest=NombreControllerTest
```

(Desde la carpeta `app/`.)

Cuando termine, resume el resultado en una tabla:

| Caso | Resultado | Observaciones |
|------|-----------|---------------|

## Paso 7 — Restricción sobre el código de producción

**Nunca modifiques `app/src/main`** para que una prueba pase sin antes preguntarle al usuario y recibir aprobación explícita. Si la prueba falla por un bug real, informa el problema y espera instrucciones.
