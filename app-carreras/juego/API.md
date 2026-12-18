# Motor de «Las dos posadas» · API (`:juego`, paquete `posadas.juego`)

**Cambios de API** (lo más reciente arriba)
- _17 dic, motor completo._ Sin cambios de firmas. Solo se **añaden** campos con valor por defecto:
  `EstadoPosada.ropaDisponible` y `EstadoPosada.exteriorDisponible` (lo que está a la venta) y
  `GameConfig.ropaInicial`. `Cambio.Poner` sin hueco en un cuarto lleno supone que sale el mueble
  que menos le aporta. `version()` devuelve `"juego-1"`.
- _17 dic, v1 de la API._ Primera versión publicada.

Kotlin puro, sin Android. Todo es **inmutable** y **puro**: cada función recibe el estado y devuelve
`Resultado(estado, eventos, aHuchaC)`. La interfaz anima `eventos` en orden y el repositorio guarda
`estado` en `posadas/{uid}` y suma `aHuchaC` a `pairs/main.hucha` (con `FieldValue.increment`).

## Convenciones
- **Días:** `Int`, días desde el **6 de enero de 2027 (día 0)**, hora de España. `Dias.dia(LocalDate)`,
  `Dias.dia(epochMs)`, `Dias.fecha(dia)`, `Dias.texto(dia)` («2027-01-12»), `Dias.semana(dia)` («2027-W02»).
- **Monedas:** céntimos (`Long`), en el estado y en los eventos (`…C`). En pantalla, `monedasC / 100`
  (o `estado.monedas`). Los precios del contenido van en monedas enteras (`Int`).
- **Ids:** habitaciones `"h1".."h6"` (pared con pared: h1-h2, h3-h4, h5-h6); huéspedes `"g-<runId>"`,
  `"melchora"` o `"bienvenida"`; muebles y ropa con los ids de `simulacion.py` (`"farol_seta"`).
- **Config:** todas las funciones aceptan `config: GameConfig = GameConfig()` al final. `GameConfig()`
  tiene los valores del script; `config.conCambios(mapaDeConfigGame)` aplica `config/game`
  (claves del script: `"TARIFA_BASE"`…). `GameConfig.SOLO_ARTE_V1`: sin topo y sin camino de las dos (ver abajo).

## Contenido (`Contenido`)
`MUEBLES` / `MUEBLE[id]` (`Mueble(id, nombre, estilo?, gusto?, precio, pagina)`, `esPapel`), `PAGINAS`,
`SETS`, `ROPA` / `ROPA_POR_ID` (`Ropa(id, nombre, precio, origen, parte)`), `EXTERIOR`, `OJALES`
(`Ojal(km, tipo, dato, version)`), `ESPECIES_INICIO`, `ESPECIE_INVIERNO`, `NOMBRES`, `MELCHORA`.
Enums: `Estilo`, `Gusto`, `Parte`, `Cara` (`A_GUSTO`, `CONTENTO`, `ENCANTADO`, `DE_CASA`).

## Estado (`@Serializable`, espejo de 19.2)
`EstadoPosada(v, contenido, hoy, monedasC, tarro{acumuladoC, ultimaNoche}, cordones{kmPropios, kmOtra,
ojal, primeraSalida, guardados, paginasPorElegir, permiso, camino}, catalogo, paginas, almacen{id→n},
coleccion, exterior, habitaciones[Habitacion(id, nivel, papel, muebles, huesped)],
huespedes[Huesped(...)], dePaso: DePaso?, album{especies, postales, cartas},
silencio{semanas, recuerdos, salidas, antojos}, carrerasDia, carrerasProcesadas, jugadora)`.
- `huespedes` tiene a los del **banco** y a los **residentes** (`estado`), en orden de llegada.
  Atajos: `estado.banco`, `estado.residentes`, `estado.huesped(id)`, `estado.habitacionDe(id)`.
- `Huesped(id, especie, nombre, pelaje, estilo, gusto, rasgo, ilustre, estado, llegada, runId, amistad,
  n, deseo: Deseo?, esperaHasta, cumplido, deseosCumplidos, diaDeCasa)`.
  `Deseo(tipo = CONCRETO, item)` o `Deseo(tipo = ABIERTO, gusto, estilo)`.
- `Habitacion.muebles`: el hueco `i` es `muebles[i]`; los huecos libres son los del final
  (`huecosLibres(...)`). El papel va aparte y no ocupa hueco.
- `jugadora: Jugadora(posadera{…, estiloFavorito}, ropa{tiene, puesta[Parte→id]})` es lo de `users/{uid}`:
  el repositorio lo guarda allí, no en la posada.
- `hoy`: el último día que ha visto el motor. Las acciones ocurren ese día.

