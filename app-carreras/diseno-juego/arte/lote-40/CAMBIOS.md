# Cambios para aplicar a mano

La copia de `Textos.kt` conserva las 227 claves y su orden. Cambian diez entradas de bienvenida, avisos y pantallas vacías. He conservado las cartas. Antes de regenerar, trasladar esas diez diferencias al original del lote 14 que cita la cabecera. La generación las sobrescribiría.

Cada fila identifica un fragmento literal de una sola línea, con enlace a la fuente. Sustituir solo ese tramo, conservando comillas exteriores y espacios de unión. Las expresiones con dólar son de Kotlin. Los números de línea corresponden a esta lectura. Si el archivo se mueve, buscar el fragmento en la misma función. Las condiciones nuevas van en [ESTADOS.md](ESTADOS.md).

## Qué queda de la revisión de privacidad

- Confirmado en `Nube.kt` 128–146 y 186–190. Al sincronizar se filtran distancia, tiempo y kilómetros contados, pulso, velocidad y vueltas. El detalle enviado excluye pasos, cadencia, desnivel, potencia y dispositivo. `Carreras.kt` 114–117 condiciona el total anual a que ambas compartan distancia. Retiro las advertencias anteriores sobre esos puntos. `Salud.kt` 36–43 sí pide cadencia, que faltaba en las dos explicaciones.
- «Solo viaja lo que enciendas» sigue siendo demasiado amplio. `Nube.kt` 135 y 190 conserva el inicio exacto incluso sin duración. La copia incluye el resultado de la salida. Los parciales pueden llevar tiempos y metros por vuelta y muestras de velocidad (`Salud.kt` 178–185). Permiten deducir cifras. El acumulado de la posada viaja aparte. Apagar una opción necesita sincronización para actualizar una copia anterior.
- El ritmo se calcula al mostrar la ficha. Si solo se comparte ritmo, con la distancia a cero aparece una raya y con el tiempo a cero puede aparecer 0:00. Ver `Carreras.kt` 90–94, 242 y 284. Ocultar el valor cuando falten operandos. Recuperar una partida desde la nube trae también esos ceros (`Nube.kt` 109–112). Distinguir dato ausente de un registro real antes de sumar o calcular marcas.
- «Lo veo yo» necesita un alcance claro. Los resúmenes propios, semanas y marcas en `Carreras.kt` 112–123 siguen visibles. El detalle del cordón en 309–316 usa los kilómetros locales aunque se haya ocultado la distancia. Aplicar las condiciones de ESTADOS antes de mostrar esas cantidades. La ayuda sobre permisos de la ficha solo corresponde a la vista propia.
- Revisión estática. Comprobar con dos cuentas una salida con vueltas, apagar distancia, luego tiempo y después parciales, sincronizar y abrir de nuevo en el otro móvil. Repetir con una cuenta recién restaurada. No he consultado cuentas ni datos reales.

## Criterios de aplicación

Conservar la carta personal de David si ya está disponible. El texto de bienvenida de la tabla cubre solo la versión provisional. La lista de Huéspedes de `Pestanas.kt` 125 recorre residentes y banco. Se mantiene «En el banco» hasta que entren otros asientos. Los nombres de zona son ordinales porque los límites se estiman. Añadir los intervalos calculados a la lectura accesible, sin inventar umbrales.

Aplicar juntas las filas de descarte del motor y sus dos lectores. Para mensajes antiguos con motivos abreviados, usar la versión neutra de ESTADOS. Al sustituir los textos de cordón y corazones, `suyos` y `numeros` pueden quedar sin uso. Las cifras de requisitos de salida y pistas corresponden a `GameConfig` por defecto. Si se personalizan, interpolar la configuración activa.

En importes, usar singular para una moneda y plural para las demás. Los precios de compra se pagan en monedas enteras. Para la hucha, mantener los céntimos. En el reparto del tarro aplicar la misma precisión en `Avisos.kt` y `Celebracion.kt`.

## Posada, habitaciones y decoración

