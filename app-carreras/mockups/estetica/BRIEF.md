# Prueba estética: «Las dos posadas» en 4 estilos

El concepto ya está decidido. Ahora solo comparamos **estéticas**. Los 4 mockups muestran **la misma pantalla, con el mismo contenido y la misma interacción**; solo cambia el estilo. Así Mei y Cristina pueden elegir mirando únicamente cómo se ve.

## Contexto (léelo)
- `app-carreras/PRODUCT.md`: quiénes son Mei y Cristina y qué es la app (ojo: el concepto de mundo y mapa de ese archivo **ha cambiado**; manda este brief).
- `app-carreras/mockups/propuestas/BRIEF.md`: formato técnico, voz, lista anti-IA, skills y cómo verificar. Todo sigue valiendo, salvo la lista de fuentes vetadas si tu estilo la contradice (ver más abajo).
- La propuesta de partida: `app-carreras/mockups/propuestas/juego-ar/1.html` («El par: posada de zapatillas») y su `fichas.json`.
- Capturas y notas de los juegos de Mei: `inspiracion/animal-restaurant/` e `inspiracion/cats-and-soup/`. Míralas con Read.

## El concepto (igual en los 4)
- **Dos posadas de animalitos, una al lado de la otra**: la de Mei y la de Cristina. Cada posada tiene forma de **zapatilla de lona** (la de Mei en menta, la de Cristina en lavanda; puedes ajustar los tonos a tu estilo). Por dentro están en corte, con sus habitaciones a la vista.
- **Ellas mismas son dos bichitos permanentes**, las posaderas, personalizables al empezar. Para el mockup, **Mei es una gatita** y **Cristina una ardillita**, cada una en su habitación propia.
- **Los animalitos llegan y se quedan** como huéspedes. Las habitaciones se abren corriendo (los km de las dos). Las monedas **las dejan los huéspedes** y se gastan en muebles y decoración.
- **Los huéspedes tienen preferencias**: un bocadillo de pensamiento con lo que quieren (por ejemplo, una lámpara). Si su habitación lo tiene, se ponen muy contentos (corazones) y pagan más; si no, pagan menos.

## La pantalla (contenido fijo, igual en los 4)
Pantalla principal «La posada», a 390×844.

**Arriba**
- Las monedas: **240**.
- El progreso para la próxima habitación: «**3,2 km** para abrir otra habitación», con una barra o el equivalente de tu estilo.

**Centro: las dos zapatillas-posada**
- **Zapatilla de Mei**:
  - su habitación con la gatita;
  - una habitación de huéspedes donde **un erizo** tiene un **bocadillo con una lámpara** (la quiere y no la tiene);
  - una habitación **cerrada**, en silueta o con candado según tu estilo.
- **Zapatilla de Cristina**:
  - su habitación con la ardillita;
  - una habitación con **una liebre feliz echando corazones** (tiene lo que pedía, una estantería);
  - encima de ella, **monedas para recoger**: un tarro, un montoncito o una bolsita, en tu estilo.
- **En la puerta**: un **ratoncito recién llegado con su maleta**, esperando habitación.

**Abajo**
- Un aviso: «Cristina ha corrido 4,2 km · ha llegado alguien a la puerta».
- La barra de navegación: **Posada**, **Tienda**, **Huéspedes** (álbum), **Carreras** (las estadísticas). Los iconos son dibujados por ti, sin emoji.
- El botón principal: **Salir a correr**.

## La interacción (igual en los 4)
1. Tocar el **erizo** abre una hoja pequeña: «Quiere una lámpara · Colocar lámpara (60 monedas)». Al aceptar:
   - aparece la lámpara en su cuarto;
   - el bocadillo se convierte en corazones;
   - las monedas bajan a 180;
   - suena un «+» de felicidad.
2. Tocar las **monedas** de la liebre las recoge: suben con animación.
3. Respeta `prefers-reduced-motion`.

## Los 4 estilos (uno por agente)
1. **`lapiz.html`: lápiz de colores ilustrado.** El de «El par» (`propuestas/juego-ar/1.html`): grano de lápiz, contorno granate, atardecer cálido, álbum ilustrado. Puedes reutilizar y mejorar su arte.
2. **`acuarela.html`: acuarela de cuaderno de naturaleza.** El de «El árbol de las dos» (`propuestas/casa-a/3.html`): tinta fina, lavados de acuarela, papel, notas a mano. Delicado, cottagecore.
3. **`cute.html`: cute de app de animalitos**, al estilo de los juegos móviles que le gustan a Mei (mira las capturas de `inspiracion/animal-restaurant/` y `inspiracion/cats-and-soup/`):
   - personajes chibi muy redondos, con ojos de punto y coloretes;
   - contorno marrón suave y grueso;
   - pasteles cálidos;
   - interfaz de paneles redondeados tipo madera o crema con botones gorditos.

   El objetivo es ser **lo más cute posible**. Toma la *sensación*: no copies personajes, iconos ni interfaz de esos juegos.
4. **`isla.html`: inspirado en Animal Crossing.** Busca referencias reales (WebSearch, y descarga 4-6 capturas, solo imágenes, a `inspiracion/animal-crossing/`; míralas con Read) de su lenguaje visual:
   - formas blanditas y redondeadas;
   - verdes y cremas de hierba, con texturas de hojas;
   - bocadillos de diálogo redondos;
   - la interfaz de móvil con apps redondeadas;
   - la tipografía redondeada y amable;
   - la luz soleada.

   Tradúcelo a esta pantalla **con personajes, iconos y logotipos propios**: nada de sus personajes, su hoja, sus nombres ni sus fuentes propietarias. Tiene que evocarlo sin ser una copia.

**Sobre las fuentes:** en los estilos 3 y 4 el estilo pide letra redondeada. Puedes usar una redondeada si la justificas, pero evita Fredoka, Nunito, Baloo y Quicksand por ser lo más visto. Busca algo como M PLUS Rounded, Kosugi Maru, Zen Maru Gothic, Mochiy Pop, Varela Round, Dongle o similar, con criterio.

## Entrega
- El HTML (`lapiz.html`, `acuarela.html`, `cute.html` o `isla.html`) en `C:\Users\user\SynologyDrive\PROYECTOS\RMagos2027\app-carreras\mockups\estetica\`.
- Un `<nombre>.json` al lado con:
  - `titulo`;
  - `estetica` (2-3 frases);
  - `paleta` (hex);
  - `tipografias`;
  - `inspiracion` (array de `{referencia, url, que_tomo}`);
  - `skills` (array de `{skill, uso}`);
  - `por_que_no_es_copia` (en los estilos 3 y 4).
- Verifica en `http://localhost:8765/estetica/<nombre>.html` con tu propia pestaña (`tabs_create`), a 390×844 y 375×812. Una ronda de revisión, una de arreglos y una de confirmación.
- No toques archivos de otros ni hagas commits.
