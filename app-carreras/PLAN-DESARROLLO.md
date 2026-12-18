# Plan de desarrollo · «Las dos posadas» (app Android)

El documento que manda es `diseno-juego/GDD.md`, sección 19 («Plan de implementación v1»), y los números están en `diseno-juego/simulacion.py`. Este archivo lleva el **estado real** y lo que se decide al construir.

**Prioridad (decidida por el usuario, 17 dic):** primero una versión **jugable**. El pulido estético va al final. El estilo irá hacia el 1 (lápiz), el 3 (cute) o un híbrido; lo elige una crítica y se puede cambiar.

**Regla de trabajo:** cada paso se cierra con una evaluación (tests, build y prueba en el navegador o el emulador) y una crítica breve, apuntada abajo, antes de pasar al siguiente. No se hacen commits ni se publica nada sin permiso.

> **17 dic, tarde: revisión 1 de David.** El plan que manda a partir de ahora está en [`REVISION-1.md`](REVISION-1.md): el mundo con zoom (bota · jardín · bota), cuartos con capas, el bucle de decorar rehecho, Carreras como app principal, el jardín de las dos y la lista de pendientes. Lo de abajo es el historial.

## Estado

| # | Paso | Estado | Evaluación |
|---|---|---|---|
| 0 | Elegir dirección de estilo (crítica entre lápiz, cute e híbrido) | ✅ | Híbrido **«Lápiz y caramelo»** (formas cute + trazo granate tembloroso + grano de papel + boceto a grafito para lo que no tienes). Reglas en `ESTILO.md` |
| 1 | Esqueleto Gradle: `:app` (Compose) y `:juego` (Kotlin puro), que compile | ✅ | AGP 9.2.1, Kotlin 2.2.21, compileSdk 37 (lo exige Compose 1.12). APK debug instalado en el emulador. Fuentes subconjuntadas (~210 KB) con licencias OFL |
| 2 | Motor `:juego`: GameConfig, contenido, estado, carrera, noches, acciones, «cara si…», con tests unitarios y de paridad contra `simulacion.py --traza` | ✅ | **50 tests** en verde: 41 de reglas (uno por punto de 19.1), una partida de 40 días con 20 semillas y 8 trazas de paridad (16 posadas día a día). Diferencias abiertas en `juego/API.md` |
| 3 | Guardado local: la posada en un archivo JSON con una sola puerta de escritura (`avanzar`) | ✅ | `datos/Repositorio.kt`: `avanzar` con mutex y escritura atómica (tmp + rename). `Partida` guarda posada, carreras, km de la otra, hucha y preferencias |
| 4 | **Jugable con cajas grises:** la posada, las llegadas, elegir cuarto, deseos, tarro, tienda, almacén, decorar tocando, cordones, de paso, y un botón de depuración «simular carrera» | ✅ | Probado en el emulador de punta a punta: bienvenida → Melchora al banco → cuarto 1 (paga 12) → deseo cumplido (−30 +25) → 2 carreras (abre el cuarto 2, llega Cosme, Fermín de paso) → pasa un día (tarro, deseo nuevo). Ver crítica abajo |
| 5 | Carreras: totales de semana, mes y año, «Juntas este año», récord en positivo, las mías y las suyas, detalle (pantalla 20) y «Mis datos» con «lo veo yo / lo ve la otra» | ✅ | Probado con 4 carreras de Health Connect (una en bici que no entra, una tercera del día que no cuenta) y dos suyas |
| 6 | Health Connect: permisos, lectura, worker de 15 min, duplicados y topes | 🟡 | Hecho y probado en el emulador (Android 16) con el módulo `:probador`, que escribe carreras como Samsung Health. **Falta la prueba en un Samsung real** |
| 7 | Firebase: Auth con Google, posada en Firestore, la posada de la otra, buzón y pegatinas (**hace falta que el usuario cree el proyecto de Firebase**) | ⬜ | — |
| 8 | Onboarding (dedicatoria, posadera, permisos) y avisos | 🟡 | Local hecho (8a y 8b) y avisos tras cada carrera importada. Falta el texto de la carta y el inicio de sesión (paso 7) |
| 9 | Arte con el estilo elegido, por orden: zapatilla y cuarto, posaderas, 4 especies, muebles, interfaz, ropa, Melchora | 🟡 | **Muebles ✅** (los 43, dibujados en código: `arte/Muebles.kt`) e **icono de la app ✅** (adaptable y temático). **Ropa ✅** (paso 4g). Falta: Melchora en postal, la ruta en el ritual, retocar botijo y caracola, pulido general |
| 10 | Prueba con dos móviles, APK firmado y entrega | ⬜ | — |
| B1 | **Carreras:** ficha completa con Health Connect (pulso, velocidad, parciales, pausas, desnivel, pasos, ruta), resumen de 12 semanas, mejores marcas, lista por semanas y «Mis datos» ampliado | ✅ | Probado en el emulador con una carrera completa del probador. Falta la ruta de otras apps (permiso por carrera) y verlo en el Samsung real (B3) |
| B2 | **Firebase:** entrar con Google, las dos posadas de verdad, sus carreras (filtradas por lo que comparte), pegatinas por el buzón, la hucha común y avisos de la otra | 🟡 | Hecho; consola lista (David, 17 dic). Falta probar el login con una cuenta de Google |
| C1 | **Cuartos:** un solo dibujo para la bota y el primer plano, zoom de verdad, luz según la hora | ✅ (estructura) | Probado en el emulador. El dibujo de la caja, papeles, suelos y piezas grandes puede mejorarlo otro modelo: `diseno-juego/prompt-arte-cuartos.md` |
| A1-A4 | **Revisión 1, fase A:** huecos con tipo, capas y encanto en el motor; el mundo bota · jardín · bota con zoom; el cuarto ampliado como diorama | ✅ | Probado en el emulador (crítica abajo). Encantados en junio, 15 % frente a 55-65 %: pendiente de ajuste (A5) |

| 4b | Respuesta y celebración: contador que rueda, momentos (deseo cumplido, otra habitación, llaman a la puerta, corazones, tarro) en cola, caras distinguibles, paisaje (loma y nubes) | ✅ | Probado en el emulador: una carrera de 6,1 km encadena «¡Otra habitación!» y «¡Llaman a la puerta!» |
| 4c | Restos de 4b: banco con 3 sitios y «+N», aviso que dice qué hacer ahora y abre la hoja, cuarto que pasa de boceto a color al abrirse | ✅ | Probado en el emulador (partida nueva: 1.ª carrera abre el cuarto 2 y se revela tras la tarjeta) |
| 4d | Visitar la posada de la otra: su posada (simulada en local con el motor y una jugadora automática), solo mirar, fichas de sus huéspedes y 4 pegatinas para su puerta; su zapatilla pequeña enseña sus cuartos abiertos | ✅ | Probado en el emulador: «Ella 3 km» ×2 → su posada con 3 cuartos → ficha de Fuensanta → pegatina de corazón |
| 8a | Onboarding local (GDD §10): carta que se abre sola, quién eres, tu posadera (3 pelajes tocando a cada una, nombre, estilo favorito con 3 tarjetas) | ✅ | Probado en el emulador con Cristina: ardilla gris, «Bosque» → Nicasio en el banco y «Bosque · página 1» en la tienda. Faltan el inicio de sesión (paso 7) y los permisos (paso 6) |
| 8b | Permisos al final del onboarding (GDD §10, minuto 6:30): carreras (Health Connect), avisos y «que no se duerma» (batería), cada uno con para qué sirve | ✅ | Probado desde cero: cada tarjeta pasa a «Listo» en verde; al abrir la posada se importan las carreras que ya hubiera ese día |
| 4e | El cuarto ampliado (GDD pantalla 11): huecos de tiza y la pared, catálogo y almacén abajo; tocar un hueco y luego un mueble; el cuarto enseña cómo quedaría y la cara del huésped en vivo | ✅ | Probado: el tarro de galletas en el hueco 1 → «Melchora pasaría a contento» con la cara ya sonriendo; comprar y poner cumple el deseo (162 → 157 con propina); el papel de fresas tiñe la pared en la prueba |
| 4f | Tras correr (GDD 1.4 y pantalla 13): ritual de 3-4 s con la distancia que sube, el tiempo y «+X km para los cordones de la otra»; «¡Otra habitación!» si la abrió; la llegada con el rastro punteado y la llamada | ✅ | Probado: 3,4 km → ritual → Eusebio sigue el rastro, «toc, toc», viene de paso → la posada con los cordones avanzados. La 3.ª carrera del día enseña solo el ritual (no trae a nadie) |
| 4g | El armario de la posadera (GDD 7.2-7.3): espejo con vista previa, pestañas de cabeza y cuello, probar antes de comprar; la ropa se ve en la posada | ✅ | Probado: gorro de lana probado en el espejo → «Comprarla y ponérmela · 80» (157 → 77) → Mei lo lleva en su cuarto, con la bufanda de cordón. Sin los 3 conjuntos con nombre (v1.1) |

## Lo que necesito del usuario
- **Probar Health Connect en un Samsung:** instalar el APK de depuración, dar permisos desde Carreras, salir a correr 1 km con Samsung Health y abrir la app. Si no aparece, mirar en Samsung Health → Ajustes → Health Connect que la sincronización esté activa. (cuando pueda)
- **Firebase:** crear el proyecto (plan Spark), activar Google Sign-In y Firestore, y dejar `google-services.json` en `app-carreras/app/`. Hasta entonces, la app funciona en local.
- **Un Samsung** con Samsung Health y Health Connect para probar la importación.
- Las fechas de cumpleaños (GDD 16.5) y **el texto de la carta de bienvenida** (hay un hueco provisional en `ui/Onboarding.kt`, `DEDICATORIA_PROVISIONAL`). ¿Una carta para las dos o una para cada una?

## Diario
- **17 dic, madrugada.** Terminado el GDD v3 (investigación + 2 rondas de crítica). Arranca el desarrollo.

- **17 dic, 1–3 h.** Estilo decidido por crítica: «Lápiz y caramelo» (`ESTILO.md`). Esqueleto en verde. Primera escena de la zapatilla en el emulador.
- **17 dic, 4 h.** El motor (`:juego`) termina con 50 tests y paridad con el script. La app ya juega con el motor real: guardado local, mapeo estado → escena, pantalla Posada con barra de monedas y cordones, aviso, «Salir a correr» y 4 pestañas (Posada, Tienda, Huéspedes, Carreras), hojas para elegir cuarto, ficha y deseo, decorar, de paso y tarro, y un panel de pruebas (correr, la otra corre, pasa un día, empezar de 0).

