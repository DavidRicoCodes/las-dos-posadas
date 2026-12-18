# Dos botas hasta el 30 de junio de 2027

**El primer cuello de botella son las estrellas.** En el recorrido A las dos estrenan jardineras el 28 de marzo. Mei puede estrenar toldo el día 30. Mientras tanto, once ilustres han llamado ya en enero y el costurero sigue siendo un solar hasta el 7 de marzo. Abriría el álbum desde Reyes y ensayaría primero la bajada de 35 a 32 puntos. [Cambios y prueba de contraste](NUMEROS.md).

## Tres recorridos enlazados

Del miércoles 6 de enero al miércoles 30 de junio, ambos incluidos. S1 va del 6 al 12. S26 contiene solo el último miércoles. Las semanas del motor van de lunes a domingo. Hay siempre dos cuentas por el cordón y el dinero común. A sirve de referencia de Mei. B introduce el parón de Cristina. C conserva el parón y deja en marzo únicamente el sábado 13 para las dos. Comparar B con A aísla febrero y C con B aísla marzo.

Mei sale lunes, miércoles y sábado. Cristina, jueves y sábado. Siempre 3 km, a las 18 h entre semana y a las 9 h los sábados. Ritmo de 7 min/km entre semana y 8 el sábado. Ambas entradas se sincronizan ese día. Son los perfiles pedidos, más activos que los 12–18 km mensuales del perfil normal de [simulacion.py](../../simulacion.py). Este ejercicio determinista sigue el calendario real y las reglas de Kotlin. El simulador anual anterior no contiene el costurero ni estas catorce fichas.

## Qué se cuenta

- [GameConfig](../../../juego/src/main/kotlin/posadas/juego/GameConfig.kt), [Recibidor](../../../juego/src/main/kotlin/posadas/juego/Recibidor.kt), [Fachada](../../../juego/src/main/kotlin/posadas/juego/Fachada.kt), Reglas, Motor y Contenido para tarifas, habitaciones, permisos y obras. [GDD §3, §6.5 y §10](../../GDD.md) para invitados, hucha y Reyes. [Economía §3](../../estudio-economia.md) para contrastar etapas. Conservo el cobro a la mañana siguiente confirmado en la [revisión del 20](../lote-20/REVISION.md).
- Un cuarto ocupado de bienvenida, segundo con la primera salida propia y otro a 6, 14, 32 y 70 km de cordón. Cada cordón suma los km propios y un cuarto de los ajenos. Cada salida propia añade una plaza ocupada si cabe. Modelo de ocupación estable con relevos inmediatos. El invitado en espera no añade renta. No simulo el sorteo de deseos, cambios de humor ni la cola física del sillón.
- Comienzo con 150 por cuenta. Cada noche cobro 8,40 por plaza ocupada, tarifa de contento, por el multiplicador de la etapa al acostarse. Redondeo cada tarro diario a céntimos y aparto el 10 % para la hucha, también a céntimos. Recogida diaria. Excluyo adelantos, propinas, premios, visitas, rentas de jardín y gasto de ropa. La rotación evita la tarifa de casa de 2. Son saldos de escenario. Un huésped que permanezca en casa o un cuarto vacío los rebaja.
- La hucha ahorra primero para el costurero propuesto de 450. Sin aportes manuales. Un pago al alcanzar el precio. Las dos conservan el álbum aunque no hayan pagado. No descuento otras metas comunes. Cada mañana se cobra, se estrena lo pagado ayer, se suman salidas y se compra. Una variante por etapa en orden, la de menor precio. Luego banco largo de 200 desde el día 40 y tinaja de 250 desde el 80, contando Reyes como día cero. Se reintentan compras sin saldo.
- Decoración por sobres de 25 hasta invertir por cuarto abierto 200, 325, 450, 575 y 575 según etapa. Son presupuestos acumulados. Para que la partida se pueda repetir sin decidir centenares de muebles, estimo encanto medio como mínimo de 92 y 15 + 0,134 × inversión media. Es una hipótesis de decoración, no una fórmula del motor. El motor calcula capas, cama, techo, ocupación y coherencia de estilo. Excluyo exterior adicional y jardín. Aplico la parte entera de 70 % de la media más 30 % de 15 por mejora y 15 por sitio con variante de pago. Mantengo el máximo histórico de estrellas. Pago la obra al final, si cumple km, estrellas y saldo. A los 70 días en una etapa el requisito de km baja un tercio.
- Para fechas de ilustres uso [las condiciones del 28](../lote-28/ILUSTRES.md) y las seis de [Contenido](../../../juego/src/main/kotlin/posadas/juego/Contenido.kt). En el papel el móvil de hojas está colocado al invertir 70, limonero desde 22 km de cordón y 300 invertidos, adorno de ventana con 350, luz nocturna desde 50 km y 500, barreño desde 95 km y 800. Estas son decisiones de compra supuestas, sujetas a tener la página. Pegatina cada siete días desde el 13 de enero, seis cartas el día 35 y cuatro recuerdos el día 90. No son umbrales nuevos del motor.
- Cada llegada es la primera convocatoria a la puerta o al sillón. La mudanza exige que termine la estancia. No cuento una ventana encendida por el mero desbloqueo. Un ilustre por salida, primero Mei en el desempate de la prueba. El día de Reyes ocupa su turno Melchora. Primero invitación de Cándida, luego temporada, los otros cuatro del catálogo y los del 28 por orden. Reevalúo en la siguiente salida si coinciden. El estado diario de lazo se conoce al sincronizar ambas. MC indica una pista conjunta, con una única convocatoria. Al repetirla solo se añade insignia. Es una propuesta del 30. Hoy el código descarta al conocido por la otra y solo incluye seis ilustres.

