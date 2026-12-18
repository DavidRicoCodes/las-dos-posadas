# Cola de trabajo del asistente de arte y diseño

La mantiene Claude. Astra hace los lotes **en este orden**, uno detrás de otro, **sin esperar** la revisión del anterior.

**Antes de empezar cada lote**, mira si algún lote anterior tiene un `REVISION.md` nuevo que pida cambios. Si lo pide, haz esos cambios primero, en la carpeta de ese lote, y apúntalo en sus `NOTAS.md`.

**Dónde están los documentos que citan los encargos** (todo bajo `app-carreras/`):
- `PRODUCT.md`, `ESTILO.md` y `REVISION-1.md`, en la raíz;
- `diseno-juego/GDD.md` y `diseno-juego/catalogo-c2.md`;
- `diseno-juego/arte/CONTRATO.md` y `diseno-juego/arte/referencia/`.

El código de la app (`app/`, `juego/`) **se puede leer, pero no se toca nunca**. Si un encargo cambia una regla del contrato (otra geometría, otro lienzo), manda el encargo.

| Lote | Qué | Tipo | Estado |
|---|---|---|---|
| 0 | El cuarto del pinar | arte | ✅ en la app |
| 01 | Capas y camas | arte | ✅ en la app |
| 02 | Los 35 muebles existentes | arte | ✅ en la app |
| 03 | Muebles de bosque, dulce y básicos | arte | ✅ en la app · **REVISION.md pide rehacer 2 motivos** |
| 04 | Muebles de huerta y marinero | arte | ✅ en la app · **REVISION.md pide 2 arreglos** |
| 05 | Muebles de noche, temporada, lazo y viajero | arte | ✅ en la app |
| 06 | El jardín del lazo | arte | ✅ aceptado (la pantalla del jardín la programa Claude) |
| 07 | La bota por fuera, sus 5 etapas y el recibidor | arte | 📦 entregado |
| 08 | Los personajes: posaderas, 8 comunes, Melchora y Tula | arte | 📦 entregado |
| 09 | La ropa (24 prendas y el conjunto de carrera) | arte | 📦 entregado |
| 10 | La interfaz: iconos, pegatinas, postales, sellos y carta | arte | 📦 entregado |
| 11 | El mundo: cielo a 3 horas, loma, lazo y jardín | arte | 📦 entregado |
| 12 | Después de correr: celebración y guiones de animación | arte y animación | 📦 entregado |
| 13 | Ilustres, sus exclusivos y recuerdos de especie (v1.1) | arte | 📦 entregado |
| 14 | Los textos: cartas, postales, deseos, avisos y estados vacíos | escritura | 📦 entregado |
| 15 | Diseño de pantallas: álbum, armario, jardín, recibidor, carreras y onboarding | diseño | 📦 entregado |
| 16 | Las temporadas de 2027 (catálogo y arte) | diseño y arte | 📦 entregado |
| 17 | Proyectos del lazo: laguito, 24 peces y huerto | arte | 📦 entregado |
| 18 | Tu biblia de estilo | documentación | 📦 entregado |
| 19 | Huéspedes que no se repiten | arte | 📦 entregado |
| 20 | Inventario y auditoría de jugadora | documentación y diseño | 📦 entregado |
| 21 | Volver de correr sin conexión | diseño | 📦 entregado |
| 22 | Decorar con una mano | diseño | 📦 entregado |
| 23 | El domingo de las dos | arte y escritura | 📦 entregado |
| 24 | Visitas de antiguos huéspedes | arte y escritura | 📦 entregado |
| 25 | Fachada, andamio, luces y sillón | arte | 📦 entregado |
| 26 | La vista de lejos | arte | 📦 entregado |
| 27 | La posadera a tu gusto | arte y diseño | 📦 entregado |
| 28 | Catorce ilustres más | diseño y textos | 📦 entregado |
| 29 | Catorce ilustres más | arte | 📦 entregado |
| 30 | La residencia de los ilustres | arte y diseño | 📦 entregado |
| 31 | Icono, barra y vista lejana | arte | 📦 entregado |
| 32 | Los momentos que faltan | arte y escritura | 📦 entregado |
| 33 | La entrega del 6 de enero | arte y diseño | 📦 entregado |
| 34 | Auditoría con todo | diseño y documentación | 📦 entregado |
| 35 | El recibidor decorable | arte y diseño | 📦 entregado |
| 36 | Más vecinos y poses | arte y escritura | 📦 entregado |
| 37 | Repaso de los textos | edición | 📦 entregado |
| 38 | Dirección visual del Wrapped | diseño | 📦 entregado |
| 39 | La web de Entre líneas | web | 📦 entregado |
| 41 | La residencia y el jardín de noche | arte | 📦 entregado |

**Cuando termines un lote**, cambia su estado en esta tabla a «📦 entregado» y empieza el siguiente. Si llegas al final, escribe en `diseno-juego/arte/ESPERANDO.md` qué has terminado. Mientras tanto, propón tú en ese archivo lotes nuevos que creas que le faltan al juego.
