# Lote 10: la interfaz (iconos, pegatinas, postales y carta)

**Lee antes:**
- `CONTRATO.md`;
- `ESTILO.md`, `PRODUCT.md` y `GDD.md` §3.9 y §6.4;
- las pantallas de hoy: `app/src/main/java/posadas/app/ui/` (`Pestanas.kt`, `comp/Piezas.kt`, `Celebracion.kt`), solo para leer.

**Escribe solo en** `diseno-juego/arte/lote-10/`.

## La regla
La app **no usa iconos de Material, ni emoji, ni iconos de librería**: todo lo dibujado tiene que ser de la misma mano que los muebles. Hoy la interfaz es lo que más se parece a «una app más»; este lote es lo que la quita.

## Geometría de los iconos
- `viewBox="0 0 48 48"`, línea granate `#4A2832` de 2,6 de grosor.
- Se ven a **24 dp**: como mucho 2 rellenos y 1 detalle.
- Cada uno en `<g id="icono">`.

## Piezas
| Grupo | Archivos | Notas |
|---|---|---|
| Pestañas | `tab-posada`, `tab-tienda`, `tab-huespedes`, `tab-carreras`, cada una con `-on` y `-off` | Inactiva: solo línea. Activa: con relleno miel. Ideas: la zapatilla-casa, un toldito, una maleta, unas zapatillas |
| Moneda y dinero | `moneda`, `hucha` (la común, de las dos), `tarro` | La moneda es la del juego; que no parezca un euro |
| Felicidad | `hojita-vacia`, `hojita-llena`, `corazon-vacio`, `corazon-lleno` | Las 3 hojitas y los corazones de amistad |
| Gustos | `gusto-luz`, `gusto-textil`, `gusto-plantas`, `gusto-lectura`, `gusto-golosinas` | Salen en los deseos («algo de luz») y en la tienda |
| Estilos | `estilo-bosque`, `estilo-huerta`, `estilo-dulce`, `estilo-marinero`, `estilo-noche` | Son las pegatinas redondas de la maleta. `viewBox="0 0 32 32"` |
| Rasgos | `rasgo-ventanera`, `rasgo-cotilla`, `rasgo-musical`, `rasgo-golosa`, `rasgo-coleccionista`, `rasgo-presumida`, `rasgo-dormilona`, `rasgo-manitas` | El carácter de cada huésped |
| Detalles | `bocadillo` (la nube del deseo, 60 × 48, vacía), `candado`, `huellita` (la que deja la otra al pasar a saludar), `regalo-cerrado`, `regalo-abierto` | |
| Pegatinas para la otra | 12 archivos, `pegatina-01` … `pegatina-12`, de 64 × 64 | Se pegan en la posada de la otra para saludar. Troqueladas con borde blanco. Ideas: zapatilla con alas, dos tazas, corazón menta y lavanda, sol de mañana (sin cara), «¡bravo!» dibujado sin letras (unas manos que aplauden), una medalla de chocolate, un limón de Murcia, una granada, un oso con madroño, un gato y una ardilla chocando la mano, una estrella fugaz y una tirita con corazón (para los días malos) |
| Postales | `postal-de_paso`, `postal-sigue_viaje`, `postal-dos_corazones`, `postal-regalo`, de 300 × 200 | Marcos de postal, uno por tipo, con su sello y matasellos. El centro, vacío: ahí va el huésped |
| Sellos | `sello-01` … `sello-06`, de 40 × 48 | Coleccionables, con borde dentado: la ruta de las dos (Murcia, Granada, Madrid, una zapatilla, un lazo y la luna) |
| Carta | `papel-carta.svg`, de 320 × 440 | El papel de las cartas de los huéspedes: pautado suave, con una cenefa. Lo bastante limpio para leer encima |

## Jugabilidad
- Los **iconos de gusto y de estilo** son la información del juego: con ellos se decide qué mueble comprar.
- **Las pegatinas** son el gesto social de cada día.
- Los **sellos y las postales** son la colección.
- Si una pieza no tiene uso, dilo en tus notas y la quitamos.

## Entrega
- Los SVG;
- `hoja.png`, con:
  - todo a su tamaño real y ampliado;
  - la barra de pestañas montada, con una activa;
  - una postal con un huésped dentro;
- `NOTAS.md`.