## Cuándo llama cada vecino

M y C indican la puerta de la primera invitación individual. En las pistas de ambas se indica MC. En cada pareja se comparte la fecha de llegada. Trinidad queda fuera de enero a junio por calendario.

| Ilustre | A · regular | B · parón | C · marzo flojo |
|---|---|---|---|
| Melchora | S1 · 06/01 M | S1 · 06/01 M | S1 · 06/01 M |
| Bartolo | S5 · 08/02 M | S5 · 08/02 M | S5 · 08/02 M |
| Cayetano | S1 · 09/01 C | S1 · 09/01 C | S1 · 09/01 C |
| Nieves | S10 · 10/03 M | S10 · 10/03 M | S14 · 10/04 M |
| Abu | S3 · 23/01 MC | S3 · 23/01 MC | S3 · 23/01 MC |
| Cándida | S20 · 19/05 M | S20 · 19/05 M | S24 · 19/06 M |
| Félix | S1 · 07/01 C | S1 · 07/01 C | S1 · 07/01 C |
| Inés | S1 · 11/01 M | S1 · 11/01 M | S1 · 11/01 M |
| Rosario | S1 · 09/01 M | S1 · 09/01 M | S1 · 09/01 M |
| Blasco | S2 · 13/01 M | S2 · 13/01 M | S2 · 13/01 M |
| Rufina | S2 · 16/01 MC | S2 · 16/01 MC | S2 · 16/01 MC |
| Gaspar | S2 · 14/01 C | S2 · 14/01 C | S2 · 14/01 C |
| Pilar | S6 · 10/02 M | S6 · 10/02 M | S6 · 10/02 M |
| Anselmo | S3 · 21/01 MC | S3 · 21/01 MC | S3 · 21/01 MC |
| Mercedes | S2 · 16/01 MC | S2 · 16/01 MC | S2 · 16/01 MC |
| Jacinta | S8 · 01/03 M | S8 · 01/03 M | S10 · 13/03 M |
| Leonor | S7 · 20/02 MC | S8 · 24/02 MC | S8 · 24/02 MC |
| Facundo | S22 · 02/06 M | S22 · 02/06 M | S22 · 02/06 M |
| Trinidad | Desde septiembre | Desde septiembre | Desde septiembre |
| Eusebio | S10 · 13/03 MC | S11 · 20/03 MC | S14 · 10/04 MC |

## Caja y estrenos

En cada celda de caja figuran entradas del mes, pagos del mes y saldo al cierre, en ese orden. Enero incluye la bienvenida. La última columna compara saldo con el gasto pendiente elegible en cada bolsillo y en la hucha. El signo menos indica cuánto falta para completar el plan de ese día. El positivo es el excedente tras reservarlo. No hay préstamos entre cuentas ni se pagan por adelantado obras bloqueadas. Km propios acumulados. La columna de visitas cuenta ilustres únicos convocados.

### A · Mei sale tres veces, Cristina dos

Costurero compartido · S9 · 07/03.

| Posada | Recién estrenada | Jardineras | Toldo | Buhardilla | Banderines |
|---|---|---|---|---|---|
| Mei | S1 · 06/01 | S12 · 28/03 | S12 · 30/03 | S18 · 08/05 | S25 · 27/06 |
| Cristina | S1 · 06/01 | S12 · 28/03 | S13 · 02/04 | S18 · 10/05 | S26 · 30/06 |