## Crítica del paso 4 (17 dic)
**Lo que funciona.** El bucle se entiende sin explicación: alguien espera, le das cuarto, piensa algo, se lo das y paga. Que cada opción enseñe la cara que pondría («→ contento») convierte decorar en una decisión, no en una lista. La zapatilla con cuartos bloqueados a grafito y «1,0 km» dice qué falta sin texto.
**Lo que falla (por orden).**
1. **No hay celebración.** Cumplir un deseo o abrir un cuarto solo cambia una frase del aviso. Hace falta un momento: monedas que saltan al contador, corazón que se llena, el cuarto que pasa de boceto a color. Es lo que más «juego» da por menos trabajo → siguiente paso.
2. **Caras casi iguales.** A gusto y contento se distinguen poco en la escena; la cara es la noticia principal del juego. Afinar los ojos/boca en `Chibi.kt`.
3. **Hueco vacío** encima y debajo de la zapatilla en pantallas altas. Probar: el aviso flotando sobre el cielo y la escena algo mayor, o el suelo/hierba llenando la base.
4. **Especies sin dibujo** (topo, oveja, pato, petirrojo, Melchora-camella) salen como ratón. Decidir `GameConfig.SOLO_ARTE_V1` (sin topo ni camino de las dos) o dibujarlas.
5. Las hojas son listas largas; la de decorar debería agrupar por hueco y enseñar primero lo del almacén.
6. Tienda sin iconos dibujados: fichas por categoría provisionales (paso 9).
**Decisión pendiente (motor):** usar `GameConfig.SOLO_ARTE_V1` en la app, que se ajusta al arte de la v1 del GDD. Propuesta: sí, salvo que se quiera dibujar topo y camino de invierno.

- **17 dic, 5 h.** Paso 4b: celebraciones en cola a partir de los eventos del motor (tarjeta que cae con rebote, monedas y corazones que saltan, vibración, se va sola o al tocar), contador de monedas que rueda y bota, caras rehechas (a gusto: ojos entornados; contento: ojos grandes con brillo y boca «w»; encantado: saltito), y la zapatilla apoyada en una loma con nubes. **Build fuera de Synology Drive**: el sincronizado bloqueaba la caché de Kotlin; ahora se compila en `%LOCALAPPDATA%\posadas-build` (el APK está en `posadas-build/app/outputs/apk/debug/`).

## Crítica del paso 4b (17 dic)
**Mejor.** Ahora cada cosa buena *se siente*: correr y volver tiene recompensa visible. Las tres caras se leen a 64 dp; en la escena (42 dp) contento y a gusto ya se distinguen por el brillo.
**Pendiente (por orden).**
1. **El banco solo enseña 2.** Con 3 esperando, la tercera no se ve: poner «+1» o un tercer sitio en el banco.
2. **El cuarto que se abre no cambia de boceto a color** con animación (ESTILO.md §6). Es el siguiente pulido de la escena.
3. **El aviso de arriba se queda viejo** («¡Se ha abierto otra habitación!» horas después). Que caduque o que diga lo más útil ahora («Cosme espera cuarto»).
4. Hoja de decorar demasiado larga (ver crítica del paso 4).
5. **Siguiente bloque jugable:** visitar la posada de la otra (de momento en local, con una posada simulada) y onboarding mínimo (nombre, pelaje). Firebase espera al proyecto del usuario.

- **17 dic, 5 h 30.** Paso 4c. El aviso ya no repite noticias (eso lo hacen las celebraciones): dice lo más útil ahora, por orden (quién espera en el banco → el de paso → tarro casi lleno → un deseo → monedas en el tarro), y al tocarlo abre la hoja que lo resuelve. El banco sienta a 3 (más pequeños) y, si hay más, «+N».

## Crítica del paso 4c (17 dic)
- **Aviso:** es el cambio que más ayuda a jugar: siempre hay un «Ver» que lleva a la siguiente acción. Riesgo: que se sienta como una lista de tareas. Mantener el tono («sueña con…», «le apetece…») y nunca contar lo que falta por hacer.
- **Revelado:** funciona pero es sutil, porque un cuarto vacío es crema sobre crema. Ganará con el papel pintado y los muebles dibujados (paso 9). No tocar más ahora.
- **El tercero del banco** pisa un poco el mostrador. Aceptable hasta el arte final del recibidor.
- **Siguiente:** (a) visitar la posada de la otra con una posada simulada en local (el lazo ya invita a tocarla y no hace nada) y (b) onboarding mínimo: nombre de la posadera, pelaje y dedicatoria. Después, Health Connect (paso 6).

- **17 dic, 6 h.** Paso 4d: visitas. `datos/Otra.kt` simula a la otra con el motor real y una jugadora automática (coloca a quien espera, cumple deseos con lo más barato, recoge el tarro, atiende al de paso). «Ella 3 km» ahora la hace correr de verdad (con sus topes) y sus km contados son los que suman a mis cordones. Tocar su zapatilla abre «La posada de Cristina»: solo sus cuartos abiertos (GDD §98, I1), fichas de solo lectura y 4 pegatinas dibujadas (corazón, margarita, seta, fresa), una de cada al día. Con Firebase, `Otra.kt` se sustituye por la lectura de `posadas/{uidOtra}` y las pegatinas van por el buzón.

## Crítica del paso 4d (17 dic)
- **Funciona y se siente suyo:** su lona lavanda, su ardilla, sus huéspedes. Que su zapatilla pequeña se encienda cuarto a cuarto en mi pantalla hace que la otra esté presente sin mirar números.
- **La parte de arriba de su zapatilla queda vacía** cuando tiene pocos cuartos: se ve «hueca», no «terminada». En el arte (paso 9), pintar ahí pared con ventanita y hiedra en vez de dejar la lona lisa.
- **Faltan de §687:** «pasar a saludar» (+1 de amistad a sus huéspedes una vez al día y la huellita en su puerta) y ver las pegatinas que *ella* me deja. Las dos necesitan el buzón → van con Firebase (paso 7). Mientras, se pueden simular igual que su posada.
- **Siguiente:** onboarding mínimo (nombre de la posadera, pelaje y la dedicatoria de David, GDD §832) y luego Health Connect (paso 6), que es lo que convierte esto en una app de correr de verdad.

- **17 dic, 6 h 30.** Paso 8a: onboarding local. La carta (fuente Mali, papel ladeado) se despliega sola y luego aparece «Abrir la posada»; después «¿Quién abre esta?» y «Tu posadera»: los pelajes se eligen tocando a la posadera en miniatura (no círculos de color), nombre con un campo propio sin Material y estilo favorito con tarjetas del color de su papel. Atrás vuelve un paso. El aviso del tarro casi lleno ya no mete prisa (GDD §11 prohíbe «tu tarro está lleno»): «lo que ya no quepa irá a la hucha de las dos».

## Crítica del paso 8a (17 dic)
- **Bien:** en tres pantallas sabes quién eres y tu posadera ya es tuya; el estilo elegido se nota al instante en la tienda.
- **La carta es la pantalla más importante del regalo y ahora es un panel con texto.** En el pulido: papel de carta (pieza del 19.7) con renglones, un sello o lacre, y que el texto aparezca como escrito a mano poco a poco. Necesita el texto de David.
- **A Cristina le falta el guiño de Melchora** (GDD §10: su primer huésped trae «una postal de Melchora en la maleta», y el 7 de enero el roscón por el buzón). Va con el buzón (paso 7), pero la postal de la maleta se puede hacer ya en local.
- **Sin tutorial guiado:** el aviso «Ver» basta para avanzar, pero el GDD pide enseñar la regla en un gesto (el tarro de galletas → contento). Probar una flecha dibujada a mano que señale a Melchora la primera vez.
- **Siguiente:** Health Connect (paso 6). Se puede programar y probar a medias en el emulador (Health Connect viene en Android 14+ y admite datos de prueba); la prueba real necesita el Samsung.

- **17 dic, 7 h.** Paso 6: Health Connect.
  - `datos/Salud.kt` lee sesiones de correr (y cinta), ignora las de la propia app y suma la distancia de la misma app dentro de la sesión; el tiempo descuenta las pausas. El id es `hc-<id del registro>`.
  - `datos/Sincronizar.kt` importa al abrir y desde el worker. Antes del 6 de enero (o con «Pasa un día») las fechas se mueven al día de juego para poder probar; con la app de verdad el desfase es 0 y lee desde el 6 de enero.
  - `datos/Pasos.kt` reúne los pasos que comparten pantalla y worker, y `Repositorio.de()` es único por proceso para que los dos usen el mismo cerrojo.
  - `trabajo/CarrerasWorker.kt`: cada 15 min pone la posada al día e importa; si llega una carrera, un aviso («Tu carrera ya está en la posada» · «Ginés llama a la puerta»).
  - Pantalla de privacidad que exige Health Connect (`PrivacidadActivity`), banner amable en Carreras («No vemos tus carreras de Samsung. ¿Lo miramos?») que pide lectura, segundo plano y avisos, en ese orden.
  - **Probado:** permisos del sistema; una carrera de 3,4 km abre la habitación 2 y trae huésped; no hay duplicados («2 leídas, 1 nueva»); una salida en bici de 9 km no cuenta; con la app cerrada el worker importa y llega el aviso.
  - **Fallo encontrado y arreglado:** la distancia por `aggregate` volvía vacía en el emulador; ahora se leen los `DistanceRecord` de la sesión y se suman.

## Crítica del paso 6 (17 dic)
- **Bien:** el camino completo funciona sin abrir la app, que es la promesa del GDD («no hace falta abrir nada»). Los textos no culpan.
- **El riesgo sigue vivo hasta probarlo en un Samsung:** si Samsung Health no escribe `DistanceRecord` junto a la sesión, la carrera se ignora. Plan B si pasa: leer `StepsRecord` o la distancia del resumen del día; decidirlo con datos reales. **Es lo primero que hay que probar cuando David tenga el móvil a mano** (instalar el APK, correr 1 km, abrir la app).
- **El aviso usa el icono genérico de Android:** falta el icono de la app (va con el arte, paso 9).
- **Si la carrera llega con la app abierta por el worker,** la pantalla se actualiza pero sin celebración. Poco probable (la app importa al abrir), pero se puede escuchar el repositorio y celebrar.
- **El botón de permisos del onboarding (GDD §10, minuto 6:30) aún no existe:** hoy se piden desde Carreras. Llevar el mismo banner al final del onboarding, con el paso guiado de Samsung Health, y el de batería.
- **Siguiente:** el paso guiado de permisos al final del onboarding y la pestaña de carreras con el detalle (paso 5); luego Firebase (paso 7) en cuanto David cree el proyecto.

