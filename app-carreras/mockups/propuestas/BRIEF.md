# Brief común: 9 direcciones visuales para la app de Mei y Cristina

Lo leen los tres agentes. Cada uno tiene además su **territorio** (en su encargo) y entrega **3 mockups distintos entre sí**.

## El regalo
App Android privada, regalo de Reyes (6 ene 2027) para dos amigas:
- **Mei**: vive en Madrid.
- **Cristina**: vive en Granada.
- Nacieron y se conocieron en **Murcia**.

Corren poco (menos de 20 km al mes cada una), cada una en su ciudad. Antes se mandaban capturas de Samsung Health.

Cristina lo pidió así: un juego cute en el que **salir a correr da recompensas** (monedas). Con ellas se construye un mundo con casitas (como una app de estudio suya, donde las monedas construyen una ciudad) o se compra ropita para un personaje. Además, ver datos tipo Strava, pudiendo quitar los que no quieran (las calorías fuera), y compartir cositas.

Les encanta:
- el **cottagecore** y el **fairycore**;
- la naturaleza, las **plantitas** y los **animalitos**.

Al que hace el regalo le encanta **Animal Crossing**: tómalo como **motivación** (el cariño, el ritmo tranquilo, el mundo que se va llenando de cosas tuyas), **no como estética a copiar**.

Contexto completo (léelos):
- `app-carreras/PRODUCT.md`
- `PLAN.md`, Fase 2
- `inspiracion/samsung-health-reto-nieve.jpg`: el reto que Mei puso de ejemplo, un camino ilustrado entre hitos.

## Qué tiene que mostrar cada mockup (la pantalla principal, "el mundo")
1. **El mundo compartido**, con la **casita de Mei** y la **casita de Cristina** reconocibles, y un guiño a **Murcia**. La huerta, el Segura, una barraca, la abubilla, el limonero o el azahar sirven; elige con gusto, no con tópico.
2. **El progreso conjunto**: una **compañera** (diséñala tú: hada, bichito, fruta con patas, lo que encaje en tu mundo) que avanza por un **camino** o similar hacia la próxima zona que se desbloquea con los km de las dos juntas.
3. **Recompensas**: monedas o el equivalente de tu mundo (bote común) y la sensación de que cada carrera deja algo en el mundo (una planta que brota, una baldosa, una puntada…).
4. **La acción principal**: salir a correr / registrar carrera.
5. **Lo último que ha pasado**: la carrera de la otra, una notita…
6. **Una interacción que funcione** (JS sencillo): por ejemplo, tocar algo para simular "Cristina ha corrido 4,2 km" y ver cómo reacciona el mundo (avanza la compañera, brota algo, suben las monedas). Respeta `prefers-reduced-motion`.

Datos de ejemplo coherentes (úsalos tal cual):

| Concepto | Datos |
|---|---|
| Esta semana | Mei 3,1 km (lunes); Cristina 5,4 km (martes); Mei 2,0 km y Cristina 2,6 km (jueves, el mismo día = "lazo") |
| Este mes juntas | 23 km |
| Próxima zona | se abre a los 40 km |
| Monedas | 240 en el bote común |
| Economía | 10 monedas/km + 20 por salir |

No hace falta diseñar el resto de pantallas. Si te ayuda a explicar el concepto, puedes añadir **un estado o una hoja inferior** (p. ej. la celebración tras correr), pero dentro de la misma pantalla del móvil.

## Formato técnico (obligatorio, para la galería)
- Un HTML autocontenido por mockup, que **es solo la pantalla del móvil**:
  - el `body` ocupa el viewport;
  - el diseño está pensado para **390×844** y funciona a 375×812;
  - sin marco de móvil, sin barra de estado falsa, sin texto explicativo fuera de la app.
- Tipografías de Google Fonts por `<link>`; todo lo demás inline (CSS, SVG, JS). Sin librerías externas ni imágenes externas.
- **Arte vectorial propio en SVG**, hecho a mano en el código.
  - Nada de emojis como iconos.
  - Nada de imágenes generadas, clip-art ni iconos de stock.
- Texto en **español de España**. Voz tierna y neutra, que nunca riñe ni mete prisa. Sin regionalismos.
- Accesibilidad mínima:
  - contraste AA en texto;
  - objetivos táctiles de 48 px o más;
  - `aria-label` en lo que sea solo gráfico.
- Aunque será una app Android (Compose), **no tiene por qué parecer Material**: el mundo manda. Que sea implementable en Compose: Canvas, vectores y animación por código, nada que exija 3D real.
- Además del HTML, un `fichas.json` en tu carpeta con un array de 3 objetos:

