#!/usr/bin/env python3
# -*- coding: utf-8 -*-
# COPIA de diseno-juego/simulacion.py para los tests de paridad del motor (juego/). Solo añade
# llamadas tz() a la traza (no consumen azar ni cambian nada): 'inicio', 'inicial', 'elige_pagina',
# 'sale', 'cordones', km_otra en 'carrera' y más campos en 'estado'. Regenerar con generar_trazas.sh.
"""
Simulación de la economía de «Las dos posadas» durante 12 meses · versión 3, final (tras la crítica 2).

Python estándar, sin dependencias. Simula a las dos jugadoras a la vez (porque hay
mecánicas compartidas: cordones con ayuda, lazo, viajero, hucha, desbordamiento) con tres perfiles:

  flojo   : 0-5 km al mes  (~1 salida de 2-3,5 km)
  normal  : 12-18 km al mes (~4 salidas de 2,5-5 km)
  animado : 30-40 km al mes (~7 salidas de 3-6,5 km)

y una pareja asimétrica (animado + flojo) para el caso límite «una corre mucho y la otra nada».

Cambios de la v2 (ver GDD, sección 17): la v1 es el bucle mínimo y lo demás se cuenta en
silencio hasta la v1.1 (1-feb); la 1.ª salida abre una habitación; quien llega sin cuarto es
huésped de paso; los de casa se OFRECEN a estrenar casita (sin monedas); deseos abiertos y
hojita «Lo que pidió» con suelo de contento; Tula recurrente; rebose del tarro a la hucha;
barrio desde la v1.3; métricas corregidas (S1-S11).

Cambios de la v3 (ver GDD, sección 18, «Respuesta a la crítica 2»):
  - N1: sin lista de espera. El de paso se va con su postal; desde la v1.1, si tu posada está
    llena y la de la otra tiene cuarto, pasa la noche de paso en la tuya y por la mañana se muda
    a la suya («venía hacia aquí»). Un ilustre nunca es de paso: espera en el sillón de la posadera.
  - N2: «caprichos de casa»: los de casa piden un deseo cada 10 días (propina 10, sin amistad).
  - N3/S12: azar reproducible. Todo recorrido de un conjunto acaba ordenado por id antes de
    sortear o desempatar: la salida no depende de PYTHONHASHSEED.
  - N4: el de paso da una pista de estilo desde la v1.1 (20 con la categoría, 30 si es de su estilo).
  - UMBRAL_ENCANTADO = 11. El deseo bloqueado, desde la v1.1. S13: el día 0 siempre se abre la app.
  - El de paso se despide por la mañana (antes de las carreras del día), no por la noche.
  - S14: --encariñada (acepta 1 de cada 5 mudanzas) y un bloque de sensibilidad en la salida estándar.
  - --traza: registro JSON de una partida (entradas, decisiones y estado diario) para los tests
    de paridad del motor en Kotlin.

Métricas clave (debajo de cada tabla): cuándo se abre cada habitación, qué pasa en la puerta
(con cuarto en el acto, de paso, casitas), días hasta comprar lo desbloqueado, reparto del gasto,
cada cuántos días se estrena algo y la racha más larga sin estrenar nada (métrica de «muro»),
espera de las obras, días con 800 monedas o más y días sin nada útil que hacer.

Uso:
  python simulacion.py                     # los 4 escenarios (30 semillas)
  python simulacion.py --semillas 100
  python simulacion.py --solo-v1           # solo v1 + v1.1 (sin las actualizaciones de temporada)
  python simulacion.py --politica austera  # la jugadora solo gasta en lo útil: ¿sobra dinero? (S3)
  python simulacion.py --estres            # las dos corren 60-70 km al mes (fuera del brief)
  python simulacion.py --encariñada        # la jugadora acepta solo 1 de cada 5 mudanzas (S14)
  python simulacion.py --detalle normal --semilla 3   # cronología de una partida concreta
  python simulacion.py --traza normal --semilla 1 --dias 26 > traza.json   # para los tests de paridad

Todos los números ajustables viven en la clase GameConfig (el mismo nombre que tendrá
el objeto `GameConfig` en Kotlin).
"""
import argparse
import datetime as dt
import json
import random
import statistics
from collections import Counter, defaultdict


# =====================================================================================
# GameConfig: TODOS los números del juego
# =====================================================================================
class GameConfig:
    INICIO = dt.date(2027, 1, 6)
    DIAS = 365

    # --- Versiones (crítica 1, G1): la v1 es el bucle mínimo; lo demás se cuenta en silencio
    #     desde el día 1 y se entrega con efecto retroactivo al instalar la v1.1 ---
    DIA_V11 = 26                  # 1 de febrero de 2027 (día 0 = 6 de enero)
    DIA_V12 = 73                  # 20 de marzo de 2027 (primavera)
    DIA_V13 = 166                 # 21 de junio de 2027 (verano): el barrio del lazo (G3, I7)
    BARRIO_MARGEN = 40            # la jugadora simulada atiende un deseo de vecino si le sobra esto
    ESTILOS_V1 = ['bosque', 'huerta', 'dulce']   # marinero y noche llegan con la v1.1
    RASGOS_V11 = ['ventanera', 'presumida', 'golosa', 'dormilona']   # los que no dependen de vecinos
    # cotilla, musical, manitas y coleccionista: con la v1.2, cuando la adyacencia esté probada

    # --- Carreras ---
    KM_MAX_CARRERA = 8.0          # km que cuentan por carrera
    KM_MAX_DIA = 10.0             # km que cuentan por día
    CARRERAS_MAX_DIA = 2          # carreras que traen huésped por día
    KM_MIN_CARRERA = 1.0          # o 10 minutos
    AYUDA_PAREJA = 0.25           # fracción de los km de la otra que suma a tus cordones
    HAB_PRIMERA_SALIDA = True     # la 1.ª salida propia abre una habitación, mida lo que mida (G2)
    DIAS_CALMA_TULA = 21          # Tula se duerme en el lazo tras 21 días sin salir (o 2 × tu intervalo mediano)
    TULA_FACTOR_INTERVALO = 2.0   # …y se despierta con tu siguiente salida, cada vez (G6)
    RAREZA_PELAJE_CADA = 6        # (no simulado: cosmético) pelaje raro garantizado cada 6 llegadas

    # --- Tarro, tarifas y felicidad ---
    TARIFA_BASE = 6               # monedas por huésped y día
    MULT = {'a_gusto': 1.0, 'contento': 1.4, 'encantado': 1.8}
    UMBRAL_CONTENTO = 5           # puntos de felicidad
    UMBRAL_ENCANTADO = 11         # crítica 2: con 10, el puzle se resolvía en mayo; con 11 dura hasta la primavera
    PTS_LO_QUE_PIDIO = 3          # hojita «Lo que pidió»: el objeto del último deseo sigue en el cuarto…
    SUELO_LO_QUE_PIDIO = 'contento'  # …y entonces como mínimo está contento (G4)
    TARRO_DIAS = 3                # el tarro guarda como mucho 3 días de propinas
    REBOSE_A_HUCHA = True         # lo que rebosa cae por el lazo a la hucha común (I2)
    PROPINA_INSTALARSE = 2        # al instalarse paga la 1.ª noche por adelantado: 2 × la tarifa de su cara
    PROPINA_DESEO = 25            # al cumplir un deseo (una vez por deseo)
    PROPINA_DESEO_ESTILO = 40     # deseo abierto cumplido con una pieza de su estilo
    FIESTA_COSTE = 150
    FIESTA_ENFRIAMIENTO = 14      # días
    FIESTA_PUNTOS = 2             # felicidad extra durante 3 días
    FIESTA_DURACION = 3

    # --- Huésped de paso (G2): llega alguien y no hay cuarto libre ---
    PROPINA_DE_PASO_OK = 20       # si se le cumple su deseo rápido (almacén o tienda) + postal
    PROPINA_DE_PASO_ESTILO = 30   # …y si además la pieza es de su estilo (pista de estilo, desde la v1.1: N4)
    PROPINA_DE_PASO = 8           # si no
    DE_PASO_PISTA_DESDE = 26      # día en que el de paso empieza a dar pista de estilo (= DIA_V11)
    DE_PASO_MAX = 1               # uno por recibidor
    LISTA_ESPERA_MAX = 0          # crítica 2, N1: la lista de espera se ha quitado (se deja por compatibilidad)
    DESBORDE_DIRECTO = True       # desde la v1.1: sin cuarto aquí y con cuarto en la otra posada →
                                  # noche de paso en la tuya y por la mañana se muda a la suya
    DE_PASO_COMPRA_MARGEN = 60    # la jugadora simulada compra para un de paso si le sobra esto

    # --- Amistad ---
    PTS_DIA = {'a_gusto': 1, 'contento': 2, 'encantado': 3}
    PTS_DESEO = 5
    PTS_DESEO_ESTILO = 8          # deseo abierto cumplido con una pieza de su estilo
    PTS_SALUDO = 0                # «buenos días, posada»: frase y animación, sin puntos (I2)
    CORAZONES = [0, 12, 30, 55, 90]  # puntos acumulados para 1, 2, 3, 4 y 5 corazones
    TARIFA_DE_CASA = 2            # con 5 corazones ya es «de casa»: no paga cuarto, deja un regalito
    BONUS_ANFITRION = 1           # un huésped «de casa» da +1 de felicidad a su vecino de pared
    REGALO_5_CORAZONES = 0        # al estrenar casita en el lazo: un recuerdo, sin monedas (G3)
    DIAS_PARA_OFRECERSE = 7       # días con 5 ♥ antes de ofrecerse a estrenar casita
    PROB_ACEPTAR_MUDANZA = 0.75   # la jugadora simulada dice «todavía no» 1 de cada 4 veces
    PROB_ACEPTAR_ENCARINADA = 0.2 # con --encariñada: acepta 1 de cada 5 (S14)
    ESPERA_DESEO = 5              # días entre un deseo cumplido y el siguiente…
    ESPERA_DESEO_RAPIDA = 1       # …salvo tras el 1.º y el 2.º (los primeros días no están vacíos)
    CAPRICHO_DESDE = 26           # caprichos de casa (N2), con la v1.1: los de casa siguen pidiendo…
    CAPRICHO_ESPERA = 10          # …un deseo cada 10 días (14 si en febrero hay demasiados bocadillos)…
    CAPRICHO_PROPINA = 10         # …con propina 10 y sin amistad (ya tienen 5 ♥)
    BLOQUEADO_DESDE = 26          # el deseo bloqueado (con candadito y ojal reservado) llega con la v1.1
    SE_SIENTE_EN_CASA = [1, 3]    # «se siente en casa»: +1 tras su 1.er deseo cumplido y +1 más tras el 3.º.
                                  # Con UMBRAL_ENCANTADO = 11, así todo huésped puede llegar a encantado en la v1
                                  # (con +1 solo, los de gusto lectura o plantas se quedaban en 10 como máximo)
    VARIANTES_POR_DISENO = 1      # teñidos de cada diseño (cambio de paleta en código)
    VARIANTES_POR_PAQUETE = 2
    VARIANTES_POR_CASA = 1        # cada huésped que llega a 5 corazones enseña un teñido de su estilo
    HUCHA_PORCENTAJE = 0.10       # al vaciar el tarro, el 10 % va solo a la hucha del lazo (se puede apagar)
    HUCHA_EXTRA_DESDE = 1000      # si una tiene más de esto, echa a mano la mitad de lo que sobre

    # --- Rasgos (uno por huésped; cada uno cambia UNA regla) ---
    RASGO_VENTANERA_EXTRA = 1     # la ventana (nivel 2+) le vale +2 en vez de +1
    RASGO_COTILLA = 1             # +1 si las habitaciones de pared están ocupadas
    RASGO_MUSICAL = 1             # da +1 a quien duerma pared con pared (no se acumula con otro músico)
    RASGO_GOLOSA_ESPERA = 3       # piensa deseos cada 3 días…
    RASGO_GOLOSA_PROPINA = 15     # …pero cada deseo da menos propina
    RASGO_COLECCIONISTA_PROPINA = 40  # pide cosas que aún no tienes; propina de deseo mayor
    RASGO_PRESUMIDA_PAPEL = 2     # el papel pintado de su estilo le vale +2 extra
    RASGO_DORMILONA_PTS = 1       # +1 de amistad por noche (se hace de casa antes)
    RASGO_MANITAS_DESCUENTO = 0.30  # al llegar a 3 corazones, la próxima obra cuesta un 30 % menos
    UMBRAL_SOBRA = 800            # métrica: monedas a partir de las cuales «sobra»

    # --- Posada ---
    HABITACIONES_MAX = 6          # de huéspedes, más la de la posadera
    # El banco ya no es una sala de espera: solo se sienta quien tiene un cuarto libre reservado
    # («elige su cuarto»). Quien llega sin cuarto es huésped de paso (G2).
    HUECOS = {1: 3, 2: 4, 3: 5}   # huecos de mueble por nivel de habitación
    COSTE_MEJORA = {2: 200, 3: 450}
    HUECOS_POSADERA = 8           # escaparate: un ejemplar de cada diseño
    # Adyacencia (I8): tres alturas de dos. Pared con pared = la otra habitación de la misma altura.
    PAREJAS_PARED = [(0, 1), (2, 3), (4, 5)]

    # --- Viajero de la semana (tramo de esta semana del camino de las dos) ---
    VIAJERO_UMBRALES = [0, 3, 8, 15]   # postal, mueble común, diseño, mueble raro

    # --- Lazo (días en que corren las dos) ---
    LAZO_UMBRALES = [1, 2, 4, 6, 9, 12, 16]

    # --- Camino de temporada (km sumados de las dos, por temporada) ---
    TEMPORADA_UMBRALES = [2, 6, 12, 25, 45, 75]

    # --- Sellos: semanas con al menos una salida (constancia, nunca se rompe) ---
    SELLOS_UMBRALES = [1, 2, 4, 6, 9, 12, 16, 20, 26, 32, 40, 52]
    # premio de cada sello: ropa exclusiva o 2 teñidos, alternando

    # --- Proyectos del lazo (compartidos): (monedas de la hucha, vecinos). Ya no piden km (G5) ---
    PROYECTOS = [
        ('Farolillos del lazo', 300, 0),
        ('Columpio doble', 700, 2),
        ('La noria de la huerta', 1400, 5),
        ('Mirador del lazo', 2400, 10),
        ('Huerto colgante', 3600, 16),
    ]

    # --- Eventos del calendario (sección 9): cada uno deja un regalo en la puerta de las dos ---
    # (mes, día). En --solo-v1 solo existen los de invierno (Reyes y el día de las amigas).
    EVENTOS = [(1, 6), (2, 13), (3, 20), (3, 30), (4, 3), (5, 3), (5, 15), (6, 21), (6, 23),
               (8, 1), (9, 6), (9, 23), (10, 31), (12, 1), (12, 24)]
    EVENTOS_V1 = [(1, 6), (2, 13)]

    # --- Cola del cordón: cuando se acaban los ojales, un paquete cada X km ---
    PAQUETE_CADA_KM = 15

    # --- Ojales de tus cordones: (km de tus cordones, tipo, dato) ---
    # tipos: hab, pagina, ropa, exterior, permiso, especie, invitacion
    # La habitación de la 1.ª salida no está aquí: la abre tu primera carrera, mida lo que mida.
    OJALES = [
        (0, 'hab', 1),
        (0, 'pagina', 'favorito'),
        (6, 'hab', 3),
        (10, 'pagina', 'elegir'),
        (14, 'hab', 4),
        (18, 'ropa', 2),
        (22, 'pagina', 'elegir'),
        (27, 'exterior', 2),          # color de los cordones: es solo paleta, sin arte nuevo
        (32, 'hab', 5),               # antes a 44 km: acorta el hueco de febrero (respuesta a G2)
        (38, 'permiso', 2),
        (44, 'ropa', 2),
        (50, 'pagina', 'elegir'),
        (56, 'especie', 1),
        (63, 'pagina', 'elegir'),
        (70, 'hab', 6),
        (78, 'pagina', 'elegir'),
        (86, 'ropa', 2),
        (95, 'pagina', 'elegir'),
        (105, 'exterior', 2),
        (115, 'pagina', 'elegir'),
        (125, 'permiso', 3),
        (136, 'especie', 1),
        (148, 'pagina', 'elegir'),
        (160, 'ropa', 2),
        (173, 'pagina', 'elegir'),
        (187, 'exterior', 2),
        (200, 'invitacion', 'ilustre_cordon'),
    ]

    # --- Comportamiento simulado de las jugadoras ---
    PERFILES = {
        #           salidas/mes   km por salida  prob. abrir la app un día sin correr  prob. carrera nocturna  lenta
        'flojo':   dict(salidas=1.2, km=(2.0, 3.5), abrir=0.30, noche=0.25, lenta=0.30),
        'normal':  dict(salidas=4.0, km=(2.5, 5.0), abrir=0.55, noche=0.25, lenta=0.15),
        'animado': dict(salidas=7.0, km=(3.0, 6.5), abrir=0.85, noche=0.25, lenta=0.05),
        # Fuera del brief, solo para pruebas de estrés (--estres): 60-70 km al mes cada una
        'mucho':   dict(salidas=12.0, km=(4.0, 7.0), abrir=0.90, noche=0.25, lenta=0.05),
    }
    # «noche» ahora es «al amanecer o al atardecer» (± 45 min de la salida o la puesta de sol): pista de Bartolo
    # Estacionalidad de las salidas (enero de propósitos, agosto de calor)
    ESTACIONALIDAD = {1: 1.2, 2: 1.0, 3: 1.1, 4: 1.1, 5: 1.1, 6: 0.9,
                      7: 0.75, 8: 0.6, 9: 1.0, 10: 1.0, 11: 0.9, 12: 0.8}
    # En flojo, algunos meses son de cero: probabilidad de «mes en blanco»
    MES_EN_BLANCO = {'flojo': 0.35, 'normal': 0.03, 'animado': 0.0, 'mucho': 0.0}
    # Política de gasto de la jugadora simulada: 'normal' (se da caprichos) o 'austera'
    # (solo deseos, decorar para subir caras y obras). La austera mide si el dinero sobra (S3).
    POLITICA = 'normal'


