# Datos de muestra para Entre líneas

Ejemplo completamente ficticio de enero a diciembre de 2026. El relato habla desde el yo que escribe el regalo al tú que lo recibe. No enviar el chat al navegador. Preparar únicamente estos agregados en local. Usar enteros no negativos, fechas civiles ISO, días de lunes a domingo y la zona Europe/Madrid. Contar una unidad por envío de una de las dos personas, incluidos adjuntos. Dejar fuera avisos de servicio y duplicados. Excluir días sin cobertura del archivo de las afirmaciones sobre ausencia. Si un dato no se puede calcular, omitir la página y renumerar. Nunca inventar un dato para la versión personal.

| N.º | Campos exactos | Ejemplo ficticio y cálculo |
|---|---|---|
| 01 | inicio y fin, dos fechas YYYY-MM-DD | 2026-01-01 y 2026-12-31. Ajustar la referencia a un año si cambia el intervalo. |
| 02 | mensajes, entero | 48210. Formato visible 48 210. |
| 03 | fechaMax, fecha, y totalDia, entero | 2026-04-14 y 720. Mayor total conjunto. En empate tomar la primera fecha y escribir «Uno de los días más habladores». El día de semana se deriva de la fecha. |
| 04 | horaPunta, entero de 0 a 23 | 22 para el intervalo de 22:00 a 22:59. Contar por hora local y elegir la primera en empate. |
| 05 | abreYo y abreTu, dos enteros | 60 y 40. Por cada mañana entre 06:00 y 11:59 contar solo el primer envío. Excluir empates de hora exacta sin orden conocido y mañanas vacías. Denominador igual a la suma. Adaptar el pie a quién inicia más mañanas o al empate. |
| 06 | palabras, lista de cinco objetos con forma de texto y veces entero | vale 500, luego 400, anda 300, aquí 200 y claro 100. Agrupar mayúsculas y espacios. Revisar a mano nombres y muletillas. Hasta 12 caracteres por etiqueta. |
| 07 | favoritos, tres objetos con idDibujo de tipo texto y usos entero | gato 300, flor 200, corazon 100. Mapeo manual a recortes propios. No reproducir archivos de stickers ni glifos del sistema. |
| 08 | diasSeguidos, entero | 120. Mayor intervalo de días civiles consecutivos con al menos un envío de cualquiera. En la muestra cada marca equivale a un día. Si supera 180, usar una rueda de 60 divisiones decorativas y el valor exacto al centro. |
| 09 | gatos, dos objetos con alias de texto y menciones entero | Miga 200 y Pipa 150. Nombres de prueba. Asociar apodos solo tras revisión de David. Un mensaje cuenta una vez por gato. |
| 10 | temas, cuatro objetos con etiqueta de texto y cantidad entero | Planes 400, Comida 300, Música 200 y Cine 100. Una categoría principal por mensaje clasificado. Dividir por la suma de las cuatro y repartir el redondeo por mayores restos. Anchura máxima proporcional a la mayor. |
| 11 | mes, cadena YYYY-MM, y diarios, lista de enteros en orden civil | 2026-06. La lista bajo la tabla tiene 30 valores. Desplazar el primer día según calendario. Admitir 28 a 31 días y hasta seis filas. |
| 12 | hitos, lista de uno a tres objetos con fecha ISO y titulo de hasta 20 caracteres | 2026-02-10 El paseo, 2026-05-20 La escapada, 2026-10-30 El concierto. Son huecos que David sustituye manualmente. |
| 13 | fraseDavid, texto de hasta 100 caracteres, y meses, entero | Marcador [Frase final de David] y 12 meses. Eliminar el pie de prueba al colocar su frase. Si está vacía, no mostrar el marcador en la entrega. |
| 14 | fin, fecha ISO reutilizada de la portada, y cierre, texto breve | 2026-12-31 y «Me queda una cosa que decirte. Te la mando ahora». Adaptar el cierre al periodo. |

## Calendario de ejemplo

[0, 5, 12, 25, 60, 10, 5, 14, 30, 40, 5, 20, 45, 65, 0, 5, 21, 30, 4, 0, 12, 17, 33, 56, 30, 1, 4, 2, 12, 20]

Junio empieza en lunes. Hay 27 días con mensajes. Las clases son 0, de 1 a 9, de 10 a 24, de 25 a 49 y desde 50. Marfil, maíz, rosa, bermellón y tinta, en ese orden. Un dato ausente se representa aparte como «sin datos».

## Hueco opcional de David

Entre 12 y 13 reservar en la implementación un objeto opcional pausa con habilitada de tipo booleano y texto manual. Por defecto está ausente. Solo si David lo activa explícitamente y aporta el texto, insertar una página de papel marfil con sus palabras, sin estadísticas, animación ni etiquetas automáticas. Renumerar las 15 páginas. No inferir discusiones, emociones ni ausencias a partir del chat. Revisar la selección de palabras, temas y fechas antes de usarla.
