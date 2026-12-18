# Entre líneas en el navegador

Abrir web/index.html con doble clic. Las dos fuentes y sus licencias están en fuentes. Los 21 recortes provienen de los SVG del 38, sin las letras trazadas. He corregido el radio vertical de los tres adhesivos solo en estas copias. La hoja contiene 14 capturas de Chrome de 390 × 844 en dos filas. El marcador de la nota de David es el que trae el ejemplo del 38.

## Sustituir los datos

1. Colocar datos.json junto a datos-ejemplo.json con el mismo formato. En un origen que permita leer archivos vecinos, index.html intenta datos.json primero y el ejemplo después. No combina ambas fuentes.
2. Al abrir con doble clic, Chrome bloquea la lectura automática de JSON vecinos desde file://. Por eso se incluye una copia del ejemplo en entre-lineas.js. Usar Abrir datos para elegir el JSON local. Funciona sin servidor ni conexión y no guarda la selección al cerrar. Si el ejemplo cambia, seleccionarlo también por ese botón.
3. Para regalar una copia que abra los datos elegidos directamente con doble clic, ejecutar una vez node preparar.cjs en lote-39. Genera web/album.html, con el JSON preferente incrustado. Repetir al cambiarlo. Mantener el resto de recursos a su lado. El navegador no necesita Node. La copia contiene los datos en claro y debe quedarse en el ámbito privado. Solo he usado el ejemplo inventado.

El calendario acepta null para un día desconocido. Una página sin su dato se omite. La pausa requiere habilitada verdadera y texto. El ejemplo de fechas no incluye información de empates en el máximo diario, de modo que la web solo conoce la fecha elegida. No se calcula nada sobre un chat.

## Jugabilidad

Tocar los lados, deslizar o usar las flechas. La última página permite volver al principio. Al retroceder y con movimiento reducido queda la composición final quieta. La barra refleja las páginas presentes. El calendario ofrece su lista en un cuadro que se cierra con su botón o Escape.

Pruebas con Chrome de escritorio en modo móvil, red HTTP y HTTPS bloqueadas. En pruebas.html se ven 14, 12, 14 y 14 páginas a 360, 390 y 430 px. Se comprobó también la inserción de la pausa, el teclado, el gesto simulado y los 30 días de junio. Queda por probar el gesto y el lector de pantalla en el móvil físico. Las animaciones usan los tiempos del sistema y grupos de recortes, con movimientos conjuntos en las etiquetas y el hilo.
