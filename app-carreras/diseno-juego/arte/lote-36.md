# Lote 36: más vecinos y más poses

**Lee antes:**
- `CONTRATO.md`;
- `lote-08.md` y `lote-08/NOTAS.md`;
- `lote-13.md` (recuerdos de especie);
- `lote-14/textos.md` (cartas de 3 y 5 corazones);
- `lote-19.md` (marcas y huéspedes que no se repiten);
- `lote-26.md` (asomados) y `lote-27/PELAJES.md`;
- `lote-34/AUDITORIA.md`.

**Escribe solo en** `diseno-juego/arte/lote-36/`.

## Por qué
Hoy hay **8 huéspedes comunes**: erizo, liebre, ratón, rana, topo, oveja, pato y petirrojo. De enero a junio son muchas semanas, y en marzo ya se habrán visto todos muchas veces.

En el arte ya existen el tejón, la cabra, la cerdita y la tortuga (lote 08), pero no entran en el juego. Además, todos los personajes están siempre de pie, también los que esperan en el banco o en el sillón y los que llegan por el camino.

## 1. Ocho comunes más
- **Los cuatro que ya están dibujados:** tejón, cabra, cerdita y tortuga. Termínalos al nivel de los comunes:
  - 3 pelajes, en una tabla;
  - su asomado (`asoma-<especie>.svg`);
  - su recuerdo de especie (`recuerdo_<especie>.svg`, como los del lote 13);
  - sus cartas de 3 y 5 corazones;
  - una manía y un estilo favorito.
- **Cuatro nuevos**, con todo lo anterior más el chibi.
  - Ninguno puede repetir especie con los comunes, los 20 ilustres (`lote-28/ILUSTRES.md`) ni las 6 posaderas (`lote-27`).
  - Que alguno sea de agua, alguno de pájaro y alguno de huerta, para que los estilos tengan quien los pida.
- `ESPECIES.md`: la tabla con id, nombre de la especie, estilo, gusto, manía, pelajes y el texto de su recuerdo.
- Propón también **cuándo empiezan a llegar**: en enero, al ir avanzando el cordón o por temporada. Así la auditoría del 34 no se satura en enero.

## 2. Poses
Para los 16 comunes y las 6 posaderas, sobre su mismo cuerpo, con las capas `detras`, `cuerpo` y `delante` y los centinelas de pelaje:
- `<especie>-sentado.svg`, para el banco, la butaca y el sillón. Que encaje en el banco del recibidor, sobre todo, y dilo;
- `<especie>-anda-1.svg` y `<especie>-anda-2.svg`: dos fotogramas de caminar, para el camino y la mudanza.

Los ilustres no hace falta. Si te sobra tiempo, haz solo el `-sentado` de los 20, para el sillón.

## Entrega
- los SVG;
- `hoja.png`: los 16 comunes en fila, a 84 px, de pie, sentados y andando;
- `ESPECIES.md`;
- `textos.md`, con las cartas;
- `NOTAS.md`, con su **Jugabilidad**: que ninguna silueta se confunda a 84 px ni a 13 px.
