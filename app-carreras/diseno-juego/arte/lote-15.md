# Lote 15: diseño de pantallas (maquetas)

Este lote es de **diseño de producto**, no de piezas sueltas.

**Lee antes:**
- `PRODUCT.md`, `ESTILO.md`, `GDD.md` y `REVISION-1.md`;
- las pantallas de hoy en el código, solo para leer: `app/src/main/java/posadas/app/ui/` (`Pestanas.kt`, `Carreras.kt`, `Graficas.kt`, `Onboarding.kt`, `posada/Armario.kt`, `posada/Jardin.kt`, `posada/Visita.kt`, `posada/PantallaPosada.kt`);
- las capturas de `referencia/`.

**Escribe solo en** `diseno-juego/arte/lote-15/`.

## Qué es
Ya has dibujado el mundo, los cuartos y la interfaz. Ahora quiero tu propuesta de **cómo se montan las pantallas** que aún están flojas. Las maquetas van en SVG (o PNG exportado del SVG), de **360 × 800**, como un Samsung, con tus piezas de los lotes anteriores.

## Reglas
- **Sin Material:** ni iconos de librería, ni ondas al tocar, ni tarjetas genéricas con sombra, ni degradados.
- Tipografías de `ESTILO.md`.
- Textos en español; usa los del lote 14 si ya los tienes.
- Zonas táctiles de 48 dp como mínimo.
- **Las calorías no salen nunca.** El pulso, la ruta y los parciales no se comparten por defecto.

## Pantallas
1. **Álbum (pestaña Huéspedes):** especies, ilustres (en silueta hasta conocerlos), postales **como postales de verdad** (hoy es una lista), cartas y colecciones (sellos, despertares de Tula).
2. **Armario:** una pestaña por parte, un espejo con vista previa y 3 conjuntos guardados.
3. **Jardín del lazo:** cómo se ve, cómo se elige una pieza (la tienda del jardín se paga con la hucha común) y cómo se coloca en la cuadrícula de 12 × 5. Con el aviso a la otra.
4. **Recibidor y mejoras:** dónde se ven las mejoras (tarro, butaca, mostrador y banco), qué cuesta cada una y qué da, sin parecer una tienda de gacha.
5. **Pestaña Carreras:** la lista de carreras de las dos, el detalle de una carrera (km, tiempo, ritmo, parciales) y los interruptores de qué se comparte. Que parezca el diario de dos amigas, no Strava.
6. **Después de correr:** la secuencia de como mucho 3 momentos (lote 12), montada en pantalla.
7. **Onboarding del 6 de enero:** la carta de bienvenida (el texto lo pone David), elegir la posadera, los permisos de Health Connect explicados con cariño y la llegada de Melchora.

## Entrega
- `pantalla-<n>-<nombre>.svg` y su PNG, con 1 a 3 maquetas por pantalla (los estados importantes);
- `DISENO.md`, que diga por cada pantalla:
  - qué decide la usuaria allí;
  - qué cambia respecto a hoy;
  - un apartado **«Jugabilidad»**: qué hace cada elemento por el juego, o por qué está aunque no haga nada;
- `NOTAS.md`.

Yo programaré lo que aprobemos David y yo; no hace falta código.
