# Lote 21: volver de correr, también sin conexión (propuesta de Astra)

**Lee antes:**
- `CONTRATO.md`;
- `lote-12.md` y tu entrega del 12 (la celebración al volver);
- `lote-15/DISENO.md` §6;
- `app/src/main/java/posadas/app/datos/Sincronizar.kt` y `Salud.kt`, solo para leer cómo llega una carrera.

**Escribe solo en** `diseno-juego/arte/lote-21/`.

## Qué es
**El momento más importante del juego:** acabas de correr, abres la app y alguien llama a la puerta. La carrera llega de Samsung Health a través de Health Connect, y a veces tarda, falla o ya había llegado.

## Diseña cada estado
| Estado | Qué tiene que quedar claro |
|---|---|
| La carrera aún no ha llegado (Samsung no ha sincronizado) | Que no se ha perdido. Qué puede hacer ella (abrir Samsung Health) y que el huésped la espera |
| Sin permiso de Health Connect | Cómo darlo, en un paso, sin asustar |
| Sin conexión | La carrera cuenta igual; lo de la otra llega luego |
| La carrera ya se contó | Nada de doble premio, y sin regañar |
| La carrera no cuenta (coche, bici, menos de 1 km) | Por qué, con cariño. Sin culpa |
| Llega tarde (al día siguiente) | El huésped llega igual y se nota que esperaba |

Por cada estado:
- **maqueta** a 360 de ancho;
- **texto** con la voz de `lote-14`;
- qué hace la posadera o el huésped en la escena.

## La regla
**Nunca culpa ni caras tristes.** Si un estado necesita que ella haga algo, lo pide con un solo botón.

## Entrega
- Las maquetas (SVG y PNG);
- `DISENO.md`, con una tabla de estados y transiciones, y su apartado de **Jugabilidad**.