- **17 dic, 7 h 30.** Paso 8b: «Antes de abrir», tras la posadera. Tres tarjetas (carreras, avisos, que no se duerma) con su botón y el texto de para qué es; ninguna obliga. La batería pide directamente la exención (la app no va a Google Play) y explica la ruta de Samsung («Apps que nunca se suspenden»). La posadera elegida se guarda al girar la pantalla. Al abrir la posada se importa lo que ya haya en Health Connect desde ese día, por si corre el 6 antes de abrir el regalo.
  - **Fallo encontrado y arreglado:** el botón ocupaba toda la fila y el texto salía letra a letra; ahora el botón va debajo del texto.

## Crítica del paso 8b (17 dic)
- **Bien:** explica cada permiso antes de pedirlo, en su idioma y sin culpa; las tres en una pantalla y con estado visible.
- **Los diálogos del sistema salen en inglés en el emulador;** en sus Samsung saldrán en español. No hay nada que hacer.
- **El paso guiado de Samsung Health es solo texto.** Con capturas reales de su móvil (cuando David lo pruebe) se puede dibujar un mini paso a paso.
- **Si corre antes de abrir el regalo, la primera celebración tapa el tutorial de Melchora.** Poco probable el 6 de enero; si pasa, mejor guardar los momentos hasta que Melchora tenga cuarto.
- **Siguiente:** el detalle de carrera (paso 5: distancia, tiempo, ritmo si está encendido y «trajo a…») y lo que ve la otra de mis carreras.

- **17 dic, 8 h.** Paso 5 terminado: la pestaña Carreras pasa a `ui/Carreras.kt`.
  - Totales de semana, mes y año (km, salidas y tiempo), «Juntas este año» y «Tu salida más larga» (contra una misma).
  - Selector «Mías / De Cristina»; de ella solo se ve lo que comparte (`Partida.datosOtra`, por defecto distancia y tiempo).
  - Detalle en hoja: fecha larga, hora y origen, cifras grandes, quién trajo y cuántos km contaron para los cordones.
  - «Mis datos» con dos columnas (GDD 8.2); «lo ve la otra» se apaga sola si apagas «lo veo yo».
  - **Dos fallos encontrados al mirar el detalle y arreglados:**
    - la distancia sumaba registros de otras sesiones solapadas (una de 3,4 km salía de 18,5); ahora se toma el registro que coincide con la sesión, luego los que caben enteros y, si no, la parte proporcional;
    - las carreras que el motor descarta (ritmo de coche) contaban en los totales; ahora se marcan y se quedan fuera.

## Crítica del paso 5 (17 dic)
- **Bien:** todo en positivo, sin comparar a las dos lado a lado (solo la suma «Juntas»). El detalle explica por qué una carrera no contó sin hacer sentir mal («queda en tu histórico»).
- **Los tres totales son iguales la primera semana:** ruido. Se puede enseñar solo «esta semana» hasta que cambie el mes.
- **Falta el calendario de sellos** (GDD 8.3: semanas con salida) y el texto del récord cuando la del día lo es («la de hoy es tu salida más larga» está, sin celebración). Va con el pulido.
- **Lo que ella comparte es una simulación** (`datosOtra` fijo). Con Firebase, sus interruptores viajarán con su posada.
- **Siguiente:** Firebase necesita que David cree el proyecto. Mientras, quedan por delante el cuarto ampliado (decorar por huecos, pantalla 11) y la cola de momentos «tras correr» (pantalla 13: el rastro y la llamada), que son lo más jugable que falta.

- **17 dic, 8 h 50.** Paso 4e: `ui/posada/Decorar.kt`. La hoja del cuarto se queda con el huésped, sus hojitas y su deseo, más «Decorar el cuarto». La pantalla de decorar tiene:
  - el cuarto grande con el color del papel, el suelo, los huecos de tiza (discontinua si están libres, continua si están elegidos) y la pared como hueco aparte;
  - un panel que dice qué pasaría, con «Comprar y poner · 30» u «Otro», y «Quitarlo» si el hueco está ocupado;
  - abajo, primero el almacén y luego la tienda, solo papeles si eliges la pared; lo que pidió el huésped sale primero con «le haría ilusión».
- **Fallos encontrados y arreglados:**
  - **La cara prevista para lo que pidió salía «a gusto»** porque `caraSi` no cuenta el deseo cumplido; ahora sale de `opcionesDeseo`.
  - **`BotonGordito` se estiraba siempre a todo el ancho** (el mismo fallo de la pantalla de permisos). Ahora solo se estira si se le pide.
  - **Concordancia:** «Melchora está encantado» → «encantada». `Avisos.femenina()` mira la lista de nombres; `textoCara` y `ChipCara` concuerdan. La celebración dice «con su tarro de galletas».

## Crítica del paso 4e (17 dic)
- **Bien:** es el puzle del GDD en un gesto, y se entiende sin tutorial: hueco → mueble → «pasaría a contenta» → poner.
- **Los muebles son iconos de categoría,** no dibujos: en el cuarto grande se nota más que en la zapatilla. Es lo primero del arte (paso 9): un dibujo por mueble en el estilo lápiz y caramelo.
- **El mueble a prueba debería verse distinto** (más claro o con un brillo). Hoy el alfa apenas se nota sobre el icono.
- **No hay «deshacer»:** quitar lleva al almacén, así que no se pierde nada, pero un «vuelve a ponerlo» tras quitar sería amable.
- **Siguiente:** la cola «tras correr» (pantalla 13: el ritual de 3-4 s, el rastro y la llamada, los cordones) para que correr se sienta como el momento grande del juego.

- **17 dic, 9 h 15.** Paso 4f: `ui/Ritual.kt`.
  - `RitualCarrera`: papel a pantalla completa, «Tus 3,4 km por la tarde», la cifra grande que sube, el tiempo en movimiento y «+0,9 km para los cordones de Cristina» (sienta bien darlo).
  - `LlegadaPuerta`: tarjeta con el suelo, el rastro punteado que se dibuja (`PathMeasure`), el huésped que lo sigue a saltitos, la puerta en un trozo de lona de su zapatilla que tiembla con «toc, toc» y la frase según el destino (banco, de paso o postal).
  - `Momentos.todos` pone primero el ritual, luego «¡Otra habitación!» y luego la llegada; la tarjeta antigua de «¡Llaman a la puerta!» ya no sale tras una carrera. Todo se salta tocando.

## Crítica del paso 4f (17 dic)
- **Bien:** correr por fin tiene su momento propio y en el orden del GDD (los cordones avanzan antes de la llamada). El rastro y la puerta cuentan la fantasía de la app sin texto.
- **El ritual es una hoja casi vacía:** falta la ruta (si Samsung la da), un sello de fecha o unas huellas dibujadas. Con el arte.
- **Si llegan varias carreras a la vez** (Health Connect con la app cerrada), solo se celebra la última; las demás se ven en Carreras. Está bien así: el GDD pide como mucho tres momentos.
- **El huésped de paso y el que va al banco salen con la misma animación;** el de paso podría entrar con su maleta hasta la butaca. Pulido.
- **Siguiente:** con lo jugable ya completo en local, toca **Firebase** (paso 7) si David crea el proyecto; si no, el **arte** (paso 9): muebles dibujados, el armario de la posadera y el icono de la app.

- **17 dic, 9 h 45.** Paso 9 (arte), primera parte.
  - `arte/Muebles.kt`: los 43 muebles dibujados a mano en código, con la línea granate de la posada, relleno plano y como mucho tres colores por pieza. Los papeles se ven como un rollo con su dibujito.
  - Sustituyen a los iconos de categoría en la tienda, el catálogo de decorar, los huecos del cuarto, la zapatilla y los bocadillos de deseo cuando piden un mueble concreto. Los deseos genéricos («algo de luz») siguen con su icono de categoría.
  - Icono de la app (`mipmap-anydpi-v26`): la zapatilla menta con puerta, ventanita encendida, chimenea y el lazo lavanda, sobre el color del cielo; con capa monocroma para los iconos temáticos de Android 13+.
  - En el panel de pruebas, un «Muestrario de muebles» para revisarlos todos de un vistazo. Solo sale en depuración.

## Crítica del paso 9a (17 dic)
- **Bien:** cada mueble es él mismo y se reconoce en tamaño sello (el farolillo de seta, la tarta, el roscón, el belén). Por fin la tienda da ganas de comprar. Todos comparten trazo y paleta con la zapatilla, así que no parece un pack de iconos.
- **Retocados tras verlos:** el helecho era una mancha oscura (demasiada línea en hojitas pequeñas); el farol de nieve era igual que el de barca; la planta colgante no se leía.
- **Flojos aún:** el botijo parece una tetera y la caracola es más una ensaimada. Se arreglan en una pasada de pulido.
- **El icono:** se lee como «zapatilla-casa» a 48 dp. El aro amarillo del lanzador del emulador no es nuestro.
- **Siguiente:** la ropa de la posadera (el armario del GDD), o la pasada de pulido con impeccable sobre las pantallas principales.

- **17 dic, 10 h 10.** Paso 4g: el armario.
  - `arte/Ropa.kt`: las prendas de la v1 dibujadas sobre el cuerpo del chibi, en sus coordenadas: bufanda de cordón (lavanda, como el lazo), pañuelo de lunares, diadema de flor, gorro de lana, corona de Reyes y sombrero de paja. Ya van también la gorra de correr, la cinta y el gorro de pompón para la v1.1. `Chibi(..., ropa = …)` las pinta encima y se balancean con ella.
  - `posada/Armario.kt`: al tocar el cuarto de la posadera se abre el espejo (óvalo con marco de miel) con «El armario de Mei». Tocar una prenda te la prueba; los botones son «Ponérmela», «Quitármela» y «Comprarla y ponérmela · N». Si no llega el dinero, dice cuántas monedas faltan, sin regañar.
  - Lo que aún no ha llegado sale atenuado con su origen («Llega con tus cordones», «La trae Melchora»). La corona sale «a la venta» cuando el motor la pone disponible; en esta partida ya lo está por la configuración de Reyes.
  - En el cuarto de la posadera hay ahora un armarito dibujado: dice «aquí se toca» sin texto.