## Funciones
```kotlin
estadoInicial(HuespedInicial.MELCHORA | COMUN, jugadora, azar, dia = 0): Resultado
procesarCarrera(estado, carrera, kmOtra, azar, config, especiesVistasOtra = emptySet()): Resultado
actualizarKmOtra(estado, kmOtra): Resultado          // la otra ha corrido: tus cordones avanzan
pasarNoches(estado, hastaDia, azar): Resultado        // mañana (se va el de paso) + noche, por cada día
aplicar(estado, accion, azar): Resultado              // acción de la jugadora
caraSi(estado, huesped, habitacion, cambio = Cambio.Ninguno): Cara   // «pasaría a contento»
```
- **Orden recomendado en `avanzar()`:** `pasarNoches(hoy)` → `procesarCarrera` de cada carrera nueva →
  `actualizarKmOtra` → acciones pendientes. `procesarCarrera` ya pasa sola las noches anteriores al día
  de la carrera. Repetir una carrera ya procesada no hace nada (`carrerasProcesadas`).
- `Carrera(id, inicio, fin, distanciaM, tiempoMovS, fuente)` (ms epoch). Cuenta con ≥ 1 km o ≥ 10 min;
  se descarta si el ritmo es < 3:00 min/km o es anterior al día 0. Topes: 8 km por carrera, 10 por día;
  **solo las 2 primeras carreras válidas del día cuentan** (km y huésped), como en el script.
  El evento `CarreraContada.kmContados` es lo que se escribe en `runs/{runId}.kmContados`.
- `Cambio`: `Ninguno` (para «elige su cuarto»), `Poner(mueble, hueco?)`, `Quitar(hueco?)` (sin hueco = el papel).

## Acciones (`sealed interface Accion`, `@Serializable` para la cola sin red)
`Recoger` · `Instalar(huesped, habitacion)` · `Colocar(habitacion, mueble, hueco?)` (del almacén si hay; si
no, comprándolo; si el hueco está ocupado, lo de antes vuelve al almacén; si cumple el deseo del huésped
del cuarto, lo cumple) · `Quitar(habitacion, hueco?)` · `Comprar(mueble)` (al almacén) ·
`CumplirDeseo(huesped, mueble, hueco?)` · `AtenderDePaso(mueble?, comprar)` (null = «no tengo nada») ·
`ElegirPagina(estilo)` · `ComprarRopa(ropa)` · `Vestir(parte, ropa?)` · `ComprarExterior(pieza)` ·
`RecibirRegalo(mueble, de?)` (buzón: el roscón del 7 de enero) · `CambiarPosadera(posadera)`.
Si no se puede, el estado no cambia y llega `Evento.Rechazada(accion, motivo)`.
`motivoRechazo(estado, accion)` dice antes si se puede (para habilitar botones).

## Eventos (`sealed interface Evento`)
Carreras y cordones: `CarreraContada`, `CarreraDescartada`, `CordonesAvanzan`, `OjalAlcanzado`,
`HabitacionAbierta`, `PaginaDesbloqueada`, `PaginaParaElegir` (enseñar la hoja), `RopaDisponible`,
`ExteriorDisponible`, `PremioGuardado` («llega en la próxima versión»), `CaminoTemporada`.
Huéspedes: `Llegada(huesped, destino = BANCO | DE_PASO | SIGUE)`, `Instalado`, `DeseoNuevo`,
`DeseoCumplido`, `CaraCambia`, `Corazones(huesped, n, premio = postal | carta | guardado)`, `DeCasa`,
`DePasoAtendido`, `DePasoSeVa(propina, postal)`. Dinero: `Noche`, `TarroRebosa(aHuchaC)`,
`Recogido(total, paraTi, aHucha)`, `Pagado`. Cosas: `Colocado`, `Quitado`, `AlAlmacen`, `RopaComprada`,
`Vestida`, `PostalNueva`, `CartaNueva`. Y `Rechazada`.

## Consultas (Consultas.kt)
`corazones(huesped)`, `hojitas(estado, huesped)` (`Hojitas(loQuePidio, loSuyo, comodidad, sorpresas,
puntos, cara)`), `puntos`, `cara`, `tarifaC`, `ingresoDiarioC`, `topeTarroC`, `kmCordones`,
`siguienteOjal`, `kmParaSiguienteOjal`, `kmParaSiguienteHabitacion` («3,2 km para abrir otra
habitación»), `hayCuartoLibre`, `huecosLibres`, `catalogoMuebles`, `comprables`, `ropaDisponible`,
`exteriorDisponible`, `paginasElegibles`, `opcionesDeseo(estado, huesped)` (almacén y tienda, con la cara
que pondría), `opcionesDePaso`, `motivoRechazo`.

## Azar
`interface Azar { elegir(clave, opciones, pesos?); siCon(clave, p) }`.
- `AzarSemilla(semilla = uid)`: SHA-256 de `"<semilla>|<clave>"`. Claves: `"<runId>|huesped|especie"`
  (y `|estilo`, `|gusto`, `|pelaje`, `|nombre`, `|rasgo`), `"<huespedId>|deseo|<n>|item"`,
  `"…|deseo|<n>|propio"` y `"…|deseo|<n>|gusto"`, `"bienvenida|huesped|…"`.
