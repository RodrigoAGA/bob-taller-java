# Convenciones del equipo

- Responde y documenta en español; el código y los identificadores van en inglés o como ya estén en el proyecto.
- Todo monto de dinero nuevo se maneja con BigDecimal y 2 decimales, con redondeo HALF_UP.
- Al traducir o migrar código legacy, conserva el redondeo del original (por ejemplo, Round de VB6 es
  bancario: HALF_EVEN), aunque sea distinto de HALF_UP.
- No modifiques la carpeta legacy sin pedir confirmación explícita.
- Antes de editar, lista los archivos que vas a cambiar.
- Al terminar, resume los cambios y cómo se validaron.