| Mes | Km M / C | Visitas | Mei · entra / paga / saldo | Cristina · entra / paga / saldo | Hucha · entra / paga / saldo | Libre o falta M / C / hucha |
|---|---|---|---|---|---|---|
| Enero | 33 / 24 | 11 | 837,96 / 825,00 / 12,96 | 807,72 / 800,00 / 7,72 | 149,52 / 0,00 / 149,52 | -162,04 / -192,28 / -300,48 |
| Febrero | 69 / 48 | 14 | 1118,88 / 575,00 / 556,84 | 1058,40 / 400,00 / 666,12 | 241,92 / 0,00 / 391,44 | 556,84 / 666,12 / -58,56 |
| Marzo | 111 / 72 | 17 | 1411,60 / 1945,00 / 23,44 | 1364,88 / 1570,00 / 461,00 | 308,49 / 450,00 / 249,93 | -831,56 / -39,00 / 249,93 |
| Abril | 147 / 99 | 17 | 1442,40 / 855,00 / 610,84 | 1439,68 / 1430,00 / 470,68 | 320,10 / 0,00 / 570,03 | -289,16 / -429,32 / 570,03 |
| Mayo | 189 / 126 | 18 | 1532,34 / 1900,00 / 243,18 | 1528,70 / 1900,00 / 99,38 | 339,88 / 0,00 / 909,91 | -1256,82 / -1400,62 / 909,91 |
| Junio | 228 / 150 | 19 | 1503,78 / 1500,00 / 246,96 | 1497,00 / 1500,00 / 96,38 | 333,18 / 0,00 / 1243,09 | -53,04 / -203,62 / 1243,09 |

### B · Cristina descansa del 8 al 14 de febrero

Costurero compartido · S9 · 07/03.

| Posada | Recién estrenada | Jardineras | Toldo | Buhardilla | Banderines |
|---|---|---|---|---|---|
| Mei | S1 · 06/01 | S12 · 28/03 | S13 · 31/03 | S18 · 08/05 | S25 · 27/06 |
| Cristina | S1 · 06/01 | S12 · 28/03 | S13 · 03/04 | S18 · 11/05 | S26 · 30/06 |

| Mes | Km M / C | Visitas | Mei · entra / paga / saldo | Cristina · entra / paga / saldo | Hucha · entra / paga / saldo | Libre o falta M / C / hucha |
|---|---|---|---|---|---|---|
| Enero | 33 / 24 | 11 | 837,96 / 825,00 / 12,96 | 807,72 / 800,00 / 7,72 | 149,52 / 0,00 / 149,52 | -162,04 / -192,28 / -300,48 |
| Febrero | 69 / 42 | 14 | 1103,76 / 575,00 / 541,72 | 1058,40 / 400,00 / 666,12 | 240,24 / 0,00 / 389,76 | 541,72 / 666,12 / -60,24 |
| Marzo | 111 / 66 | 17 | 1410,24 / 1945,00 / 6,96 | 1327,08 / 1570,00 / 423,20 | 304,14 / 450,00 / 243,90 | -848,04 / -76,80 / 243,90 |
| Abril | 147 / 93 | 17 | 1442,40 / 855,00 / 594,36 | 1438,32 / 1430,00 / 431,52 | 319,95 / 0,00 / 563,85 | -305,64 / -468,48 / 563,85 |
| Mayo | 189 / 120 | 18 | 1532,34 / 1900,00 / 226,70 | 1526,88 / 1900,00 / 58,40 | 339,68 / 0,00 / 903,53 | -1273,30 / -1441,60 / 903,53 |
| Junio | 228 / 144 | 19 | 1503,78 / 1500,00 / 230,48 | 1497,00 / 1500,00 / 55,40 | 333,18 / 0,00 / 1236,71 | -69,52 / -244,60 / 1236,71 |

### C · Se suma un marzo de una salida por amiga

Costurero compartido · S9 · 07/03.

| Posada | Recién estrenada | Jardineras | Toldo | Buhardilla | Banderines |
|---|---|---|---|---|---|
| Mei | S1 · 06/01 | S12 · 28/03 | S13 · 31/03 | S18 · 08/05 | S25 · 27/06 |
| Cristina | S1 · 06/01 | S12 · 28/03 | S12 · 30/03 | S19 · 16/05 | — |