## Crítica del paso 4g (17 dic)
- **Bien:** probar en el espejo antes de comprar es lo que hace que la ropa apetezca. Al estar en coordenadas del cuerpo, vale para gata y ardilla sin repetir nada. Las orejas que asoman por el gorro quedan muy tiernas.
- **Pequeños:** los iconos de prenda en la lista salen algo altos en su cuadro (encuadre de 44 unidades); se centran en el pulido. Faltan los 3 conjuntos con nombre (GDD 7.3), que pasan a la v1.1 porque con 2 huecos no aportan.
- **Falta enseñar la ropa** en la tarjeta de cada carrera y en las escenas de lazo (GDD 7.2). La tarjeta de carrera no lleva todavía a la posadera. Se hará con Firebase, cuando se vea en la posada de la otra.
- **Siguiente:** pulido con impeccable de las cuatro pantallas principales (jerarquía, textos, estados vacíos), y el botijo y la caracola.

- **17 dic, tarde-noche. Fase A de la revisión 1 (A1-A4).**
  - **A1-A2, motor:** huecos con tipo (`Sitio`: suelo, pared, mesa, techo, ventana, cama) y capas (papel, piso, vista). Encanto de 0 a 100. Deseos de capa, de ambiente y de conjunto. Obra solo al **cambiar** un suelo (60) o una ventana (120); el primero es gratis. Migración de partidas guardadas (`ponerAlDia`, `CONTENIDO_VERSION = 3`). Vista básica nueva: «Ventana a los tejados» (60).
  - **A3, el mundo** (`posada/Mundo.kt`): bota · jardín · bota en una tira, con cámara de 3 niveles (mundo, posada, cuarto). Se toca para acercar y se desliza para pasar. Va de borde a borde y lleva rótulos en la hierba.
  - **A4, el cuarto ampliado** (`posada/Decorar.kt`, `arte/Capas.kt`): diorama con pared, suelo en perspectiva, ventana con vista, mesilla y cama, más huecos de tiza por sitio. Se toca el sitio y abajo salen solo las piezas que caben, con «qué pasaría» (cara, encanto ahora → prueba, qué iría al almacén). El cuarto queda fijo arriba mientras la lista baja.
  - Lo que no llega se puede **probar igual** (atenuado). Las cuatro capas y las piezas nuevas (camas, bombilla, lámpara de cesta, cuadro, cortina) están dibujadas. Los cuartos pequeños de la bota enseñan ya papel, suelo y ventana.
  - En el panel de pruebas hay ahora **«+500 monedas»**.

## Crítica de la fase A (17 dic)
- **Probado en el emulador:**
  - En el mundo, tocar acerca a la bota y deslizar pasa al jardín y luego a la bota de Cristina (con el botón «Dejarle una pegatina»).
  - El cuarto 3 se amuebló entero: musgo, tejados, cortina de lino, cama de hierro, bombilla y cuadro de flores. El encanto pasó de 7 a 62, y la cara de Fermín cambia en la vista previa.
  - Tras reiniciar la app, el musgo sigue en su sitio.
- **Bien:** por fin decorar es *componer un cuarto* y no rellenar 3 casillas. Que el cuarto se quede quieto mientras pruebas es lo que lo hace jugable. Tocar el sitio antes que el mueble elimina el «¿esto dónde va?».
- **Arreglado tras verlo:** las piezas grandes salían con trazo grueso y las pequeñas con fino; ahora todas llevan el grosor del cuarto (`dibujoMueble(…, trazo)`). El rótulo «alféizar» tapaba el cristal; ahora va bajo el alféizar.
- **Flojo:**
  - La cama de hierro es fina al lado de la mesilla.
  - La vista de tejados se lee poco detrás de la cortina.
  - El cuarto de la posadera aún no tiene capas (va en la fase C).
- **Equilibrio (BalanceTest, 16 parejas, un año):** 162 deseos al año, 46 % con el almacén (objetivo 40-50 % ✅) y 2 % de días con 800 monedas o más (objetivo < 5 % ✅). **Encantados en junio: 15 %, frente a un objetivo de 55-65 % ❌.**
  - El encanto no es el freno: la media de junio es 74.
  - El freno es el dinero. A fin de mes quedan unas 210 monedas, y casi todos los deseos pendientes están en «caro» (vista, concreto, conjunto).
  - Probado y descartado: quitar los deseos de ambiente de 3 piezas (baja a 2 %), darles menos peso (19 %) y escalar la comodidad con el encanto (`encanto/15` da 19 %; `encanto/12`, 25 %).
  - **Hace falta un paso de ajuste propio**: más ingresos por noche con encanto alto, vistas más baratas, o que el deseo cumplido cuente aunque el cuarto se toque después. Va antes de la fase C.
- **Siguiente:** ese ajuste (A5), y después la fase B (Carreras y Firebase).
- **Cambio de David (17 dic):** el ajuste no va ahora. El balance pasa a ser la **fase E**, al final, con el jardín (que quizá dé dinero poco a poco), las mejoras y la **evolución de la posada** (nueva, C5: cambia de aspecto y puede multiplicar lo que se gana) ya hechos. Antes, un estudio de otros juegos de decoración y evolución (E0). Orden: B1 → B2 → C → E → D.

- **17 dic, noche. Paso B1: Carreras, la app donde ven sus carreras.**
  - **Health Connect** lee, además, pulso, velocidad, pasos, cadencia, desnivel, potencia, vueltas, pausas y la ruta (`datos/Salud.kt`). Los permisos nuevos son opcionales: sin ellos se juega igual. Si faltan, Carreras lo ofrece con un aviso amable («Tus carreras pueden contar más»). Las calorías no se leen.
  - **Guardado:** cada carrera guarda su `Detalle`, con las series reducidas a unas 240 muestras. Las carreras importadas antes lo leen al abrir la pestaña (`Sincronizar.completarDetalles`).
  - **Cuentas** (`datos/Analisis.kt`, con 8 tests): parciales por km (por la velocidad, la ruta o las vueltas, sin contar las pausas), zonas de pulso, mejores marcas y km por semana.
  - **Pantalla:**
    - resumen con «Las últimas 12 semanas» (barras, la de ahora en miel);
    - «Tus mejores marcas»: la más larga, 1 km, 5 km y 10 km más ágiles, y la semana con más salidas;
    - lista por semanas.
  - **Ficha:** total frente a tiempo en movimiento, ritmo por km («el más ágil» y «el más tranquilo»), «Cómo fue» (velocidad), pulso con zonas (Suave, A gusto, Alegre, Con fuerza, A tope), «Más cosas» (cuesta, pasos, cadencia, potencia), la ruta sobre papel y «Datos de…».
  - **«Mis datos»:** filas nuevas para parciales, pulso y ruta. Ninguna se comparte por defecto.
  - **El probador** (`--ez completa true`) escribe una carrera como la de un Galaxy Watch, con todo lo anterior.

## Crítica del paso B1 (17 dic)
- **Probado en el emulador:**
  - El aviso pide los permisos y el diálogo de Health Connect lista solo lo que se lee.
  - Una carrera de 5,3 km del probador entra con pulso, velocidad, parciales, pausa de 1 min, desnivel y pasos.
  - Las marcas usan sus parciales: 1 km en 5:39 y 5 km en 30:09.
- **Bien:** por fin la ficha es la de una app de correr, pero con la mano de la posada: tinta granate, rellenos pastel, nada de rejillas, y nombres de zona sin jerga. Las marcas van siempre en positivo. Las semanas sin salir son una rayita de tiza, sin reproche.
- **Arreglado tras verlo:**
  - Los parciales dependían del interruptor de ritmo, que viene apagado; ahora tienen el suyo.
  - «Alegre» y «Con fuerza» tenían casi el mismo color.
  - La gráfica de velocidad empezaba en 0 y salía plana.
- **Falta:**
  - **La ruta de otras apps:** en Health Connect 1.1 pide permiso carrera a carrera, y el probador la escribe, pero la app aún no pide ese permiso. Se hará solo si el Samsung real pasa rutas (prueba B3).
  - La minigráfica de pulso en la lista.
  - Las barras de semanas no dicen los km de la más alta.
  - «De Cristina» enseñará el detalle cuando llegue con Firebase (B2), filtrado por lo que ella comparta.
- **Siguiente:** B2, Firebase. Antes, comprobar en la consola que están activados el inicio con Google y Firestore (europe-west).

- **17 dic, noche. Paso B2: Firebase, la otra posada de verdad.**
  - **Librerías** (repos oficiales de Google): Firebase BoM 34.19.0 (Auth y Firestore), Credential Manager 1.6.0 y googleid 1.2.0. Las más nuevas (BoM 35) ya vienen compiladas con Kotlin 2.4 y el proyecto usa 2.2; se elige la última que compila sin cambiar de Kotlin.
  - **La partida sigue en el móvil** (`partida.json`) y **la nube es su espejo y el puente** (`datos/Nube.kt`). Una sincronización sube mi posada, mi ficha, mis carreras nuevas o cambiadas y mis pegatinas, suma a la hucha lo que ha cambiado aquí, y baja su posada, sus carreras, lo que comparte y lo que hay en mi buzón. Va tras cada cambio (con 4 s de espera), al volver a la app, al entrar de visita y cada 15 minutos en el worker. Sin red, se corta a los 45 s y se reintenta luego.
  - **Datos en Firestore:** `pairs/main` (miembros y hucha), `users/{uid}`, `posadas/{uid}` (el estado entero como JSON, unos 24 KB), `runs/{id}` y `buzon/{id}`.
  - **Lo que sube de una carrera:** distancia y tiempo siempre (el juego los necesita); parciales, pulso y ruta solo si «lo ve ella» está encendido (`Nube.paraCompartir`, con 3 tests). Las calorías no existen en la app.
  - **Con sesión la otra deja de simularse:** sus km reales mueven mis cordones con la regla de siempre (un cuarto) y el botón de pruebas «Ella 3 km» se niega con una frase.
  - **Entrar:** un paso nuevo en la bienvenida, «Un cordón entre las dos», con las dos posaderas unidas por un cordón que se ondula y «Ahora no» para jugar sin conexión. Si al entrar ya había una posada en la nube (móvil nuevo), se recupera y se salta el resto. En Carreras, un panel lo ofrece mientras no haya sesión; con sesión y sin ella, una línea: «Cuando Cristina entre en la suya, os veréis».
  - **Pegatinas:** las que dejo van por el buzón; las que me deja se pegan torcidas en mi bota (las de los últimos 7 días, hasta 4).
  - **Avisos:** canal propio, «La otra posada»: «Cristina ha salido a correr: 4,2 km. Tus cordones lo notan.» o «Cristina te ha dejado una margarita en la puerta.» Si no comparte distancia, sin km. La primera sincronización no avisa de carreras antiguas.
  - **Reglas** (`firestore.rules`): solo entran los correos de `config/acceso`; la pareja admite dos y no más; cada una escribe solo su posada, su ficha y sus carreras; el buzón lo crea quien manda y solo lo marca quien recibe; la hucha no baja de 0.

