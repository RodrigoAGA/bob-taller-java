# Lab 00 — Preparación del entorno

## Objetivo

Dejar Bob listo, con la maqueta abierta, antes de empezar el Lab 01. Toma aprox. 10 minutos.

## Paso 0.1 — Verificar Bob

1. Abre **IBM Bob**. Si te pide iniciar sesión, usa tu IBMid (el mismo correo con el que te invitaron).
2. Abre el panel de Bob con el ícono de Bob de la barra lateral, o con el atajo:

   | Sistema | Atajo |
   |---|---|
   | Windows | `Ctrl + Alt + B` |
   | macOS | `Option + Command + B` |

3. Criterio de éxito: ves la caja de chat y, a su izquierda, el selector de modos (**Agent**, **Plan**, **Ask**).

> Si Bob no te deja entrar o no ves el paquete de Java, avísalo en el chat de Teams.

## Paso 0.2 — Obtener el repositorio

**Opción A, con Git:**

```powershell
cd $HOME
git clone https://github.com/RodrigoAGA/bob-taller-java.git taller-bob
```

**Opción B, sin Git:** en `https://github.com/RodrigoAGA/bob-taller-java`, botón **Code → Download ZIP**,
y descomprímelo en tu carpeta de usuario como `C:\Users\<tu_usuario>\taller-bob`.

## Paso 0.3 — Abrir la carpeta en Bob

En Bob: **File → Open Folder** → elige la carpeta `taller-bob` (la raíz, no `app`).

Si Bob pregunta si confías en los autores de la carpeta, responde que sí: es la maqueta del taller.

Criterio de éxito: en el explorador de archivos ves `app/`, `labs/` y `README.md`.

## Paso 0.4 — Ejecutar la maqueta

Opcional en la sesión 1; **obligatorio desde la sesión 2**. Necesitas Java 17. Abre una terminal en Bob (**Terminal → New Terminal**); se abre en la carpeta
`taller-bob`. Deja esta terminal solo para la aplicación:

```powershell
java -version
```

Debe decir `17` (o superior). Luego:

```powershell
cd app
.\mvnw.cmd spring-boot:run
```

En macOS o Linux: `cd app` y luego `./mvnw spring-boot:run`.

Cuando veas `Started CuentasAhorroApiApplication`, abre en el navegador:

```
http://localhost:8080
```

Debes ver la pantalla **Resumen** con el saldo total y la tabla de 6 cuentas. Haz clic en una cuenta para
ver su detalle y sus movimientos. Para detener la aplicación: `Ctrl + C` en la terminal.

> **Si el puerto 8080 está ocupado** (error `Port 8080 was already in use`), levántala en el 8081:
>
> ```powershell
> .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
> ```
>
> y usa `http://localhost:8081` en todos los labs.

> La primera vez descarga Maven y las librerías desde internet. Si falla por la red, no te preocupes:
> todo el Lab 01 se puede hacer sin ejecutar la aplicación.