C = GameConfig

# Traza para los tests de paridad del motor en Kotlin (--traza). None = apagada (sin coste).
TRAZA = None


def tz(dia, quien, tipo, **datos):
    if TRAZA is not None:
        TRAZA.append(dict(dia=dia, posada=quien, tipo=tipo, **datos))


ESTILOS = ['bosque', 'huerta', 'dulce', 'marinero', 'noche']
GUSTOS = ['luz', 'textil', 'plantas', 'lectura', 'golosinas']
RASGOS = ['ventanera', 'cotilla', 'musical', 'golosa', 'coleccionista', 'presumida', 'dormilona', 'manitas']
RASGO_ILUSTRE = {'melchora': 'golosa', 'bartolo': 'coleccionista', 'cayetano': 'ventanera',
                 'nieves': 'musical', 'abu': 'cotilla', 'ilustre_cordon': 'manitas'}

# =====================================================================================
# Contenido (debe coincidir con el GDD, sección 12)
# =====================================================================================
# (id, nombre, estilo|None, gusto|None, precio, pagina)
MUEBLES = [
    # Básicos: disponibles desde el principio
    ('lamparita', 'Lamparita de pinza', None, 'luz', 30, 'basicos'),
    ('cojin', 'Cojín de retales', None, 'textil', 25, 'basicos'),
    ('maceta', 'Maceta de barro', None, 'plantas', 30, 'basicos'),
    ('libros', 'Pila de libros', None, 'lectura', 30, 'basicos'),
    ('galletas', 'Tarro de galletas', None, 'golosinas', 30, 'basicos'),
    ('alfombra', 'Alfombra redonda', None, 'textil', 45, 'basicos'),
    # Bosque
    ('farol_seta', 'Farolillo de seta', 'bosque', 'luz', 70, 'bosque_1'),
    ('manta_hojas', 'Manta de hojas', 'bosque', 'textil', 80, 'bosque_1'),
    ('papel_bosque', 'Papel de helechos', 'bosque', None, 100, 'bosque_1'),
    ('helecho', 'Helecho en tocón', 'bosque', 'plantas', 90, 'bosque_2'),
    ('estante_rama', 'Estantería de rama', 'bosque', 'lectura', 140, 'bosque_2'),
    # Huerta (Murcia)
    ('candil', 'Candil de aceite', 'huerta', 'luz', 70, 'huerta_1'),
    ('mantel', 'Mantel de cuadros', 'huerta', 'textil', 60, 'huerta_1'),
    ('papel_huerta', 'Papel de limones', 'huerta', None, 100, 'huerta_1'),
    ('limonero', 'Limonero en maceta', 'huerta', 'plantas', 120, 'huerta_2'),
    ('nyoras', 'Ristra de ñoras', 'huerta', 'golosinas', 50, 'huerta_2'),
    # Dulce
    ('lampara_magdalena', 'Lámpara magdalena', 'dulce', 'luz', 90, 'dulce_1'),
    ('cojin_lazo', 'Cojín con lazo', 'dulce', 'textil', 70, 'dulce_1'),
    ('papel_dulce', 'Papel de fresas', 'dulce', None, 100, 'dulce_1'),
    ('tarta', 'Tarta de tres pisos', 'dulce', 'golosinas', 80, 'dulce_2'),
    ('estante_caramelo', 'Estantería de caramelo', 'dulce', 'lectura', 150, 'dulce_2'),
    # Marinero (Mar Menor)
    ('farol_barco', 'Farol de barca', 'marinero', 'luz', 90, 'marinero_1'),
    ('caracola', 'Maceta caracola', 'marinero', 'plantas', 60, 'marinero_1'),
    ('papel_marinero', 'Papel de rayas', 'marinero', None, 100, 'marinero_1'),
    ('hamaca', 'Hamaca de red', 'marinero', 'textil', 140, 'marinero_2'),
    ('barreno', 'Barreño de baño', 'marinero', None, 160, 'marinero_2'),
    # Noche
    ('vela', 'Vela en palmatoria', 'noche', 'luz', 50, 'noche_1'),
    ('leche_miel', 'Leche con miel', 'noche', 'golosinas', 60, 'noche_1'),
    ('papel_noche', 'Papel de estrellas', 'noche', None, 100, 'noche_1'),
    ('edredon', 'Edredón de estrellas', 'noche', 'textil', 130, 'noche_2'),
    ('atlas', 'Atlas del cielo', 'noche', 'lectura', 110, 'noche_2'),
    # Invierno (camino de temporada de la v1)
    ('roscon', 'Roscón de Reyes', 'dulce', 'golosinas', 70, 'invierno_1'),
    ('camilla', 'Mesa camilla con brasero', 'huerta', 'textil', 150, 'invierno_1'),
    ('farol_nieve', 'Farolillo de nieve', 'noche', 'luz', 90, 'invierno_2'),
    ('belen', 'Belén de barro', 'huerta', 'lectura', 180, 'invierno_2'),
    # Lazo (rincón murciano, solo por días de lazo)
    ('botijo', 'Botijo', 'huerta', None, 80, 'lazo'),
    ('azulejo', 'Azulejo de la Fuensanta', 'huerta', None, 80, 'lazo'),
    ('columpio_mini', 'Columpio de dos', 'dulce', None, 160, 'lazo'),
    # Viajero de la semana (diseños que trae)
    ('maleta_cuadro', 'Maleta-mesilla', None, 'lectura', 90, 'viajero'),
    ('globo', 'Globo terráqueo', None, 'lectura', 120, 'viajero'),
    ('farolillo_papel', 'Farolillo de papel', None, 'luz', 70, 'viajero'),
    ('planta_colgante', 'Planta colgante', None, 'plantas', 80, 'viajero'),
]

# Páginas de las actualizaciones de temporada (solo si no es --solo-v1)
MUEBLES_ACTUALIZACIONES = [
    ('ramo_azahar', 'Ramo de azahar', 'huerta', 'plantas', 90, 'primavera_1'),
    ('cometa', 'Cometa de papel', 'dulce', None, 80, 'primavera_1'),
    ('banco_flores', 'Banquito de flores', 'bosque', 'plantas', 130, 'primavera_2'),
    ('farol_feria', 'Farolillo de feria', 'dulce', 'luz', 110, 'primavera_2'),
    ('sombrilla', 'Sombrilla de rayas', 'marinero', 'textil', 100, 'verano_1'),
    ('granizado', 'Granizado de limón', 'huerta', 'golosinas', 60, 'verano_1'),
    ('red_estrellas', 'Red con estrellas de mar', 'marinero', 'luz', 120, 'verano_2'),
    ('nevera_playa', 'Nevera de playa', 'marinero', 'golosinas', 140, 'verano_2'),
    ('castanas', 'Cucurucho de castañas', 'bosque', 'golosinas', 60, 'otono_1'),
    ('farol_calabaza', 'Farol de calabaza', 'noche', 'luz', 90, 'otono_1'),
    ('mecedora', 'Mecedora de mimbre', 'bosque', 'textil', 160, 'otono_2'),
    ('libros_otono', 'Estantería de otoño', 'noche', 'lectura', 140, 'otono_2'),
    ('arbol_navidad', 'Arbolito de Navidad', 'bosque', 'luz', 120, 'navidad_1'),
    ('calcetines', 'Calcetines en la chimenea', 'dulce', 'textil', 80, 'navidad_1'),
    ('turron', 'Bandeja de turrón', 'huerta', 'golosinas', 70, 'navidad_2'),
    ('nacimiento', 'Belén de Salzillo en miniatura', 'huerta', 'lectura', 200, 'navidad_2'),
]

ROPA_INICIAL = 4           # prendas que ya tienes
ROPA = [  # (id, precio, origen)
    ('delantal', 0, 'inicio'), ('bufanda_cordon', 0, 'inicio'),
    ('diadema_flor', 60, 'inicio'), ('gorro_lana', 80, 'inicio'),
    ('chubasquero', 120, 'inicio'), ('zapatillas_mini', 90, 'inicio'),
    ('sombrero_paja', 90, 'ojal'), ('pañuelo_lunares', 70, 'ojal'),
    ('jersey_ochos', 140, 'ojal'), ('peto_huerta', 130, 'ojal'),
    ('capa_noche', 180, 'ojal'), ('mochila_seta', 110, 'ojal'),
    ('rebeca', 120, 'ojal'), ('gorra_correr', 80, 'ojal'),
    ('corona_reyes', 100, 'invierno'), ('orejeras', 90, 'invierno'),
    ('bufandas_gemelas', 120, 'lazo'),
    ('chapa_sello', 60, 'sellos'), ('calcetines_rayas', 70, 'sellos'),
    ('cinta_pelo', 60, 'sellos'), ('chaleco_reflectante', 110, 'sellos'),
    ('gorro_pompon', 90, 'sellos'), ('capa_lluvia', 130, 'sellos'),
]
ROPA_ACTUALIZACIONES = [
    ('corona_azahar', 100, 'primavera'), ('vestido_huertana', 180, 'primavera'),
    ('gafas_sol', 80, 'verano'), ('bañador_rayas', 120, 'verano'),
    ('boina', 90, 'otono'), ('chal_otono', 140, 'otono'),
    ('gorro_reno', 100, 'navidad'), ('jersey_navidad', 150, 'navidad'),
]
EXTERIOR = [('cordon_menta', 80), ('cordon_lavanda', 80), ('parche_limon', 120),
            ('parche_estrella', 120), ('puntera_cereza', 150), ('veleta', 200)]

ESPECIES_INICIO = ['erizo', 'liebre', 'raton', 'rana', 'topo']
ESPECIES_OJAL = ['oveja', 'pato']
ESPECIES_TEMPORADA = {'invierno': 'petirrojo', 'primavera': 'abeja', 'verano': 'cangrejo',
                      'otono': 'tejon', 'navidad': 'reno'}
