# Repaso editorial de la app

## Antes de entregar el regalo

**La promesa de que los datos se quedan en el móvil sigue siendo demasiado amplia.** El problema de la ruta detectado en el lote 34 ha cambiado. Salud.kt 94–100 separa el acceso básico y el de detalle. En 155–187 intenta obtener las series permitidas, procesa pulso, velocidad, pasos, cadencia, desnivel y potencia, y deja vacía la ruta. Nube.kt 129 también vacía la ruta. No encontré lectura de calorías. Actualizar la viñeta 5 de la guía del 33 antes de distribuirla. Texto sugerido «Conecta hora, duración y distancia. Puedes autorizar más detalles, como el pulso. La posada no lee la ruta ni las calorías».

1. **Lectura.** Salud.kt 112–139 usa sesiones de carrera de Health Connect, con distancia de la misma fuente. Omite registros sin distancia o con menos de 100 m. No identifica siempre Samsung. Motor.kt 121–138 aplica después los criterios del juego y los topes. Separar ausencia de permiso, lectura sin resultados, fallo, descarte y límite diario.
2. **Envío.** Nube.kt 123–131 copia CarreraGuardada y filtra velocidad y vueltas según parciales, pulso según sus dos casillas y ruta siempre. La carrera con inicio, fin, metros y segundos permanece. En el detalle permanecen título, origen, pasos, cadencia, desnivel, potencia y pausas si existen (Partida.kt 27–42). Nube.kt 163–175 serializa estado, opciones y carreras para sincronizarlos. Ocultar tiempo o distancia en pantalla no los elimina de la copia. Incluso sin un campo de ritmo, distancia y tiempo permiten calcularlo.
3. **Vista.** Carreras.kt 114–115 suma ambas distancias sin aplicar el selector. En 311–315 muestra km del cordón fuera de la comprobación de visibilidad de la cabecera. En 352–358 el permiso visual de tiempo da paso a las cifras adicionales. Verificarlo con dos cuentas y una carrera de prueba que tenga datos de detalle.
4. **Antes de publicar.** Elegir qué datos necesita el juego y separar la copia personal de la vista compartida. Enviar a la otra cuenta solo los campos autorizados, comprobar documentos anteriores al apagar opciones y tapar las cifras indirectas. La redacción describe el comportamiento observado. Una frase por sí sola no aplica los permisos. Este análisis de código no demuestra qué documentos existen en producción ni quién puede acceder a ellos.

## Cómo usar las tablas

La referencia enlaza al fuente de esta revisión. La segunda columna reproduce el literal o el fragmento de plantilla de la rama afectada. Las llaves en las propuestas indican datos dinámicos que debe resolver la app, con singular y plural. Las cifras de configuración se muestran con sus valores actuales. En estados ausentes, la línea indica dónde añadir el texto. Las variantes condicionales requieren comprobar el estado correspondiente.


## Promesas y datos personales

