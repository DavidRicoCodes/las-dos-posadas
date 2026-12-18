# Lote 39: la web de «Entre líneas»

**Lee antes:**
- `CONTRATO.md`;
- todo `lote-38/`: `NOTAS.md`, `SISTEMA.md`, `DATOS.md` y las 14 stories.

**Escribe solo en** `diseno-juego/arte/lote-39/`. **No abras `wrapped/`**, ni para mirar: ahí está el chat de verdad. Todo lo que uses sale del lote 38 y es inventado.

## Qué es
Hasta ahora el Wrapped son maquetas. Este lote es **construirlo**: una web que funcione, con los datos inventados del 38. Después, Claude le conecta en local los datos de verdad, sin que tú los veas.

## Lo que necesito
`lote-39/web/`, una web estática que se abre con doble clic, sin servidor y sin internet:
- **`index.html`, `estilo.css` y `entre-lineas.js`**, en JavaScript sin librerías. Las fuentes, si hacen falta, en `web/fuentes/`, sacadas de github.com/google/fonts.
- **`datos-ejemplo.json`**, con los campos **exactos** de `DATOS.md`. La web lee los datos de ahí, o de un `datos.json` que esté al lado si existe. Así Claude solo tiene que poner el suyo.
- **Las 14 páginas** con su identidad. El texto va en HTML de verdad, no en curvas, para que se pueda leer con lector de pantalla y se adapte a los datos. Los dibujos y los recortes van en SVG inline o en `web/dibujos/`.
- **Pasar página:**
  - tocar o deslizar en el móvil, flechas en el ordenador;
  - el ritmo de `SISTEMA.md`;
  - una barra de progreso arriba, como las stories;
  - con movimiento reducido, sin animación.
- **Si falta un dato, la página no sale y se renumera** (`DATOS.md`). También la pausa opcional entre la 12 y la 13.
- **Formato:** números con espacio de miles, fechas en castellano y nunca «undefined», «NaN» ni nada vacío.
- **El calendario**, con su alternativa en lista.
- **Tamaño:** pensado para un móvil de 360 a 430 de ancho. En el ordenador, centrado con el aspecto de un móvil.

## Pruebas
- `web/pruebas.html`: carga cuatro juegos de datos inventados y enseña cada página con cada uno:
  - el completo;
  - uno sin gatos ni temas, para probar que las páginas se quitan;
  - uno con cifras enormes;
  - uno con textos al límite de largo.
- Capturas a 390 × 844 de las 14 páginas en `hoja.png`.

## Entrega
- `web/` completa;
- `hoja.png`;
- `NOTAS.md`: cómo se cambia de `datos-ejemplo.json` a `datos.json`, y lo que no hayas podido resolver.