- `AzarGuion(mapa clave→respuesta)`: para los tests; falla si la respuesta no está entre las opciones.

## Paridad con la simulación
`ParidadTest` reproduce 8 trazas de 26 días (normal 1-5, floja 2, animada 1 y 3; las dos posadas de
cada una, 16 en total) generadas con `juego/herramientas/simulacion_traza.py` (copia del script que solo
añade datos a la traza: estilo favorito, huésped inicial, páginas elegidas, mueble que sale, km de la
otra y más campos en `estado`; se ha comprobado que la traza original queda idéntica). Para regenerarlas:
`cd juego/herramientas && sh generar_trazas.sh`. El azar de Python no se reproduce: las llegadas y los
deseos salen de la traza con `AzarGuion` (y el guion falla si el motor no ofrecía esa opción). Cada día
coinciden monedas y tarro (±0,01), km de cordones, ojal, habitaciones, banco, de paso, almacén, catálogo,
ropa y, por huésped, cuarto, amistad, corazones, cara, deseo, lo que pidió, muebles, papel y esperas.

## Diferencias con la simulación
1. **«De su estilo» en un deseo abierto.** El motor paga +40 y +8 siempre que la pieza sea de su estilo
   (GDD 19.1). El script solo lo hace si la jugadora simulada la eligió *por* su estilo; si la compra por
   ser la más barata y resulta ser de su estilo, paga +25 y +5 (un artefacto de su política de gasto).
   Ocurre en 11 deseos de las 8 trazas; el test lo corrige y lo cuenta para seguir comparando.
2. **Ojales de 38-63 km antes del 1 de febrero.** El motor los guarda («llega en la próxima versión»,
   GDD 4.6 y 19.1) en `cordones.guardados`; el script pone ya a la venta la ropa del ojal de 44 km
   (jersey de ochos y peto) y suma la oveja a los 56 km. En las trazas solo pasa con la ropa (animadas);
   el test la cuenta como guardada.
3. **Orden carrera/noche del mismo día.** El script calcula la noche de un día después de sus carreras.
   En la app, si ya se abrió la app ese día, la noche ya está pasada cuando llega la carrera. Solo cambia
   el catálogo con el que se piensa el deseo de esa noche. `procesarCarrera` sí pasa sola las noches
   anteriores al día de la carrera.
4. **Las especies vistas son de cada posada.** En el script, el ×4 de «no está en el álbum» mira lo visto
   en las dos posadas; el motor mira su álbum y lo que se le pase en `especiesVistasOtra`.
5. **No implementado en el motor v1** (el script lo hace en v1.1 o con decisiones de su jugadora): rasgos,
   teñidos (al llegar a 5 ♥), deseo bloqueado, mudanzas a casitas, obras, fiestas, proyectos, viajero, lazo,
   sellos, Tula e ilustres por pista. Ninguno ocurre en las trazas de 26 días.
6. **El de paso «atendido sin nada».** Como en el script, `AtenderDePaso(null)` lo marca atendido y se va
   a la mañana siguiente con 8. Se guarda `atendidoDia` para que se vaya «a la mañana siguiente» aunque la
   carrera llegue más tarde ese mismo día.
7. **Carreras no válidas en el tope diario.** El script cuenta por posición todas las salidas del día; el
   motor solo cuenta las válidas para el tope de 2.

## Decisiones abiertas (GDD frente al script)
`GameConfig()` hace lo del script, que es lo que dan las trazas. `GameConfig.SOLO_ARTE_V1` hace lo que
dibuja el GDD para el 6 de enero. Hay que elegir uno:
- **Topo:** el script lo tiene entre las comunes desde el día 0; el arte de la v1 (19.7) solo tiene erizo,
  liebre, ratón y rana (el topo es de la v1.1, 12.2).
- **Camino de las dos:** el script lo da desde el día 0 (2 km: corona de Reyes; 6 km: petirrojo; 12 km:
  roscón y mesa camilla; 25 km: orejeras; 45 km: farolillo de nieve y belén). El GDD 19.1 lo deja en
  silencio hasta la v1.1. Sin él, la corona de Reyes está a la venta desde el principio (`ropaInicial`).
- **Ropa de inicio:** el script vende también chubasquero y zapatillas mini (y regala el delantal); el GDD
  los deja para la v1.1 (hueco del cuerpo).
- **Alfombra de Oriente** (exclusivo de Melchora, 19.7): está en el contenido, pero ni el GDD ni el script
  dicen cuándo llega. Se puede dar con `RecibirRegalo("alfombra_oriente", "melchora")`.
- **Nombres** de los comunes: provisionales, en `Contenido.NOMBRES`.
