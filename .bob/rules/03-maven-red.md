# Maven y la red

Contexto: en la red de trabajo no hay salida directa a internet. Maven descarga dependencias y plugins
solo a través de un repositorio proxy interno (por ejemplo, Nexus), configurado en el `settings.xml` de
Maven de cada usuario. Si no lo tienes en cuenta, las descargas fallan por tiempo de espera y se pierde
tiempo y consumo reintentando.

- Ejecuta Maven con el Maven Wrapper desde `app/` (`.\mvnw.cmd` en Windows, `./mvnw` en Linux o macOS).
- Maven usa por defecto `%USERPROFILE%\.m2\settings.xml` en Windows (`~/.m2/settings.xml` en Linux o
  macOS). Si una descarga falla, revisa primero que ese archivo exista y tenga un `<mirror>` o un
  repositorio que apunte al proxy interno.
- Si el `settings.xml` no está en esa ruta, pregúntale al usuario dónde está y ejecuta Maven con
  `-s "<ruta del settings.xml>"`.
- Si el Maven Wrapper no puede descargar Maven (su `distributionUrl` apunta a internet), pregunta si hay
  un Maven instalado (`mvn -v`) y úsalo en su lugar. No cambies `maven-wrapper.properties` sin
  confirmación.
- Si las dependencias ya se descargaron antes y solo falla la red, prueba con `-o` (modo sin conexión).
- Si una descarga falla (`Could not transfer artifact`, `Connect timed out`, `UnknownHostException`),
  no repitas el mismo comando más de una vez: detente, muestra el error y propón el siguiente paso.
- Nunca intentes saltarte el proxy: no descargues dependencias con `curl`, `Invoke-WebRequest` ni el
  navegador, no agregues repositorios públicos al `pom.xml`, no desactives la verificación SSL y no
  modifiques el `settings.xml` si el usuario no lo pide.