## Crítica del paso B2 (17 dic)
- **Probado en el emulador:**
  - Compila y pasan los tests (los 11 de la app y los del motor).
  - Sin sesión el juego es el de antes: la partida de prueba se ha restaurado entera y la otra se sigue simulando.
  - «Entrar con Google» abre el flujo de Google (el id de cliente está bien). El emulador no tiene ninguna cuenta y no se ha metido ninguna. Cancelar vuelve sin error.
  - La bienvenida enseña el paso nuevo, y «Ahora no» sigue a «¿Quién abre esta?».
- **Sin probar (necesita la consola y dos cuentas):** entrar de verdad, las reglas, la sincronización de ida y vuelta, el buzón y los avisos. Es lo primero de B3, con dos móviles o el emulador y un móvil.
- **Bien:** la nube no manda en el juego, así que sin red no se rompe nada y la regla de oro (cada una escribe solo lo suyo) la hacen cumplir las reglas, no la buena fe de la app.
- **Flojo:**
  - Si las dos tocan la hucha a la vez, gana la suma (es una transacción), pero el jardín (C3) tendrá que gastar de ella con su propia transacción.
  - La posada sube entera en cada cambio (24 KB): de sobra para el plan gratuito con dos personas, pero no escala.
  - Al conectar por primera vez, sus km reales sustituyen a los simulados. En la entrega no importa, porque se empieza de 0.
  - La pegatina en mi bota está abajo en el centro, no en una puerta dibujada; cuando C1 dibuje la puerta, irá allí.
- **Siguiente:** que David haga los pasos de la consola y pruebe a entrar. Mientras, la fase C (C1, el arte de los cuartos).

- **17 dic, noche. Paso C1: los cuartos (primera parte, la estructura).**
  - **Lo que vio David:** al tocar un cuarto, la cámara hacía zoom pero el cuarto cambiaba. Eran dos dibujos distintos (la ficha pequeña de la bota y el diorama de decorar) y con proporciones distintas (80 × 76 frente a 360 × 280).
  - **Un solo dibujo** (`posada/CuartoDibujo.kt`): la caja, las capas, la luz y los muebles en 360 × 280. La bota lo pinta de lejos (línea de 4,6, sin la tiza de los huecos, el huésped más grande y su bocadillo) y decorar, de cerca (línea de 2,2, con tiza y zonas que se tocan). `VistaCuarto` va de lejos (t = 0) a cerca (t = 1).
  - **Los cuartos de la bota tienen la proporción del primer plano:** 84 × 65,3. El cuarto de la posadera gana algo de alto.
  - **El zoom es de verdad:** al tocar, el mismo cuarto sale de su sitio en la bota y crece hasta el primer plano en 0,44 s. Detrás, el cielo de la app tapa la bota, y el resto de la pantalla aparece en la segunda mitad. «Volver» y el gesto de atrás lo encogen hasta su sitio.
  - **La luz de la hora** (la del móvil): por la mañana, una mancha corta y clara en el suelo; por la tarde, larga y de miel; de noche, penumbra azul y cada lámpara con su corro de luz, en escalones y sin degradado.
  - **Prompt para otro modelo** (`diseno-juego/prompt-arte-cuartos.md`): le pide el dibujo en sí, en SVG con estas mismas coordenadas, para pasarlo a código.

## Crítica del paso C1 (17 dic)
- **Probado en el emulador:**
  - Los cuatro cuartos abiertos de la bota de Mei se ven como dioramas pequeños: se reconoce quién duerme, qué desea, el suelo, la ventana, la cama y la lámpara.
  - Con la animación ralentizada a 16 s y 6 capturas, el cuarto crece desde su sitio y en ningún momento cambia de dibujo.
  - Tocar un hueco sigue funcionando y «Volver» lo devuelve a la bota.
  - De noche (forzada para probar), las lámparas se encienden en la bota y de cerca.
  - Pasan los tests de la app y del motor.
- **Bien:**
  - La bota ya no es un esquema: es una casa de muñecas de verdad, y cada cuarto es distinto a simple vista.
  - El zoom tiene continuidad espacial: se sabe en todo momento de qué cuarto se viene y a cuál se vuelve.
- **Flojo:**
  - La caja del cuarto es plana y algo sosa (pared lisa, aristas finas): es lo que se le pide al otro modelo.
  - De noche el velo no oscurece al huésped, que es otra capa.
  - El bocadillo de lejos tapa los cuadros de la pared.
  - Queda sin usar el código de la cámara que hacía zoom al cuarto (`Vista.CUARTO`); se puede quitar cuando se cierre C1.
  - El cuarto de la posadera sigue con el dibujo antiguo.
- **Jugabilidad** (la regla de David: cada cosa tiene que servir al juego, o estar justificado que sea solo bonita):
  - **Que el cuarto se lea de lejos sirve al bucle principal:** desde la bota se ve quién quiere algo (el bocadillo) y en qué cuarto, sin abrir nada. Antes había que entrar para enterarse.
  - **Los huecos de cada cuarto son pocos y cada uno cuenta:** 6 en el nivel 1, 8 en el 2 y 10 en el 3, más papel, suelo y vista. Cada hueco lleno sube el encanto (hasta 30) y puede ser lo que pide un deseo. No hay huecos solo decorativos.
  - **La luz de la hora es estética a propósito y no castiga:** no cambia nada del juego, para que abrir la app de noche no sea peor. Pero da a las lámparas un papel que se ve: de noche, un cuarto con lámpara brilla y uno sin ella no. Eso apoya la regla de encanto que ya existe (+10 por la lámpara) sin añadir ninguna.
  - **Lo que falta y es de juego:** de lejos no se ve el encanto del cuarto, ni si le quedan huecos libres. Se propone para C2 o E una marca pequeña (por ejemplo, una estrellita en el marco cuando el cuarto pasa de 50 y puede encantar), solo si las pruebas dicen que hace falta.
- **Siguiente:** si David trae el arte del otro modelo, pasarlo a código en estas coordenadas; si no, mejorarlo aquí. Después, C2 (contenido).

- **17 dic, tarde. C1: el arte del asistente (GPT‑6.3 Astra) entra en la app.**
  - Astra hizo el lote 0 (`diseno-juego/cuarto-pinar/`, 15 SVG).
  - `herramientas/svg_a_kotlin.py` pasa los SVG a datos de Kotlin (`ui/arte/ArteCuarto.kt`, generado) y `ui/arte/Trazos.kt` los pinta. Cada trazo se queda como su `d`, se lee con PathParser y se pinta con el grosor de cerca o de lejos. No hay imágenes en la app.
  - Ya son de Astra:
    - la caja, la ventana y el pinar a tres horas, con la luz de mañana y de tarde;
    - la mesilla y el somier;
    - la tarima y el papel de rayas;
    - el farolillo de papel, la maceta, el cuadro de flores y la alfombra de Oriente.
  - De lejos, el motivo del papel baja al 45 %.
  - Probado de día y de noche en el emulador. Pasan los tests.
  - **Cómo se trabaja con el asistente de arte:**
    - `diseno-juego/arte/CONTRATO.md` fija el estilo, la técnica que sabe leer la app, la geometría y las reglas (solo escribe en la carpeta de su lote);
    - cada lote tiene su encargo (`lote-NN.md`) y su revisión (`REVISION.md`).
    - El lote 01 (capas y camas, 30 SVG) está listo para pasárselo.

- **17 dic, tarde-noche. Lote 01 de arte dentro; catálogo C2 diseñado.**
  - El conversor ya lee carpetas enteras (`arte/lote-NN/`) y genera tres mapas (`MOTIVOS`, `VISTAS`, `PIEZAS`). La app los usa:
    - en el cuarto (papel, suelo, vista según la hora, camas y colchas);
    - en las muestras de la tienda;
    - en cualquier hueco (`huecoDeArte` y `piezaEnHueco`).

    Un lote nuevo entra volviendo a generar el archivo, sin tocar código.
  - Lote 01 (30 SVG) probado en el emulador con un cuarto de cada estilo, de día y de noche, y en la tienda. Pasan los tests. Revisión para Astra en `arte/lote-01/REVISION.md`.
  - `diseno-juego/catalogo-c2.md`: los 65 muebles nuevos (de 45 a 110), con sitio, estilo y gusto, más 5 papeles y 2 suelos, y su apartado de jugabilidad. **Falta meterlos en el motor** (`Contenido.kt`, con precio y página), según llegue su arte.
  - Encargos para Astra en `diseno-juego/arte/COLA.md`:
    - 02: los 35 muebles que existen;
    - 03 a 05: los muebles nuevos;
    - 06: el jardín, con 25 piezas y el papel de cada una en el juego (4 productivas, 4 con función y 17 de encanto).

- **17 dic, noche. Lote 02 dentro.** Los 35 muebles existentes, redibujados por Astra, entran sin cambios (86 dibujos en `ArteCuarto.kt`). Probados de lejos, de cerca y en la tienda; los tests pasan. Revisión en `arte/lote-02/REVISION.md`. Pendiente para la fase E: si las ñoras siguen siendo «algo dulce».
- **17 dic, noche. Astra entrega los lotes 03 a 06 (96 SVG): pendientes de revisar y meter en la app.** La cola sube hasta el lote 18 (`diseno-juego/arte/COLA.md`):
  - arte: la bota por fuera y sus etapas, el recibidor, los personajes, la ropa, la interfaz, el mundo, la celebración, los ilustres, las temporadas y el laguito con sus peces;
  - escritura: cartas, postales, deseos y avisos;
  - diseño: maquetas de las pantallas flojas;
  - documentación: su biblia de estilo.

  Lo que integra Claude: las piezas por el conversor; los personajes, la ropa, la bota y la interfaz necesitan ampliar el conversor (colores centinela `#C8C8C8` y `#A0A0A0` y lienzos nuevos).