# Ilustres (únicos, compartidos): estilo fijo
ILUSTRES = {
    'melchora': ('camella', 'dulce', 'golosinas'),     # Reyes, llega en el onboarding
    'bartolo': ('buho', 'noche', 'lectura'),           # salida al amanecer o al atardecer + luz de noche
    'cayetano': ('caracol', 'bosque', 'plantas'),      # salida con calma + planta de bosque
    'nieves': ('nutria', 'marinero', 'golosinas'),     # 5 km en una semana + barreño
    'abu': ('abubilla', 'huerta', 'luz'),              # día de lazo + limonero (va a la posada con menos ilustres)
    'ilustre_cordon': ('cigüeña', 'marinero', 'lectura'),  # invitación del ojal de 200 km
}
# Tula ya no es ilustre de cuarto: es un personaje del lazo que se duerme tras un parón y se
# despierta con la siguiente salida, cada vez (G6).

TEMPORADAS = [  # (nombre, inicio)
    ('invierno', dt.date(2027, 1, 6)), ('primavera', dt.date(2027, 3, 20)),
    ('verano', dt.date(2027, 6, 21)), ('otono', dt.date(2027, 9, 23)),
    ('navidad', dt.date(2027, 12, 1)),
]


def construir_catalogo(solo_v1):
    muebles = {m[0]: dict(id=m[0], nombre=m[1], estilo=m[2], gusto=m[3], precio=m[4], pagina=m[5])
               for m in MUEBLES}
    ropa = {r[0]: dict(id=r[0], precio=r[1], origen=r[2]) for r in ROPA}
    if not solo_v1:
        for m in MUEBLES_ACTUALIZACIONES:
            muebles[m[0]] = dict(id=m[0], nombre=m[1], estilo=m[2], gusto=m[3], precio=m[4], pagina=m[5])
        for r in ROPA_ACTUALIZACIONES:
            ropa[r[0]] = dict(id=r[0], precio=r[1], origen=r[2])
    # Teñidos: cada diseño no básico tiene variantes de color con los mismos efectos
    for m in list(muebles.values()):
        if m['pagina'] != 'basicos':
            for v in range(1, C.VARIANTES_POR_DISENO + 1):
                muebles[f"{m['id']}@{v}"] = dict(m, id=f"{m['id']}@{v}", pagina='variante')
    paginas = defaultdict(list)
    for m in muebles.values():
        paginas[m['pagina']].append(m['id'])
    return muebles, ropa, paginas


def base(m):
    return m.split('@')[0]


SETS = {  # tres piezas del mismo set en una habitación = «habitación con encanto»
    'bosque': {'farol_seta', 'manta_hojas', 'helecho'},
    'huerta': {'mantel', 'limonero', 'nyoras'},
    'dulce': {'lampara_magdalena', 'cojin_lazo', 'tarta'},
    'marinero': {'farol_barco', 'caracola', 'hamaca'},
    'noche': {'vela', 'edredon', 'atlas'},
}


# =====================================================================================
# Entidades
# =====================================================================================
def rasgo_activo(g, dia):
    """Los rasgos llegan por versiones (crítica 1, decisión 8): ninguno en la v1, 4 en la v1.1
    y los que dependen de los vecinos de pared en la v1.2. El rasgo se sortea al llegar y se
    «enciende» al actualizar."""
    if dia < C.DIA_V11:
        return None
    if g.rasgo in C.RASGOS_V11:
        return g.rasgo
    return g.rasgo if dia >= C.DIA_V12 else None


class Huesped:
    _n = 0

    def __init__(self, especie, estilo, gusto, dia, ilustre=None):
        Huesped._n += 1
        self.id = Huesped._n
        self.especie, self.estilo, self.gusto = especie, estilo, gusto
        self.ilustre = ilustre
        self.rasgo = RASGO_ILUSTRE[ilustre] if ilustre else random.choice(RASGOS)
        self.manitas_hecho = False
        self.llegada = dia
        self.pts = 0
        # deseo: None · {'tipo': 'concreto', 'item': id} · {'tipo': 'abierto', 'gusto': g, 'estilo': e}
        self.deseo = None
        self.cumplido = None          # objeto del último deseo cumplido: hojita «Lo que pidió»
        self.n_deseo = 0
        self.deseos_cumplidos = 0
        self.espera_hasta = dia
        self.dia_5c = None
        self.hab = None

    def corazones(self):
        return sum(1 for u in C.CORAZONES if self.pts >= u)


class Habitacion:
    def __init__(self):
        self.nivel = 1
        self.muebles = []   # ids (los papeles cuentan como mueble especial sin hueco)
        self.papel = None
        self.huesped = None

    def huecos_libres(self):
        return C.HUECOS[self.nivel] - len(self.muebles)