| Mes | Km M / C | Visitas | Mei · entra / paga / saldo | Cristina · entra / paga / saldo | Hucha · entra / paga / saldo | Libre o falta M / C / hucha |
|---|---|---|---|---|---|---|
| Enero | 33 / 24 | 11 | 837,96 / 825,00 / 12,96 | 807,72 / 800,00 / 7,72 | 149,52 / 0,00 / 149,52 | -162,04 / -192,28 / -300,48 |
| Febrero | 69 / 42 | 14 | 1103,76 / 575,00 / 541,72 | 1058,40 / 400,00 / 666,12 | 240,24 / 0,00 / 389,76 | 541,72 / 666,12 / -60,24 |
| Marzo | 72 / 45 | 15 | 1410,24 / 1945,00 / 6,96 | 1176,33 / 1820,00 / 22,45 | 287,40 / 450,00 / 227,16 | -848,04 / -707,55 / 227,16 |
| Abril | 108 / 72 | 17 | 1442,40 / 855,00 / 594,36 | 1378,32 / 1180,00 / 220,77 | 313,28 / 0,00 / 540,44 | -305,64 / 220,77 / 540,44 |
| Mayo | 150 / 99 | 17 | 1532,34 / 1900,00 / 226,70 | 1517,78 / 1650,00 / 88,55 | 338,68 / 0,00 / 879,12 | -1273,30 / -161,45 / 879,12 |
| Junio | 189 / 123 | 19 | 1503,78 / 1500,00 / 230,48 | 1497,00 / 250,00 / 1335,55 | 333,18 / 0,00 / 1212,30 | -69,52 / -164,45 / 1212,30 |

## Hallazgos para jugar en dos teléfonos

| Momento | Qué puede fallar | Por qué importa | Propuesta y prueba |
|---|---|---|---|
| Antes de aceptar Salud | PrivacidadActivity.kt excluye pulso y ruta. Salud.kt pide detalle junto al acceso básico y procesa pulso y ruta si llegan. | La promesa de Reyes entra en conflicto con el permiso visible. | Corregir el aviso antes de distribuir. Separar permisos básicos y detalle voluntario. Probar sin detalle, con pulso y con una sesión que traiga ruta. Las calorías quedan fuera. |
| Primer sábado | A las dos les puede tocar el mismo ilustre antes de sincronizar. | Una llegada doble abriría dos estancias y dos luces. | Guardar una estancia por pareja e ilustre y dos insignias por separado. Sincronizar en orden inverso y comprobar una mudanza. |
| Enero, con el solar vacío | Once convocatorias antes de pagar. El sillón solo representa una espera. | Un álbum bloqueado escondería buena parte del regalo. Una espera nueva podría desplazar a la anterior. | Permitir lectura en el solar. Reservar cada convocatoria con su fecha en una lista y comprobar dos ilustres sin cuarto el mismo sábado. No cobrar ni iluminar hasta la mudanza. |
| Semana de febrero sin carrera | En B se mantiene el ingreso de habitaciones y cambia la fecha de Eusebio. | Si la ola de visitas se confunde con una racha, el descanso parece un castigo. | Guardar días compartidos distintos y comprobar que la vuelta suma uno sin borrar los anteriores. |
| 28 a 30 de marzo | Las mejoras externas concentran dos obras de Mei en 48 horas. | Apenas hay tiempo de ver la jardinera desde la otra cuenta. | Ensayar 32 puntos y agrupar avisos pendientes por bota. Abrir la visita en la última versión elegida. |
| 30 de junio, escenario C | Cristina tiene 1.335,55 y le faltan 164,45 para la obra de 1.500. La hucha tiene 1.212,30. | El total compartido puede parecer dinero disponible para la fachada. | Mostrar el saldo personal y la diferencia en la obra. No mezclar fondos. |
| Insignia de Melchora | Cristina recibe roscón y postal, mientras la estancia es de Mei. | La placa podría exigir a Cristina una llegada que nunca se repetirá. | Hacer que abrir el regalo del 7 conceda su insignia retroactiva sin duplicar la camella. |
| Junio y septiembre | La torre queda cerrada aunque se salga a diario. | Con 19 visitas puede parecer una avería. | Mostrar la pista de otoño en el último hueco. Mantener el avance del costurero al cambiar de año. |

La prueba prioritaria es repetir C con una sola plaza de espera real, huéspedes que alcancen cinco corazones y cobro no diario. La tabla mide capacidad de financiación y fechas posibles. La ocupación efectiva, las páginas sorteadas y las fechas de salida del cuarto requieren el motor integrado.