- **17 dic, noche. Lotes 03 a 06 dentro.**
  - El catálogo pasa a **110 muebles + 10 papeles + 8 suelos** (`MUEBLES_C2` en `Contenido.kt`, precios provisionales para la fase E). `CONTENIDO_VERSION` sube a 4, para que las partidas guardadas reciban las piezas nuevas de sus páginas.
  - El conversor separa el jardín en su propio mapa (`JARDIN`), aparta los lienzos que aún no sabe colocar y genera cada dibujo con `by lazy` (el inicializador estático único pasaba del límite de la JVM).
  - Las cortinas que enmarcan la ventana van en `CORTINAS`.
  - Arreglado: la maceta de barro del lote 0 salía sin icono (su dibujo está en el alféizar).
  - Pedidos a Astra: rehacer los motivos vichy, esparto e hidráulica, y redibujar `libro_nudos`, que se lee como «aa».
  - Astra ya ha entregado los lotes 07, 08 y 09 (bota, personajes y ropa): necesitan ampliar el conversor.
- **17 dic, noche. Lotes 07, 08 y 09 dentro: bota, personajes y ropa.**
  - **Coordinación con Astra:** el conversor solo lee los lotes de `herramientas/lotes-integrados.txt` (los mantiene Claude) y se salta los SVG que no puede leer. Claude solo escribe los `REVISION.md`; `COLA.md` es de Astra. Está apuntado en `CONTRATO.md`.
  - **El conversor genera cinco mapas nuevos:** `BOTA`, `PERSONAJES` (por capas), `CARAS`, `FIGURAS` y `ROPA_ARTE`. Los centinelas `#C8C8C8` y `#A0A0A0` se tiñen con `teñir()`.
  - **La bota:**
    - se pinta con el arte, teñida de menta o lavanda;
    - lleva el exterior comprado (`EscenaUi.exterior`) y, si no hay cordones comprados, los de la dueña;
    - el recibidor lleva mostrador, banco, butaca y tarro (vacío, medio o lleno);
    - los ojales de los km siguen encima.
  - **Los personajes** van con el arte del lote 08 y los pelajes de Astra. Hay 4 especies nuevas en la interfaz: topo, oveja, pato y petirrojo.
  - **La ropa** se pinta por capas.
  - Se conserva el dibujo antiguo como respaldo, si falta el arte.
  - Pedido a Astra: rehacer a Melchora para que se lea como camella.
  - **Pendiente para C4 y C5:** etapas, mejoras del recibidor, marcas, maleta, pose de saludo y Tula.
- **17 dic, noche. C3: el jardín del lazo, jugable.**
  - Las reglas y su jugabilidad están en `diseno-juego/jardin-c3.md`.
  - **Motor** (`juego/Jardin.kt`):
    - 25 piezas: 4 productivas, 4 de función y 17 de encanto. Las productivas y las de función son únicas;
    - cuadrícula de 12 × 5: plantar con la hucha y mover gratis;
    - las productivas dan 1 moneda por noche a cada tarro, ×1,5 si la dueña ha corrido en 7 días (`GameConfig.jardinRentaC` y `jardinRiego`). Entran en la noche y en el tope del tarro;
    - jardín de partida, regalo de David: el banco, el buzón, el camino y la valla;
    - `JardinTest`: 9 tests.
  - **Datos:**
    - `Partida.jardin`;
    - con sesión, `jardin/main` en Firestore. Plantar y mover son una transacción junto con la hucha, para que no se cobre si la otra ocupa la casilla a la vez;
    - en cada sincronización baja el jardín y avisa de lo que ha puesto la otra («Cristina ha plantado la lavanda junto al banco»).
  - **Reglas de Firestore:** se ha añadido `jardin/{doc}`. **David tiene que volver a publicar `firestore.rules` en la consola.**
  - **Pantalla:**
    - el jardín en el mundo, con el suelo del lote 11 y las piezas del lote 06 con sus estados (regadera, buzón, farolillos de noche o en día de lazo, y limones que maduran);
    - la hoja del jardín, con la hucha, el encanto, la renta y la tienda;
    - la cuadrícula de colocar del lote 15 (media cuadrícula de 52 dp con botones de mitad).
  - Probado en el emulador: plantar la colmena (la hucha baja de 620 a 470) y moverla. Capturas: `referencia/c3-*.png`.
  - Encargados a Astra el lote 19 (huéspedes por piezas: 20 especies, marcas, 32 accesorios que dicen el gusto y pelajes raros) y el lote 20 (inventario y auditoría de jugadora).
  - **Pendiente:**
    - el banco con un huésped de casa y el encanto en las estrellas llegan con C5;
    - el resto del lote 11 (cielo a 3 horas, loma y lazo) está sin integrar.
- **17 dic · Integrados los lotes 10, 11, 12 y 14 de Astra, y sus correcciones de 03, 04 y 08:**
  - **El mundo:** cielo de la hora, sol que se pone tras la bota de Cristina, nubes que pasan, loma, lazo con banderines, luciérnagas y letreros de madera.
  - **La interfaz:** iconos en las pestañas, corazones, iconos de gusto y 12 pegatinas.
  - **El álbum:** las postales y las cartas se abren, en su marco o su papel, con las frases del lote 14.
  - **Al volver de correr:** huellas que se dibujan y un sello con los km; confeti en las tarjetas.
  - Herramientas nuevas: `herramientas/textos_a_kotlin.py` y los mapas `ICONOS` y `MUNDO` en el conversor de arte.
  - Tests y build en verde; probado en el emulador. Capturas: `referencia/lote1*-*.png`.
  - **Pendiente:**
    - la moneda, la hucha y el tarro de arte en la barra de arriba;
    - el lote 13 (ilustres), el 15 (maquetas), el 16 (temporadas) y el 17 (laguito y huerto).
- **17 dic · Astra entrega los lotes 19 (huéspedes por piezas) y 20 (inventario y auditoría).**
  - **Lote 19:** aprobado.
  - **Hallazgo 2 de la auditoría, arreglado:** había dos formas de pasar las noches (la noche de hoy se cobraba por adelantado entrando por la posada). Ahora hay una sola, `alDia` en el motor, que usan la app, la simulación de la otra y el botón de pruebas. Nuevo `AlDiaTest` (3 tests).
  - **Reparto de los 10 hallazgos:** en `arte/lote-20/REVISION.md`.
  - **Siguiente, propuesto:**
    - la pasada de cooperación (hallazgos 3, 6 y 8);
    - la integración del lote 19 (huéspedes únicos);
    - después, C4 y C5.
- **17 dic · Cooperación (auditoría del lote 20) y huéspedes únicos (lote 19):**
  - **Hallazgo 6, el cuarto que abre la otra:**
    - `Habitacion.deLaOtra` y `HabitacionAbierta.porLaOtra`;
    - la celebración dice «Cristina ha corrido y te ha abierto la habitación 5», y la puerta del cuarto, «La abrió Cristina con sus kilómetros».
  - **Hallazgo 3, el de paso se queda:**
    - acción `QuedarseDePaso`. Si estaba atendido, cobra hoy su propina, y no hay postal ni segunda propina al día siguiente;
    - aparece en la sugerencia de arriba («Cristina te ha abierto la habitación 5: ¿se queda Isidro?») y en la hoja del de paso.
  - **Hallazgo 8, Melchora:**
    - el día del alta, Cristina lee «Melchora está en la posada de Mei. Mañana te escribe»;
    - al día siguiente le llega el roscón al almacén y una postal (un único envío), con su celebración.
  - **Lote 19:**
    - **en el motor** (`Aspecto.kt`):
      - marca o motivo raro, con un 5 % de raros y garantía en la 6.ª llegada;
      - accesorios con las reglas de mezcla de Astra;
      - las 8 especies nuevas llegan según los km del cordón: zorro 4, nutria 9, búho 15, cerdita 21, tejón 28, cabra 36, tortuga 46 y caracol 58. Se ajusta en la fase E;
    - **en la pantalla:**
      - pelajes raros, marcas teñidas según el pelaje y accesorios en su capa;
      - la ficha dice «Trae una piruleta».
  - **Tests:** `AlDiaTest`, `CooperacionTest` y `AspectoTest` (1000 sorteos que cumplen las reglas y más de 600 combinaciones distintas). Todo en verde.
  - Probado en el emulador. Capturas: `referencia/lote19-ficha-nutria.png` y `referencia/lote20-*.png`.
  - **Pendiente:**
    - la pegatina en el cuarto recién abierto (hallazgo 6, segunda parte);
    - la escena semanal del lote 23;
    - después, C4 y C5.
- **17 dic · C4 (mejoras del recibidor) y C5 (la bota crece):**
  - **Motor** (`Recibidor.kt`, acciones `Mejorar` y `Ampliar`):
    - **las cinco mejoras** de REVISION-1 §5, con los precios del estudio de economía:
      - tinaja (250): el tarro guarda 4 días;
      - tinaja con lazo (500): 5 días y +5 % por la noche;
      - mostrador (350): la primera noche paga ×2,5;
      - butaca doble (400, con 4 cuartos): dos de paso;
      - banco largo (200): hasta 2 esperan sin cuarto ni butaca. Pasan a la butaca o al primer cuarto que se abra; si en 2 noches no hay sitio, siguen su viaje con su postal;
    - **el banco largo cambia respecto a REVISION-1**, que decía «4 sitios en el banco». Desde la S4, el banco solo tiene sitios para cuartos libres, así que eso no daba nada. Ahora es la lista de espera que el GDD ya proponía (`LISTA_ESPERA_MAX`), recortada a 2;
    - **etapas 2 a 5:**
      - cada una pide km de cordones (20/60/100/160), estrellas (2/3/4/5) y la obra (250/500/900/1.500);
      - la obra dura un día y se estrena a la mañana siguiente;
      - multiplican la noche (×1,03 a ×1,15), con un tope conjunto de ×1,15 junto al lazo;
      - si llevas 70 días en una etapa, los km de la siguiente bajan un tercio;
    - **estrellas:** el 70 % sale de la media de encanto de los cuartos y el 30 % de lo que se ve fuera (mejoras, piezas de la bota y encanto del jardín). No dan dinero.
  - **Pantalla:**
    - el recibidor pinta cada mejora con el arte del lote 07: tinajas, mostrador, banco largo y butaca doble con dos huéspedes;
    - las etapas van en una capa por delante de los cuartos;
    - tocar el tarro abre la hoja «El tarro de las propinas»: el tarro, «Mejorar el recibidor» y «Tu posada», con estrellas dibujadas, la bota de la etapa siguiente en pequeño, los requisitos y «Pagar la obra»;
    - celebración «¡Tu posada ha crecido!» con la bota;
    - aviso «Tu posada puede crecer» cuando ya se puede;
    - ficha para quien espera en el banco largo;
    - en Pruebas, botón «Bota +1».
  - **Tests:** `RecibidorTest` (7). Todo en verde: 90 del motor más los de la app.
  - **Probado en el emulador:**
    - las cinco compras;
    - la obra (250 monedas) y su estreno al día siguiente;
    - las etapas 2-5 en el mundo y de cerca;
    - la butaca doble con dos de paso y el banco largo con quien espera.
  - Capturas en `referencia/c4-*.png` y `referencia/c5-*.png`.
  - **Pendiente** (lo que el estudio pedía y no está):
    - los sitios nuevos de la fachada para decorar en cada etapa (jardinera, letrero, farol…);
    - el andamio de palillos durante la obra;
    - la luz de noche de cada etapa;
    - el aviso a la otra cuando tu bota crece;
    - el recibidor decorable (3 huecos).
  - **Para la fase E:**
    - todos los precios, umbrales y multiplicadores están en `GameConfig`;
    - el aviso «el tarro está casi lleno» contradice el I2 del GDD («desaparece el aviso de tarro lleno»), y hay que decidir si se queda.
  - **Para C5, todavía sin hacer:** cartas de los 5 corazones e historias de los ilustres (lote 13). Falta preguntar a David por las «dos coronas de papel» de Melchora.
