# Brief: diseño de juego de «Las dos posadas»

Objetivo: un **documento de diseño de juego (GDD)** completo, coherente y divertido, con una economía equilibrada y comprobada por simulación. Tiene que dejar todo claro para programarlo en Kotlin + Compose con Firebase.

## Contexto que hay que leer
- `app-carreras/PRODUCT.md`: quiénes son, el stack, las restricciones y los principios. Ojo: el concepto de mapa o mundo de ese archivo **ha cambiado**; manda este brief.
- `PLAN.md`: arquitectura técnica (Health Connect, GPS, Firestore en el plan Spark sin Cloud Functions, WorkManager cada 15 min, avisos locales).
- `inspiracion/animal-restaurant/notas.md` e `inspiracion/cats-and-soup/notas.md`, con sus capturas (los juegos favoritos de Mei).
- `app-carreras/mockups/propuestas/juego-ar/fichas.json` y `.../1.html`: la propuesta «El par: posada de zapatillas», que es la base.
- `app-carreras/mockups/estetica/BRIEF.md`: la pantalla de referencia que se está dibujando.

## Las jugadoras y sus números reales
- Mei (Madrid) y Cristina (Granada) corren **menos de 20 km al mes cada una**. Son corredoras ocasionales: salidas de 2 a 8 km, entre 2 y 6 veces al mes cada una.
- Hay que diseñar también para un mes flojo (0-5 km) y para un mes en que se animen (30-40 km cada una).
- La app se entrega el **6 de enero de 2027**. Tiene que divertir desde el día 1 y seguir teniendo cosas que hacer a los 12 meses.

## Lo que ha decidido el usuario (respetar)
- **Dos posadas de animalitos**, una de Mei y otra de Cristina. Que sean zapatillas es divertido pero no obligatorio.
- **Ellas son dos bichitos permanentes**, las posaderas, que se personalizan al empezar.
- **Los animalitos llegan y se quedan.**
- **Al principio cada posada tiene pocas habitaciones**: la suya y una para huéspedes.
- **Correr desbloquea habitaciones**, porque así anima más a correr. Las **monedas las dejan los huéspedes**.
- **Problema de balance:** no puede haber habitaciones infinitas ni 400 si corren mucho. Una idea del usuario: correr también desbloquea **visitantes nuevos** y **diseños nuevos** (muebles, decoraciones) que luego se compran con las monedas de los huéspedes.
- **Las habitaciones se decoran por dentro.**
- **Preferencias de los huéspedes:**
  - un bocadillo de pensamiento con lo que quieren (por ejemplo, una lámpara);
  - si su habitación no lo tiene, pagan menos;
  - si lo tiene, se ponen muy contentos, echan corazones y pagan más.
- Quiere **una lógica compleja e interesante** de juego de hotelito o restaurante, al estilo de Animal Restaurant (llega alguien que pide un pescado y, si no lo tienes, no hay propina). Aquí, en versión hotel.
- **Una pestaña de estadísticas tipo Strava**: distancia, tiempo, ritmo e intervalos o parciales, con interruptores para ocultar datos (por ejemplo, las calorías).

## Lo que pidió Cristina
- Monedas que sirvan para algo: decoración y **ropita para las mascotas o personajes**.
- Ver lo corrido como en Strava.
- **Nada de conquistar territorio.**

## Principios que no se rompen (de PRODUCT.md)
- Constancia antes que rendimiento: un trote de 2 km también se celebra.
- **Juntas, nunca contra**: nada de rankings entre ellas. Pero sí puede haber dos posadas con identidad propia que se ayudan: regalos, huéspedes que se mudan de una a otra, lo que sea.
- **Cariño sin presión.** Nada de castigos, culpa ni rachas que se rompen con drama. Ningún huésped se va enfadado para siempre ni se muere nada. Un mes sin correr no destruye nada.
- Sin monetización, sin anuncios y sin compras: es un regalo. Que no haya diseños que «empujen a gastar».

## Qué debe contener el GDD (`app-carreras/diseno-juego/GDD.md`)
1. **Fantasía y bucle principal**: el minuto a minuto, el día a día, la semana y el mes. Qué hace la jugadora cuando abre la app sin haber corrido y cuando abre tras correr.
2. **Entidades y su modelo de datos**:
   - posada, habitación, mueble o decoración, diseño o receta, huésped (especie, rasgos, preferencias, estancia, felicidad), posadera (personalización, ropa), carrera, monedas, inventario, colección o álbum, eventos;
   - propuesta de colecciones de Firestore y qué vive en local (Room).
3. **Huéspedes**:
   - cómo llegan: ligado a correr, tiempo, decoración o rareza;
   - cuánto se quedan, si «se quedan» para siempre o en rotación, y cómo encaja eso con «los animalitos se quedan»;
   - preferencias (una o varias, categorías, estilos o temas);
   - felicidad, cómo se calcula y qué cambia (propina, corazones, recuerdos, amistad);
   - rarezas o huéspedes especiales;
   - historias, cartas, recuerdos y álbum.
4. **Economía** completa con números: fuentes y sumideros de monedas, precios, costes de habitaciones, tablas de desbloqueo por km, ingresos mientras no juegas (con tope) y recogida.
5. **Progresión y techo**: la solución al problema de las habitaciones infinitas, explicada y justificada. Por ejemplo, un número de habitaciones con techo, plantas, mejoras de habitación, alas temáticas, temporadas, diseños, huéspedes raros… Qué da correr cuando ya está todo abierto.
6. **Lo cooperativo**:
   - qué pasa cuando corren el mismo día o la misma semana;
   - qué comparten (bote, huéspedes, regalos, visitas a la posada de la otra);
   - cómo se evita que una se quede atrás y se sienta mal.
7. **Personalización**: las posaderas, su ropa y el armario.
8. **Estadísticas**: qué datos, parciales por km, histórico, interruptores y cómo se conectan con el juego sin presionar.
9. **Eventos y estaciones**: calendario de un año, con Navidad, primavera…
10. **Onboarding**: los primeros 10 minutos del 6 de enero, con la dedicatoria.
11. **Avisos**: qué notificaciones locales y cuándo, sin agobiar.
12. **Contenido para la v1** (lo que hay que dibujar, con listas y cantidades): especies, muebles, ropa, diseños.
13. **Alcance**: v1 para el 6 de enero frente a lo que viene después. Hay que ser realista: queda menos de 3 semanas y todo el arte es vectorial hecho a mano.
14. **Casos límite**: un mes sin correr; una corre mucho y la otra nada; carreras duplicadas; dos móviles a la vez (conflictos en Firestore); reloj del móvil manipulado (no importa mucho, pero que no se rompa).
15. **Simulación**: un script `app-carreras/diseno-juego/simulacion.py` (Python estándar, sin dependencias) que simule 12 meses con los tres perfiles (flojo, normal y animado). Debe enseñar cuándo se abre cada habitación, cuántas monedas hay, cuánto tarda en comprarse cada cosa y si en algún momento la jugadora se queda sin nada que hacer o con demasiadas monedas. Incluye la salida resumida en el GDD.

Todo en español de España. Las fórmulas y tablas tienen que ser concretas (números, no «un poco más»), pero ajustables desde un único `GameConfig`.
