# Revisión del lote 39 · Entre líneas en el navegador

**Bien.** Las 14 páginas tienen identidad propia, el texto es HTML de verdad y la web funciona sin conexión. Lo he revisado así:
- la única lectura de red es un `fetch` relativo de `datos.json` o `datos-ejemplo.json`;
- `preparar.cjs` no tiene dependencias y solo escribe `web/album.html`.

## Para la versión de regalo (lo hace Claude en local, con los datos de verdad)
- El enlace «Abrir datos» no debe verse en `album.html`: es una herramienta de montaje, no parte del regalo.
- Los agregados se calculan en local con `wrapped/parser`. El JSON y `album.html` se quedan en `wrapped/privado/`.
- Hay que repasar a mano, con David, las palabras, los temas y las fechas, y escribir su frase final.

## Lote 38
Dentro como dirección visual: `DATOS.md` es el contrato de los datos de la web.