- **17 dic, tarde. C5: cartas e ilustres (lote 13 dentro).**
  - **Arte:** el lote 13 entra en el conversor sin cambios: los 5 ilustres, sus siluetas, los 5 exclusivos y los 8 recuerdos de especie. Cada ilustre tiene un solo pelaje, el que propone Astra.
  - **Cartas:**
    - los comunes escriben a los 3 corazones y ahora también a los 5;
    - los ilustres cuentan su historia en 5 cartas: la 1 al darles cuarto y otra con cada corazón;
    - `Carta` lleva `numero` e `ilustre`, y el álbum dice «carta 2 de 5» o «al llegar a cinco corazones».
  - **Regalos a los 3 corazones:** el ilustre deja su exclusivo (no se vende) y el primer huésped de cada especie, su recuerdo. Van al almacén, con la celebración «Un regalo para la posada».
  - **Ilustres de pista** (`juego/Ilustres.kt`, GDD §3.7):
    - Bartolo: salir al amanecer o al atardecer con una luz de noche puesta;
    - Cayetano: más de 20 minutos a ritmo de paseo con una planta de bosque;
    - Nieves: 5 km en la semana con el barreño;
    - Abu: día de lazo con un limonero en cualquier posada o en el jardín;
    - Cándida: la invitación del ojal de los 200 km.
  - **Reglas de los ilustres:**
    - llegan en lugar del común de esa carrera y no se repiten entre las dos posadas;
    - nunca son de paso: sin cuarto esperan en el **sillón** de la posadera y entran los primeros en cuanto se abre uno.
  - **App:**
    - `Pasos.contextoIlustres` reúne lo que el motor no sabe: lo de la otra, el día de lazo, el limonero y los km de la semana;
    - Huéspedes tiene una sección «Ilustres», con quien ya vino y sus cartas, quien está en la otra posada, y las siluetas con su pista;
    - textos de llegada al banco y al sillón.
  - **Tests:** `IlustresTest` (4) y el de corazones, reescrito. La paridad con el script se mantiene apagando los regalos y los ilustres en `GameConfig.LEGADO`. Todo en verde: 87 del motor más los de la app.
  - **Probado en el emulador:** el álbum con Melchora y las 5 siluetas (`referencia/c5-ilustres-album.png`). La llegada de un ilustre y el regalo solo están probados en los tests.
  - **Pendiente:**
    - la visita de cortesía de la primera semana;
    - que la otra simulada tampoco repita los ilustres que ya tengo yo;
    - el ilustre en el sillón se pinta en el banco, junto a quien espera. Si Astra dibuja el sillón, que vaya allí.
- **17 dic, tarde. C5: la fachada decorable.**
  - **Motor** (`juego/Fachada.kt`):
    - cada etapa abre un sitio: jardineras (2), toldo y letrero (3), ventana redonda (4) y banderines (5);
    - cada sitio tiene la versión que trae la etapa, gratis, y 3 o 4 más para comprar, de 120 a 300 monedas;
    - lo comprado es tuyo para siempre: cambiar de versión no cuesta nada;
    - cada sitio con una versión comprada puesta suma 15 al apartado «de fuera» de las estrellas. Decorar la fachada ayuda a abrir la etapa siguiente.
    - Acción `PonerFachada` y evento `FachadaPuesta`.
  - **Pantalla:**
    - en la hoja del tarro, «Decorar la bota por fuera» abre «Tu bota por fuera»;
    - funciona como el armario: tocas una versión y debajo aparece su sitio ampliado con «Comprarla y ponerla»;
    - la hoja se queda abierta al comprar;
    - en la misma hoja se compran por fin los cordones, parches, puntera y veleta que dan los ojales, que no tenían dónde comprarse.
  - **Arte provisional:** las versiones cambian los colores del arte del lote 07. El letrero lleva la inicial de la posadera, y en la bota de Cristina no sale en espejo. Encargado a Astra el arte propio (`arte/lote-25.md`), junto con el andamio, las luces de noche y el sillón de los ilustres.
  - **Tests:** `FachadaTest` (3). Todo en verde: 90 del motor más los de la app.
  - **Probado en el emulador:**
    - compra de claveles y vidriera de ámbar (999 → 629 monedas), visibles en la escena;
    - prueba ampliada de jardineras y banderines;
    - capturas `referencia/c5-fachada-*.png`.
  - **Jugabilidad:** cada etapa da un sitio que decorar, decorarlo da estrellas y las estrellas abren la siguiente etapa. Lo que pones se ve desde la otra posada.
- **17 dic, noche. C5: la bota cerrada de lejos.** Lo pidió David: de lejos todo se amontonaba, y ni la fachada ni el interior se apreciaban.
  - **De lejos**, la bota está cerrada:
    - se ven la lona, una ventana por cuarto, las dos ventanas de la casa de la posadera, y el escaparate y la puerta del recibidor;
    - también todo lo decorado por fuera;
    - cada ventana dice cómo está su cuarto: contraventanas si aún no se ha abierto, cristal si está vacío, visillos si hay huésped y, de noche, luz.
  - **De cerca** se quita la fachada: el interior se ve limpio, sin jardineras, enredadera ni banderines por delante. El lazo entre las dos posadas también se aparta, y vuelve en el jardín y de lejos.
  - La transición es un fundido de 360 ms mientras la cámara se acerca.
  - **Volver:** tocar el cielo, por encima de la loma y fuera de la bota, devuelve la vista de lejos. También funcionan el gesto de atrás y el pellizco.
  - La bota en pequeño de las hojas (tarro y «Tu bota por fuera») usa la misma fachada cerrada.
  - **Encargado a Astra** el arte de la bota cerrada (lote 25, apartado 5).
  - **Tests:** todo en verde.
  - **Probado en el emulador:**
    - de lejos, cerrada;
    - de cerca, el interior;
    - al tocar el cielo, de vuelta lejos;
    - capturas `referencia/c5-lejos-cerrada.png` y `c5-cerca-interior.png`.
  - **Jugabilidad:** de lejos se ve lo que decoras por fuera y, de cerca, lo que decoras por dentro. Cada vista tiene su sentido, y las ventanas dicen de un vistazo cuántos huéspedes hay.
- **17 dic, noche. C5: la vista de lejos con vida.** Lo pidió David: las ventanas estaban vacías y sobraban cielo y césped.
  - **Asomados:** cada huésped se asoma a la ventana de su cuarto, con los visillos recogidos, y la posadera se asoma a una de las de su casa. De noche se ve su sombra contra la luz. Por ahora se recorta su chibi; Astra dibuja los asomados en el lote 26.
  - **La cometa de la semana**, en el cielo, atada al jardín:
    - su cola tiene siete lazos, de lunes a domingo, y cada uno lleva el color de quien salió ese día;
    - si salieron las dos, los dos colores y un corazón;
    - no compara a una con otra, y un día de descanso solo deja un lazo sin color;
    - es, de paso, el calendario de la semana que estaba pendiente.
  - **El camino:** un camino de tierra cruza el césped bajo los letreros. Por él llegan los que vienen de paso o esperan cuarto, como mucho tres por bota.
  - Todo esto solo se ve de lejos; de cerca, nada cambia.
  - **Encargos a Astra:**
    - lote 26, la vista de lejos;
    - lote 27, la posadera a tu gusto;
    - lotes 28 y 29, catorce ilustres más (diseño y arte);
    - lote 30, la residencia de los ilustres.
  - **Tests:** todo en verde.
  - **Capturas:** `referencia/c5-lejos-asomados.png` y `c5-lejos-ventanas.png`.
  - **Jugabilidad:** de lejos se lee quién vive en cada posada, quién está llegando y cómo va la semana de las dos, sin abrir nada.
- **17 dic, noche. C5: el lote 25 dentro.**
  - **Fachada:** cada versión tiene su pieza propia, en lugar de un cambio de color. El conversor saca de las etapas 4 y 5 lo que sustituyen las versiones: el cristal de la buhardilla y los banderines.
  - **De noche** se encienden las luces de cada etapa: farolillos, bombilla, ventana redonda y luciérnagas.
  - **En obras** se pinta el andamio de palillos.
  - **El sillón de la posadera:** el ilustre que llega sin cuarto libre espera ahí, y no en el banco. Hallazgo 11 de la auditoría.
  - **Tests:** todo en verde.
  - **Probado en el emulador:** de día y de noche, cambiando la hora del emulador y devolviéndola después, y el sillón de cerca. Capturas `referencia/c5-lote25-*.png`. `lote-25/REVISION.md` escrito.
  - **Sin probar en el emulador:**
    - el andamio, porque la partida de prueba no tiene obra pendiente;
    - un ilustre sentado en el sillón.
  - **Visto de paso:** de noche, el césped y el camino siguen con el color de día.