| Archivo | Línea | Texto exacto de hoy | Texto nuevo |
|---|---:|---|---|
| [App · Visita.kt](../../../app/src/main/java/posadas/app/ui/posada/Visita.kt#L133) | 133 | `${ella.residentes.size} huéspedes · ${ella.habitaciones.size} habitaciones · solo mirar` | `Estás de visita. Puedes mirar los cuartos y dejar una pegatina.` |
| [App · Visita.kt](../../../app/src/main/java/posadas/app/ui/posada/Visita.kt#L151) | 151 | `La verá al abrir su posada.` | `La verá en su puerta cuando se sincronicen las posadas.` |
| [App · Visita.kt](../../../app/src/main/java/posadas/app/ui/posada/Visita.kt#L151) | 151 | `Ya le has dejado ${dejadasHoy.size} hoy. Las verá al abrir su posada.` | `Hoy llevas ${dejadasHoy.size}. Las verá al sincronizar las posadas.` |
| [App · Visita.kt](../../../app/src/main/java/posadas/app/ui/posada/Visita.kt#L168) | 168 | `Se la dejas en la puerta. La verá al abrir su posada.` | `Se la dejas en la puerta. La verá cuando se sincronicen las posadas.` |
| [App · Visita.kt](../../../app/src/main/java/posadas/app/ui/posada/Visita.kt#L168) | 168 | `Ya le has dejado ${dejadasHoy.size} hoy. Las verá al abrir su posada.` | `Hoy llevas ${dejadasHoy.size}. Las verá al sincronizar las posadas.` |
| [App · Mundo.kt](../../../app/src/main/java/posadas/app/ui/posada/Mundo.kt#L496) | 496 | `Aún sin salidas` | `La cometa de esta semana tiene los lazos en blanco.` |
| [App · PantallaPosada.kt](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L239) | 239 | `El tarro está casi lleno: lo que ya no quepa irá a la hucha de las dos.` | `Cuando se llena el tarro, el resto pasa a la hucha común.` |
| [App · PantallaPosada.kt](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L281) | 281 | `Tu primera carrera la abre.` | `Tu primera salida válida abre esta habitación.` |
| [App · PantallaPosada.kt](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L282) | 282 | `Te faltan ${Avisos.km(it)} km de cordones para abrirla. Cuentan tus km y un cuarto de los de la otra.` | `Quedan ${Avisos.km(it)} km de cordón. Suman tus kilómetros y un cuarto de los de tu amiga.` |
| [App · PantallaPosada.kt](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L302) | 302 | `Lo suyo` | `Sus gustos` |
| [App · PantallaPosada.kt](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L310) | 310 | `Aún no tienes nada así. Corre para desbloquear más páginas del catálogo.` | `En las próximas páginas del catálogo habrá más opciones.` |
| [App · PantallaPosada.kt](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L322) | 322 | `Decórala: quien llegue la elegirá según lo que tenga.` | `Habitación libre. Decórala y elige a quién dar la llave.` |
| [App · PantallaPosada.kt](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L355) | 355 | `No hay cuartos libres.` | `Todos los cuartos están ocupados. Puedes mirar el siguiente ojal.` |
| [App · PantallaPosada.kt](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L383) | 383 | `Espera en el banco largo. En cuanto se libre la butaca o se abra un cuarto, es suyo. Si en dos noches no hay sitio, seguirá su viaje.` | `Puede esperar dos noches en el banco largo. Si queda un cuarto o una butaca libre, pasará allí. Después seguirá su viaje.` |
| [App · PantallaPosada.kt](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L396) | 396 | `Espera en tu sillón. No hay prisa: en cuanto se abra un cuarto, será para ${if (posadas.app.ui.Avisos.femenina(g.nombre)) "ella" else "él"}.` | `Espera en tu sillón. El próximo cuarto será para esta visita.` |
| [App · PantallaPosada.kt](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L407) | 407 | `Ya está atendido: mañana se irá contento.` | `Ya has atendido a esta visita. Mañana seguirá su viaje.` |
| [App · PantallaPosada.kt](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L423) | 423 | `No tengo nada` | `Atender sin prestar nada` |
| [App · Escena.kt](../../../app/src/main/java/posadas/app/ui/posada/Escena.kt#L651) | 651 | `${resto.size} más esperan` | `${if (resto.size == 1) "Espera una visita más" else "Esperan ${resto.size} visitas más"}` |
| [App · Pestanas.kt](../../../app/src/main/java/posadas/app/ui/Pestanas.kt#L105) | 105 | `El catálogo está vacío. Corre para desbloquear páginas.` | `El catálogo tendrá más páginas a medida que avance tu cordón.` |
| [App · Armario.kt](../../../app/src/main/java/posadas/app/ui/posada/Armario.kt#L88) | 88 | `Toca una prenda para probártela en el espejo. La ropa es para gustarse: no cambia nada del juego.` | `Toca una prenda para verla en el espejo. La ropa solo cambia el aspecto.` |
| [App · Armario.kt](../../../app/src/main/java/posadas/app/ui/posada/Armario.kt#L105) | 105 | `Probándotela` | `En prueba` |
| [App · Armario.kt](../../../app/src/main/java/posadas/app/ui/posada/Armario.kt#L138) | 138 | `Comprarla y ponérmela · ${r.precio}` | `Comprar y poner · ${r.precio} monedas` |
| [App · Decorar.kt](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L189) | 189 | `Libre: quien llegue la elegirá por lo que tenga` | `Habitación libre. Tú eliges quién se instala aquí.` |
| [App · Decorar.kt](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L245) | 245 | `Toca la pared, el suelo, la ventana o un hueco de tiza, y elige abajo qué poner.` | `Toca un hueco, la pared, el suelo o la ventana. Después elige una pieza abajo.` |
| [App · Decorar.kt](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L250) | 250 | `${huesped.nombre} pasaría a ${textoCara(caraPrueba, fem)}: le gusta más lo que hay.` | `Con este cambio, a ${huesped.nombre} le gustaría menos el cuarto.` |
| [App · Decorar.kt](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L268) | 268 | `Comprar y obra · ${m.precio + costeObra}` | `Comprar y hacer la obra · ${m.precio + costeObra} monedas` |
| [App · Decorar.kt](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L285) | 285 | `El suelo está desnudo. El primero no cuesta obra.` | `El primer suelo no lleva coste de obra.` |
| [App · Decorar.kt](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L286) | 286 | `La ventana aún no da a nada. La primera vista no cuesta obra.` | `La primera vista no lleva coste de obra.` |
| [App · Decorar.kt](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L295) | 295 | `Quitarlo (va al almacén)` | `Guardar en el almacén` |
| [App · Decorar.kt](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L316) | 316 | `Nada más para ${NOMBRE_SITIO[s] ?: "aquí"} por ahora: corre para desbloquear páginas del catálogo.` | `Por ahora has visto todas las opciones. Tu cordón abre más páginas.` |
| [App · Decorar.kt](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L379) | 379 | `Desde $umbral, lo que le haga ilusión puede dejarle encantado. Suben el encanto las capas, la lámpara, la cama, los huecos llenos y que todo sea de un estilo.` | `Con $umbral de encanto, cumplir un deseo puede dar la mayor alegría. Prueba con papel, suelo y vista del mismo estilo.` |
| [App · Decorar.kt](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L392) | 392 | `te faltan ${m.precio + costeObra - (e.monedasC / 100).toInt()}` | `Falta por cubrir · ${m.precio + costeObra - e.monedasC / 100} monedas` |
| [App · Mapeo.kt](../../../app/src/main/java/posadas/app/ui/posada/Mapeo.kt#L36) | 36 | `algo blandito` | `algo mullido` |
| [App · Mapeo.kt](../../../app/src/main/java/posadas/app/ui/posada/Mapeo.kt#L39) | 39 | `algo mullidito` | `algo mullido` |
| [App · Progreso.kt](../../../app/src/main/java/posadas/app/ui/posada/Progreso.kt#L58) | 58 | `La primera noche de cada huésped paga ×2,5 en vez de ×2.` | `La propina al instalarse pasa del doble a dos veces y media la tarifa.` |
| [App · Progreso.kt](../../../app/src/main/java/posadas/app/ui/posada/Progreso.kt#L144) | 144 | `Al recogerlo: 90 % para ti y 10 % a la hucha. En la hucha hay ${p.huchaC / 100}.` | `Al recoger, el 90 % es para ti y el 10 % va a la hucha común. Saldo común · ${"%.2f".format(java.util.Locale.forLanguageTag("es-ES"), p.huchaC / 100.0)} monedas.` |
| [App · Progreso.kt](../../../app/src/main/java/posadas/app/ui/posada/Progreso.kt#L183) | 183 | `Decora cuartos, recibidor y fachada para la siguiente estrella.` | `Para sumar estrellas, decora los cuartos, la fachada y el jardín o mejora el recibidor.` |
| [App · Progreso.kt](../../../app/src/main/java/posadas/app/ui/posada/Progreso.kt#L187) | 187 | `Ya es una posada de cuento. No le falta nada.` | `Has llegado a la última etapa. Puedes elegir los banderines.` |
| [App · Progreso.kt](../../../app/src/main/java/posadas/app/ui/posada/Progreso.kt#L215) | 215 | `Te faltan monedas para la obra.` | `Para la obra faltan ${s.obra - e.monedasC / 100} monedas.` |
| [App · FachadaUi.kt](../../../app/src/main/java/posadas/app/ui/posada/FachadaUi.kt#L187) | 187 | `Se ve desde la posada de $otra. Cada sitio que decores suma a tus estrellas.` | `Cada sitio con una versión distinta de la inicial suma puntos para tus estrellas.` |
| [App · FachadaUi.kt](../../../app/src/main/java/posadas/app/ui/posada/FachadaUi.kt#L223) | 223 | `No llegan las monedas` | `Faltan ${pieza.precio - e.monedasC / 100} monedas` |
| [Juego · Recibidor.kt](../../../juego/src/main/kotlin/posadas/juego/Recibidor.kt#L32) | 32 | `antes, la tinaja` | `Primero necesitas la tinaja.` |
| [Juego · Recibidor.kt](../../../juego/src/main/kotlin/posadas/juego/Recibidor.kt#L33) | 33 | `con ${config.butacaHabitaciones} habitaciones abiertas` | `al abrir ${config.butacaHabitaciones} habitaciones` |
| [Juego · Recibidor.kt](../../../juego/src/main/kotlin/posadas/juego/Recibidor.kt#L115) | 115 | `faltan ${String.format(java.util.Locale.ROOT, "%.1f", s.km - km).replace('.', ',')} km de cordones` | `quedan ${String.format(java.util.Locale.ROOT, "%.1f", s.km - km).replace('.', ',')} km de cordón` |
| [Juego · Recibidor.kt](../../../juego/src/main/kotlin/posadas/juego/Recibidor.kt#L116) | 116 | `pide ${s.estrellas} estrellas` | `se abre con ${s.estrellas} estrellas` |
| [Juego · Fachada.kt](../../../juego/src/main/kotlin/posadas/juego/Fachada.kt#L57) | 57 | `no existe esa pieza` | `Esta versión ya no está disponible. Vuelve a abrir la fachada.` |
| [Juego · Fachada.kt](../../../juego/src/main/kotlin/posadas/juego/Fachada.kt#L62) | 62 | `no llegan las monedas` | `te faltan ${p.precio - e.monedasC / 100} monedas para ponerla` |

## Avisos y visitas

| Archivo | Línea | Texto exacto de hoy | Texto nuevo |
|---|---:|---|---|
| [App · Ritual.kt](../../../app/src/main/java/posadas/app/ui/Ritual.kt#L140) | 140 | `+${Avisos.km(d.kmParaLaOtra)} km para los cordones de ${d.nombreOtra}` | `Tu salida suma ${Avisos.km(d.kmParaLaOtra)} km al cordón de ${d.nombreOtra}.` |
| [App · CarrerasWorker.kt](../../../app/src/main/java/posadas/app/trabajo/CarrerasWorker.kt#L95) | 95 | `${posadas.app.ui.Avisos.km(km)} km más en tus cordones.` | `${if (km > 0) "Tu cordón avanza ${posadas.app.ui.Avisos.km(km)} km." else "Salida guardada en Carreras."}` |
| [App · Avisos.kt](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L64) | 64 | `${posadas.app.datos.Otra.nombre(p.soyMei)} te ha abierto la habitación ${it.habitacion.drop(1)} con sus kilómetros.` | `Con la ayuda de ${posadas.app.datos.Otra.nombre(p.soyMei)} se ha abierto la habitación ${it.habitacion.drop(1)}.` |
| [App · Avisos.kt](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L72) | 72 | `Ha llegado $quien. No hay sitio, pero espera en el banco largo.` | `$quien te espera en el banco largo.` |
| [App · Avisos.kt](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L89) | 89 | `¡Tu posada ha crecido! Ya es una posada ${posadas.app.ui.posada.Progreso.ETAPAS[(it.etapa - 1).coerceIn(0, 4)].lowercase()}.` | `¡Tu bota ha crecido! Ya es una posada ${posadas.app.ui.posada.Progreso.ETAPAS[(it.etapa - 1).coerceIn(0, 4)].lowercase()}.` |
| [App · Avisos.kt](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L100) | 100 | `Has recogido ${monedas(it.paraTiC)} monedas. ${monedas(it.aHuchaC)} van a la hucha de las dos.` | `Para ti · ${"%.2f".format(java.util.Locale.forLanguageTag("es-ES"), it.paraTiC / 100.0)} monedas. Para la hucha común · ${"%.2f".format(java.util.Locale.forLanguageTag("es-ES"), it.aHuchaC / 100.0)} monedas.` |
| [App · Avisos.kt](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L97) | 97 | `Ya tiene cuarto. Ha pagado ${monedas(it.propinaC)} por su primera noche.` | `Ya tiene cuarto. Te deja ${monedas(it.propinaC)} monedas al instalarse.` |
| [App · Avisos.kt](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L98) | 98 | `Le tienes cada vez más cariño: ${"♥".repeat(it.corazones)}` | `Cariño · ${it.corazones} de 5` |
| [App · Avisos.kt](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L99) | 99 | `El de paso se ha ido con una sonrisa: +${monedas(it.propinaC)} y una postal.` | `Tu visita de paso deja una postal y ${monedas(it.propinaC)} monedas.` |
| [App · Avisos.kt](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L101) | 101 | `Tus cordones han llegado a un ojal nuevo.` | `Nuevo ojal en tu cordón. Mira qué se ha abierto.` |
| [App · Avisos.kt](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L105) | 105 | `Esa carrera no cuenta: ${it.motivo}` | `Salida guardada sin avanzar el cordón. ${it.motivo}` |
| [App · Avisos.kt](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L132) | 132 | `$ella ha salido a correr ${nuevas.size} veces. Tus cordones lo notan.` | `Han llegado ${nuevas.size} salidas de $ella.` |
| [App · Avisos.kt](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L133) | 133 | `$ella ha salido a correr: ${km(nuevas[0].carrera.km)} km. Tus cordones lo notan.` | `Nueva salida de $ella · ${km(nuevas[0].carrera.km)} km.` |
| [App · Avisos.kt](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L134) | 134 | `$ella ha salido a correr. Tus cordones lo notan.` | `Hay noticias de la posada de $ella.` |
| [App · Celebracion.kt](../../../app/src/main/java/posadas/app/ui/Celebracion.kt#L129) | 129 | `$n ha oído hablar de tu posada y ha venido a verla. No hay cuarto libre: espera en tu sillón y será ${if (ella) "la primera" else "el primero"} en entrar.` | `$n ha venido a conocerte. Espera en tu sillón y tendrá el próximo cuarto.` |
| [App · Celebracion.kt](../../../app/src/main/java/posadas/app/ui/Celebracion.kt#L130) | 130 | `$n ha oído hablar de tu posada y ha venido a verla. Es de ${if (ella) "las ilustres" else "los ilustres"}: te contará su historia carta a carta.` | `$n es una visita ilustre. Te contará su historia en cinco cartas.` |
| [App · Celebracion.kt](../../../app/src/main/java/posadas/app/ui/Celebracion.kt#L132) | 132 | `$n ha seguido tu rastro. Espera en el banco a que le des cuarto.` | `$n ha oído tus pasos. Te espera en el banco.` |
| [App · Celebracion.kt](../../../app/src/main/java/posadas/app/ui/Celebracion.kt#L184) | 184 | `$nombre está ${if (Avisos.femenina(nombre)) "encantada" else "encantado"} con su ${Avisos.mueble(it.mueble)}" + if (it.deSuEstilo) ", ¡y es de su estilo!" else "."` | `¡Qué ilusión le ha hecho a $nombre!" + if (it.deSuEstilo) " Es de su estilo." else ""` |
| [App · Celebracion.kt](../../../app/src/main/java/posadas/app/ui/Celebracion.kt#L191) | 191 | `Es suyo y de nadie más: no está en la tienda.` | `Es un regalo exclusivo de esta visita. No se vende en la tienda.` |
| [App · Celebracion.kt](../../../app/src/main/java/posadas/app/ui/Celebracion.kt#L210) | 210 | `${it.aHuchaC / 100} van a la hucha de las dos.` | `A la hucha común · ${"%.2f".format(java.util.Locale.forLanguageTag("es-ES"), it.aHuchaC / 100.0)} monedas.` |
| [App · Ritual.kt](../../../app/src/main/java/posadas/app/ui/Ritual.kt#L241) | 241 | `Alguien sigue tu rastro…` | `Se oyen pasos en la entrada…` |
| [App · Recuerdos.kt](../../../app/src/main/java/posadas/app/ui/Recuerdos.kt#L61) | 61 | `Un recuerdo de la posada.` | `Una postal de recuerdo de esta visita.` |
| [App · Recuerdos.kt](../../../app/src/main/java/posadas/app/ui/Recuerdos.kt#L66) | 66 | `Aquí se está tan bien que he deshecho la maleta del todo. Gracias por el cuarto.` | `Ya sé volver a esta puerta con los ojos cerrados. Gracias por hacerme sitio.` |
| [App · Recuerdos.kt](../../../app/src/main/java/posadas/app/ui/Recuerdos.kt#L101) | 101 | `al llegar a ${numeros[(c.numero - 1).coerceIn(0, 4)]} corazones` | `${if (c.numero == 1) "con 1 corazón" else "con ${c.numero} corazones"}` |

## Carreras y permisos

| Archivo | Línea | Texto exacto de hoy | Texto nuevo |
|---|---:|---|---|
| [App · AvisoSalud.kt](../../../app/src/main/java/posadas/app/ui/AvisoSalud.kt#L65) | 65 | `Si tu reloj registra el pulso, la velocidad, los pasos, el desnivel o la potencia, con este permiso cada carrera tiene su ficha con parciales y gráficas.` | `Con tu permiso podemos leer el pulso, la velocidad, los pasos, la cadencia, el desnivel y la potencia que haya registrado tu dispositivo.` |
| [App · AvisoSalud.kt](../../../app/src/main/java/posadas/app/ui/AvisoSalud.kt#L66) | 66 | `A la otra solo le llegan el pulso y los parciales si los enciendes en «Mis datos». La ruta y las calorías no se leen nunca.` | `En «Mis datos» puedes compartir el pulso y los parciales, incluida la velocidad. La posada nunca lee tu ruta ni tus calorías.` |
| [App · AvisoSalud.kt](../../../app/src/main/java/posadas/app/ui/AvisoSalud.kt#L72) | 72 | `La posada lee de Health Connect la distancia y el tiempo de cuando sales a correr. Nada más, salvo que luego quieras la ficha completa.` | `Health Connect nos da la hora, la duración y la distancia de tus salidas. Para ver más detalles puedes dar otro permiso después.` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L387) | 387 | `Lo que ves tú y lo que ve $ella de tus carreras. Quién trajiste lo veis siempre las dos.` | `Elige qué ves en cada ficha y qué compartes con $ella. Las dos veis la hora de inicio y quién llegó. Los totales de tu posada se comparten siempre.` |
| [App · PrivacidadActivity.kt](../../../app/src/main/java/posadas/app/PrivacidadActivity.kt#L43) | 43 | `Si además le das permiso para la ficha completa, puede leer el pulso, la velocidad, los pasos, el desnivel y la potencia` | `Con tu permiso, la ficha completa puede incluir pulso, velocidad, pasos, cadencia, desnivel y potencia` |
| [App · PrivacidadActivity.kt](../../../app/src/main/java/posadas/app/PrivacidadActivity.kt#L44) | 44 | `de cada carrera (si tu reloj los registra), para enseñarte sus parciales y gráficas. Es opcional y lo puedes quitar cuando quieras en Health Connect.\n\n` | `de cada salida si están disponibles. Puedes retirar el permiso en Health Connect.\n\n` |
| [App · PrivacidadActivity.kt](../../../app/src/main/java/posadas/app/PrivacidadActivity.kt#L47) | 47 | `De cada carrera, solo viaja lo que enciendas en Carreras → «Mis datos»: por defecto, la distancia y el tiempo (con los dos se puede calcular el ritmo).` | `Cada salida incluye su hora de inicio. En Carreras → «Mis datos» eliges qué más compartir. Al principio compartes distancia y tiempo. Con ambos se puede calcular el ritmo.` |
| [App · PrivacidadActivity.kt](../../../app/src/main/java/posadas/app/PrivacidadActivity.kt#L48) | 48 | `El pulso y los parciales solo viajan si los enciendes; lo que apagues no se sube. Los pasos, el desnivel, la potencia y tu reloj no salen nunca de tu móvil.` | `El pulso y los parciales se comparten si los activas. Los parciales pueden incluir tiempos, distancias y velocidades. Los pasos, la cadencia, el desnivel, la potencia y el modelo de reloj se quedan en tu móvil.` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L313) | 313 | `De ${Avisos.km(car.km)} km, ${Avisos.km(contados)} contaron para $suyos cordones.` | `De ${Avisos.km(car.km)} km, ${Avisos.km(contados)} sumaron al cordón.` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L314) | 314 | `${Avisos.km(contados)} km para $suyos cordones.` | `${Avisos.km(contados)} km para el cordón.` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L360) | 360 | `Más cosas` | `Otros datos de la salida` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L288) | 288 | `$ella no comparte los números de sus carreras.` | `Esta ficha de $ella no muestra cifras.` |
| [App · AvisoSalud.kt](../../../app/src/main/java/posadas/app/ui/AvisoSalud.kt#L64) | 64 | `Si quieres, tus carreras pueden contar más` | `¿Quieres ver más detalles de tus salidas?` |
| [App · AvisoSalud.kt](../../../app/src/main/java/posadas/app/ui/AvisoSalud.kt#L71) | 71 | `No vemos tus carreras de Samsung` | `Conecta tus salidas con la posada` |
| [App · AvisoSalud.kt](../../../app/src/main/java/posadas/app/ui/AvisoSalud.kt#L74) | 74 | `¿Lo miramos?` | `Revisar permisos` |
| [App · AvisoSalud.kt](../../../app/src/main/java/posadas/app/ui/AvisoSalud.kt#L83) | 83 | `Sin él la posada no ve tus carreras. Mientras, puedes probar con los botones de arriba.` | `En este móvil no podemos leer las salidas. Puedes seguir visitando la posada.` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L129) | 129 | `$ella todavía no ha salido. Cuando corra, su carrera aparecerá aquí.` | `Aquí aparecerán las salidas de $ella cuando se sincronicen.` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L130) | 130 | `Todavía no hay carreras. La primera abre otra habitación.` | `Aquí verás tus salidas. Si ya guardaste una, revisa la conexión con Health Connect.` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L192) | 192 | `1 km más ágil` | `Mejor kilómetro` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L193) | 193 | `5 km más ágiles` | `Mejor tiempo en 5 km` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L194) | 194 | `10 km más ágiles` | `Mejor tiempo en 10 km` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L250) | 250 | `Hoy ya habían contado dos salidas: esta queda en tu histórico` | `Salida guardada en el historial` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L337) | 337 | `Cómo fue", "Más arriba, más ágil` | `Velocidad durante la salida", "Más arriba, más velocidad` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L352) | 352 | `$ella no comparte su pulso.` | `El pulso no está visible en esta ficha.` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L355) | 355 | `Hoy había cuesta` | `Desnivel positivo` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L396) | 396 | `Tiempo` | `Tiempo en movimiento` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L400) | 400 | `Parciales` | `Parciales y velocidad` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L415) | 415 | `$nombre, lo ve la otra` | `$nombre, compartir con tu amiga` |
| [App · Graficas.kt](../../../app/src/main/java/posadas/app/ui/Graficas.kt#L99) | 99 | `Km por semana, de hace ${semanas.size - 1} semanas a esta:` | `Kilómetros por semana, de la más antigua a la actual.` |
| [App · Graficas.kt](../../../app/src/main/java/posadas/app/ui/Graficas.kt#L164) | 164 | `"Suave", "A gusto", "Alegre", "Con fuerza", "A tope"` | `"Zona 1", "Zona 2", "Zona 3", "Zona 4", "Zona 5"` |
| [Juego · Motor.kt](../../../juego/src/main/kotlin/posadas/juego/Motor.kt#L121) | 121 | `anterior al 6 de enero de 2027` | `La posada cuenta las salidas desde el 6 de enero de 2027.` |
| [Juego · Motor.kt](../../../juego/src/main/kotlin/posadas/juego/Motor.kt#L122) | 122 | `menos de 1 km y de 10 minutos` | `La salida registrada no alcanzó ni 1 km ni 10 minutos en movimiento.` |
| [Juego · Motor.kt](../../../juego/src/main/kotlin/posadas/juego/Motor.kt#L123) | 123 | `ritmo de menos de 3:00 min/km` | `El ritmo registrado es inferior a 3:00 min/km. Puedes revisar la sesión en tu app de ejercicio.` |

## Bienvenida y conexión

| Archivo | Línea | Texto exacto de hoy | Texto nuevo |
|---|---:|---|---|
| [App · Onboarding.kt](../../../app/src/main/java/posadas/app/ui/Onboarding.kt#L183) | 183 | `y la hucha sea de verdad de las dos. Solo sirve para eso.` | `y compartáis la hucha, el jardín y los datos de las salidas que elijáis en «Mis datos».` |
| [App · Permisos.kt](../../../app/src/main/java/posadas/app/ui/Permisos.kt#L75) | 75 | `Samsung Health se las cuenta a la posada por Health Connect: solo la distancia y el tiempo.` | `Health Connect nos da la hora, la duración y la distancia de tus salidas.` |
| [App · PantallaPosada.kt](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L431) | 431 | `Corre con Samsung Health como siempre. Al volver, tu carrera llegará sola y alguien llamará a la puerta.` | `Guarda la salida en Samsung Health. Cuando llegue por Health Connect, podrás verla en Carreras.` |
| [App · PantallaPosada.kt](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L432) | 432 | `Cuenta desde 1 km o 10 minutos. Las dos primeras del día traen huésped.` | `Cuenta desde 1 km o 10 minutos en movimiento. Las dos primeras salidas válidas del día traen visita. Suman hasta 8 km por salida y 10 km al día.` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L246) | 246 | `No contó: iba demasiado rápido para ir a pie` | `En el historial sin sumar al cordón. ${c.descartada}` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L272) | 272 | `de Samsung Health` | `de Health Connect` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L322) | 322 | `El pulso y los parciales salen si les das permiso y Samsung Health los pasa a Health Connect.` | `Si faltan datos, revisa los permisos de la ficha completa y lo que comparte tu aplicación de ejercicio.` |
| [App · Onboarding.kt](../../../app/src/main/java/posadas/app/ui/Onboarding.kt#L101) | 101 | `(Aquí irá la carta de David.)\n\nEsta posada es tuya. Cada vez que salgas a correr, alguien llamará a la puerta.` | `Bienvenida a tu posada. Hay una visita en el banco.` |
| [App · Onboarding.kt](../../../app/src/main/java/posadas/app/ui/Onboarding.kt#L200) | 200 | `Esa cuenta no es de ninguna de las dos posadas. Prueba con la tuya de siempre.` | `Esta cuenta no está vinculada a las posadas. Prueba con la que elegiste para el regalo.` |
| [App · Onboarding.kt](../../../app/src/main/java/posadas/app/ui/Onboarding.kt#L201) | 201 | `Ahora no ha podido ser (¿hay conexión?). Puedes seguir y entrar luego desde Carreras.` | `No se ha podido iniciar sesión. Puedes seguir y volver a intentarlo en Carreras.` |
| [App · Onboarding.kt](../../../app/src/main/java/posadas/app/ui/Onboarding.kt#L388) | 388 | `· la primera página de tu catálogo` | `· así empieza tu catálogo` |
| [App · Permisos.kt](../../../app/src/main/java/posadas/app/ui/Permisos.kt#L71) | 71 | `Tres cosas para que la posada se entere sola de tus carreras. Ninguna es obligatoria.` | `Puedes seguir y elegir después. Para que lleguen las salidas, conecta Health Connect.` |
| [App · Permisos.kt](../../../app/src/main/java/posadas/app/ui/Permisos.kt#L93) | 93 | `Que no se duerma` | `Permitir actividad en segundo plano` |
| [App · Permisos.kt](../../../app/src/main/java/posadas/app/ui/Permisos.kt#L101) | 101 | `Lo que falte lo puedes hacer luego desde Carreras.` | `Puedes revisar la conexión en Carreras y los permisos en Ajustes del móvil.` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L455) | 455 | `Tu posada ya está en el cordón. Cuando $ella entre en la suya, os veréis.` | `Tu cuenta está vinculada. Verás la otra posada cuando se sincronicen las dos.` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L457) | 457 | `Ver la posada de $ella de verdad` | `Conectar con la posada de $ella` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L459) | 459 | `Ahora su posada es de mentira, para probar. Entra con Google y será la suya: sus carreras, sus pegatinas y la hucha de las dos.` | `Estás viendo una posada de muestra. Entra con Google para ver la de $ella y compartir la hucha.` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L469) | 469 | `Esa cuenta no es de ninguna de las dos posadas.` | `Esta cuenta no está vinculada. Prueba con la cuenta del regalo.` |
| [App · Carreras.kt](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L470) | 470 | `Ahora no ha podido ser. ¿Hay conexión?` | `No se ha podido iniciar sesión. Puedes volver a intentarlo.` |
| [App · PosadaViewModel.kt](../../../app/src/main/java/posadas/app/ui/PosadaViewModel.kt#L58) | 58 | `Algo no ha salido bien: ${e.message}` | `No se ha podido guardar el cambio. Revisa cómo ha quedado antes de repetirlo.` |

## Álbum, pistas y jardín

| Archivo | Línea | Texto exacto de hoy | Texto nuevo |
|---|---:|---|---|
| [App · Pestanas.kt](../../../app/src/main/java/posadas/app/ui/Pestanas.kt#L172) | 172 | `Aquí irán las postales.` | `Aquí guardarás las cartas y las postales de tus visitas.` |
| [Juego · Contenido.kt](../../../juego/src/main/kotlin/posadas/juego/Contenido.kt#L413) | 413 | `Viene si alguna sale al amanecer o al atardecer y hay una luz de estilo noche en su posada.` | `Sal entre las 6 y las 9:59 o entre las 17 y las 21:59 con una luz de estilo noche en tu posada.` |
| [Juego · Contenido.kt](../../../juego/src/main/kotlin/posadas/juego/Contenido.kt#L414) | 414 | `Viene con quien sale con calma, más de 20 minutos a ritmo de paseo, y tiene una planta de bosque en casa.` | `Una planta de bosque y una salida de más de 20 minutos, a 7:30 min/km o más despacio.` |
| [Juego · Contenido.kt](../../../juego/src/main/kotlin/posadas/juego/Contenido.kt#L416) | 416 | `Viene un día de lazo si hay un limonero en alguna posada.` | `Salid el mismo día con un limonero en una de las posadas o en el jardín.` |
| [App · Jardin.kt](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L173) | 173 | `Se le ve la carta cuando la otra te deja algo` | `Cuando tu amiga te deja algo, asoma una carta en el buzón.` |
| [App · Jardin.kt](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L190) | 190 | `Es de las dos y se paga con la hucha común. Lo que pongas, ${Otra.nombre(p.soyMei)} lo verá en su móvil.` | `El jardín y la hucha son de las dos. Los cambios se comparten al sincronizar.` |
| [App · Jardin.kt](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L199) | 199 | `Da ${monedasConDecimal(renta)} cada noche a tu tarro, y también al suyo.` | `Esta noche el jardín aporta ${monedasConDecimal(renta)} monedas a tu tarro. Cada posada recibe su parte según el riego.` |
| [App · Jardin.kt](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L200) | 200 | `Si corres esta semana, rinde la mitad más.` | `En una semana con salida, tu tarro recibe un 50 % más del jardín.` |
| [App · Jardin.kt](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L203) | 203 | `Enseñan cosas` | `Tienen una función` |
| [App · Jardin.kt](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L203) | 203 | `Lo bonito` | `Decoran` |
| [App · Jardin.kt](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L250) | 250 | `Ahí no cabe.` | `${if (JardinReglas.ancho(pieza.id) == 1) "Busca una casilla libre." else "Busca dos casillas libres seguidas."}` |
| [App · Jardin.kt](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L259) | 259 | `Hucha común · ${p.huchaC / 100} monedas` | `Hucha común · ${"%.2f".format(java.util.Locale.forLanguageTag("es-ES"), p.huchaC / 100.0)} monedas` |
| [App · Jardin.kt](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L330) | 330 | `Plantar por ${d.precio} monedas` | `Colocar por ${d.precio} monedas` |
| [Juego · Jardin.kt](../../../juego/src/main/kotlin/posadas/juego/Jardin.kt#L116) | 116 | `Esa pieza no existe.` | `Esta pieza ya no está disponible.` |
| [Juego · Jardin.kt](../../../juego/src/main/kotlin/posadas/juego/Jardin.kt#L117) | 117 | `Ya tenéis ${d.articulo}: solo hay uno.` | `Ya tenéis ${d.articulo} en el jardín.` |
| [Juego · Jardin.kt](../../../juego/src/main/kotlin/posadas/juego/Jardin.kt#L118) | 118 | `En la hucha no hay bastante todavía.` | `Faltan ${d.precio - huchaC / 100} monedas en la hucha común.` |
| [Juego · Jardin.kt](../../../juego/src/main/kotlin/posadas/juego/Jardin.kt#L135) | 135 | `En la hucha no hay bastante todavía.` | `Faltan ${PRECIO_COSTURERO - huchaC / 100} monedas en la hucha común.` |
| [App · PosadaViewModel.kt](../../../app/src/main/java/posadas/app/ui/PosadaViewModel.kt#L217) | 217 | `${d.nombre}, en el jardín. ${posadas.app.datos.Otra.nombre(p.soyMei)} lo verá al abrir la app.` | `Has colocado ${d.nombre}. ${posadas.app.datos.Otra.nombre(p.soyMei)} lo verá al sincronizar.` |
| [App · PosadaViewModel.kt](../../../app/src/main/java/posadas/app/ui/PosadaViewModel.kt#L233) | 233 | `Ahí no cabe.` | `Elige un espacio libre para la pieza.` |

## Acciones que no se pueden completar

| Archivo | Línea | Texto exacto de hoy | Texto nuevo |
|---|---:|---|---|
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L158) | 158 | `no llegan las monedas` | `Te faltan ${precio - e.monedasC / 100} monedas.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L160) | 160 | `no existe la habitación $habId` | `Esta habitación ya no está disponible. Vuelve a la posada.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L161) | 161 | `no existe el mueble $mueble` | `Esta pieza no está disponible. Elige otra en el catálogo.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L164) | 164 | `no está en el catálogo` | `Esta pieza aún no aparece en tu catálogo.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L169) | 169 | `el cuarto está lleno: toca un hueco` | `Toca la pieza que quieras sustituir.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L178) | 178 | `no está en el banco` | `Esta visita ya no está en el banco. Busca su ficha en Huéspedes.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L179) | 179 | `no existe la habitación` | `Elige otra habitación en la posada.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L180) | 180 | `el cuarto está ocupado` | `Ese cuarto ya tiene huésped. Elige uno libre.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L189) | 189 | `no es residente` | `Esta visita ya no está en ese cuarto.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L190) | 190 | `no tiene deseo` | `Ahora mismo no hay un deseo a la vista.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L191) | 191 | `no existe el mueble` | `Esta pieza ya no está disponible.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L192) | 192 | `no es lo que pidió` | `Esta combinación aún no cumple el deseo. Revisa lo que falta.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L193) | 193 | `no es lo que pidió` | `Busca una pieza que coincida con el deseo.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L200) | 200 | `no existe la habitación` | `Vuelve a elegir habitación.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L201) | 201 | `no hay papel` | `Esta pared ya está sin papel pintado.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L202) | 202 | `el hueco está vacío` | `Elige una pieza para guardarla en el almacén.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L207) | 207 | `no existe el mueble` | `Esta pieza ya no está disponible en la tienda.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L208) | 208 | `no está en el catálogo` | `Esta pieza todavía no está en tu catálogo.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L214) | 214 | `no hay nadie de paso` | `Esta visita ya no está en la butaca.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L215) | 215 | `no existe la habitación` | `Elige un cuarto disponible.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L216) | 216 | `el cuarto está ocupado` | `Este cuarto ya tiene huésped. Puedes elegir otro.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L224) | 224 | `no hay nadie de paso` | `Esta visita ya ha dejado la butaca.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L225) | 225 | `ya está atendido` | `Ya has atendido a esta visita.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L227) | 227 | `no existe el mueble` | `Esa pieza no está disponible.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L228) | 228 | `no es de su categoría` | `Busca una pieza que coincida con su gusto.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L229) | 229 | `no está en el catálogo` | `La pieza aún no aparece en tu catálogo.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L230) | 230 | `no está en el almacén` | `No hay una unidad libre en el almacén.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L235) | 235 | `no hay página por elegir` | `Ya has elegido todas las páginas disponibles.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L236) | 236 | `no hay página de ese estilo` | `No quedan páginas de ese estilo. Prueba otro.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L242) | 242 | `no existe la prenda` | `Esta prenda ya no está disponible.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L243) | 243 | `aún no está a la venta` | `Esta prenda se consigue más adelante.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L244) | 244 | `ya la tienes` | `Ya está en tu armario.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L252) | 252 | `no existe la prenda` | `Vuelve al armario para elegir otra prenda.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L253) | 253 | `no la tienes` | `La estás probando. Aún no está en tu armario.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L254) | 254 | `no va en ese hueco` | `Elige una prenda para esa parte del conjunto.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L261) | 261 | `no existe la pieza` | `Esta pieza de la bota no está disponible.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L262) | 262 | `aún no está a la venta` | `Se abre con un nuevo ojal del cordón.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L263) | 263 | `ya la tienes` | `Ya la tienes en la decoración exterior.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L267) | 267 | `no existe el mueble` | `No podemos abrir este regalo. Vuelve a la posada y revisa el buzón.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L272) | 272 | `no existe esa mejora` | `Esta mejora del recibidor ya no está disponible.` |
| [Juego · Consultas.kt](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L273) | 273 | `ya la tienes` | `La mejora ya está instalada en el recibidor.` |
