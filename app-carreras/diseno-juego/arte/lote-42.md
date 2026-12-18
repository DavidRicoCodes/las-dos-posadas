# Lote 42: guía de prueba con los dos móviles

**Esto no es diseño:** es el plan de pruebas que hará David antes de Reyes, con dos móviles Samsung y dos cuentas. Tú escribes la guía; él la sigue y anota.

**Lee antes:**
- `PENDIENTES.md`;
- `PLAN-DESARROLLO.md`;
- `lote-33/` (la guía de instalación);
- `lote-40/CAMBIOS.md` (tu propia propuesta de prueba de privacidad con dos cuentas).

Puedes leer el código de `app/` y `juego/` para saber qué debe pasar, pero no lo toques: Claude está trabajando en él.

**Escribe solo en** `diseno-juego/arte/lote-42/`.

**No abras `wrapped/`.** Tampoco escribas en la guía correos, teléfonos ni contraseñas: donde haga falta, pon «la cuenta de Mei» o «la de Cristina».

## Lo que necesito
`PRUEBA.md`, una lista de comprobación en orden, para unas dos horas. Cada paso con:
- qué hacer, en qué móvil;
- qué debe verse;
- una casilla para «bien», «mal» o «raro», y una línea para anotar.

Que cubra, como mínimo:
1. **Instalación limpia** desde el enlace y el QR del lote 33, y el onboarding hasta la posadera.
2. **Entrar con Google en los dos** (lo que llamamos B3) y comprobar que cada una ve la posada de la otra.
3. **Permisos de Health Connect y Samsung Health:**
   - primero solo distancia y tiempo;
   - luego la ficha completa;
   - luego quitar el permiso y ver qué pasa.
4. **Una salida corta de verdad** en cada móvil: llega el huésped, suben los cordones, aparece la carrera de la otra.
5. **Tu prueba de privacidad con dos cuentas:**
   - apagar la distancia, luego el tiempo y luego los parciales, sincronizar y mirar en el otro móvil;
   - repetir con una cuenta recién restaurada.
6. **Lo de las dos:**
   - la hucha y una pieza del jardín comprada desde un móvil y vista en el otro;
   - el costurero, si da la hucha;
   - una pegatina en la puerta;
   - la cometa de la semana.
7. **Sin conexión:** correr sin datos y abrir la app después.
8. **Lo que no debe pasar nunca:**
   - leer la ruta o las calorías;
   - que salga «undefined» o un texto vacío;
   - que la app se cierre sola;
   - que la batería caiga mucho en segundo plano.

Al final, `FALLOS.md`: una plantilla para que David apunte cada fallo (qué hizo, qué esperaba, qué vio y una captura). Así Claude lo puede arreglar sin más preguntas.

## Entrega
- `PRUEBA.md`;
- `FALLOS.md`;
- `NOTAS.md`, breve: qué partes no se pueden probar sin que pase una semana de verdad y cómo simularlas, si se puede.
