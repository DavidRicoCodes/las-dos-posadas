# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Stack
Kotlin + Jetpack Compose. Un solo módulo `:app`, con MVVM + StateFlow, Navigation Compose y Room para la caché local. minSdk 28, targetSdk 35. Backend: Firebase en el plan gratuito Spark (Auth con Google, Firestore), sin Cloud Functions. Se distribuye como APK firmado (Firebase App Distribution o envío directo), no por Google Play.

## Users
Dos usuarias, y solo dos: **Mei** (vive en Madrid) y **Cristina** (vive en Granada). Son amigas, nacieron en Murcia y se conocieron allí. Las dos tienen móvil Samsung y salen a correr por su cuenta, cada una en su ciudad. Hasta ahora se mandaban capturas de Samsung Health para animarse. Corren menos de 20 km al mes cada una: son corredoras ocasionales, no atletas.

## Product Purpose
App privada solo para Mei y Cristina, que corren a distancia (Madrid y Granada). Convierte cada carrera en monedas y en una planta que brota en un mundo cottagecore que construyen juntas. Lo importante es la constancia y la compañía, no el rendimiento.

Habrá funcionado si las dos tienen ganas de salir a correr para ver qué pasa en su mundo, y si la app sustituye a las capturas que se mandaban.

Es un regalo de Reyes para Mei, con entrega el 6 de enero de 2027.

## Positioning
No es una app de running genérica ni una red social: es un juego íntimo para dos personas concretas.
- **Cada carrera planta algo** en un mundo compartido, de modo que el jardín acaba siendo el diario visual de todo lo que han corrido.
- Los **km sumados** de las dos desbloquean zonas nuevas del mapa.
- No hay clasificaciones contra desconocidos, ni dietas, ni presión por el rendimiento.

## Operating Context
- **Antes de salir:** cada una corre sola en su ciudad. Graba la carrera con Samsung Health, que la app importa vía Health Connect, o con el grabador GPS propio de la app.
- **Después de correr:** abre la app y ve la celebración (monedas, la planta que brota), y luego la carrera de la otra en el feed.
- **Entre carreras:** gastan monedas en la tienda, colocan objetos en el mundo, se mandan regalos, notitas y reacciones, y miran la "postal de la semana" que trae la compañera los domingos.
- **El ritual de entrega:** el 6 de enero, con el equipo de las dos ya creado y una dedicatoria en el onboarding.

## Capabilities and Constraints
- **Datos de carrera:** se importan las sesiones de running de Samsung Health vía Health Connect y hay además un grabador GPS propio (foreground service). Se evita duplicar carreras cuando las dos fuentes se solapan.
- **Economía:** se ganan monedas al correr, con un bonus de "lazo" cuando las dos corren el mismo día o la misma semana, rachas semanales, y un bote común más las monedas propias.
- **Mundo compartido:** una cuadrícula con zonas que se desbloquean por km sumados, una tienda (casitas, plantas, animalitos, decoración) y la colocación de objetos.
- **Compañera:** un personaje que vive en el mundo, reacciona y tiene algunos accesorios. Nunca se pone triste ni castiga si no corren.
- **Compartir:** reacciones con pegatinas propias, regalos, notitas, foto de la carrera (comprimida y guardada en Firestore) y la postal semanal.
- **Estadísticas tipo Strava:** distancia, ritmo, tiempo y parciales, con **interruptores para elegir qué datos se ven**. Cristina pidió expresamente poder quitar las calorías.
- **Restricciones técnicas:** sin mapas de Google (las rutas se dibujan como trazo estilizado); sin Cloud Storage ni Cloud Functions, para seguir en el plan gratuito; los avisos son notificaciones locales que lanza un worker periódico.
- **Plazo:** 6 de enero de 2027.
- **Pendiente de decidir:** el nombre de la app y qué compañera será (hada, fresa con patas, animalito del bosque…).

## Brand Commitments
- **Voz:** tierna y neutra, cariñosa y cercana, en español de España, sin regionalismos. Nunca exige, riñe ni culpabiliza.
- **Arte:** ilustración vectorial propia, sin imágenes generadas por IA, clip-art ni packs de stock.
- **Lo que les gusta, confirmado por ellas:** el cottagecore y el fairycore, la naturaleza, las plantitas y los animalitos.
- **Murcia** es su origen común y tiene que aparecer en el mundo.
- **Requisito explícito del encargo:** que no parezca una app genérica ni "hecha por IA".

## Evidence on Hand
- `../inspiracion/samsung-health-reto-nieve.jpg`: captura del reto que Mei puso como ejemplo (un camino ilustrado entre hitos).
- Idea de Cristina, en un audio transcrito: una app de estudio en la que las monedas construyen una ciudad, personaje con ropita, "gamificar" salir a correr, poder activar y desactivar datos.
- No hay todavía datos reales de carreras, ni nombre, ni logo. No hay que inventar testimonios ni cifras.

## Product Principles
1. **Constancia antes que rendimiento:** salir cuenta más que correr mucho. Un trote de 2 km también se celebra.
2. **Juntas, nunca contra:** todo lo compartido suma; nada las enfrenta en un ranking.
3. **El mundo recuerda:** cada carrera deja una huella visible y permanente.
4. **Cariño sin presión:** sin castigos, sin culpa y sin rachas que se rompen con drama.
5. **Ellas eligen qué ven:** los datos se muestran solo si ellas quieren.

## Accessibility & Inclusion
No hay necesidades específicas confirmadas. Mínimos: contraste AA en textos, objetivos táctiles de al menos 48 dp, respetar el tamaño de fuente del sistema y la preferencia de reducir animaciones.