```json
{
  "archivo": "1.html",
  "titulo": "Nombre de la dirección (2-4 palabras)",
  "en_una_frase": "La idea en una frase que entienda Cristina",
  "concepto": "3-5 frases: qué mundo es, de dónde sale, por qué encaja con ellas",
  "como_funciona": ["Correr → ...", "El camino/progreso → ...", "Las casitas/el mundo → ...", "Compartir → ..."],
  "companera": "Quién es la compañera y cómo se comporta",
  "inspiracion": ["referencias reales que has mirado y qué tomas de cada una"],
  "paleta": ["#hex", "..."],
  "tipografias": ["Display", "Texto"],
  "por_que_no_es_ia": "Qué decisión concreta la aleja del look genérico"
}
```

## Lo que NO queremos (anti "IA slop")
- Degradados violeta-azul, glassmorphism, tarjetas blancas con sombra suave en rejilla, Inter/Roboto/Poppins tal cual, iconos de línea genéricos, emojis.
- **Fredoka, Nunito, Baloo, Quicksand y Comic Neue**: son el "cozy por defecto". Si usas una redondeada, que esté justificada y combinada con carácter.
- Crema + serif + terracota sin más. Etiquetas en versalitas por todas partes. Ilustración plana genérica estilo "corporate Memphis".
- Copiar Animal Crossing, Stardew o Ghibli. Inspirarse sí: cariño, ritmo, coleccionar, mundo vivo.
- **Ya existe una propuesta**: «La baraja de la huerta», naipes hanafuda con flora de la huerta murciana y tintas planas. **No la repitas**: nada de cartas/naipes ni de hanafuda.

## Cómo trabajar
1. **Lee primero** las skills de diseño:
   - `C:\Users\user\.claude\skills\impeccable\SKILL.md` y `reference\craft-floor.md`. Úsalas como suelo de calidad. **No ejecutes** `impeccable init` ni escribas en `.impeccable/`, `PRODUCT.md` o `DESIGN.md`.
   - `RMagos2027\.claude\skills\ui-ux-pro-max\SKILL.md`; puedes usar su `scripts/search.py` para paletas, tipos y UX.
   - Si existen: `mobile-design`, `mobile-android-design` y el `frontend-design` de `~/.claude/plugins/marketplaces/claude-plugins-official/plugins/frontend-design/skills/frontend-design/SKILL.md`. Encuéntralas con Glob en `~/.claude/skills`, `RMagos2027/.claude/skills` y `RMagos2027/.agents`.
2. **Busca inspiración real** con WebSearch: cottagecore, fairycore, juegos cozy, ilustración infantil, artesanía, lo que pida tu territorio, más referencias murcianas. Anota qué tomas de cada una.
3. Decide 3 direcciones **muy distintas entre sí**, distintas en:
   - **cómo se ve el mundo**: cenital, lateral, isométrico, en un objeto, dentro de una página…;
   - **la metáfora del progreso**;
   - **la tipografía**;
   - **la paleta**.

   Dentro de tu territorio, que no parezcan hermanas.
4. Constrúyelas con el máximo oficio: es lo que verá Cristina para elegir.
5. **Verifica** en el navegador interno, sirviendo en `http://localhost:8765/propuestas/<tu-carpeta>/N.html` (el servidor ya está en marcha):
   - **Crea tu propia pestaña** con `mcp__Claude_Browser__tabs_create` y usa siempre ese `tabId`. No toques otras pestañas y no cambies el tamaño de la pestaña de otros.
   - Para emular el móvil usa `resize_window` con `width` 375, `height` 812 y tu `tabId`.
   - Una ronda de revisión, una de arreglos y como mucho una de confirmación. Después para.
6. No hagas commits de git. No toques archivos fuera de tu carpeta.

## Ampliación: jugabilidad propia en cada mockup
Cada mockup propone **su propia mecánica de juego**, con sentido dentro de su mundo y distinta de las demás. Hay que responder:
- qué da cada carrera;
- en qué se gasta;
- cómo avanza el progreso conjunto;
- qué pasa cuando corren el mismo día.

No tiene que poder jugarse, pero la pantalla debe dejar ver cómo se juega.

Cristina valorará **estética y jugabilidad por separado** («la estética del 2 con el juego del 4»). En `fichas.json` hay que añadir los campos `"jugabilidad"` (3-5 frases con el bucle completo) y `"estetica"` (1-2 frases).