| Archivo y línea | Texto actual | Problema | Propuesta |
|---|---|---|---|
| [PrivacidadActivity.kt:46](../../../app/src/main/java/posadas/app/PrivacidadActivity.kt#L46) | Esos datos de salud se quedan en tu móvil. A la otra posada solo le llega lo que tú enciendas en Carreras → «Mis datos»:  | La copia sincronizada conserva datos de salud incluso con las casillas apagadas. | Al conectar las posadas se sincronizan tus carreras. «Mis datos» controla qué se muestra en las fichas. Ocultar una cifra no la borra de la copia sincronizada. |
| [PrivacidadActivity.kt:47](../../../app/src/main/java/posadas/app/PrivacidadActivity.kt#L47) | por defecto, la distancia y el tiempo. El pulso, el ritmo y los parciales no se comparten salvo que tú lo elijas. | Distancia y duración permiten deducir el ritmo. Los extras carecen de selector propio. | Al empezar se muestran distancia y tiempo. Puedes cambiar la vista en Carreras. El pulso y los parciales tienen controles propios. |
| [PrivacidadActivity.kt:43](../../../app/src/main/java/posadas/app/PrivacidadActivity.kt#L43) | Si además le das permiso para la ficha completa, lee el pulso, la velocidad, los pasos, la cadencia, el desnivel y la potencia  | La cadencia se calcula. El permiso de detalle no garantiza todas las muestras. | Si das permiso para la ficha completa, podemos leer pulso, velocidad, pasos, desnivel y potencia, y calcular pasos por minuto. |
| [AvisoSalud.kt:66](../../../app/src/main/java/posadas/app/ui/AvisoSalud.kt#L66) | Se queda en tu móvil: a la otra solo le llega lo que tú elijas en «Mis datos». La ruta y las calorías no se leen nunca. | Repite la garantía de permanencia local. | Si conectas las posadas, se sincronizan datos de la carrera. Consulta qué se comparte antes de dar permiso. La ruta y las calorías quedan fuera. |
| [AvisoSalud.kt:65](../../../app/src/main/java/posadas/app/ui/AvisoSalud.kt#L65) | Con permiso para el pulso, la velocidad, los pasos y el desnivel, cada carrera tiene su ficha con parciales y gráficas.  | Falta potencia y depende del origen. | Si tu reloj registra estos datos, puedes añadir pulso, velocidad, pasos, desnivel y potencia a la ficha. |
| [Carreras.kt:385](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L385) | Lo que ves tú y lo que ve $ella de tus carreras. Quién trajiste lo veis siempre las dos. | Confunde selección visual con autorización de envío. | Elige qué cifras aparecen en cada ficha. Los kilómetros del cordón y el resumen conjunto se calculan aparte. |
| [Carreras.kt:115](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L115) | Juntas este año: ${Avisos.km(juntas)} km | Suma las dos distancias completas incluso si se ocultó una. Sincronizar el permiso antes de mostrarlo. | Si ambas comparten distancia, «Este año, entre las dos, {km} km». En otro caso, «Vuestras salidas de este año», sin total. |
| [Carreras.kt:311](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L311) | De ${Avisos.km(car.km)} km, ${Avisos.km(contados)} contaron para $suyos cordones. | Revela la distancia real en la segunda parte de la ficha aunque la cabecera la oculte. | Si la distancia está oculta, «Esta salida hizo avanzar el cordón». Si está visible, «De {total} km, {parte} km sumaron al cordón». |
| [Carreras.kt:312](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L312) | ${Avisos.km(contados)} km para $suyos cordones. | El avance exacto también puede revelar la distancia. | Con permiso, «{km} km para el cordón». En otro caso, «El cordón avanzó». |
| [Carreras.kt:358](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L358) | Más cosas | Mostrar tiempo da acceso visual a pasos, cadencia, desnivel y potencia. Separar esos permisos. | «Otros datos de mi salida». Reservarlos a la vista propia hasta que cada dato tenga control. |
| [Carreras.kt:286](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L286) | $ella no comparte los números de sus carreras. | Atribuye a la amiga una decisión que puede deberse a falta de datos. | No hay cifras visibles en esta ficha. |
| [Onboarding.kt:183](../../../app/src/main/java/posadas/app/ui/Onboarding.kt#L183) | y la hucha sea de verdad de las dos. Solo sirve para eso. | El acceso también permite recuperar partida y sincronizar carreras. | Con tu cuenta puedes recuperar tu posada y compartir el jardín, la hucha y datos de las carreras. |
| [Permisos.kt:75](../../../app/src/main/java/posadas/app/ui/Permisos.kt#L75) | Samsung Health se las cuenta a la posada por Health Connect: solo la distancia y el tiempo.  | Omite hora y posible lectura en segundo plano. | Health Connect nos da la hora, la duración y la distancia de tus salidas. Si tu móvil lo permite, también puedes autorizar la consulta en segundo plano. |
| [PantallaPosada.kt:425](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L425) | Corre con Samsung Health como siempre. Al volver, tu carrera llegará sola y alguien llamará a la puerta. | La importación depende de permisos, datos válidos y lectura del dispositivo. | Guarda la salida en Samsung Health. Cuando llegue por Health Connect, podrás verla en Carreras. |
| [PantallaPosada.kt:426](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L426) | Cuenta desde 1 km o 10 minutos. Las dos primeras del día traen huésped. | Faltan las condiciones del registro y los límites de distancia. | Desde 1 km o 10 minutos en movimiento. Las dos primeras salidas válidas del día traen visita. Suman hasta 8 km por salida y 10 km al día. |
| [Carreras.kt:244](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L244) | No contó: iba demasiado rápido para ir a pie | Una sola causa para los tres rechazos de Motor. Mostrar el motivo guardado. | Esta salida quedó en el historial sin sumar al cordón. {motivo} |
| [Carreras.kt:270](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L270) | de Samsung Health | Puede proceder de otra aplicación de ejercicio. | Desde Health Connect |
| [Carreras.kt:320](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L320) | El pulso y los parciales salen si les das permiso y Samsung Health los pasa a Health Connect. | Una ficha básica puede existir con las series vacías. Decidir por dato ausente. | Si faltan datos, revisa los permisos de la ficha completa y lo que comparte tu aplicación de ejercicio. |

## Bienvenida, permisos y conexión

| Archivo y línea | Texto actual | Problema | Propuesta |
|---|---|---|---|
| [Onboarding.kt:101](../../../app/src/main/java/posadas/app/ui/Onboarding.kt#L101) | (Aquí irá la carta de David.)  Esta posada es tuya. Cada vez que salgas a correr, alguien llamará a la puerta. | Marcador provisional y promesa universal. | Reservar la carta a David. Si falta, «Bienvenida a tu posada. Hay una visita en el banco». |
| [Onboarding.kt:200](../../../app/src/main/java/posadas/app/ui/Onboarding.kt#L200) | Esa cuenta no es de ninguna de las dos posadas. Prueba con la tuya de siempre. | El error no prueba cuál es la cuenta habitual. | Esta cuenta no está vinculada a las posadas. Prueba con la que elegiste para el regalo. |
| [Onboarding.kt:201](../../../app/src/main/java/posadas/app/ui/Onboarding.kt#L201) | Ahora no ha podido ser (¿hay conexión?). Puedes seguir y entrar luego desde Carreras. | Pregunta por una causa desconocida. | No se ha podido iniciar sesión. Puedes seguir y volver a intentarlo en Carreras. |
| [Onboarding.kt:388](../../../app/src/main/java/posadas/app/ui/Onboarding.kt#L388) |  · la primera página de tu catálogo | El efecto del estilo se pierde al final de la frase. | Tu catálogo empezará con {estilo}. Podrás abrir otros estilos después. |
| [Permisos.kt:71](../../../app/src/main/java/posadas/app/ui/Permisos.kt#L71) | Tres cosas para que la posada se entere sola de tus carreras. Ninguna es obligatoria. | Se mezclan permisos de lectura, avisos y batería. | Puedes elegir ahora o seguir. Para que las salidas lleguen a la posada hace falta conectar Health Connect. |
| [Permisos.kt:93](../../../app/src/main/java/posadas/app/ui/Permisos.kt#L93) | Que no se duerma | La metáfora oculta un ajuste de batería. | Buscar salidas en segundo plano |
| [Permisos.kt:101](../../../app/src/main/java/posadas/app/ui/Permisos.kt#L101) | Lo que falte lo puedes hacer luego desde Carreras. | No todos los ajustes tienen un control en Carreras. | Puedes revisar la conexión en Carreras y los permisos en Ajustes del móvil. |
| [AvisoSalud.kt:64](../../../app/src/main/java/posadas/app/ui/AvisoSalud.kt#L64) | Si quieres, tus carreras pueden contar más | Parece ofrecer más kilómetros a cambio del permiso. | ¿Quieres ver más detalles de tus salidas? |
| [AvisoSalud.kt:71](../../../app/src/main/java/posadas/app/ui/AvisoSalud.kt#L71) | No vemos tus carreras de Samsung | Afirma que faltan carreras cuando falta acceso. | Conecta tus salidas con la posada |
| [AvisoSalud.kt:74](../../../app/src/main/java/posadas/app/ui/AvisoSalud.kt#L74) | ¿Lo miramos? | La acción abre permisos, no una explicación. | Revisar permisos |
| [AvisoSalud.kt:83](../../../app/src/main/java/posadas/app/ui/AvisoSalud.kt#L83) | Sin él la posada no ve tus carreras. Mientras, puedes probar con los botones de arriba. | Remite a botones de prueba que pueden no existir. | En este móvil no podemos leer las salidas. Puedes seguir visitando la posada. |
| [Carreras.kt:453](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L453) | Tu posada ya está en el cordón. Cuando $ella entre en la suya, os veréis. | Depende también de la conexión del otro dispositivo. | Tu cuenta está vinculada. Verás la otra posada cuando se sincronicen las dos. |
| [Carreras.kt:455](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L455) | Ver la posada de $ella de verdad | No identifica el paso de inicio de sesión. | Conectar con la posada de {nombre} |
| [Carreras.kt:457](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L457) | Ahora su posada es de mentira, para probar. Entra con Google y será la suya: sus carreras, sus pegatinas y la hucha de las dos. | «De mentira» resta valor a la partida local. | Estás viendo una posada de muestra. Entra con Google para ver la de {nombre} y compartir la hucha. |
| [Carreras.kt:467](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L467) | Esa cuenta no es de ninguna de las dos posadas. | Falta salida concreta. | Esta cuenta no está vinculada. Prueba con la cuenta del regalo. |
| [Carreras.kt:468](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L468) | Ahora no ha podido ser. ¿Hay conexión? | Atribuye el fallo a la red sin evidencia. | No se ha podido iniciar sesión. Puedes volver a intentarlo. |
| [PosadaViewModel.kt:58](../../../app/src/main/java/posadas/app/ui/PosadaViewModel.kt#L58) | Algo no ha salido bien: ${e.message} | Se muestra una excepción interna sin traducir. | No se ha podido guardar el cambio. Revisa cómo ha quedado antes de repetirlo. |

## Carreras, fichas y gráficas

| Archivo y línea | Texto actual | Problema | Propuesta |
|---|---|---|---|
| [Carreras.kt:127](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L127) | $ella todavía no ha salido. Cuando corra, su carrera aparecerá aquí. | Una lista vacía no demuestra inactividad. | Aquí aparecerán las salidas de {nombre} cuando se sincronicen. |
| [Carreras.kt:128](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L128) | Todavía no hay carreras. La primera abre otra habitación. | Falta una ayuda para la primera importación. | Aquí verás tus salidas. Si ya guardaste una, revisa la conexión con Health Connect. |
| [Carreras.kt:190](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L190) | 1 km más ágil | El número parece un recuento de tramos. | Tu kilómetro más rápido |
| [Carreras.kt:191](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L191) | 5 km más ágiles | Unidad sin contexto. | Tu mejor tiempo en 5 km |
| [Carreras.kt:192](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L192) | 10 km más ágiles | Mismo criterio que en 5 km. | Tu mejor tiempo en 10 km |
| [Carreras.kt:248](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L248) | Hoy ya habían contado dos salidas: esta queda en tu histórico | «Hoy» caduca y el mensaje cambia de persona en la ficha ajena. | Ese día ya habían contado dos salidas. Esta se guarda en el historial. |
| [Carreras.kt:335](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L335) | Cómo fue / Más arriba, más ágil | No explica qué eje se lee. | Ritmo durante la salida. Los tramos más rápidos se ven más arriba. |
| [Carreras.kt:350](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L350) | $ella no comparte su pulso. | No atribuir una ausencia a una decisión de la amiga. | El pulso no está visible en esta ficha. |
| [Carreras.kt:353](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L353) | Hoy había cuesta | Se ve también en salidas antiguas. | Desnivel positivo |
| [Carreras.kt:394](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L394) | Tiempo | Puede confundirse con hora de inicio. | Tiempo en movimiento |
| [Carreras.kt:398](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L398) | Parciales | Término técnico sin ejemplo. | Parciales por kilómetro |
| [Carreras.kt:413](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L413) | $nombre, lo ve la otra | Lectura de pantalla sin el nombre de la destinataria. | {dato}, visible para {nombre} |
| [Graficas.kt:99](../../../app/src/main/java/posadas/app/ui/Graficas.kt#L99) | Km por semana, de hace ${semanas.size - 1} semanas a esta:  | Evitar mayúscula de unidad y explicar el orden. | Kilómetros por semana, de la más antigua a la actual. |
| [Graficas.kt:164](../../../app/src/main/java/posadas/app/ui/Graficas.kt#L164) | Suave / A gusto / Alegre / Con fuerza / A tope | Sugiere una evaluación personal a partir de franjas estimadas. | Pulso por intervalos estimados. Leer los límites en pulsaciones por minuto. |
| [Ritual.kt:140](../../../app/src/main/java/posadas/app/ui/Ritual.kt#L140) | +${Avisos.km(d.kmParaLaOtra)} km para los cordones de ${d.nombreOtra} | El plural se confunde con dos barras. | Tu salida suma {km} km al cordón de {nombre}. |
| [CarrerasWorker.kt:95](../../../app/src/main/java/posadas/app/trabajo/CarrerasWorker.kt#L95) | ${posadas.app.ui.Avisos.km(km)} km más en tus cordones. | Con cero km anuncia progreso inexistente. | Si suma, «Tu cordón avanza {km} km». Si no, «Salida guardada en Carreras». |

## Puerta, visitas y avisos

| Archivo y línea | Texto actual | Problema | Propuesta |
|---|---|---|---|
| [Avisos.kt:39](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L39) | ${posadas.app.datos.Otra.nombre(p.soyMei)} te ha abierto la habitación ${it.habitacion.drop(1)} con sus kilómetros. | El cuarto pertenece a las dos aportaciones. | Con la ayuda de {nombre} se ha abierto la habitación {n}. |
| [Avisos.kt:47](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L47) | Ha llegado $quien. No hay sitio, pero espera en el banco largo. | «No hay sitio» contradice la espera disponible. | {nombre} te espera en el banco largo. |
| [Avisos.kt:54](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L54) | ¡Tu posada ha crecido! Ya es una posada ${posadas.app.ui.posada.Progreso.ETAPAS[(it.etapa - 1).coerceIn(0, 4)].lowercase()}. | La concatenación genera una frase forzada. | Tu bota estrena {detalle}. |
| [Avisos.kt:62](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L62) | Ya tiene cuarto. Ha pagado ${monedas(it.propinaC)} por su primera noche. | El ingreso al instalarse es una propina distinta de la noche. | Ya tiene cuarto. Te deja {cantidad} monedas al instalarse. |
| [Avisos.kt:63](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L63) | Le tienes cada vez más cariño: ${"♥".repeat(it.corazones)} | Atribuye a la jugadora un sentimiento. | {nombre} ya tiene {n} corazones. |
| [Avisos.kt:64](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L64) | El de paso se ha ido con una sonrisa: +${monedas(it.propinaC)} y una postal. | Masculino genérico y moneda sin unidad. | Tu visita de paso deja una postal y {cantidad} monedas. |
| [Avisos.kt:66](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L66) | Tus cordones han llegado a un ojal nuevo. | No indica qué se puede hacer. | Nuevo ojal en tu cordón. Mira qué se ha abierto. |
| [Avisos.kt:70](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L70) | Esa carrera no cuenta: ${it.motivo} | Suena a corrección de la carrera. | Salida guardada sin avanzar el cordón. {motivo} |
| [Avisos.kt:97](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L97) | $ella ha salido a correr ${nuevas.size} veces. Tus cordones lo notan. | El recuento ajeno puede acabar en una comparación. | Han llegado noticias de {nombre}. Vuestro cordón ha avanzado. |
| [Avisos.kt:98](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L98) | $ella ha salido a correr: ${km(nuevas[0].carrera.km)} km. Tus cordones lo notan. | La notificación expone la distancia en la pantalla bloqueada. | Una salida de {nombre} ha hecho avanzar tu cordón. |
| [Avisos.kt:99](../../../app/src/main/java/posadas/app/ui/Avisos.kt#L99) | $ella ha salido a correr. Tus cordones lo notan. | Evitar anunciar actividad sin avance. | Hay noticias de la posada de {nombre}. |
| [Celebracion.kt:129](../../../app/src/main/java/posadas/app/ui/Celebracion.kt#L129) | $n ha oído hablar de tu posada y ha venido a verla. No hay cuarto libre: espera en tu sillón y será ${if (ella) "la primera" else "el primero"} en entrar. | El nombre se usa para inferir género. | {nombre} ha venido a conocerte. Espera en tu sillón y tendrá el próximo cuarto. |
| [Celebracion.kt:130](../../../app/src/main/java/posadas/app/ui/Celebracion.kt#L130) | $n ha oído hablar de tu posada y ha venido a verla. Es de ${if (ella) "las ilustres" else "los ilustres"}: te contará su historia carta a carta. | El género depende de una lista de nombres. | {nombre} es una visita ilustre. Te contará su historia en cinco cartas. |
| [Celebracion.kt:132](../../../app/src/main/java/posadas/app/ui/Celebracion.kt#L132) | $n ha seguido tu rastro. Espera en el banco a que le des cuarto. | El rastro sugiere que se sigue la ubicación. | {nombre} ha oído tus pasos. Te espera en el banco. |
| [Celebracion.kt:184](../../../app/src/main/java/posadas/app/ui/Celebracion.kt#L184) | $nombre está ${if (Avisos.femenina(nombre)) "encantada" else "encantado"} con su ${Avisos.mueble(it.mueble)}" + if (it.deSuEstilo) ", ¡y es de su estilo!" else ". | Género inferido y posesivo delante de artículo. | A {nombre} le ha hecho ilusión {pieza con artículo}. |
| [Celebracion.kt:191](../../../app/src/main/java/posadas/app/ui/Celebracion.kt#L191) | Es suyo y de nadie más: no está en la tienda. | «Suyo y de nadie más» es ambiguo tras regalarlo. | Es un regalo exclusivo de {nombre}. No se vende en la tienda. |
| [Celebracion.kt:210](../../../app/src/main/java/posadas/app/ui/Celebracion.kt#L210) | ${it.aHuchaC / 100} van a la hucha de las dos. | División entera. Puede decir cero con una aportación real. | La hucha recibe {cantidad exacta} monedas. |
| [Ritual.kt:241](../../../app/src/main/java/posadas/app/ui/Ritual.kt#L241) | Alguien sigue tu rastro… | Evitar la idea de seguimiento. | Se oyen pasos en la entrada… |
| [Recuerdos.kt:61](../../../app/src/main/java/posadas/app/ui/Recuerdos.kt#L61) | Un recuerdo de la posada. | La alternativa puede dar a entender que se perdió el mensaje. | Una postal de recuerdo de esta visita. |
| [Recuerdos.kt:66](../../../app/src/main/java/posadas/app/ui/Recuerdos.kt#L66) | Aquí se está tan bien que he deshecho la maleta del todo. Gracias por el cuarto. | El texto de tres corazones puede repetirse al quinto. | Si falta la quinta carta, «Ya sé volver a esta puerta con los ojos cerrados. Gracias por hacerme sitio». |
| [Recuerdos.kt:101](../../../app/src/main/java/posadas/app/ui/Recuerdos.kt#L101) | al llegar a ${numeros[(c.numero - 1).coerceIn(0, 4)]} corazones | «Uno corazones» sería incorrecto si llega una carta de un corazón. | Con 1 corazón / Con {n} corazones |
| [Visita.kt:133](../../../app/src/main/java/posadas/app/ui/posada/Visita.kt#L133) | ${ella.residentes.size} huéspedes · ${ella.habitaciones.size} habitaciones · solo mirar | El recuento invita a comparar y la restricción suena seca. | Estás de visita. Puedes mirar los cuartos y dejar una pegatina. |
| [Visita.kt:151](../../../app/src/main/java/posadas/app/ui/posada/Visita.kt#L151) | La verá al abrir su posada. | La recepción exige sincronización. | La verá en su puerta cuando se sincronicen las posadas. |
| [Visita.kt:168](../../../app/src/main/java/posadas/app/ui/posada/Visita.kt#L168) | Se la dejas en la puerta. La verá al abrir su posada. | Repite la garantía de entrega inmediata. | Al sincronizarse, aparecerá en su puerta. Hoy llevas {n}. |
| [Mundo.kt:493](../../../app/src/main/java/posadas/app/ui/posada/Mundo.kt#L493) | Aún sin salidas | Una semana sin actividad parece una tarea pendiente. | La cometa de esta semana tiene los lazos en blanco. |

## Habitaciones y huéspedes

| Archivo y línea | Texto actual | Problema | Propuesta |
|---|---|---|---|
| [PantallaPosada.kt:233](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L233) | El tarro está casi lleno: lo que ya no quepa irá a la hucha de las dos. | La capacidad se presenta como urgencia. | Cuando se llena el tarro, el resto pasa a la hucha común. |
| [PantallaPosada.kt:275](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L275) | Tu primera carrera la abre. | La primera actividad no siempre es válida. | Tu primera salida válida abre esta habitación. |
| [PantallaPosada.kt:276](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L276) | Te faltan ${Avisos.km(it)} km de cordones para abrirla. Cuentan tus km y un cuarto de los de la otra. | «La otra» despersonaliza la ayuda. | Para abrirla quedan {km} km de cordón. Se suman tus kilómetros y un cuarto de los de {nombre}. |
| [PantallaPosada.kt:296](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L296) | Lo suyo | No se sabe si es una prenda o un objeto. | Sus gustos |
| [PantallaPosada.kt:304](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L304) | Aún no tienes nada así. Corre para desbloquear más páginas del catálogo. | Orden de correr para desbloquear. | En las próximas páginas del catálogo habrá más opciones. |
| [PantallaPosada.kt:316](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L316) | Decórala: quien llegue la elegirá según lo que tenga. | La asignación la hace la jugadora. | Habitación libre. Decórala y elige a quién dar la llave. |
| [PantallaPosada.kt:349](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L349) | No hay cuartos libres. | Estado bloqueado sin orientación. | Todos los cuartos están ocupados. Puedes mirar el siguiente ojal. |
| [PantallaPosada.kt:377](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L377) | Espera en el banco largo. En cuanto se libre la butaca o se abra un cuarto, es suyo. Si en dos noches no hay sitio, seguirá su viaje. | Distinguir la espera del banco largo de la plaza del sillón. | Puede esperar dos noches en el banco largo. Si se abre un cuarto o queda una butaca libre, pasará allí. |
| [PantallaPosada.kt:390](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L390) | Espera en tu sillón. No hay prisa: en cuanto se abra un cuarto, será para ${if (posadas.app.ui.Avisos.femenina(g.nombre)) "ella" else "él"}. | Pronombre decidido por nombre. | {nombre} espera en tu sillón. El próximo cuarto será para esta visita. |
| [PantallaPosada.kt:401](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L401) | Ya está atendido: mañana se irá contento. | Se presupone masculino. | Ya tiene lo que pidió. Mañana seguirá su viaje. |
| [PantallaPosada.kt:417](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L417) | No tengo nada | La acción registra la atención sin objeto en Motor.kt 282–291. | Atender sin prestar nada |
| [Escena.kt:649](../../../app/src/main/java/posadas/app/ui/posada/Escena.kt#L649) | ${resto.size} más esperan | Con una persona falla la concordancia. | Espera una visita más / Esperan {n} visitas más |
| [Pestanas.kt:105](../../../app/src/main/java/posadas/app/ui/Pestanas.kt#L105) | El catálogo está vacío. Corre para desbloquear páginas. | Imperativo que convierte el descanso en bloqueo. | El catálogo tendrá más páginas a medida que avance tu cordón. |
| [Pestanas.kt:134](../../../app/src/main/java/posadas/app/ui/Pestanas.kt#L134) | En el banco | Toda persona fuera de cuarto aparece en el banco. | Mostrar el lugar real. En el banco / En la butaca / En el sillón / En el banco largo |
| [Textos.kt:163](../../../app/src/main/java/posadas/app/ui/Textos.kt#L163) | La primera página está en blanco. Aquí irá la primera postal que recibas. | El texto generado solo anuncia postales. Cambiar vacio_album en el 14. | Aquí se guardarán tus cartas y postales. |
| [Pestanas.kt:170](../../../app/src/main/java/posadas/app/ui/Pestanas.kt#L170) | Aquí irán las postales. | El álbum también recibe cartas. | Aquí guardarás las cartas y las postales de tus visitas. |
| [Contenido.kt:398](../../../juego/src/main/kotlin/posadas/juego/Contenido.kt#L398) | Viene si alguna sale al amanecer o al atardecer y hay una luz de estilo noche en su posada. | «Amanecer» cambia con el año. La condición usa horas fijas. | Sal entre las 6 y las 9:59 o entre las 17 y las 21:59, con una luz de estilo noche en tu posada. |
| [Contenido.kt:399](../../../juego/src/main/kotlin/posadas/juego/Contenido.kt#L399) | Viene con quien sale con calma, más de 20 minutos a ritmo de paseo, y tiene una planta de bosque en casa. | «Con calma» no explica el ritmo mínimo del motor. | Una planta de bosque y una salida de más de 20 minutos, a 7:30 min/km o más despacio. |
| [Contenido.kt:401](../../../juego/src/main/kotlin/posadas/juego/Contenido.kt#L401) | Viene un día de lazo si hay un limonero en alguna posada. | Falta el jardín como ubicación admitida. | Salid el mismo día con un limonero en una de las posadas o en el jardín. |

## Tienda, armario y decoración

| Archivo y línea | Texto actual | Problema | Propuesta |
|---|---|---|---|
| [Armario.kt:88](../../../app/src/main/java/posadas/app/ui/posada/Armario.kt#L88) | Toca una prenda para probártela en el espejo. La ropa es para gustarse: no cambia nada del juego. | Explicación larga antes de tocar nada. | Toca una prenda para verla en el espejo. La ropa solo cambia el aspecto. |
| [Armario.kt:105](../../../app/src/main/java/posadas/app/ui/posada/Armario.kt#L105) | Probándotela | Fragmento sin indicar si se ha comprado. | En prueba |
| [Armario.kt:138](../../../app/src/main/java/posadas/app/ui/posada/Armario.kt#L138) | Comprarla y ponérmela · ${r.precio} | El precio carece de unidad. | Comprar y poner · {precio} monedas |
| [Decorar.kt:189](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L189) | Libre: quien llegue la elegirá por lo que tenga | Promete elección automática de cuarto. | Habitación libre. Tú eliges quién se instala aquí. |
| [Decorar.kt:245](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L245) | Toca la pared, el suelo, la ventana o un hueco de tiza, y elige abajo qué poner. | Falta indicar la selección en dos pasos. | Toca un hueco, la pared, el suelo o la ventana. Después elige una pieza abajo. |
| [Decorar.kt:250](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L250) | ${huesped.nombre} pasaría a ${textoCara(caraPrueba, fem)}: le gusta más lo que hay. | El adjetivo puede equivocarse y se oculta el perjuicio. | Con este cambio, a {nombre} le gustaría menos el cuarto. |
| [Decorar.kt:268](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L268) | Comprar y obra · ${m.precio + costeObra} | Acción incompleta y coste ambiguo. | Comprar y hacer la obra · {total} monedas |
| [Decorar.kt:285](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L285) | El suelo está desnudo. El primero no cuesta obra. | «No cuesta obra» puede sugerir suelo gratis. | El primer suelo se paga una vez, sin coste de obra. |
| [Decorar.kt:286](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L286) | La ventana aún no da a nada. La primera vista no cuesta obra. | No distingue comprar de instalar. | La primera vista no lleva coste de obra. Puedes elegir una que ya tengas. |
| [Decorar.kt:295](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L295) | Quitarlo (va al almacén) | Puede ser una cama o lámpara. | Guardar en el almacén |
| [Decorar.kt:316](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L316) | Nada más para ${NOMBRE_SITIO[s] ?: "aquí"} por ahora: corre para desbloquear páginas del catálogo. | Impone salir. | Por ahora has visto todas las opciones. Tu cordón abre más páginas. |
| [Decorar.kt:379](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L379) | Desde $umbral, lo que le haga ilusión puede dejarle encantado. Suben el encanto las capas, la lámpara, la cama, los huecos llenos y que todo sea de un estilo. | «Capas» es vocabulario de producción. | Desde {umbral} de encanto, un deseo puede dar la mayor alegría. Prueba con papel, suelo y vista del mismo estilo. |
| [Decorar.kt:392](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L392) | te faltan ${m.precio + costeObra - (e.monedasC / 100).toInt()} | El saldo no expresa unidad. | Faltan {n} monedas, incluida la obra si la hay. |
| [Mapeo.kt:35](../../../app/src/main/java/posadas/app/ui/posada/Mapeo.kt#L35) | algo blandito | Dos nombres para textil. | Algo mullido |
| [Mapeo.kt:38](../../../app/src/main/java/posadas/app/ui/posada/Mapeo.kt#L38) | algo mullidito | El diminutivo cambia el nombre del gusto. | Algo mullido |

## Recibidor y fachada

| Archivo y línea | Texto actual | Problema | Propuesta |
|---|---|---|---|
| [Progreso.kt:58](../../../app/src/main/java/posadas/app/ui/posada/Progreso.kt#L58) | La primera noche de cada huésped paga ×2,5 en vez de ×2. | El factor afecta a la instalación. La tarifa ordinaria sigue aparte. | La propina al instalarse pasa del doble a dos veces y media la tarifa. |
| [Progreso.kt:144](../../../app/src/main/java/posadas/app/ui/posada/Progreso.kt#L144) | Al recogerlo: 90 % para ti y 10 % a la hucha. En la hucha hay ${p.huchaC / 100}. | La cifra de hucha pierde céntimos. | Al recoger, recibes el 90 % y la hucha común el 10 %. Saldo común de {cantidad} monedas. |
| [Progreso.kt:183](../../../app/src/main/java/posadas/app/ui/posada/Progreso.kt#L183) | Decora cuartos, recibidor y fachada para la siguiente estrella. | Hoy hay mejoras del recibidor y también puntúa el jardín. | Para sumar estrellas, decora los cuartos, la fachada y el jardín o mejora el recibidor. |
| [Progreso.kt:187](../../../app/src/main/java/posadas/app/ui/posada/Progreso.kt#L187) | Ya es una posada de cuento. No le falta nada. | «No le falta nada» oculta la última personalización. | Has llegado a la última etapa. Puedes elegir los banderines. |
| [Progreso.kt:215](../../../app/src/main/java/posadas/app/ui/posada/Progreso.kt#L215) | Te faltan monedas para la obra. | No indica la diferencia. | Para la obra faltan {n} monedas. |
| [FachadaUi.kt:187](../../../app/src/main/java/posadas/app/ui/posada/FachadaUi.kt#L187) | Se ve desde la posada de $otra. Cada sitio que decores suma a tus estrellas. | Solo cuenta una variante de pago puesta en cada sitio. | Cada sitio con una versión distinta de la inicial suma puntos para tus estrellas. |
| [FachadaUi.kt:223](../../../app/src/main/java/posadas/app/ui/posada/FachadaUi.kt#L223) | No llegan las monedas | Sin importe. | Faltan {n} monedas para esta versión. |
| [Recibidor.kt:32](../../../juego/src/main/kotlin/posadas/juego/Recibidor.kt#L32) | antes, la tinaja | No explica la dependencia. | Primero necesitas la tinaja. |
| [Recibidor.kt:33](../../../juego/src/main/kotlin/posadas/juego/Recibidor.kt#L33) | con ${config.butacaHabitaciones} habitaciones abiertas | Frase incompleta. | Disponible al abrir {n} habitaciones. |
| [Recibidor.kt:115](../../../juego/src/main/kotlin/posadas/juego/Recibidor.kt#L115) | faltan {km} km de cordones | Unidad de juego en plural. | Quedan {km} km de cordón. |
| [Recibidor.kt:116](../../../juego/src/main/kotlin/posadas/juego/Recibidor.kt#L116) | pide ${s.estrellas} estrellas | «Pide» no explica el objetivo. | La obra se abre con {n} estrellas. |
| [Fachada.kt:57](../../../juego/src/main/kotlin/posadas/juego/Fachada.kt#L57) | no existe esa pieza | Error técnico para un cambio de catálogo. | Esta versión ya no está disponible. Vuelve a abrir la fachada. |
| [Fachada.kt:62](../../../juego/src/main/kotlin/posadas/juego/Fachada.kt#L62) | no llegan las monedas | Falta el saldo pendiente. | Te faltan {n} monedas para ponerla. |

## Jardín común

| Archivo y línea | Texto actual | Problema | Propuesta |
|---|---|---|---|
| [Jardin.kt:151](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L151) | Se le ve la carta cuando la otra te deja algo | No especifica la señal visual. | Cuando {nombre} te deja algo, asoma una carta en el buzón. |
| [Jardin.kt:168](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L168) | Es de las dos y se paga con la hucha común. Lo que pongas, ${Otra.nombre(p.soyMei)} lo verá en su móvil. | No reconoce posibles retrasos. | El jardín y la hucha son de las dos. Los cambios se comparten al sincronizar. |
| [Jardin.kt:177](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L177) | Da ${monedasConDecimal(renta)} cada noche a tu tarro, y también al suyo.  | El riego depende de cada posada. La cifra propia no garantiza la ajena. | Esta noche el jardín aporta {importe} a tu tarro. Cada posada recibe su parte según el riego. |
| [Jardin.kt:178](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L178) | Si corres esta semana, rinde la mitad más. | La segunda frase empuja a correr. | En una semana con salida, tu tarro recibe un 50 % más del jardín. |
| [Jardin.kt:181](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L181) | Dan monedas / Enseñan cosas / Lo bonito | «Enseñan cosas» es impreciso. | Dan monedas / Tienen una función / Decoran |
| [Jardin.kt:228](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L228) | Ahí no cabe. | No indica qué corregir. | Prueba en un espacio libre de {ancho} casillas. |
| [Jardin.kt:237](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L237) | Hucha común · ${p.huchaC / 100} monedas | Redondeo inconsistente. | Hucha común · {saldo exacto} monedas |
| [Jardin.kt:308](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L308) | Plantar por ${d.precio} monedas | Plantar una fuente resulta extraño. | Colocar por {precio} monedas |
| [Jardin.kt:114](../../../juego/src/main/kotlin/posadas/juego/Jardin.kt#L114) | Esa pieza no existe. | Detalle interno. | Esta pieza ya no está disponible. |
| [Jardin.kt:115](../../../juego/src/main/kotlin/posadas/juego/Jardin.kt#L115) | Ya tenéis ${d.articulo}: solo hay uno. | «Uno» no concuerda con colmena. | Ya tenéis esta pieza en el jardín. |
| [Jardin.kt:116](../../../juego/src/main/kotlin/posadas/juego/Jardin.kt#L116) | En la hucha no hay bastante todavía. | No indica que es saldo compartido. | Faltan {cantidad} monedas en la hucha común. |
| [PosadaViewModel.kt:217](../../../app/src/main/java/posadas/app/ui/PosadaViewModel.kt#L217) | ${d.nombre}, en el jardín. ${posadas.app.datos.Otra.nombre(p.soyMei)} lo verá al abrir la app. | No garantiza recepción al abrir. | Has colocado {pieza}. {nombre} lo verá al sincronizar. |
| [PosadaViewModel.kt:224](../../../app/src/main/java/posadas/app/ui/PosadaViewModel.kt#L224) | Ahí no cabe. | Sin pista de tamaño. | Elige un espacio libre para la pieza. |

## Mensajes del motor

| Archivo y línea | Texto actual | Problema | Propuesta |
|---|---|---|---|
| [Motor.kt:121](../../../juego/src/main/kotlin/posadas/juego/Motor.kt#L121) | anterior al 6 de enero de 2027 | No da la fecha desde la que se admite una salida. | La posada cuenta las salidas desde el 6 de enero de 2027. |
| [Motor.kt:122](../../../juego/src/main/kotlin/posadas/juego/Motor.kt#L122) | menos de 1 km y de 10 minutos | El doble negativo oculta que basta una condición. | La salida registrada no alcanzó ni 1 km ni 10 minutos en movimiento. |
| [Motor.kt:123](../../../juego/src/main/kotlin/posadas/juego/Motor.kt#L123) | ritmo de menos de 3:00 min/km | Describir la regla sin juzgar a quien corre. | El ritmo registrado es inferior a 3:00 min/km. Puedes revisar la sesión en tu app de ejercicio. |
| [Consultas.kt:158](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L158) | no llegan las monedas | Falta la diferencia y el origen del pago. | Te faltan {n} monedas personales. |
| [Consultas.kt:160](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L160) | no existe la habitación $habId | Expone el id técnico. | Esta habitación ya no está disponible. Vuelve a la posada. |
| [Consultas.kt:161](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L161) | no existe el mueble $mueble | Muestra la clave interna. | Esta pieza no está disponible. Elige otra en el catálogo. |
| [Consultas.kt:164](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L164) | no está en el catálogo | No identifica el catálogo personal. | Esta pieza aún no aparece en tu catálogo. |
| [Consultas.kt:169](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L169) | el cuarto está lleno: toca un hueco | Tocar un hueco vacío es imposible si está lleno. | Toca la pieza que quieras sustituir. |
| [Consultas.kt:178](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L178) | no está en el banco | La persona puede haber cambiado de lugar. | Esta visita ya no está en el banco. Busca su ficha en Huéspedes. |
| [Consultas.kt:179](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L179) | no existe la habitación | Sin acción para volver. | Elige otra habitación en la posada. |
| [Consultas.kt:180](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L180) | el cuarto está ocupado | Falta una salida. | Ese cuarto ya tiene huésped. Elige uno libre. |
| [Consultas.kt:189](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L189) | no es residente | «Residente» es un estado interno. | Esta visita ya no está en ese cuarto. |
| [Consultas.kt:190](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L190) | no tiene deseo | Un deseo oculto también llega aquí. | Ahora mismo no hay un deseo a la vista. |
| [Consultas.kt:191](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L191) | no existe el mueble | Motivo técnico. | Esta pieza ya no está disponible. |
| [Consultas.kt:192](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L192) | no es lo que pidió | Un conjunto puede fallar aunque una pieza sea válida. | Esta combinación aún no cumple el deseo. Revisa lo que falta. |
| [Consultas.kt:193](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L193) | no es lo que pidió | Falta orientación. | Busca una pieza que coincida con el deseo. |
| [Consultas.kt:200](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L200) | no existe la habitación | Cambio entre selección y confirmación. | Vuelve a elegir habitación. |
| [Consultas.kt:201](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L201) | no hay papel | «Papel» puede ser una carta. | Esta pared ya está sin papel pintado. |
| [Consultas.kt:202](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L202) | el hueco está vacío | Falta acción. | Elige una pieza para guardarla en el almacén. |
| [Consultas.kt:207](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L207) | no existe el mueble | Error al comprar. | Esta pieza ya no está disponible en la tienda. |
| [Consultas.kt:208](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L208) | no está en el catálogo | Distinguir tienda y almacén. | Esta pieza todavía no está en tu catálogo. |
| [Consultas.kt:214](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L214) | no hay nadie de paso | Comprueba un id, no todas las plazas. | Esta visita ya no está en la butaca. |
| [Consultas.kt:215](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L215) | no existe la habitación | Falta orientación. | Elige un cuarto disponible. |
| [Consultas.kt:216](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L216) | el cuarto está ocupado | Indicar qué ocurre con la visita. | Este cuarto ya tiene huésped. Puedes elegir otro. |
| [Consultas.kt:224](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L224) | no hay nadie de paso | Puede haber otra visita en la segunda plaza. | Esta visita ya ha dejado la butaca. |
| [Consultas.kt:225](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L225) | ya está atendido | Género supuesto. | Ya has atendido a esta visita. |
| [Consultas.kt:227](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L227) | no existe el mueble | Redacción interna. | Esa pieza no está disponible. |
| [Consultas.kt:228](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L228) | no es de su categoría | «Categoría» no coincide con la etiqueta de la ficha. | Busca algo de su gusto, por ejemplo {pieza}. |
| [Consultas.kt:229](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L229) | no está en el catálogo | No concreta el objeto. | La pieza aún no aparece en tu catálogo. |
| [Consultas.kt:230](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L230) | no está en el almacén | Puede estar colocada en un cuarto. | No hay una unidad libre en el almacén. |
| [Consultas.kt:235](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L235) | no hay página por elegir | Falta una explicación. | Ya has elegido todas las páginas disponibles. |
| [Consultas.kt:236](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L236) | no hay página de ese estilo | Indicar alternativa. | No quedan páginas de ese estilo. Prueba otro. |
| [Consultas.kt:242](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L242) | no existe la prenda | Mensaje técnico. | Esta prenda ya no está disponible. |
| [Consultas.kt:243](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L243) | aún no está a la venta | No todas las prendas son de compra. | Esta prenda se consigue más adelante. |
| [Consultas.kt:244](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L244) | ya la tienes | No indica dónde está. | Ya está en tu armario. |
| [Consultas.kt:252](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L252) | no existe la prenda | Falta recuperación. | Vuelve al armario para elegir otra prenda. |
| [Consultas.kt:253](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L253) | no la tienes | No se distingue posesión de prueba. | La estás probando. Aún no está en tu armario. |
| [Consultas.kt:254](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L254) | no va en ese hueco | No aplica el nombre del hueco. | Prueba esta prenda en {sitio}. |
| [Consultas.kt:261](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L261) | no existe la pieza | Objeto ambiguo. | Esta pieza de la bota no está disponible. |
| [Consultas.kt:262](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L262) | aún no está a la venta | Falta explicar el ojal. | Se abre con un nuevo ojal del cordón. |
| [Consultas.kt:263](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L263) | ya la tienes | Falta el destino. | Ya la tienes en la decoración exterior. |
| [Consultas.kt:267](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L267) | no existe el mueble | Es un regalo y no una compra. | No podemos abrir este regalo. Vuelve a la posada y revisa el buzón. |
| [Consultas.kt:272](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L272) | no existe esa mejora | No es un mueble. | Esta mejora del recibidor ya no está disponible. |
| [Consultas.kt:273](../../../juego/src/main/kotlin/posadas/juego/Consultas.kt#L273) | ya la tienes | Falta confirmar efecto. | La mejora ya está instalada en el recibidor. |

## Estados que faltan

| Archivo y línea | Texto actual | Problema | Propuesta |
|---|---|---|---|
| [Sincronizar.kt:33](../../../app/src/main/java/posadas/app/datos/Sincronizar.kt#L33) | Falta este estado | Un fallo de lectura acaba como lista vacía. Requiere estado de error distinto. | No hemos podido consultar Health Connect. Puedes volver a intentarlo en Carreras. |
| [Sincronizar.kt:37](../../../app/src/main/java/posadas/app/datos/Sincronizar.kt#L37) | Falta este estado | Distinguir consulta correcta sin novedades. | Última consulta a las {hora}. Sin salidas nuevas. |
| [Carreras.kt:111](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L111) | Falta este estado | La sincronización de salud es distinta de la conexión entre amigas. | Tu salida está en este móvil. Falta sincronizarla con la otra posada. |
| [Carreras.kt:384](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L384) | Falta este estado | Falta advertir de la diferencia entre visibilidad y datos enviados. | Ocultar una cifra cambia la ficha. La copia sincronizada puede conservarla. |
| [Carreras.kt:146](../../../app/src/main/java/posadas/app/ui/Carreras.kt#L146) | Falta este estado | Falta confirmación al cambiar permisos de vista sin red. | Cambio guardado aquí. La otra posada verá el cambio cuando se sincronice. |
| [Onboarding.kt:302](../../../app/src/main/java/posadas/app/ui/Onboarding.kt#L302) | Falta este estado | No se ve que las tiras continúan. | Desliza para ver más opciones. Puedes dejar el detalle en blanco. |
| [Pestanas.kt:88](../../../app/src/main/java/posadas/app/ui/Pestanas.kt#L88) | Falta este estado | Primer uso del almacén. | Compra aquí. Después toca un hueco del cuarto para colocar tu compra. |
| [Pestanas.kt:124](../../../app/src/main/java/posadas/app/ui/Pestanas.kt#L124) | Falta este estado | Si no hay visitas alojadas, separar del álbum vacío. | Hoy los cuartos están libres. Tus cartas siguen en el álbum. |
| [Decorar.kt:257](../../../app/src/main/java/posadas/app/ui/posada/Decorar.kt#L257) | Falta este estado | Explicar el efecto antes de retirar una pieza pedida. | Al guardar {pieza}, {nombre} perderá lo que pidió. ¿Quieres seguir? |
| [Progreso.kt:142](../../../app/src/main/java/posadas/app/ui/posada/Progreso.kt#L142) | Falta este estado | Tarro vacío al estrenarse. | Aquí aparecerá lo que dejen las visitas después de pasar la noche. |
| [Jardin.kt:168](../../../app/src/main/java/posadas/app/ui/posada/Jardin.kt#L168) | Falta este estado | Posible conflicto si ambas eligen la misma casilla. | La casilla ha cambiado. Revisa el jardín antes de elegir otra. |
| [Visita.kt:167](../../../app/src/main/java/posadas/app/ui/posada/Visita.kt#L167) | Falta este estado | Distinguir una pegatina en cola de una entregada. | Pegatina guardada en este móvil. Pendiente de enviar. |
| [Armario.kt:88](../../../app/src/main/java/posadas/app/ui/posada/Armario.kt#L88) | Falta este estado | Primer uso de una prenda bloqueada. | Puedes ver cómo queda antes de decidir. |
| [PantallaPosada.kt:349](../../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt#L349) | Falta este estado | Evitar confundir la espera con una pérdida de visita. | Toca a quien espera para ver dónde se queda. |

## Criterios de edición y cobertura

Revisados 65 fuentes Kotlin de app y juego. 194 intervenciones propuestas. Se mantienen los nombres de catálogo, frases de carta y títulos que ya funcionan. Los dos Jardin.kt se distinguen por el enlace. Editar las cadenas generadas desde su fuente del 14. Los mensajes de depuración no forman parte del regalo. Usar tú en acciones propias, vosotras en decisiones comunes y el nombre de la amiga en avisos. Probar TalkBack con cero, una y dos visitas, con la puerta sin conexión y al recuperar permisos.

## Glosario de las dos posadas

| Forma preferida | Uso |
|---|---|
| posada | La casa de cada amiga y el lugar al que vuelves. |
| bota | El edificio que crece y se decora. |
| posadera | El personaje elegido. Usar su nombre si se conoce. |
| habitación | Nombre de navegación y de la llave numerada. |
| cuarto | En diálogo y cartas, la misma habitación. |
| recibidor | Zona del mostrador y las esperas. |
| banco | Se elige habitación para quien espera aquí. |
| banco largo | Espera de hasta dos noches. |
| butaca | Plaza de una visita de paso. |
| sillón | Asiento de una visita ilustre sin cuarto. |
| visita de paso | Evitar «el de paso». |
| huésped | Usar el nombre o «quien se aloja» si el género es desconocido. |
| ilustre | Una visita con pista propia. |
| deseo | Lo que pide la visita ahora. |
| gusto | Preferencia que orienta la elección de una pieza. |
| estilo | Bosque, huerta, dulce, noche o marinero. Minúscula en frases. |
| encanto | Puntos de decoración de un cuarto o jardín. |
| estrellas | Valoración de la posada que permite ampliar la bota. |
| etapa | Aspecto alcanzado por la bota. |
| obra | Cambio que cuesta monedas. Indicar importe total. |
| almacén | Aquí se guardan piezas disponibles. |
| catálogo | Páginas abiertas en la tienda. |
| tarro | Lo que se recoge en el recibidor. |
| tinaja | Mejora que amplía el tarro. |
| hucha común | Dinero del jardín de las dos. En diálogo, «la hucha de las dos». |
| monedas | Indicar a quién pertenece el saldo. Usar singular con una. |
| cordón | Progreso propio con la ayuda de la amiga. Cordones para el dibujo físico. |
| ojal | Punto del cordón que abre algo. |
| lazo | Vínculo compartido y espacio del jardín. |
| día de lazo | Las dos salieron el mismo día. |
| salida | Actividad registrada. Carreras es la pestaña. |
| tiempo en movimiento | Duración descontando las pausas registradas. |
| ritmo | Minutos por kilómetro. Ejemplo, 7:30 min/km. |
| parciales | Tiempo de cada tramo de la salida. |
| distancia | Coma decimal y espacio antes de la unidad, 2,5 km. |
| sincronizar | Actualizar los datos entre los dos móviles. Distinguir de consultar Health Connect. |
| álbum | Lugar de cartas, postales y recuerdos. |
| pegatina | La que se deja en la puerta. No confundir con una postal. |
