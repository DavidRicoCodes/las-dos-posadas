#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Pruebas de la respuesta a la crítica 2, sobre simulacion.py v3 (lo importa sin modificarlo).

Uso (desde esta carpeta; en Windows conviene PYTHONIOENCODING=utf-8):
  python respuesta-2-pruebas.py azar       # la misma orden con PYTHONHASHSEED 0, 1 y 2: ¿salida idéntica?
  python respuesta-2-pruebas.py v1         # lo que se vive del 6 al 31 de enero (la v1 sola), 30 partidas
  python respuesta-2-pruebas.py caprichos  # ajuste de los caprichos de casa con una jugadora que se encariña
"""
import os
import statistics
import subprocess
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import simulacion as S  # noqa: E402

C = S.C
modo = sys.argv[1] if len(sys.argv) > 1 else 'v1'
med = lambda xs: statistics.mean(xs) if xs else 0.0

if modo == 'azar':
    aqui = os.path.dirname(os.path.abspath(__file__))
    salidas = []
    for hs in ('0', '1', '2'):
        env = dict(os.environ, PYTHONHASHSEED=hs, PYTHONIOENCODING='utf-8')
        salidas.append(subprocess.run([sys.executable, os.path.join(aqui, 'simulacion.py'), '--semillas', '5'],
                                      capture_output=True, text=True, encoding='utf-8', env=env).stdout)
    print('Salidas idénticas con PYTHONHASHSEED 0, 1 y 2:', salidas[0] == salidas[1] == salidas[2],
          f'({len(salidas[0].splitlines())} líneas)')

elif modo == 'v1':
    C.DIAS = C.DIA_V11
    print('Del 6 al 31 de enero (26 días, solo la v1), 30 partidas por perfil, posada de Mei:')
    for pa in ('flojo', 'normal', 'animado'):
        res = [S.simular(pa, pa, s) for s in range(1, 31)]
        A = [r[0] for r in res]
        cero = sum(1 for a in A if a.salidas == 0)
        nov = med([len([d for d in a.novedades if d > 0]) for a in A])
        print(f'  {pa:7}: salidas {med([a.salidas for a in A]):3.1f} (ninguna en {cero}/30) · '
              f'habitaciones {med([len(a.habs) for a in A]):3.1f} · huéspedes {med([len(a.residentes) for a in A]):3.1f} · '
              f'de paso {med([a.de_paso_n for a in A]):3.1f} (se van con postal {med([r[2].se_van_con_postal for r in res]):3.1f} '
              f'entre las dos) · deseos {med([a.deseos_ok for a in A]):4.1f} · monedas a 31-ene {med([a.monedas for a in A]):4.0f} · '
              f'ropa {med([len(a.ropa) for a in A]):3.1f} · días con estreno {nov:3.1f}')

elif modo == 'caprichos':
    print('Pareja normal, 20 partidas: ingresos/año, deseos (caprichos) y encantados en junio de Mei')
    p0, e0, pr0 = C.PROB_ACEPTAR_MUDANZA, C.CAPRICHO_ESPERA, C.CAPRICHO_PROPINA
    for p in (0.75, 0.2):
        for espera, propina in ((10, 10), (14, 10), (10, 15)):
            C.PROB_ACEPTAR_MUDANZA, C.CAPRICHO_ESPERA, C.CAPRICHO_PROPINA = p, espera, propina
            res = [S.simular('normal', 'normal', s) for s in range(1, 21)]
            f = S.fila_sensibilidad(res)
            print(f'  acepta {p:4.0%} · capricho cada {espera} d, propina {propina}: ganado {f["ganado"]:6.0f} · '
                  f'deseos {f["deseos"]:4.0f} ({f["caprichos"]:3.0f}) · encant jun {f["jun"]:3.0f}% · saldo dic {f["saldo"]:4.0f}')
    C.PROB_ACEPTAR_MUDANZA, C.CAPRICHO_ESPERA, C.CAPRICHO_PROPINA = p0, e0, pr0
