# Lote 28: catorce ilustres más (diseño y textos)

**Lee antes:**
- `CONTRATO.md`;
- `lote-13.md` y `lote-13/NOTAS.md`: los cinco primeros ilustres y Melchora;
- `lote-14/textos.md`: el tono de las cartas;
- `juego/src/main/kotlin/posadas/juego/Ilustres.kt` y `Contenido.kt` (lista `ILUSTRES`). Son solo de lectura: mira cómo se escriben hoy las pistas.

**Escribe solo en** `diseno-juego/arte/lote-28/`.

## Por qué
A David le encantan los ilustres: personajes misteriosos que llegan cuando se cumple su pista, como un logro que se descubre. Quiere **20 en total**. Hoy hay 6: Melchora, Bartolo, Cayetano, Nieves, Abu y Cándida. Faltan **14**.

Además, a partir de ahora los ilustres **se quedan para siempre**: cuando acaba su estancia se mudan a la residencia de las dos (lote 30). Así que cada uno es, a la vez, un logro compartido y un vecino.

## Lo que necesito por ilustre
Una ficha en `ILUSTRES.md` con:

| Campo | Qué |
|---|---|
| id | en minúsculas y sin tildes, como `bartolo` |
| nombre | un nombre de persona mayor y entrañable, variado: que no se repitan las terminaciones |
| especie | **distinta** de los huéspedes comunes, de las posaderas (lote 27) y de los otros ilustres |
| manía | una palabra, como «dormilona» o «cotilla» |
| estilo y gusto | uno de los estilos del juego (bosque, huerta, dulce, noche, marinero…) y un gusto (lectura, plantas, golosinas, luz, música…) |
| pista | la frase que se lee bajo su silueta. Tiene que decir qué hacer, con cariño y sin números fríos |
| condición | la regla exacta para el motor, con las señales de la lista de abajo |
| 5 cartas | una por corazón, de 2 a 4 frases. Cuentan su historia poco a poco, y la quinta cierra algo |
| exclusivo | el mueble que deja a los 3 corazones: id, nombre, hueco (techo, pared, ventana, mesilla, cama o suelo) y estilo |
| placa | la frase de su placa en la residencia, de unas 6 palabras |

## Las señales que el motor sabe leer
Escribe cada condición **solo** con estas señales:
- **De una carrera:** hora de salida, duración, km, ritmo (min/km), día de la semana y mes.
- **Acumulado:**
  - km de la semana, de una o de las dos;
  - semanas seguidas con alguna salida;
  - km totales;
  - ojales del cordón.
- **Las dos:** día de lazo (las dos corren el mismo día) y semanas en las que corrieron las dos.
- **La posada:**
  - un mueble concreto colocado, o uno de cierto estilo, hueco o gusto;
  - papel, suelo o vista de ventana;
  - etapa de la bota;
  - una versión de fachada puesta;
  - piezas del jardín.
- **Los huéspedes:** alguien con N corazones, cartas recibidas, recuerdos de especie y cuartos abiertos.
- **Lo social:** pegatinas dejadas en la puerta de la otra y visitas a su posada.

**Nunca** uses calorías, pulso, ruta, lugar, tiempo atmosférico ni una comparación entre las dos. Y tampoco rachas que se rompan al descansar: «semanas seguidas» solo puede sumar, nunca quitar lo ganado.

## Reparto
Que la lista entera tenga variedad:
- **unos 4 fáciles**, para el primer mes (una salida de tarde, colocar algo concreto);
- **unos 6 medios**, para el invierno;
- **unos 4 largos**, para la primavera (100 km de las dos, diez días de lazo);
- **al menos 5 que pidan algo de las dos**, porque el juego es de dos.
- **Uno por temporada:** invierno, primavera, verano y otoño, que solo llegue en esos meses. Así enero no lo agota todo.

## Entrega
- `ILUSTRES.md`, con las 14 fichas y una tabla final con id, especie, dificultad, condición y exclusivo;
- `NOTAS.md`, con su **Jugabilidad**: en qué mes del año calculas que llega cada uno si corren 2 o 3 veces por semana, y por qué ninguno se siente imposible ni castiga descansar.

El arte de los 14 es el lote 29.