class Posada:
    def __init__(self, nombre, perfil, rng, mundo):
        self.nombre, self.perfil, self.rng, self.mundo = nombre, perfil, rng, mundo
        self.p = C.PERFILES[perfil]
        self.km = 0.0
        self.km_cordon = 0.0
        self.km_semana = 0.0
        self.salidas = 0
        self.ultima_salida = None
        self.huecos_salida = []        # días entre salidas (para el umbral de Tula)
        self.ojal = 0
        self.paquetes = 0
        self.paginas_pendientes = 0    # ojales de página alcanzados antes de que haya contenido
        self.habs = []
        self.permiso = 1
        self.banco = []                # solo quien tiene un cuarto libre reservado
        self.de_paso = None            # {'g', 'dia', 'atendido', 'ok'}
        self.residentes = []
        self.vecinos = 0
        self.monedas = 150    # regalo de bienvenida del onboarding
        self.tarro = 0.0
        self.catalogo = set(mundo.paginas['basicos'])
        self.paginas = {'basicos'}
        self.inventario = Counter()   # muebles sin colocar (el almacén)
        self.coleccion = set()        # diseños de los que ya tiene un ejemplar
        self.ropa_disp = {r for r, d in mundo.ropa.items() if d['origen'] == 'inicio'}
        self.ropa = {r for r, d in mundo.ropa.items() if d['precio'] == 0}
        self.exterior_disp = set()
        self.exterior = set()
        self.ropa_ojal = [r for r, d in mundo.ropa.items() if d['origen'] == 'ojal']
        self.fiesta_hasta = -1
        self.fiesta_ultima = -99
        self.estilo_fav = rng.choice(C.ESTILOS_V1)
        self.reserva_estilo = None    # deseo bloqueado: el próximo ojal de página es para este estilo (I4)
        self.semanas_con_salida = 0
        self.sello_idx = 0
        self.dia_permiso = {2: 0, 3: 0}
        self.dia_hab = {}
        self.descuento_obra = False   # lo deja una manitas al llegar a 3 corazones
        self.ilustres = 0
        # métricas
        self.novedades = set()        # días en que se estrena algo
        self.dias_sobra = 0
        self.espera_obra = []         # días desde el permiso hasta pagar cada obra
        self.ganado = 0.0
        self.gastado = Counter()
        self.perdido_tarro = 0.0      # ahora no se pierde: rebosa a la hucha (se mide igual)
        self.deseos_ok = 0
        self.deseos_estilo = 0        # deseos abiertos cumplidos con una pieza de su estilo
        self.deseos_almacen = 0       # deseos cumplidos con algo del almacén (gratis)
        self.desbloqueo_dia = {}
        self.compra_dia = {}
        self.eventos = []
        self.dias_vacios = 0
        self.dias_ociosos = 0
        self.dias_abiertos = 0
        self.dias_meta_cerca = 0
        self.dias_meta_total = 0
        self.llegadas = Counter()     # ('total'|'cuarto', 'ini'|'resto')
        self.de_paso_n = 0
        self.de_paso_ok = 0
        self.de_paso_quedan = 0       # el de paso se queda porque alguien estrena casita
        self.de_paso_estilo = 0       # deseo rápido cumplido con una pieza de su estilo (30)
        self.desbordados = 0          # llegan a esta posada desde la otra, que estaba llena (v1.1)
        self.en_camino = 0            # cuartos reservados para un desbordado que duerme de paso en la otra
        self.caprichos = 0            # deseos de los de casa cumplidos (N2)
        self._cat_n = -1
        self._cat_ord = []
        self.aperturas_paso = Counter()  # ('con'|'total', 'ini'|'resto')
        self.mudanzas_ofrecidas = 0
        self.tula = 0
        self.casitas_pend = []        # deseos de vecino (estilo) por atender: una pieza para su casita
        self.casitas_encendidas = 0

    # ---------------- utilidades ----------------
    def ev(self, dia, txt):
        self.eventos.append((dia, txt))

    @property
    def vuelven(self):                # compatibilidad con las pruebas de la crítica 2
        return self.desbordados

    def cat_ord(self):
        """N3/S12: el catálogo ordenado por id. Todo sorteo o desempate se hace sobre esta lista,
        nunca sobre el conjunto (su orden cambia con PYTHONHASHSEED; en Kotlin, con el HashSet)."""
        if len(self.catalogo) != self._cat_n:
            self._cat_ord = sorted(self.catalogo)
            self._cat_n = len(self.catalogo)
        return self._cat_ord

    def desbloquear_pagina(self, pag, dia):
        if pag in self.paginas or pag not in self.mundo.paginas:
            return
        self.paginas.add(pag)
        for m in self.mundo.paginas[pag]:
            if m not in self.catalogo:
                self.catalogo.add(m)
                self.desbloqueo_dia.setdefault(m, dia)

    def abrir_habitacion(self, dia, motivo):
        if len(self.habs) >= C.HABITACIONES_MAX:
            return
        self.habs.append(Habitacion())
        self.dia_hab[id(self.habs[-1])] = dia
        self.novedades.add(dia)
        self.ev(dia, f'abre la habitación {len(self.habs)} ({motivo})')

    def puntos(self, hab, g, muebles=None):
        """Puntos de la habitación para el huésped (sin vecinos ni fiesta, sin suelo)."""
        M = self.mundo.muebles
        r = rasgo_activo(g, self.mundo.hoy)
        mm = hab.muebles if muebles is None else muebles
        pts = 0
        # hojita «Comodidad»
        if any(M[m]['gusto'] == 'luz' for m in mm):
            pts += 1                               # hay luz
        if len(mm) >= 3:
            pts += 1                               # cuarto vestido
        pts += hab.nivel - 1                       # ventana (nv2) y rincón (nv3)
        if r == 'ventanera' and hab.nivel >= 2:
            pts += C.RASGO_VENTANERA_EXTRA
        # hojita «Lo suyo» (estilo y gusto)
        n_est = sum(1 for m in mm if M[m]['estilo'] == g.estilo)
        if hab.papel and M[hab.papel]['estilo'] == g.estilo:
            n_est += 1
            if r == 'presumida':
                pts += C.RASGO_PRESUMIDA_PAPEL
        pts += min(n_est, 3)
        s = {base(m) for m in mm}
        pts += min(sum(1 for m in mm if M[m]['gusto'] == g.gusto), 2)
        # sorpresa: habitación con encanto
        if any(st <= s for st in SETS.values()):
            pts += 1
        # hojita «Lo que pidió» (S1: dura mientras el objeto siga en el cuarto)
        if g.cumplido and g.cumplido in s:
            pts += C.PTS_LO_QUE_PIDIO
        pts += sum(1 for u in C.SE_SIENTE_EN_CASA if g.deseos_cumplidos >= u)
        return pts

    def tiene_lo_que_pidio(self, hab, g, muebles=None):
        mm = hab.muebles if muebles is None else muebles
        return g.cumplido is not None and g.cumplido in {base(m) for m in mm}

    def vecindad(self, hab, g):
        """Sorpresas de pared (I8): solo cuenta la otra habitación de la misma altura."""
        i = self.habs.index(hab)
        j = i ^ 1
        v = self.habs[j].huesped if j < len(self.habs) else None
        if v is g:
            v = None
        pts = 0
        if v is not None and v.corazones() >= 5:
            pts += C.BONUS_ANFITRION
        if v is not None and rasgo_activo(v, self.mundo.hoy) == 'musical':
            pts += C.RASGO_MUSICAL
        if rasgo_activo(g, self.mundo.hoy) == 'cotilla' and v is not None:
            pts += C.RASGO_COTILLA
        return pts

    def valor(self, hab, g, muebles=None, dia=None):
        """Puntos totales con vecinos y fiesta, y con el suelo de «Lo que pidió» (G4)."""
        pts = self.puntos(hab, g, muebles) + self.vecindad(hab, g)
        if dia is not None and dia <= self.fiesta_hasta:
            pts += C.FIESTA_PUNTOS
        if self.tiene_lo_que_pidio(hab, g, muebles) and C.SUELO_LO_QUE_PIDIO == 'contento':
            pts = max(pts, C.UMBRAL_CONTENTO)
        return pts

    def estado(self, hab, g, dia):
        pts = self.valor(hab, g, dia=dia)
        if pts >= C.UMBRAL_ENCANTADO:
            return 'encantado'
        if pts >= C.UMBRAL_CONTENTO:
            return 'contento'
        return 'a_gusto'

    def tarifa(self, g, dia):
        if g.corazones() >= 5:
            return C.TARIFA_DE_CASA
        return C.TARIFA_BASE * C.MULT[self.estado(g.hab, g, dia)]

    def ingreso_diario(self, dia):
        return sum(self.tarifa(g, dia) for g in self.residentes)

    def estilos_hoy(self, dia):
        return ESTILOS if dia >= C.DIA_V11 else C.ESTILOS_V1

    # ---------------- deseos ----------------
    def nuevo_deseo(self, g, dia):
        """1.º concreto (tutorial) · 2.º abierto · 3.º concreto de su estilo (puede estar bloqueado)
        · 4.º abierto · 5.º la pieza más especial de su estilo · luego se alternan abierto y concreto."""
        M = self.mundo.muebles
        cat = [m for m in self.cat_ord() if (M[m]['gusto'] or M[m]['estilo']) and '@' not in m]
        rng = self.rng
        n = g.n_deseo
        g.n_deseo += 1
        if n % 2 == 1:   # abierto: una categoría y una pista de estilo
            gusto = g.gusto if (n == 1 or rng.random() < 0.5) else rng.choice(GUSTOS)
            g.deseo = {'tipo': 'abierto', 'gusto': gusto, 'estilo': g.estilo}
            tz(dia, self.nombre, 'deseo', huesped=g.id, n=n, deseo=dict(g.deseo))
            return
        en_cuarto = {base(x) for x in g.hab.muebles} if g.hab else set()
        if n == 0:       # primero: algo sencillo de su gusto, ya desbloqueado
            op = [m for m in cat if M[m]['gusto'] == g.gusto and M[m]['precio'] <= 90]
        elif n == 2:     # tercero: algo de su estilo; a veces aún bloqueado, con reglas (I4)
            op = [m for m in cat if M[m]['estilo'] == g.estilo]
            bloq = self.bloqueado_posible(g)
            if bloq and (not op or rng.random() < 0.3):
                op = bloq
                self.reserva_estilo = g.estilo
        elif n == 4:     # quinto: la pieza más especial de su estilo que tengas
            op = sorted([m for m in cat if M[m]['estilo'] == g.estilo], key=lambda m: (-M[m]['precio'], m))[:2]
        else:            # libres: de su estilo o su gusto
            op = [m for m in cat if M[m]['estilo'] == g.estilo or M[m]['gusto'] == g.gusto]
        op = [m for m in op if m not in en_cuarto]
        if rasgo_activo(g, dia) == 'coleccionista':
            nuevos = [m for m in op if m not in self.coleccion]
            if not nuevos and n > 0:
                nuevos = [m for m in cat if m not in self.coleccion and m not in en_cuarto
                          and (M[m]['estilo'] == g.estilo or M[m]['gusto'] == g.gusto)]
            op = nuevos or op
        if not op:
            op = [m for m in cat if M[m]['gusto'] == g.gusto and m not in en_cuarto] or cat
        g.deseo = {'tipo': 'concreto', 'item': rng.choice(op)}
        tz(dia, self.nombre, 'deseo', huesped=g.id, n=n, deseo=dict(g.deseo))

    def bloqueado_posible(self, g):
        """Solo se pide algo bloqueado si: es la v1.1 o posterior (en la v1 no hay candaditos),
        no hay otro deseo bloqueado en la posada, el estilo existe ya en esta versión y el
        próximo ojal de página está a 2 salidas o menos."""
        if self.mundo.hoy < C.BLOQUEADO_DESDE:
            return []
        if self.reserva_estilo is not None or g.estilo not in self.estilos_hoy(self.mundo.hoy):
            return []
        sig = [k for k, t, _ in C.OJALES[self.ojal:] if t == 'pagina']
        if not sig or sig[0] - self.km_cordon > 2 * sum(self.p['km']) / 2:
            return []
        pag = g.estilo + ('_1' if g.estilo + '_1' not in self.paginas else '_2')
        if pag in self.paginas:
            return []
        return [m for m in self.mundo.paginas.get(pag, []) if self.mundo.muebles[m]['gusto']]

    # ---------------- llegadas ----------------
    def libres(self):
        return sum(1 for h in self.habs if h.huesped is None)

    def hay_cuarto(self):
        """¿Queda un cuarto libre que no esté ya prometido (banco o desbordado en camino)?"""
        return self.libres() > len(self.banco) + self.en_camino

    def llega(self, g, dia, otra):
        """Orden (GDD 3.1): 1) cuarto libre aquí → banco («elige su cuarto»); 2) un ilustre nunca
        es de paso: espera en el sillón de la posadera; 3) huésped de paso en el recibidor y, desde
        la v1.1, si la otra posada tiene cuarto, por la mañana se muda allí («venía hacia aquí»);
        4) recibidor ocupado: a la otra posada si tiene cuarto; si no, deja su postal y sigue viaje."""
        tramo = 'ini' if dia < 60 else 'resto'
        self.llegadas[('total', tramo)] += 1
        if self.hay_cuarto():
            self.banco.append(g)                 # se sienta en el banco: «elige su cuarto»
            self.llegadas[('cuarto', tramo)] += 1
            tz(dia, self.nombre, 'llega', huesped=g.id, especie=g.especie, estilo=g.estilo,
               gusto=g.gusto, rasgo=g.rasgo, ilustre=g.ilustre, destino='banco')
            return
        if g.ilustre:                            # un ilustre nunca es de paso
            g.sillon_desde = dia
            self.mundo.ilustre_pendiente.append((g, self))
            self.ev(dia, f'{g.ilustre} espera en el sillón de la posadera')
            tz(dia, self.nombre, 'llega', huesped=g.id, especie=g.especie, estilo=g.estilo,
               gusto=g.gusto, rasgo=g.rasgo, ilustre=g.ilustre, destino='sillon')
            return
        desborde = C.DESBORDE_DIRECTO and dia >= C.DIA_V11 and otra.hay_cuarto()
        if self.de_paso is None:                 # no hay cuarto: huésped de paso (G2)
            self.de_paso = {'g': g, 'dia': dia, 'atendido': False, 'ok': 0,
                            'destino': otra if desborde else None}
            if desborde:
                otra.en_camino += 1              # su cuarto en la otra posada queda prometido
            self.de_paso_n += 1
            tz(dia, self.nombre, 'llega', huesped=g.id, especie=g.especie, estilo=g.estilo,
               gusto=g.gusto, rasgo=g.rasgo, ilustre=None,
               destino='de_paso_y_a_la_otra' if desborde else 'de_paso')
            return
        if desborde:                             # recibidor ocupado: directo a la otra posada
            otra.banco.append(g)
            otra.desbordados += 1
            tz(dia, self.nombre, 'llega', huesped=g.id, especie=g.especie, estilo=g.estilo,
               gusto=g.gusto, rasgo=g.rasgo, ilustre=None, destino='a_la_otra')
            return
        self.mundo.siguen_viaje += 1             # deja su postal en el mostrador y sigue su viaje
        tz(dia, self.nombre, 'llega', huesped=g.id, especie=g.especie, estilo=g.estilo,
           gusto=g.gusto, rasgo=g.rasgo, ilustre=None, destino='sigue_viaje')

    # ---------------- cordones ----------------
    def avanzar_cordon(self, dia):
        while self.ojal < len(C.OJALES) and self.km_cordon >= C.OJALES[self.ojal][0]:
            km, tipo, dato = C.OJALES[self.ojal]
            self.ojal += 1
            self.novedades.add(dia)
            if tipo == 'hab':
                self.abrir_habitacion(dia, f'cordones {self.km_cordon:.1f} km')
            elif tipo == 'pagina':
                if dato == 'favorito':
                    self.desbloquear_pagina(self.estilo_fav + '_1', dia)
                else:
                    pag = self.elegir_pagina(dia)
                    if pag:
                        tz(dia, self.nombre, 'elige_pagina', pagina=pag)
                        self.desbloquear_pagina(pag, dia)
                    else:
                        self.paginas_pendientes += 1   # «llega en la próxima versión»
            elif tipo == 'ropa':
                for _ in range(dato):
                    if self.ropa_ojal:
                        r = self.ropa_ojal.pop(0)
                        self.ropa_disp.add(r)
                        self.desbloqueo_dia.setdefault('ropa:' + r, dia)
            elif tipo == 'exterior':
                for e, _ in EXTERIOR:
                    if e not in self.exterior_disp:
                        self.exterior_disp.add(e)
                        self.desbloqueo_dia.setdefault('ext:' + e, dia)
                        dato -= 1
                        if dato == 0:
                            break
            elif tipo == 'permiso':
                self.permiso = dato
                self.dia_permiso[dato] = max(dia, C.DIA_V11)   # las obras llegan con la v1.1
                self.ev(dia, f'permiso de obra nivel {dato}')
            elif tipo == 'especie':
                if self.mundo.especies_ojal:
                    self.mundo.especies.append(self.mundo.especies_ojal.pop(0))
            elif tipo == 'invitacion':
                self.mundo.invitaciones.append((self, dato))
        # cola infinita: un paquete cada X km
        fin = C.OJALES[-1][0]
        if self.km_cordon > fin:
            n = int((self.km_cordon - fin) // C.PAQUETE_CADA_KM)
            while self.paquetes < n:
                self.paquetes += 1
                if self.abrir_paquete(dia):
                    self.novedades.add(dia)     # S8: la cuenta de cristal no cuenta como novedad

    def elegir_pagina(self, dia):
        # primero la del deseo bloqueado (I4); si no, la del estilo que más piden sus huéspedes
        estilos = self.estilos_hoy(dia)
        if self.reserva_estilo:
            e = self.reserva_estilo
            self.reserva_estilo = None
            for suf in ('_1', '_2'):
                if e + suf not in self.paginas and e + suf in self.mundo.paginas:
                    return e + suf
        demanda = Counter(g.estilo for g in self.residentes + self.banco)
        orden = sorted(estilos, key=lambda e: (-demanda[e], ESTILOS.index(e)))
        sufijos = ('_1', '_2') if dia >= C.DIA_V11 else ('_1',)   # las páginas 2 son de la v1.1
        for suf in sufijos:
            for e in orden:
                if e + suf not in self.paginas:
                    return e + suf
        return None

    def abrir_paquete(self, dia):
        # diseño de temporada pendiente > ropa pendiente > teñidos > recuerdo (sin efecto económico)
        for pag in sorted(self.mundo.paginas):
            if pag.split('_')[0] in ('primavera', 'verano', 'otono', 'invierno', 'navidad') and pag not in self.paginas \
                    and self.mundo.temporada_abierta(pag.split('_')[0]):
                self.desbloquear_pagina(pag, dia)
                return True
        if self.ropa_ojal:
            r = self.ropa_ojal.pop(0)
            self.ropa_disp.add(r)
            return True
        if self.desbloquear_variantes(None, C.VARIANTES_POR_PAQUETE, dia):
            return True
        self.ev(dia, 'paquete de los cordones: cuenta de cristal (recuerdo)')
        return False

    def desbloquear_variantes(self, estilo, n, dia):
        M = self.mundo.muebles
        op = sorted(m for m in M if '@' in m and m not in self.catalogo and base(m) in self.catalogo
                    and (estilo is None or M[m]['estilo'] == estilo))
        op.sort(key=lambda m: m.split('@')[1])
        hecho = 0
        for m in op[:n]:
            self.catalogo.add(m)
            self.desbloqueo_dia.setdefault(m, dia)
            hecho += 1
        return hecho

    # ---------------- la jugadora abre la app ----------------
    def abrir_app(self, dia, otra):
        self.dias_abiertos += 1
        tramo = 'ini' if dia < 60 else 'resto'
        self.aperturas_paso[('total', tramo)] += 1
        if self.de_paso:
            self.aperturas_paso[('con', tramo)] += 1
        # 1. Recoger el tarro (el 10 % cae en la hucha del lazo)
        hucha = self.tarro * C.HUCHA_PORCENTAJE
        self.monedas += self.tarro - hucha
        self.gastado['proyectos'] += hucha
        self.mundo.bote_proyecto += hucha
        self.mundo.revisar_proyecto(dia)
        tz(dia, self.nombre, 'recoger', tarro=round(self.tarro, 4), a_hucha=round(hucha, 4))
        self.tarro = 0.0
        # 2. «Buenos días, posada» (sin puntos: PTS_SALUDO = 0)
        for g in self.residentes:
            g.pts += C.PTS_SALUDO
        cand = lambda: [g for g in self.residentes if g.dia_5c is not None
                        and dia - g.dia_5c >= C.DIAS_PARA_OFRECERSE]
        # 3a. Un ilustre que espera en el sillón: si alguien de casa se ofrece, se le da su cuarto
        for g_il, P_il in list(self.mundo.ilustre_pendiente):
            if P_il is self and cand() and self.rng.random() < C.PROB_ACEPTAR_MUDANZA:
                self.echar_raices(min(cand(), key=lambda g: (g.dia_5c, g.id)), dia)
                self.mundo.ilustre_pendiente.remove((g_il, P_il))
                self.banco.append(g_il)
                self.mundo.esperas_sillon.append(dia - g_il.sillon_desde)
                self.ev(dia, f'{g_il.ilustre} deja el sillón: alguien de casa le cede su cuarto')
        # 3b. Huésped de paso: ¿alguien de casa se ofrece a estrenar casita? Si no, su deseo rápido.
        #     Si ya tiene cuarto en la otra posada (desbordado), solo su deseo rápido.
        if self.de_paso and not self.de_paso['atendido']:
            cc = cand() if self.de_paso['destino'] is None else []
            if cc:
                self.mudanzas_ofrecidas += 1
            if cc and self.rng.random() < C.PROB_ACEPTAR_MUDANZA:
                self.echar_raices(min(cc, key=lambda g: (g.dia_5c, g.id)), dia)
                self.banco.append(self.de_paso['g'])
                tz(dia, self.nombre, 'se_queda_de_paso', huesped=self.de_paso['g'].id)
                self.de_paso = None
                self.de_paso_quedan += 1
            else:
                self.atender_de_paso(dia)
        # 4. Dar habitación a quien espera en el banco (paga la 1.ª noche por adelantado)
        self.asignar(dia)
        # 5. Comprar
        self.comprar(dia, otra)
        # métricas
        self.medir(dia)

    def atender_de_paso(self, dia):
        """Deseo rápido abierto («algo para leer») y, desde la v1.1, con pista de estilo
        («…de bosque, mejor»): se le presta algo del almacén o se compra (vuelve al almacén).
        ok = 0 (sin cumplir: 8) · 1 (la categoría: 20) · 2 (la categoría y su estilo: 30)."""
        M = self.mundo.muebles
        dp = self.de_paso
        dp['atendido'] = True
        g = dp['g']
        pista = dia >= C.DE_PASO_PISTA_DESDE
        alm = sorted(m for m, n in self.inventario.items() if n > 0 and M[m]['gusto'] == g.gusto)
        alm_est = [m for m in alm if pista and M[m]['estilo'] == g.estilo]
        tienda = sorted((m for m in self.cat_ord() if '@' not in m and M[m]['gusto'] == g.gusto),
                        key=lambda m: (M[m]['precio'], m))
        tienda_est = [m for m in tienda if pista and M[m]['estilo'] == g.estilo]
        if alm_est:
            dp['ok'], m, compra = 2, alm_est[0], False
        elif tienda_est and self.monedas >= M[tienda_est[0]]['precio'] + C.DE_PASO_COMPRA_MARGEN:
            dp['ok'], m, compra = 2, tienda_est[0], True
        elif alm:
            dp['ok'], m, compra = 1, alm[0], False
        elif tienda and self.monedas >= M[tienda[0]]['precio'] + C.DE_PASO_COMPRA_MARGEN:
            dp['ok'], m, compra = 1, tienda[0], True
        else:
            tz(dia, self.nombre, 'de_paso_atendido', huesped=g.id, item=None, compra=False, ok=0)
            return
        if compra:
            self.pagar(M[m]['precio'], 'de paso', m, dia)
            self.coleccion.add(m)
            self.inventario[m] += 1              # se lo presta y vuelve al almacén
        tz(dia, self.nombre, 'de_paso_atendido', huesped=g.id, item=m, compra=compra, ok=dp['ok'])

    def despedir_de_paso(self, dia):
        """Por la mañana: deja su propina y su postal. Si tenía cuarto prometido en la otra
        posada (desbordado), se muda allí; si no, sigue su viaje y queda en el álbum."""
        dp = self.de_paso
        propina = {0: C.PROPINA_DE_PASO, 1: C.PROPINA_DE_PASO_OK, 2: C.PROPINA_DE_PASO_ESTILO}[dp['ok']]
        self.monedas += propina
        self.ganado += propina
        self.de_paso_ok += dp['ok'] > 0
        self.de_paso_estilo += dp['ok'] == 2
        self.de_paso = None
        Q = dp['destino']
        tz(dia, self.nombre, 'de_paso_se_despide', huesped=dp['g'].id, propina=propina,
           a=(Q.nombre if Q else None))
        if Q is not None:
            Q.en_camino -= 1
            Q.banco.append(dp['g'])
            Q.desbordados += 1
            Q.ev(dia, f'{dp["g"].especie} llega desde la otra posada («venía hacia aquí»)')
        else:
            self.mundo.se_van_con_postal += 1

    def echar_raices(self, g, dia):
        tz(dia, self.nombre, 'estrena_casita', huesped=g.id)
        g.hab.huesped = None
        self.residentes.remove(g)
        self.casitas_pend.append(g.estilo)   # pedirá una pieza para su casita (desde la v1.3)
        self.vecinos += 1
        self.mundo.vecinos += 1
        self.monedas += C.REGALO_5_CORAZONES
        self.ganado += C.REGALO_5_CORAZONES
        if g.especie not in self.mundo.recuerdos:
            self.mundo.recuerdos.add(g.especie)

    def asignar(self, dia):
        while self.banco:
            libres = [h for h in self.habs if h.huesped is None]
            if not libres:
                return
            g = self.banco.pop(0)
            h = max(libres, key=lambda h: self.valor(h, g, dia=dia))
            h.huesped, g.hab = g, h
            self.residentes.append(g)
            self.mundo.especies_vistas.add(g.especie)
            if g.ilustre:
                self.ilustres += 1
            propina = round(C.PROPINA_INSTALARSE * self.tarifa(g, dia))
            self.monedas += propina
            self.ganado += propina
            tz(dia, self.nombre, 'instalarse', huesped=g.id, hab=self.habs.index(h), propina=propina)
            if g.deseo is None and g.corazones() < 5:
                self.nuevo_deseo(g, dia)

    def pagar(self, coste, cat, item, dia):
        self.monedas -= coste
        self.gastado[cat] += coste
        self.compra_dia.setdefault(item, dia)
        tz(dia, self.nombre, 'pagar', motivo=cat, item=item if not item.startswith('mejora') else 'obra',
           coste=coste)

    def colocar(self, h, m, dia, motivo):
        """Coloca el mueble m en la habitación h: del almacén si hay, si no comprándolo."""
        M = self.mundo.muebles
        del_almacen = self.inventario[m] > 0
        if del_almacen:
            self.inventario[m] -= 1
        else:
            if self.monedas < M[m]['precio']:
                return False
            self.pagar(M[m]['precio'], motivo, m, dia)
            self.coleccion.add(m)
        tz(dia, self.nombre, 'colocar', hab=self.habs.index(h), item=m, del_almacen=del_almacen)
        if M[m]['estilo'] and M[m]['gusto'] is None and m.startswith('papel'):
            if h.papel:
                self.inventario[h.papel] += 1
                tz(dia, self.nombre, 'sale', hab=self.habs.index(h), item=h.papel, papel=True)
            h.papel = m
            return True
        if h.huecos_libres() <= 0:
            # quita el que menos aporta al huésped actual
            g = h.huesped
            if g:
                peor = max(h.muebles, key=lambda x: self.valor(h, g, [y for y in h.muebles if y != x]))
            else:
                peor = h.muebles[0]
            h.muebles.remove(peor)
            self.inventario[peor] += 1
            tz(dia, self.nombre, 'sale', hab=self.habs.index(h), item=peor, papel=False)
        h.muebles.append(m)
        return True

    def cumplir_abierto(self, g, dia):
        """Deseo abierto: ¿le doy algo del almacén (gratis) o compro la pieza de su estilo?"""
        M = self.mundo.muebles
        d = g.deseo
        en_cuarto = {base(x) for x in g.hab.muebles}
        ok = lambda m: M[m]['gusto'] == d['gusto'] and base(m) not in en_cuarto
        alm = sorted(m for m, n in self.inventario.items() if n > 0 and ok(m))
        alm_est = [m for m in alm if M[m]['estilo'] == d['estilo']]
        tienda = sorted((m for m in self.cat_ord() if '@' not in m and ok(m)), key=lambda m: (M[m]['precio'], m))
        tienda_est = [m for m in tienda if M[m]['estilo'] == d['estilo']]
        if alm_est:
            m, estilo, motivo = alm_est[0], True, 'almacen'
        elif tienda_est and self.monedas >= M[tienda_est[0]]['precio'] + 40:
            m, estilo, motivo = tienda_est[0], True, 'deseos'
        elif alm:
            m, estilo, motivo = alm[0], False, 'almacen'
        elif tienda and self.monedas >= M[tienda[0]]['precio']:
            m, estilo, motivo = tienda[0], False, 'deseos'
        else:
            return
        if self.colocar(g.hab, m, dia, 'deseos'):
            if motivo == 'almacen':
                self.deseos_almacen += 1
            self.cumplir_deseo(g, dia, m, estilo)

    def comprar(self, dia, otra):
        M = self.mundo.muebles
        austera = C.POLITICA == 'austera'
        # a) deseos
        for g in list(self.residentes):
            if not g.deseo or dia < g.espera_hasta:
                continue
            if g.deseo['tipo'] == 'abierto':
                self.cumplir_abierto(g, dia)
            else:
                m = g.deseo['item']
                if m in self.catalogo and m not in {base(x) for x in g.hab.muebles}:
                    alm = self.inventario[m] > 0
                    if self.colocar(g.hab, m, dia, 'deseos'):
                        if alm:
                            self.deseos_almacen += 1
                        self.cumplir_deseo(g, dia, m, False)
        # b) mejoras de habitación (una por visita; las obras llegan con la v1.1)
        if dia >= C.DIA_V11:
            for h in sorted(self.habs, key=lambda h: h.huesped is None):
                if h.nivel < self.permiso:
                    coste = self.coste_obra(h)
                    if self.monedas >= coste + 40:
                        self.pagar(coste, 'mejoras', f'mejora{h.nivel + 1}_{id(h)}', dia)
                        self.espera_obra.append(dia - max(self.dia_permiso[h.nivel + 1], self.dia_hab.get(id(h), 0)))
                        if self.descuento_obra:
                            self.descuento_obra = False
                        h.nivel += 1
                        break
        # c) mejorar la felicidad (hasta 3 compras por visita)
        for _ in range(3):
            mejor = None
            for g in self.residentes:
                if g.corazones() >= 5:
                    continue
                h = g.hab
                b0 = self.valor(h, g)
                ya = {base(x) for x in h.muebles}
                for m in self.cat_ord():
                    if base(m) in ya or m == h.papel:
                        continue
                    if '@' in m and self.inventario[m] == 0:
                        continue   # los teñidos se compran por gusto (colección), no por puntos
                    if not (M[m]['estilo'] == g.estilo or M[m]['gusto'] in (g.gusto, 'luz') or len(h.muebles) < 3):
                        continue
                    es_papel = m.startswith('papel')
                    if es_papel:
                        if h.papel and M[h.papel]['estilo'] == g.estilo:
                            continue
                        viejo = h.papel
                        h.papel = m
                        nuevo = self.valor(h, g)
                        h.papel = viejo
                    elif h.huecos_libres() > 0:
                        nuevo = self.valor(h, g, h.muebles + [m])
                    else:
                        nuevo = max(self.valor(h, g, [y for y in h.muebles if y != x] + [m]) for x in h.muebles)
                    # solo cuenta si cambia la cara (lo que se ve), o si acerca al siguiente umbral
                    gan = nuevo - b0
                    if gan <= 0:
                        continue
                    coste = 0 if self.inventario[m] > 0 else M[m]['precio']
                    if coste > self.monedas:
                        continue
                    val = gan / (coste + 10)
                    if mejor is None or val > mejor[0]:
                        mejor = (val, h, m)
            if not mejor:
                break
            self.colocar(mejor[1], mejor[2], dia, 'decoracion')
        # c2) el barrio (v1.3): cada vecino pide UNA pieza de su estilo para su casita, sin propina.
        #     Se consume: es el sumidero que crece con las salidas.
        if dia >= C.DIA_V13 and self.casitas_pend:
            pide = self.casitas_pend[0]
            if pide in self.mundo.estilos_set:      # aún no ha pensado qué pieza: la elige ahora
                op = sorted(m for m in self.catalogo if '@' not in m and M[m]['estilo'] == pide
                            and not m.startswith('papel'))
                pide = self.rng.choice(op) if op else None
                self.casitas_pend[0] = pide
            hecho = False
            if pide is None:
                hecho = True                        # su estilo aún no tiene catálogo: enciende igual
            elif self.inventario[pide] > 0:
                self.inventario[pide] -= 1
                hecho = True
            elif pide in self.catalogo and self.monedas >= M[pide]['precio'] + C.BARRIO_MARGEN:
                self.pagar(M[pide]['precio'], 'barrio', pide, dia)
                self.coleccion.add(pide)
                hecho = True
            if hecho:
                self.casitas_pend.pop(0)
                self.casitas_encendidas += 1
        if austera:
            return
        # e) ropa: la jugadora se da un capricho de ropa en cuanto puede (lo pidió Cristina)
        if self.monedas > 200:
            pend = sorted([r for r in self.ropa_disp if r not in self.ropa], key=lambda r: (self.mundo.ropa[r]['precio'], r))
            if pend and self.monedas - self.mundo.ropa[pend[0]]['precio'] >= 80:
                r = pend[0]
                self.pagar(self.mundo.ropa[r]['precio'], 'ropa', 'ropa:' + r, dia)
                self.ropa.add(r)
        # ahorro para obra: si hay una mejora permitida, no gasta en caprichos por debajo de su coste
        obra = min([self.coste_obra(h) for h in self.habs if h.nivel < self.permiso], default=0) \
            if dia >= C.DIA_V11 else 0
        if obra and self.monedas < obra + 150:
            return
        # d) colección: un ejemplar de cada diseño para el cuarto de la posadera
        if self.monedas > 300:
            pend = sorted([m for m in self.catalogo if m not in self.coleccion], key=lambda m: (M[m]['precio'], m))
            if pend and self.monedas - M[pend[0]]['precio'] >= 150:
                m = pend[0]
                self.pagar(M[m]['precio'], 'coleccion', m, dia)
                self.coleccion.add(m)
                self.inventario[m] += 1
        # f) exterior de la zapatilla
        if self.monedas > 300:
            pend = [e for e, p in EXTERIOR if e in self.exterior_disp and e not in self.exterior]
            if pend:
                e = pend[0]
                p = dict(EXTERIOR)[e]
                if self.monedas - p >= 150:
                    self.pagar(p, 'exterior', 'ext:' + e, dia)
                    self.exterior.add(e)
        # g) proyectos del lazo (compartidos)
        pr = self.mundo.proyecto_actual()
        if pr is not None and self.monedas > C.HUCHA_EXTRA_DESDE:
            aporte = int((self.monedas - C.HUCHA_EXTRA_DESDE) // 2)
            aporte = max(0, min(aporte, pr[1] - self.mundo.bote_proyecto))
            self.monedas -= aporte
            self.gastado['proyectos'] += aporte
            self.mundo.bote_proyecto += aporte
            self.mundo.revisar_proyecto(dia)
        # h) fiesta (sumidero infinito, solo si sobra mucho)
        if self.monedas > 1500 and dia - self.fiesta_ultima >= C.FIESTA_ENFRIAMIENTO and self.residentes:
            self.pagar(C.FIESTA_COSTE, 'fiestas', 'fiesta', dia)
            self.fiesta_ultima = dia
            self.fiesta_hasta = dia + C.FIESTA_DURACION

    def cumplir_deseo(self, g, dia, item, de_su_estilo):
        if g.corazones() >= 5:
            # capricho de casa (N2): propina 10, sin amistad y el siguiente dentro de 10 días
            propina = C.CAPRICHO_PROPINA
            self.caprichos += 1
            espera = C.CAPRICHO_ESPERA
        else:
            g.pts += C.PTS_DESEO_ESTILO if de_su_estilo else C.PTS_DESEO
            r = rasgo_activo(g, dia)
            propina = C.PROPINA_DESEO_ESTILO if de_su_estilo else C.PROPINA_DESEO
            if r == 'golosa':
                propina = C.RASGO_GOLOSA_PROPINA
            elif r == 'coleccionista':
                propina = C.RASGO_COLECCIONISTA_PROPINA
            if g.n_deseo <= 2:
                espera = C.ESPERA_DESEO_RAPIDA
            else:
                espera = C.RASGO_GOLOSA_ESPERA if r == 'golosa' else C.ESPERA_DESEO
        g.deseos_cumplidos += 1
        self.monedas += propina
        self.ganado += propina
        self.deseos_ok += 1
        self.deseos_estilo += de_su_estilo
        g.cumplido = base(item)
        g.deseo = None
        g.espera_hasta = dia + espera
        tz(dia, self.nombre, 'deseo_cumplido', huesped=g.id, item=item, de_su_estilo=de_su_estilo,
           propina=propina, capricho=g.corazones() >= 5)

    def coste_obra(self, h):
        c = C.COSTE_MEJORA[h.nivel + 1]
        return int(c * (1 - C.RASGO_MANITAS_DESCUENTO)) if self.descuento_obra else c

    def utiles(self):
        """S2: cosas que de verdad se pueden querer hacer: un deseo pendiente, una obra
        permitida, ropa o exterior sin estrenar, o un mueble que sube la cara de alguien.
        Los teñidos y los ejemplares de colección NO cuentan."""
        M = self.mundo.muebles
        n = sum(1 for g in self.residentes if g.deseo)
        if self.mundo.hoy >= C.DIA_V13:
            n += len(self.casitas_pend)
        if self.mundo.hoy >= C.DIA_V11:
            n += sum(1 for h in self.habs if h.nivel < self.permiso)
        n += sum(1 for r in self.ropa_disp if r not in self.ropa)
        n += sum(1 for e in self.exterior_disp if e not in self.exterior)
        for g in self.residentes:
            if g.corazones() >= 5:
                continue
            h = g.hab
            b0 = self.estado(h, g, None)
            ya = {base(x) for x in h.muebles}
            for m in self.cat_ord():
                if '@' in m or m in ya or m == h.papel or m.startswith('papel'):
                    continue
                if not (M[m]['estilo'] == g.estilo or M[m]['gusto'] in (g.gusto, 'luz')):
                    continue
                mm = h.muebles + [m] if h.huecos_libres() > 0 else h.muebles[1:] + [m]
                pts = self.valor(h, g, mm)
                cara = 'encantado' if pts >= C.UMBRAL_ENCANTADO else 'contento' if pts >= C.UMBRAL_CONTENTO else 'a_gusto'
                if cara != b0:
                    n += 1
                    break
        return n

    def coste_siguiente(self):
        M = self.mundo.muebles
        precios = [M[m]['precio'] for m in self.catalogo if m not in self.coleccion and '@' not in m]
        precios += [self.mundo.ropa[r]['precio'] for r in self.ropa_disp if r not in self.ropa]
        precios += [self.coste_obra(h) for h in self.habs if h.nivel < self.permiso]
        return min(precios) if precios else None

    def medir(self, dia):
        ut = self.utiles()
        if ut == 0 and not self.banco and not self.de_paso:
            self.dias_vacios += 1
        if ut == 0 and self.monedas >= 1000:
            self.dias_ociosos += 1
        if self.monedas >= C.UMBRAL_SOBRA:
            self.dias_sobra += 1
        # ¿hay algo cerca? (siguiente ojal a ≤ 1,5 salidas o algo pagable en ≤ 3 días de propinas)
        self.dias_meta_total += 1
        km_salida = sum(self.p['km']) / 2
        if self.ojal < len(C.OJALES):
            falta_km = C.OJALES[self.ojal][0] - self.km_cordon
        else:
            fin = C.OJALES[-1][0]
            falta_km = C.PAQUETE_CADA_KM - ((self.km_cordon - fin) % C.PAQUETE_CADA_KM)
        cerca_km = falta_km <= 1.5 * km_salida
        cs = self.coste_siguiente()
        ing = max(self.ingreso_diario(dia), 1)
        cerca_mon = cs is not None and (cs - self.monedas) <= 3 * ing
        if cerca_km or cerca_mon:
            self.dias_meta_cerca += 1


class Mundo:
    def __init__(self, rng, solo_v1):
        self.rng = rng
        self.solo_v1 = solo_v1
        self.hoy = 0
        self.muebles, self.ropa, self.paginas = construir_catalogo(solo_v1)
        self.especies = list(ESPECIES_INICIO)
        self.especies_ojal = list(ESPECIES_OJAL)
        self.especies_vistas = set()
        self.ilustres_llegados = set()
        self.invitaciones = []
        self.lista_espera = []         # crítica 2, N1: ya no existe (se deja vacía por compatibilidad)
        self.ilustre_pendiente = []    # (huésped, posada): un ilustre sin cuarto espera en el sillón
        self.se_van_con_postal = 0     # de paso que se despiden con su postal (sin cuarto en ninguna)
        self.siguen_viaje = 0          # llegan con el recibidor ocupado y sin cuarto en la otra
        self.esperas_sillon = []       # días que pasa cada ilustre en el sillón antes de tener cuarto
        self.recuerdos = set()
        self.vecinos = 0
        self.lazos = 0
        self.lazo_idx = 0
        self.km_juntas = 0.0
        self.temporada_km = Counter()
        self.temporada_idx = Counter()
        self.proyecto_idx = 0
        self.bote_proyecto = 0
        self.proyectos_hechos = []
        self.posadas = []
        self.estilos_set = set(ESTILOS)
        self.viajero_pendiente = []    # regalos del viajero guardados hasta la v1.1

    def colocar_ilustres(self, dia):
        """Un ilustre que espera en el sillón entra en cuanto haya cuarto: primero en su posada,
        después en la de la otra («venía hacia aquí»)."""
        for g, P in list(self.ilustre_pendiente):
            for Q in (P, self.otra(P)):
                if Q.hay_cuarto():
                    Q.banco.append(g)
                    if Q is not P:
                        Q.desbordados += 1
                    self.ilustre_pendiente.remove((g, P))
                    self.esperas_sillon.append(dia - g.sillon_desde)
                    Q.ev(dia, f'{g.ilustre} deja el sillón y estrena cuarto')
                    break

    def otra(self, P):
        return self.posadas[1] if P is self.posadas[0] else self.posadas[0]

    def temporada(self, fecha):
        t = TEMPORADAS[0][0]
        for nom, ini in TEMPORADAS:
            if fecha >= ini:
                t = nom
        if t == 'navidad' and self.solo_v1:
            return 'invierno'
        return t

    def temporada_abierta(self, nom):
        return nom == 'invierno' or not self.solo_v1

    def proyecto_actual(self):
        if self.proyecto_idx >= len(C.PROYECTOS):
            return None
        pr = C.PROYECTOS[self.proyecto_idx]
        if self.vecinos >= pr[2]:
            return pr
        return None

    def revisar_proyecto(self, dia):
        pr = self.proyecto_actual()
        if pr and self.bote_proyecto >= pr[1]:
            self.proyectos_hechos.append((pr[0], dia))
            self.bote_proyecto -= pr[1]      # lo que sobra pasa al siguiente
            self.proyecto_idx += 1

    def sumar_temporada(self, nom, km, dia, fecha):
        """Los km de las dos llenan el camino de la temporada actual; si está completo,
        llenan caminos de temporadas pasadas que quedaron a medias (nada se pierde).
        S7: una temporada pasada con 0 km también se rellena."""
        pasadas = [t for t, ini in TEMPORADAS if ini <= fecha and t != nom]
        for t in [nom] + pasadas:
            if not self.temporada_abierta(t):
                continue
            if self.temporada_idx[t] >= len(C.TEMPORADA_UMBRALES):
                continue
            self.temporada_km[t] += km
            while self.temporada_idx[t] < len(C.TEMPORADA_UMBRALES) and \
                    self.temporada_km[t] >= C.TEMPORADA_UMBRALES[self.temporada_idx[t]]:
                self.premio_temporada(t, self.temporada_idx[t], dia)
                self.temporada_idx[t] += 1
            return

    def premio_temporada(self, t, i, dia):
        # 0 postal + ropa · 1 especie · 2 página 1 · 3 ropa · 4 página 2 · 5 ilustre de temporada (cosmético aquí)
        if i == 1 and t in ESPECIES_TEMPORADA:
            self.especies.append(ESPECIES_TEMPORADA[t])
        for p in self.posadas:
            p.novedades.add(dia)
            if i in (0, 3):
                for r, d in self.ropa.items():
                    if d['origen'] == t and r not in p.ropa_disp:
                        p.ropa_disp.add(r)
                        p.desbloqueo_dia.setdefault('ropa:' + r, dia)
                        break
            if i == 2:
                p.desbloquear_pagina(t + '_1', dia)
            if i == 4:
                p.desbloquear_pagina(t + '_2', dia)


# =====================================================================================
# Simulación
# =====================================================================================
def generar_salidas(perfil, rng):
    """Devuelve dict día -> lista de (km, amanecer_o_atardecer, lenta)."""
    p = C.PERFILES[perfil]
    salidas = defaultdict(list)
    mes_blanco = {}
    for d in range(C.DIAS):
        f = C.INICIO + dt.timedelta(days=d)
        clave = (f.year, f.month)
        if clave not in mes_blanco:
            mes_blanco[clave] = rng.random() < C.MES_EN_BLANCO[perfil]
        if mes_blanco[clave]:
            continue
        prob = p['salidas'] * C.ESTACIONALIDAD[f.month] / 30.0
        if perfil == 'flojo':
            prob /= (1 - C.MES_EN_BLANCO['flojo'])   # mantiene la media anual
        if rng.random() < prob:
            km = round(rng.uniform(*p['km']), 1)
            salidas[d].append((km, rng.random() < p['noche'], rng.random() < p['lenta']))
    return salidas


def entregar_viajero(mundo, nivel, rng, dia):
    for P in mundo.posadas:
        if nivel == 1 or nivel == 3:
            op = [m for m in P.cat_ord() if mundo.muebles[m]['pagina'] not in ('basicos', 'variante')]  # S9
            if op:
                P.inventario[rng.choice(op)] += 1
        if nivel >= 2:
            pend = [m for m in mundo.paginas['viajero'] if m not in P.catalogo]
            if pend:
                P.catalogo.add(pend[0])
                P.desbloqueo_dia.setdefault(pend[0], dia)
                P.novedades.add(dia)


def simular(perfil_a, perfil_b, semilla, solo_v1=False):
    rng = random.Random(semilla)
    random.seed(semilla * 31 + 5)     # rasgos de los huéspedes
    Huesped._n = 0
    mundo = Mundo(rng, solo_v1)
    A = Posada('Mei', perfil_a, random.Random(semilla * 7 + 1), mundo)
    B = Posada('Cristina', perfil_b, random.Random(semilla * 7 + 2), mundo)
    mundo.posadas = [A, B]
    sal = {A: generar_salidas(perfil_a, random.Random(semilla * 13 + 3)),
           B: generar_salidas(perfil_b, random.Random(semilla * 13 + 4))}
    for P in (A, B):
        P.avanzar_cordon(0)
    # Onboarding: Melchora llega a la posada de Mei (la del regalo); Cristina recibe a su primer
    # huésped (Gaspara, si da tiempo a dibujarla: aquí cuenta como común)
    A.banco.append(Huesped('camella', 'dulce', 'golosinas', 0, 'melchora'))
    mundo.ilustres_llegados.add('melchora')
    B.banco.append(Huesped(rng.choice(mundo.especies), rng.choice(C.ESTILOS_V1), rng.choice(GUSTOS), 0))
    for P in (A, B):
        tz(0, P.nombre, 'inicio', estilo_fav=P.estilo_fav)
        g0 = P.banco[0]
        tz(0, P.nombre, 'inicial', huesped=g0.id, especie=g0.especie, estilo=g0.estilo, gusto=g0.gusto,
           rasgo=g0.rasgo, ilustre=g0.ilustre)
    for P in (A, B):
        P.asignar(0)

    mensual = defaultdict(lambda: defaultdict(float))
    semana_km = 0.0
    semana_corrio = {A: False, B: False}
    otra = {A: B, B: A}

    for d in range(C.DIAS):
        mundo.hoy = d
        fecha = C.INICIO + dt.timedelta(days=d)
        mes = (fecha.year - C.INICIO.year) * 12 + fecha.month - C.INICIO.month  # 0..12
        fin_de_mes = (fecha + dt.timedelta(days=1)).month != fecha.month or d == C.DIAS - 1
        temp = mundo.temporada(fecha)
        corrieron = set()
        # ---------- llega la v1.1: se entrega lo guardado en silencio ----------
        if d == C.DIA_V11:
            for P in (A, B):
                while P.paginas_pendientes:
                    pag = P.elegir_pagina(d)
                    if not pag:
                        break
                    P.desbloquear_pagina(pag, d)
                    P.paginas_pendientes -= 1
                P.novedades.add(d)
            for nivel in mundo.viajero_pendiente:
                entregar_viajero(mundo, nivel, rng, d)
            mundo.viajero_pendiente = []
        # ---------- la mañana: el de paso se despide (si se le atendió, o tras su 2.ª noche) ----------
        for P in (A, B):
            if P.de_paso and (P.de_paso['atendido'] or d >= P.de_paso['dia'] + 2):
                P.despedir_de_paso(d)
        # ---------- carreras ----------
        for P in (A, B):
            km_hoy = 0.0
            for i, (km, crepuscular, lenta) in enumerate(sal[P].get(d, [])):
                if i >= C.CARRERAS_MAX_DIA or km < C.KM_MIN_CARRERA:
                    continue
                km_c = min(km, C.KM_MAX_CARRERA, C.KM_MAX_DIA - km_hoy)
                km_hoy += km_c
                P.km += km_c
                P.km_semana += km_c
                P.salidas += 1
                corrieron.add(P)
                semana_km += km_c
                semana_corrio[P] = True
                mundo.km_juntas += km_c
                mundo.sumar_temporada(temp, km_c, d, fecha)
                mensual[(P.nombre, mes)]['km'] += km_c
                mensual[(P.nombre, mes)]['salidas'] += 1
                # La 1.ª salida propia abre una habitación, mida lo que mida (G2), y los cordones
                # avanzan ANTES de que llame a la puerta: si la carrera abre un cuarto, es para él
                if P.salidas == 1 and C.HAB_PRIMERA_SALIDA:
                    P.abrir_habitacion(d, 'primera salida')
                P.km_cordon = P.km + C.AYUDA_PAREJA * otra[P].km
                P.avanzar_cordon(d)
                # Tula se despierta si llevabas un parón (G6): cada vez, sin contador visible
                ref = P.ultima_salida if P.ultima_salida is not None else -1
                hueco = d - ref
                umbral = C.DIAS_CALMA_TULA
                if len(P.huecos_salida) >= 3:
                    umbral = max(umbral, C.TULA_FACTOR_INTERVALO * statistics.median(P.huecos_salida))
                if hueco >= umbral and i == 0:
                    P.tula += 1
                    P.novedades.add(d)
                    P.ev(d, f'Tula se despierta en el lazo tras {hueco} días (el que llega trae pelaje raro)')
                if P.ultima_salida is not None and i == 0:
                    P.huecos_salida.append(hueco)
                # ¿quién llega? 1) ilustre con pista cumplida (v1.1) 2) invitación 3) especie común
                g = None
                if d >= C.DIA_V11:
                    cond = {
                        'bartolo': crepuscular and any(mundo.muebles[m]['estilo'] == 'noche'
                                                       and mundo.muebles[m]['gusto'] == 'luz'
                                                       for h in P.habs for m in h.muebles),
                        'cayetano': lenta and any(base(m) in ('helecho', 'banco_flores') for h in P.habs for m in h.muebles),
                        'nieves': P.km_semana >= 5 and ('barreno' in P.coleccion),
                    }
                    for nom, ok in cond.items():
                        if ok and nom not in mundo.ilustres_llegados:
                            esp, est, gus = ILUSTRES[nom]
                            g = Huesped(esp, est, gus, d, nom)
                            mundo.ilustres_llegados.add(nom)
                            P.ev(d, f'¡llega un ilustre: {nom} ({esp})!')
                            break
                    if g is None:
                        inv = [x for x in mundo.invitaciones if x[0] is P]
                        if inv:
                            mundo.invitaciones.remove(inv[0])
                            esp, est, gus = ILUSTRES[inv[0][1]]
                            g = Huesped(esp, est, gus, d, inv[0][1])
                            mundo.ilustres_llegados.add(inv[0][1])
                if g is None:
                    no_vistas = [e for e in mundo.especies if e not in mundo.especies_vistas]
                    pool = mundo.especies + no_vistas * 3
                    g = Huesped(rng.choice(pool), rng.choice(P.estilos_hoy(d)), rng.choice(GUSTOS), d)
                tz(d, P.nombre, 'carrera', km=km, km_contados=km_c, crepuscular=crepuscular, lenta=lenta,
                   km_otra=otra[P].km)
                P.llega(g, d, otra[P])
                P.ultima_salida = d
        # ---------- lazo ----------
        if len(corrieron) == 2:
            mundo.lazos += 1
            # abubilla: día de lazo + limonero colocado; va a la posada con menos ilustres (I1, S5)
            if d >= C.DIA_V11 and 'abu' not in mundo.ilustres_llegados and \
                    any('limonero' in {base(m) for m in h.muebles} for P in (A, B) for h in P.habs):
                esp, est, gus = ILUSTRES['abu']
                Q = A if A.ilustres <= B.ilustres else B
                Q.llega(Huesped(esp, est, gus, d, 'abu'), d, otra[Q])
                mundo.ilustres_llegados.add('abu')
        # premios de lazo: el contador corre desde el día 1; los premios, desde la v1.1 (retroactivos)
        if d >= C.DIA_V11:
            while mundo.lazo_idx < len(C.LAZO_UMBRALES) and mundo.lazos >= C.LAZO_UMBRALES[mundo.lazo_idx]:
                i = mundo.lazo_idx
                for P in (A, B):
                    P.novedades.add(d)
                    if i in (0, 2, 4):
                        P.catalogo.add(['botijo', 'azulejo', 'columpio_mini'][i // 2])
                        P.desbloqueo_dia.setdefault(['botijo', 'azulejo', 'columpio_mini'][i // 2], d)
                    if i == 1:
                        P.ropa_disp.add('bufandas_gemelas')
                mundo.lazo_idx += 1
        # ---------- cordones (con ayuda de la otra) ----------
        for P in (A, B):
            tz(d, P.nombre, 'cordones', km_otra=otra[P].km)
            P.km_cordon = P.km + C.AYUDA_PAREJA * otra[P].km
            P.avanzar_cordon(d)
        mundo.colocar_ilustres(d)
        # ---------- la noche: propinas, amistad y despedida de los de paso ----------
        for P in (A, B):
            ing = 0.0
            for g in P.residentes:
                est = P.estado(g.hab, g, d)
                ing += P.tarifa(g, d)
                g.pts += C.PTS_DIA[est]
                r = rasgo_activo(g, d)
                if r == 'dormilona' and est != 'a_gusto':
                    g.pts += C.RASGO_DORMILONA_PTS
                if r == 'manitas' and not g.manitas_hecho and g.corazones() >= 3:
                    g.manitas_hecho = True
                    P.descuento_obra = True
                if g.corazones() >= 5:
                    if g.dia_5c is None:    # acaba de hacerse «de casa»: enseña un teñido
                        g.dia_5c = d
                        P.desbloquear_variantes(g.estilo, C.VARIANTES_POR_CASA, d)
                        tz(d, P.nombre, 'de_casa', huesped=g.id)
                        if g.deseo is None:
                            g.espera_hasta = max(g.espera_hasta, d + C.CAPRICHO_ESPERA)
                    # caprichos de casa (N2): siguen pidiendo, más despacio (un deseo cada 10 días)
                    if d >= C.CAPRICHO_DESDE and g.deseo is None and d >= g.espera_hasta:
                        P.nuevo_deseo(g, d)
                elif g.deseo is None and d >= g.espera_hasta:
                    P.nuevo_deseo(g, d)
            tope = C.TARRO_DIAS * ing
            antes = P.tarro
            P.tarro = min(P.tarro + ing, max(tope, P.tarro))
            rebose = ing - (P.tarro - antes)
            P.perdido_tarro += rebose
            P.ganado += P.tarro - antes
            if C.REBOSE_A_HUCHA and rebose > 0:   # I2: lo que rebosa cae a la hucha común
                mundo.bote_proyecto += rebose
                mundo.revisar_proyecto(d)
        # ---------- domingo: viajero y sellos ----------
        if fecha.weekday() == 6:
            nivel = sum(1 for u in C.VIAJERO_UMBRALES if semana_km >= u) - 1
            if semana_corrio[A] and semana_corrio[B]:
                nivel = min(nivel + 1, 3)
            if d < C.DIA_V11:
                mundo.viajero_pendiente.append(nivel)   # se guarda y se entrega con la v1.1
            else:
                entregar_viajero(mundo, nivel, rng, d)
            for P in (A, B):
                if semana_corrio[P]:
                    P.semanas_con_salida += 1
                P.km_semana = 0.0
            semana_km = 0.0
            semana_corrio = {A: False, B: False}
        # sellos: se cuentan desde el día 1; los premios, desde la v1.1 (retroactivos)
        if d >= C.DIA_V11:
            for P in (A, B):
                while P.sello_idx < len(C.SELLOS_UMBRALES) and \
                        P.semanas_con_salida >= C.SELLOS_UMBRALES[P.sello_idx]:
                    P.novedades.add(d)
                    if P.sello_idx % 2 == 0:
                        pend = [r for r, dd in mundo.ropa.items() if dd['origen'] == 'sellos' and r not in P.ropa_disp]
                        if pend:
                            P.ropa_disp.add(pend[0])
                            P.desbloqueo_dia.setdefault('ropa:' + pend[0], d)
                    else:
                        P.desbloquear_variantes(None, 2, d)
                    P.sello_idx += 1
        # ---------- eventos del calendario: un regalo envuelto para cada una ----------
        if (fecha.month, fecha.day) in (C.EVENTOS_V1 if solo_v1 else C.EVENTOS) and d > 0:
            for P in (A, B):
                op = [m for m in P.cat_ord() if mundo.muebles[m]['pagina'] not in ('basicos', 'variante')]
                if op:
                    P.inventario[rng.choice(op)] += 1
                P.novedades.add(d)
        # ---------- abrir la app ----------
        for P in (A, B):
            if not hasattr(P, '_g0'):
                P._g0 = 0.0
            if d == 0 or P in corrieron or P.rng.random() < P.p['abrir']:   # S13: el día 0 es el onboarding
                antes = sum(P.gastado.values())
                P.abrir_app(d, otra[P])
                mensual[(P.nombre, mes)]['gastado'] += sum(P.gastado.values()) - antes
        # ---------- fin de día: foto para la traza (tests de paridad) ----------
        if TRAZA is not None:
            for P in (A, B):
                tz(d, P.nombre, 'estado', monedas=round(P.monedas, 4), tarro=round(P.tarro, 4),
                   km_cordones=round(P.km_cordon, 3), ojal=P.ojal, habitaciones=[h.nivel for h in P.habs],
                   banco=[g.id for g in P.banco], de_paso=(P.de_paso['g'].id if P.de_paso else None),
                   almacen={m: n for m, n in sorted(P.inventario.items()) if n > 0},
                   catalogo=sorted(P.catalogo), ropa=sorted(P.ropa), ropa_disp=sorted(P.ropa_disp),
                   huespedes=[dict(id=g.id, hab=P.habs.index(g.hab), pts=g.pts, corazones=g.corazones(),
                                   cara=('de_casa' if g.corazones() >= 5 else P.estado(g.hab, g, d)),
                                   deseo=g.deseo, cumplido=g.cumplido,
                                   muebles=list(g.hab.muebles), papel=g.hab.papel, n=g.n_deseo,
                                   deseos_cumplidos=g.deseos_cumplidos, espera_hasta=g.espera_hasta)
                              for g in sorted(P.residentes, key=lambda g: g.id)])
        # ---------- fin de día: foto mensual ----------
        for P in (A, B):
            k = (P.nombre, mes)
            mensual[k]['ganado'] += P.ganado - P._g0   # tarro + propinas de deseo, de paso e instalarse
            P._g0 = P.ganado
            if not fin_de_mes:
                continue
            mensual[k]['habs'] = len(P.habs)
            mensual[k]['nivel'] = statistics.mean(h.nivel for h in P.habs) if P.habs else 0
            mensual[k]['residentes'] = len(P.residentes)
            mensual[k]['paso'] = P.de_paso_n
            mensual[k]['vecinos'] = P.vecinos
            mensual[k]['saldo'] = P.monedas + P.tarro
            mensual[k]['ojales'] = P.ojal + P.paquetes
            mensual[k]['catalogo'] = len(P.catalogo)
            mensual[k]['coleccion'] = len(P.coleccion)
            arco = [g for g in P.residentes if g.corazones() < 5]
            mensual[k]['encantados'] = (sum(1 for g in arco if P.estado(g.hab, g, d) == 'encantado')
                                        / len(arco)) if arco else 0
            mensual[k]['de_casa'] = len(P.residentes) - len(arco)
            mensual[k]['km_cordon'] = P.km_cordon
            mensual[k]['pendiente'] = P.utiles()
            mensual[k]['vacios'] = P.dias_vacios
            mensual[k]['ociosos'] = P.dias_ociosos
            mensual[k]['especies'] = len(mundo.especies_vistas)
            mensual[k]['ilustres'] = len(mundo.ilustres_llegados)
            mensual[k]['lazos'] = mundo.lazos
            mensual[k]['proyectos'] = len(mundo.proyectos_hechos)
            mensual[k]['meta_cerca'] = P.dias_meta_cerca / max(P.dias_meta_total, 1)
    return A, B, mundo, mensual


# =====================================================================================
# Informes
# =====================================================================================
RESULTADOS = {}
ESCENARIOS = [('flojo', 'flojo'), ('normal', 'normal'), ('animado', 'animado'), ('animado', 'flojo')]
MESES = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic', 'ene+']


def media(xs):
    return statistics.mean(xs) if xs else 0


def pct(a, b):
    return 100 * a / b if b else 0


def resumen(semillas, solo_v1):
    print('=' * 100)
    print(f'SIMULACIÓN v3 · 12 meses desde el 6-1-2027 · {semillas} semillas por escenario · '
          f'{"SOLO CONTENIDO v1 + v1.1" if solo_v1 else "con actualizaciones de temporada"} · '
          f'política de gasto {C.POLITICA}')
    print('=' * 100)
    for pa, pb in ESCENARIOS:
        res = [simular(pa, pb, s, solo_v1) for s in range(1, semillas + 1)]
        RESULTADOS[(pa, pb)] = res
        quien = ['Mei'] if pa == pb else ['Mei', 'Cristina']
        for nom in quien:
            perfil = pa if nom == 'Mei' else pb
            titulo = f'{pa}+{pb}' if pa != pb else pa
            print(f'\n### Escenario {titulo} · posada de {nom} ({perfil})')
            print('mes  | km mes | km cord | hab | niv | resid | paso | vecin | ganado | gastado |  saldo | encant | útil | vacíos | ociosos')
            for mes in range(13):
                m = lambda c: media([r[3][(nom, mes)][c] for r in res])
                if mes == 12 and m('habs') == 0:
                    continue
                print(f'{MESES[mes]:4} | {m("km"):6.1f} | {m("km_cordon"):7.1f} | {m("habs"):3.1f} | {m("nivel"):3.1f} | '
                      f'{m("residentes"):5.1f} | {m("paso"):4.1f} | {m("vecinos"):5.1f} | {m("ganado"):6.0f} | '
                      f'{m("gastado"):7.0f} | {m("saldo"):6.0f} | {m("encantados") * 100:5.0f}% | {m("pendiente"):4.1f} | '
                      f'{m("vacios"):6.1f} | {m("ociosos"):7.1f}')
            P = lambda r: r[0] if nom == 'Mei' else r[1]
            # cuándo se abre cada habitación (mediana del día)
            dias_hab = defaultdict(list)
            for r in res:
                for d, t in P(r).eventos:
                    if t.startswith('abre la habitación'):
                        dias_hab[int(t.split()[3])].append(d)
            txt = []
            for n in range(1, C.HABITACIONES_MAX + 1):
                ds = dias_hab.get(n, [])
                if len(ds) >= semillas / 2:
                    txt.append(f'H{n}: día {int(statistics.median(ds))}')
                else:
                    txt.append(f'H{n}: {100 * len(ds) // semillas}% la abre')
            print('Habitaciones (mediana): ' + ' · '.join(txt))
            # tiempo de compra
            demoras = defaultdict(list)
            for r in res:
                p = P(r)
                for item, dd in p.desbloqueo_dia.items():
                    if '@' in item:
                        continue
                    cat = 'ropa' if item.startswith('ropa:') else 'exterior' if item.startswith('ext:') else 'mueble'
                    if item in p.compra_dia or (cat == 'mueble' and item in p.coleccion):
                        demoras[cat].append(p.compra_dia.get(item, dd) - dd)
            print('Días desde que se desbloquea hasta que se compra (mediana, sin teñidos): ' +
                  ' · '.join(f'{k} {statistics.median(v):.0f}' for k, v in sorted(demoras.items()) if v))
            gast = Counter()
            for r in res:
                gast.update(P(r).gastado)
            tot = sum(gast.values()) or 1
            print('Reparto del gasto: ' + ' · '.join(f'{k} {100 * v / tot:.0f}%' for k, v in gast.most_common()))
            print(f'Deseos cumplidos/año: {media([P(r).deseos_ok for r in res]):.0f} '
                  f'(caprichos de casa: {media([P(r).caprichos for r in res]):.0f}) '
                  f'(con pieza de su estilo en abiertos: {media([P(r).deseos_estilo for r in res]):.0f} · '
                  f'con algo del almacén: {media([P(r).deseos_almacen for r in res]):.0f}) · '
                  f'rebose del tarro a la hucha: {media([P(r).perdido_tarro for r in res]):.0f} '
                  f'({100 * media([P(r).perdido_tarro / max(P(r).ganado + P(r).perdido_tarro, 1) for r in res]):.0f}%) · '
                  f'días abiertos: {media([P(r).dias_abiertos for r in res]):.0f}')
            ll = Counter()
            ap = Counter()
            for r in res:
                ll.update(P(r).llegadas)
                ap.update(P(r).aperturas_paso)
            print(f'Puerta: llegan {media([sum(v for (k, _), v in P(r).llegadas.items() if k == "total") for r in res]):.0f}/año · '
                  f'con cuarto en el acto {pct(ll[("cuarto", "ini")], ll[("total", "ini")]):.0f}% los primeros 60 días '
                  f'y {pct(ll[("cuarto", "resto")], ll[("total", "resto")]):.0f}% después · '
                  f'de paso {media([P(r).de_paso_n for r in res]):.1f}/año '
                  f'(deseo cumplido {pct(sum(P(r).de_paso_ok for r in res), max(sum(P(r).de_paso_n - P(r).de_paso_quedan for r in res), 1)):.0f}% · '
                  f'se quedan porque alguien estrena casita {media([P(r).de_paso_quedan for r in res]):.1f}) · '
                  f'aperturas con un de paso: {pct(ap[("con", "ini")], ap[("total", "ini")]):.0f}% / '
                  f'{pct(ap[("con", "resto")], ap[("total", "resto")]):.0f}% · '
                  f'con pieza de su estilo (30): {media([P(r).de_paso_estilo for r in res]):.1f} · '
                  f'llegan desde la otra posada (desbordamiento): {media([P(r).desbordados for r in res]):.1f} · '
                  f'Tula se despierta: {media([P(r).tula for r in res]):.1f} veces/año · '
                  f'en el {pct(sum(1 for r in res if P(r).tula), len(res)):.0f}% de las partidas')
            med_gap, max_gap = [], []
            for r in res:
                ds = sorted(P(r).novedades | {0, C.DIAS})
                gaps = [b - a for a, b in zip(ds, ds[1:])]
                med_gap.append(statistics.median(gaps))
                max_gap.append(max(gaps))
            obras = [x for r in res for x in P(r).espera_obra]
            print(f'Novedad (habitación, ojal, paquete, temporada, lazo, viajero, sello, evento o Tula): cada {statistics.median(med_gap):.0f} días '
                  f'de mediana · la espera más larga del año: {statistics.median(max_gap):.0f} días (peor partida: {max(max_gap)}) · '
                  f'obras: {statistics.median(obras) if obras else 0:.0f} días desde el permiso (o la v1.1) hasta pagarla · '
                  f'días abiertos con ≥{C.UMBRAL_SOBRA} monedas: '
                  f'{100 * media([P(r).dias_sobra / max(P(r).dias_abiertos, 1) for r in res]):.0f}%')
            # N3: los encantados se publican como rango (media y p25-p75 entre partidas)
            txt = []
            for mes, nm in ((0, 'ene'), (2, 'mar'), (5, 'jun'), (11, 'dic')):
                xs = sorted(100 * r[3][(nom, mes)]['encantados'] for r in res)
                q = statistics.quantiles(xs, n=4) if len(xs) >= 4 else [xs[0], 0, xs[-1]]
                txt.append(f'{nm} {media(xs):.0f}% ({q[0]:.0f}-{q[2]:.0f})')
            print('Encantados entre los huéspedes en su historia (media · p25-p75 entre partidas): ' + ' · '.join(txt))
        mund = [r[2] for r in res]
        n_esp = len(ESPECIES_INICIO) + len(ESPECIES_OJAL) + (1 if solo_v1 else len(ESPECIES_TEMPORADA))
        print(f'Compartido: especies comunes vistas {media([len(w.especies_vistas - {v[0] for v in ILUSTRES.values()}) for w in mund]):.1f}/{n_esp} · '
              f'ilustres {media([len(w.ilustres_llegados) for w in mund]):.1f}/{len(ILUSTRES)} · '
              f'lazos {media([w.lazos for w in mund]):.1f} · km juntas {media([w.km_juntas for w in mund]):.0f} · '
              f'proyectos {media([len(w.proyectos_hechos) for w in mund]):.1f}/{len(C.PROYECTOS)} · '
              f'casitas en el lazo {media([w.vecinos for w in mund]):.1f} '
              f'(encendidas con su pieza: {media([sum(p.casitas_encendidas for p in w.posadas) for w in mund]):.1f}) · '
              f'de paso que se van con su postal {media([w.se_van_con_postal for w in mund]):.1f} · '
              f'siguen viaje (recibidor ocupado) {media([w.siguen_viaje for w in mund]):.1f} · '
              f'ilustres que esperan en el sillón {media([len(w.esperas_sillon) + len(w.ilustre_pendiente) for w in mund]):.1f} '
              f'(días de espera, mediana: {statistics.median([x for w in mund for x in w.esperas_sillon] or [0]):.0f}; '
              f'siguen en él a final de año: {media([len(w.ilustre_pendiente) for w in mund]):.1f})')
        tmp = Counter()
        for w in mund:
            for t, i in w.temporada_idx.items():
                tmp[t] += i
        print('Caminos de temporada (premios de 6): ' + ' · '.join(f'{t} {tmp[t] / len(mund):.1f}' for t in ('invierno', 'primavera', 'verano', 'otono', 'navidad')))


def fila_sensibilidad(res, nom='Mei'):
    P = lambda r: r[0] if nom == 'Mei' else r[1]
    ganado = media([sum(r[3][(nom, m)]['ganado'] for m in range(12)) for r in res])
    enc = lambda mes: media([100 * r[3][(nom, mes)]['encantados'] for r in res])
    return dict(ganado=ganado, deseos=media([P(r).deseos_ok for r in res]),
                caprichos=media([P(r).caprichos for r in res]), casitas=media([P(r).vecinos for r in res]),
                postal=media([r[2].se_van_con_postal for r in res]), mar=enc(2), jun=enc(5),
                saldo=media([r[3][(nom, 11)]['saldo'] for r in res]))


def sensibilidad(semillas, solo_v1):
    """S14: la variable que más mueve la economía es cuántas mudanzas acepta la jugadora.
    Se compara la jugadora simulada (acepta 3 de cada 4) con una que se encariña (1 de cada 5),
    con y sin los caprichos de casa (N2)."""
    print('\n' + '=' * 100)
    print(f'SENSIBILIDAD (S14) · jugadora que se encariña: acepta {C.PROB_ACEPTAR_ENCARINADA:.0%} de las mudanzas '
          f'(la simulada, {C.PROB_ACEPTAR_MUDANZA:.0%}) · {semillas} semillas')
    print('=' * 100)
    print('pareja   | acepta | caprichos | ganado/año | saldo dic | deseos (caprichos) | encant mar/jun | casitas | se van con postal')
    p0, c0 = C.PROB_ACEPTAR_MUDANZA, C.CAPRICHO_DESDE
    for perfil in ('normal', 'animado'):
        filas = []
        if (perfil, perfil) in RESULTADOS:
            filas.append((p0, 'sí', RESULTADOS[(perfil, perfil)]))
        for p, cap in ((C.PROB_ACEPTAR_ENCARINADA, 'sí'), (C.PROB_ACEPTAR_ENCARINADA, 'no')):
            C.PROB_ACEPTAR_MUDANZA = p
            C.CAPRICHO_DESDE = c0 if cap == 'sí' else 10 ** 6
            filas.append((p, cap, [simular(perfil, perfil, s, solo_v1) for s in range(1, semillas + 1)]))
            C.PROB_ACEPTAR_MUDANZA, C.CAPRICHO_DESDE = p0, c0
        for p, cap, res in filas:
            f = fila_sensibilidad(res)
            print(f'{perfil:8} | {p:5.0%}  | {cap:9} | {f["ganado"]:10.0f} | {f["saldo"]:9.0f} | '
                  f'{f["deseos"]:6.0f} ({f["caprichos"]:4.0f})      | {f["mar"]:5.0f}% / {f["jun"]:3.0f}% | '
                  f'{f["casitas"]:7.1f} | {f["postal"]:5.1f}')


def traza(perfil, semilla, dias, solo_v1):
    """Registro JSON de una partida: entradas (carreras, llegadas, deseos sorteados), decisiones
    de la jugadora (colocar, pagar, atender, mudanzas) y el estado al final de cada día. El motor
    en Kotlin reproduce las entradas y decisiones con un azar inyectado y debe dar el mismo estado."""
    global TRAZA
    TRAZA = []
    C.DIAS = dias
    simular(perfil, perfil, semilla, solo_v1)
    print(json.dumps(dict(version='simulacion v3', perfil=perfil, semilla=semilla, dias=dias,
                          config={k: v for k, v in vars(GameConfig).items()
                                  if k.isupper() and isinstance(v, (int, float, str, bool))},
                          eventos=TRAZA), ensure_ascii=False, indent=1, default=str))
    TRAZA = None


def detalle(perfil, semilla, solo_v1):
    A, B, mundo, _ = simular(perfil, perfil, semilla, solo_v1)
    print(f'Cronología · pareja {perfil} · semilla {semilla}')
    for P in (A, B):
        print(f'\n-- {P.nombre}: {P.km:.1f} km, {P.salidas} salidas, estilo favorito {P.estilo_fav}')
        for d, t in P.eventos:
            print(f'  {(C.INICIO + dt.timedelta(days=d)).strftime("%d-%m")}  {t}')
    print('\nProyectos:', [(n, (C.INICIO + dt.timedelta(days=d)).strftime('%d-%m')) for n, d in mundo.proyectos_hechos])


if __name__ == '__main__':
    ap = argparse.ArgumentParser()
    ap.add_argument('--semillas', type=int, default=30)
    ap.add_argument('--solo-v1', action='store_true')
    ap.add_argument('--detalle', choices=list(C.PERFILES))
    ap.add_argument('--semilla', type=int, default=1)
    ap.add_argument('--politica', choices=['normal', 'austera'], default='normal')
    ap.add_argument('--estres', action='store_true', help='las dos corren 60-70 km al mes (fuera del brief)')
    ap.add_argument('--encariñada', '--encariniada', dest='encariniada', action='store_true',
                    help='la jugadora acepta solo 1 de cada 5 mudanzas (S14)')
    ap.add_argument('--traza', choices=list(C.PERFILES), help='registro JSON para los tests de paridad')
    ap.add_argument('--dias', type=int, default=26, help='días de la traza (26 = la v1, hasta el 1 de febrero)')
    a = ap.parse_args()
    C.POLITICA = a.politica
    if a.encariniada:
        C.PROB_ACEPTAR_MUDANZA = C.PROB_ACEPTAR_ENCARINADA
    if a.estres:
        ESCENARIOS[:] = [('mucho', 'mucho')]
    if a.traza:
        traza(a.traza, a.semilla, a.dias, a.solo_v1)
    elif a.detalle:
        detalle(a.detalle, a.semilla, a.solo_v1)
    else:
        resumen(a.semillas, a.solo_v1)
        if not (a.estres or a.encariniada or a.solo_v1) and C.POLITICA == 'normal':
            sensibilidad(a.semillas, a.solo_v1)
