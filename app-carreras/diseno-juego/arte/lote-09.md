# Lote 09: la ropa de las posaderas (24 prendas)

**Lee antes:**
- `CONTRATO.md`;
- el lote 08 (la geometría del personaje);
- `GDD.md` §7.2;
- `app/src/main/java/posadas/app/ui/arte/Ropa.kt`, solo para leer cómo es hoy.

**Escribe solo en** `diseno-juego/arte/lote-09/`.

## Geometría
- `viewBox="0 0 56 64"` y grosor 1,75, encima de los personajes del lote 08.
- Cada prenda va en `<g id="prenda">`. Si una parte tiene que ir **detrás** de la cabeza (el ala de atrás de un sombrero, una capa o una mochila), va además en un `<g id="detras">`.
- Tiene que servir para la gata y para la ardilla, con sus orejas. Más adelante, también para la coneja y la ratona: los gorros tapan las orejas, y la diadema y la cinta dejan que asomen.

## Las prendas (id, nombre, parte)
| Cabeza | Cuello | Cuerpo | Espalda |
|---|---|---|---|
| `diadema_flor` Diadema de flor | `bufanda_cordon` Bufanda de cordón | `delantal` Delantal | `capa_noche` Capa de noche |
| `gorro_lana` Gorro de lana | `pañuelo_lunares` Pañuelo de lunares | `chubasquero` Chubasquero | `mochila_seta` Mochila-seta |
| `sombrero_paja` Sombrero de paja | `bufandas_gemelas` Bufandas gemelas (menta y lavanda) | `zapatillas_mini` Zapatillas mini | `capa_lluvia` Capa de lluvia |
| `gorra_correr` Gorra de correr | `chapa_sello` Chapa de sello | `jersey_ochos` Jersey de ochos | |
| `corona_reyes` Corona de Reyes | | `peto_huerta` Peto de huerta | |
| `orejeras` Orejeras | | `rebeca` Rebeca | |
| `cinta_pelo` Cinta del pelo | | `calcetines_rayas` Calcetines de rayas | |
| `gorro_pompon` Gorro de pompón | | `chaleco_reflectante` Chaleco reflectante | |

En el nombre del archivo, la ñ de `pañuelo_lunares` se escribe `panuelo_lunares.svg`.

Añade, además, un **conjunto de carrera**: `conjunto_carrera.svg`, con camiseta técnica y dorsal sin número. Es el que llevan en la tarjeta de cada carrera.

## Jugabilidad
La ropa no da ventaja (es «para gustarse»). Pero cada prenda es **un premio de un ojal de km**, y tiene que valer la pena verla puesta. Que sean prendas que den ganas de llegar a ese ojal.

## Entrega
- Los 25 SVG;
- `hoja.png`, con cada prenda sobre la gata y sobre la ardilla, y 4 conjuntos completos (cabeza, cuello, cuerpo y espalda) que combinen;
- `NOTAS.md`.
