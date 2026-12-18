// Opcional. Ejecutar localmente con Node. No requiere dependencias.
const fs = require('node:fs');
const path = require('node:path');
const sitio = path.join(__dirname, 'web');
const leer = nombre => fs.readFileSync(path.join(sitio, nombre), 'utf8');
const origen = fs.existsSync(path.join(sitio, 'datos.json')) ? 'datos.json' : 'datos-ejemplo.json';
const datos = JSON.parse(leer(origen).replace(/^\uFEFF/, ''));
if (!datos || Array.isArray(datos) || typeof datos !== 'object') throw Error('Se esperaba un objeto JSON');
const contenido = JSON.stringify(datos).replaceAll('<', '\\u003c');
const copia = leer('index.html').replace('<head>', () => '<head><script>window.albumLocal=' + contenido + '</script>');
fs.writeFileSync(path.join(sitio, 'album.html'), copia);
console.log('Copia local lista en web/album.html con los datos de ' + origen);