- **17 dic, noche. Las estrellas ganadas no se pierden (auditoría del lote 20, hallazgo 1).**
  - **El fallo:** las estrellas salen de la media de encanto de los cuartos abiertos. Al abrirse un cuarto nuevo y vacío, por una carrera tuya o por los km de la otra, la media bajaba y la obra que ya se podía pedir volvía a pedir estrellas. Correr o recibir ayuda parecía un castigo.
  - **El arreglo:**
    - el estado guarda `estrellasAlcanzadas`, las más altas que ha tenido la posada;
    - se anotan antes de una carrera, antes de sumar los km de la otra, al ponerse al día y tras cada acción;
    - la obra se pide con `estrellasDePermiso`, la mayor entre las de ahora y las alcanzadas;
    - la hoja dice «Estrellas: ya las conseguiste».
  - Las estrellas que se ven siguen siendo las de ahora: decorar el cuarto nuevo sigue mereciendo la pena.
  - **Test:** `unCuartoVacioNoQuitaLaObraGanada`, por los dos caminos. Lo pasan los 91 del motor y los de la app.
  - **Con esto también se arregla el hallazgo 10** (la versión de serie de la fachada): bajar las estrellas ya no quita una obra ganada.
  - **Encargados a Astra los lotes 31 a 34:** icono y barra de arriba, momentos que faltan, entrega del 6 de enero y auditoría con todo.
- **17 dic, noche. Privacidad: el aviso cuenta la verdad** (hallazgo del lote 34). David eligió aviso sincero y permisos aparte.
  - **Al empezar** solo se piden las sesiones y la distancia (y leer en segundo plano, si el móvil lo admite).
  - **La ficha completa** (pulso, velocidad, pasos, cadencia, desnivel y potencia) se pide aparte y es opcional. Se ofrece en Carreras, con un «Ahora no» que no vuelve a insistir.
  - **La ruta no se lee nunca:** se quita su lectura y la fila de «Mis datos», y tampoco se comparte aunque una partida antigua la tuviera encendida. De todas formas nunca llegaba, porque faltaba el permiso de rutas.
  - **El aviso de Health Connect** dice qué se lee, que la ficha es opcional, que la ruta y las calorías no se leen nunca y que a la otra solo le llega lo que se enciende en «Mis datos». Por defecto, la distancia y el tiempo.
  - **Tests:** `CompartirTest` comprueba que la ruta no sale nunca. Todo en verde.
  - **Probado en el emulador:** el aviso y «Mis datos». La petición de permisos aparte no se ha probado, porque el emulador no tiene Samsung Health.
- **17 dic, noche. La posadera a tu gusto** (lote 27 dentro).
  - **Motor:** 4 especies más (perra, zorra, mapache y panda roja), `complemento` y `colorComplemento` en `Posadera`, y `ropaInicial`. Si eliges pañuelo o bufanda, empieza sin la bufanda de cordón, que los taparía. Las partidas de antes se leen igual. Tests: `PosaderaTest` (94 del motor, sin fallos).
  - **Dibujo:** `Tocador.kt` con los 36 pelajes de `PELAJES.md`. Cada pelaje pinta su capa de marca con su color, y el complemento va al final, salvo el delantal, que va bajo las manos. La ropa puesta en el mismo sitio tapa el complemento. El conversor saca los complementos en sus tres colores.
  - **Onboarding:** «Tu posadera» es el tocador de la maqueta de Astra:
    - un espejo redondo con repisa;
    - la posadera saluda al cambiar de especie y se alegra con el pelaje o el detalle, y se queda quieta con movimiento reducido;
    - tres tiras de seis casillas a la vista: especie, pelaje, y detalle con tres colores;
    - «Me llamo», con letra de carta, y «Mi rincón favorito».
  - **Arreglo del lote 25:** en la bota en espejo (la de Cristina), el sillón tapaba la posadera y el armario. Ahora se dan la vuelta con la bota.
  - **Jugabilidad:** es lo primero que ven, y cada una se reconoce de lejos en las escenas de lazo y en las visitas. El complemento no da ventaja; la ropa del armario lo tapa mientras la lleva, así que el armario sigue teniendo sentido.
  - **Visto en el emulador:** el tocador con Cristina (zorra, pelaje fuego y flor lavanda) y las dos botas de cerca. Capturas en `referencia/c6-*.png`.

### La vista de lejos con arte de verdad (lotes 26 y 31) · 18 dic · hecho
- **Bota cerrada:** ventanas, escaparate, puerta y pespunte de Astra.
- **Asomados:** 22 asomados teñidos con el pelaje de cada huésped. De día se asoma la mitad; de noche, todos duermen tras el visillo.
- **Cometa:** atada al banco, con un lazo por día de la semana; en un día tranquilo vuela más baja.
- **Camino:** con matas, viajeros y su maleta.
- **Cielo:** dos nubes más y una bandada por la tarde.
- **Suelo:** la hierba y el camino cambian de color con la hora.
- **Barra de arriba:** la moneda y el cordón de km dibujados.
- **Icono:** adaptable, con su versión temática.
- **Conversor:** aprende el lienzo de 30 × 32 (el mapa ASOMADOS), y hay una herramienta nueva, `herramientas/svg_a_vector.py`, para el icono.
- **Crítica:** de lejos ya se lee el estado de cada bota (cuartos cerrados, libres y ocupados, y quién espera) sin amontonarse.
  - El jardín, verde de noche, destaca demasiado.
  - Siete especies siguen sin asomado.
  - Solo está vista de noche.

### Privacidad, segunda parte (lote 37) · 18 dic · hecho
- Ahora se sube solo lo que «Mis datos» deja compartir. Lo apagado no se sube: la distancia y el tiempo ocultos viajan como 0.
- Los pasos, la cadencia, el desnivel, la potencia, las pausas, el título y el reloj no salen nunca del móvil.
- El aviso de privacidad y el de la ficha completa dicen ya lo que pasa de verdad: para el juego se comparten los km totales y los días con salida.
- «Este año, entre las dos» solo sale si las dos comparten la distancia.

### Los 20 ilustres (lotes 28 y 29) · 18 dic · hecho en el motor
- Las 14 pistas nuevas. Si se cumplen varias a la vez, primero la de temporada.
- Sus 70 cartas, sus 14 regalos, sus dibujos, sus siluetas y sus asomados.
- Las insignias del lote 30: cada una tiene la suya cuando cumple la pista. Si el ilustre ya vino a la otra posada, no vuelve, y ella lo celebra con un aviso.
- Del nombre de los huéspedes comunes salen Eusebio, Anselmo, Rosario y Jacinta, que ahora son ilustres.
- **Crítica:**
  - Félix, Inés, Rosario y Blasco son muy fáciles, y en enero pueden llegar seis o siete ilustres. Se ajusta en la fase E.
  - Las insignias comunes se encienden en cada móvil con su siguiente carrera, no las dos a la vez.
  - La residencia (lote 30) está en duda: a David le parece un nicho con lápidas.

### La residencia (lote 30) · 18 dic · hecho
- **En el jardín de las dos:** el costurero, de solar a torre, con una ventana encendida por mudanza.
- **La compra:** cuesta 450 de la hucha común, en una transacción con la nube.
- **Las mudanzas:** a los 3 días del quinto corazón, el ilustre se muda al costurero y deja libre su cuarto, con su despedida del lote 32.
- **La pantalla:** se abre tocando el costurero. Tiene la estantería de 20 huecos, las insignias de las dos y las cartas que haya abierto cualquiera.
- **Crítica:**
  - el costurero construido no se ha visto en el móvil, porque la hucha de prueba está a 0;
  - la segunda insignia es un aviso de texto, sin postal;
  - la mudanza no tiene animación.


### 18 dic (tarde) · Lotes 32, 36, 40, 41 y balance del 34
- **Lote 40:** textos aplicados y precisiones de privacidad: los parciales no viajan sin distancia y tiempo, y no hay ritmo sin operandos.
- **Lote 32:**
  - Tula, en el motor (`Tula.kt`) y dormida en el lazo;
  - el aviso de la bota que crece;
  - el sello de récord;
  - la mudanza animada;
  - la ropa en la ficha de carrera.
- **Lote 41:** la postal de la segunda insignia, los asomados y los colores de tarde y noche del jardín.
- **Lote 36:** cuatro especies nuevas, la segunda tanda por meses, los recuerdos y las poses de sentado y andando.
- **Balance (fase E):**
  - estrellas a 32/48/62/76;
  - fachada a 90/130/150/210/270;
  - cinco pistas más espaciadas;
  - como mucho un ilustre nuevo por posada cada 7 días.
- **Jugabilidad:**
  - Cada pieza da algo que mirar o algo que esperar, sin culpa. Tula aparece solo al volver; el récord es privado; el aviso de la bota invita a visitar.
  - El espaciado de ilustres convierte el aluvión de enero en una visita por semana.
  - Queda por medir en la prueba con dos móviles (lote 42).

## 18 dic (noche) · Auditoría de Astra: los fallos de la sección 3

Cada arreglo tiene su prueba. Build de debug, pruebas de la app y del motor en verde.
- 3.1 Tula (`Tula.kt`): no se despierta otra vez con una salida del mismo día o anterior; la siesta de agosto mira todo agosto.
- 3.2 Topes (`Motor.kt`, `Estado.carrerasDias`): se cuentan por la fecha de la salida. `LimitesTest`.
- 3.3 Ilustre repetido (`resolverIlustresRepetidos`, llamado al sincronizar): una estancia, dos insignias, una postal para cada una. `Evento.IlustreCompartido` con su aviso.
- 3.4 Recuperación (`ArchivoPartida`, `Repositorio.Carga`, `Nube.Recuperacion`): copia anterior, estado ilegible con «Reintentar», nada de subir encima de una nube sin leer. `ArchivoPartidaTest`.
- 3.5 Hucha (`AportacionHucha`): id guardado antes de enviar y `hucha.ultima_<uid>` en la nube. `HuchaTest`. Las reglas de Firestore ya permiten tocar `hucha.*`.
- 3.6 Celebración (`Momentos.llegadaDe`, `regreso`): la llegada de cada carrera, y una tarjeta para varias. `CelebracionTest`.
- 3.7 Pruebas (`BuildConfig.PRUEBAS`, `Pruebas.activas`): verdadero en debug, falso en release (comprobado en el BuildConfig generado).
- Además: tienda con prueba y deshacer (`Accion.Devolver`, `UltimaCompra`, `HojaCompra`), premios de febrero (`entregarGuardados`, `FebreroTest`), guía del 33 sin ruta y `EnsayosTest` (jardín simultáneo, medianoche, cambio de hora).
- Lo que la auditoría pide y nadie tiene encargado está en PENDIENTES, «Sin encargo todavía».

