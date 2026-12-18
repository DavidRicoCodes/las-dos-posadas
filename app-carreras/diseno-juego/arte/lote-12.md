# Lote 12: después de correr (celebración) y guiones de animación

**Lee antes:**
- `CONTRATO.md`;
- `GDD.md` §1.4 («abrir la app tras correr: como mucho tres momentos»), §3.8 (Tula) y §10 (onboarding);
- `app/src/main/java/posadas/app/ui/Celebracion.kt` y `Ritual.kt`, solo para leer.

**Escribe solo en** `diseno-juego/arte/lote-12/`.

## Qué es
El momento más importante del juego: **volver de correr y abrir la app**. Tiene que ser una pequeña fiesta, corta, sin presión, y nunca un «has corrido poco».

## Piezas sueltas
| Archivo | Qué |
|---|---|
| `confeti-1.svg` … `confeti-6.svg` | Piezas de confeti propio, de 16 × 16: hoja menta, pétalo lavanda, estrellita miel, monedita, corazoncito y lazo |
| `monedas-caen.svg` | Un montoncito de monedas cayendo en el tarro, en 3 grupos (`f1`, `f2`, `f3`) que la app alterna |
| `sello-carrera.svg` | Un matasellos redondo de 120 × 120 con hueco en el centro (los km los escribe la app) y el borde de zapatillas |
| `huella-camino.svg` | Una tira de huellas de zapatilla que cruza la pantalla, de 360 × 60 |
| `tarjeta-carrera.svg` | El fondo de la tarjeta de una carrera (que se comparte con la otra), de 320 × 200: papel, una esquina doblada y sitio para la posadera, los km y el ritmo. Sin números |

## Guiones (storyboards)
Las animaciones las programo yo. Tú dibujas **los fotogramas clave**: cada guion es un SVG de `viewBox="0 0 360 280"` con un `<g id="f1">`, `<g id="f2">` y siguientes, más una línea en tus notas por fotograma (qué se mueve y cuánto dura).
| Archivo | Qué |
|---|---|
| `guion-llegada.svg` | Llega un huésped con su maleta a la puerta del recibidor, la posadera le saluda y aparece el bocadillo del deseo (4 fotogramas) |
| `guion-tula.svg` | Tula se despierta en el lazo: duerme bajo la hoja, se estira, bosteza y baja corriendo a la puerta (5 fotogramas) |
| `guion-melchora.svg` | Melchora llega el 6 de enero con el roscón y la corona (4 fotogramas). Es la primera escena que verán Mei y Cristina: que sea la más bonita |
| `guion-carrera.svg` | La posadera vuelve de correr con el conjunto de carrera, las monedas van al tarro y sale el sello (4 fotogramas) |
| `guion-pegatina.svg` | Llega una pegatina de la otra: vuela un sobre, se abre y la pegatina se pega con un pequeño rebote (3 fotogramas) |

## Jugabilidad
Esto es el refuerzo de correr. Reglas:
- dura poco (menos de 3 segundos cada momento);
- se puede saltar;
- **nunca compara con la otra ni con lo que «deberías» haber corrido**.

## Entrega
- Los SVG;
- `hoja.png`, con los guiones en tira;
- `NOTAS.md`, con las duraciones.
