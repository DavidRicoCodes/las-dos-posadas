#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Pruebas de la respuesta a la crítica 1, sobre simulacion.py v2 (lo importa sin modificarlo).
Repite con el diseño nuevo las pruebas de la crítica que no están en la salida estándar.

Uso (desde esta carpeta; en Windows conviene PYTHONIOENCODING=utf-8):
  python respuesta-1-pruebas.py primer_dia   # la 1.ª semana: habitaciones, monedas, de paso, deseos
  python respuesta-1-pruebas.py mes_cero     # pareja normal sin correr del 5 de febrero al 7 de marzo: ¿despierta Tula?
  python respuesta-1-pruebas.py asimetrica   # una corre ~40 km al mes y la otra ~3
"""
import io
import contextlib
import os
import statistics
import sys
from collections import defaultdict

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import simulacion as S  # noqa: E402

C = S.C
modo = sys.argv[1] if len(sys.argv) > 1 else 'primer_dia'
orig_gen = S.generar_salidas


def resumen(escenarios, semillas, filtro=None):
    S.ESCENARIOS[:] = escenarios
    buf = io.StringIO()
    with contextlib.redirect_stdout(buf):
        S.resumen(semillas, False)
    for linea in buf.getvalue().splitlines():
        if filtro is None or linea.startswith(filtro) or linea[:3] in ('ene', 'feb', 'mar', 'abr', 'jun', 'dic'):
            print(linea)


if modo == 'primer_dia':
    for dias in (1, 7, 14):
        C.DIAS = dias
        res = [S.simular('normal', 'normal', s) for s in range(1, 31)]
        print(f'--- Tras {dias} día(s), pareja normal (30 partidas)')
        for idx, nom in ((0, 'Mei'), (1, 'Cristina')):
            P = [r[idx] for r in res]
            print(f'{nom}: habitaciones {statistics.mean(len(p.habs) for p in P):.1f} · '
                  f'residentes {statistics.mean(len(p.residentes) for p in P):.1f} · '
                  f'monedas {statistics.mean(p.monedas for p in P):.0f} · '
                  f'deseos cumplidos {statistics.mean(p.deseos_ok for p in P):.1f} · '
                  f'huéspedes de paso {statistics.mean(p.de_paso_n for p in P):.1f} · '
                  f'partidas con alguien en el banco o el recibidor: {sum(1 for p in P if p.banco or p.de_paso)}/30')

elif modo == 'mes_cero':
    def gen(perfil, rng):
        s = orig_gen(perfil, rng)
        return defaultdict(list, {d: v for d, v in s.items() if not (30 <= d < 61)})
    S.generar_salidas = gen
    resumen([('normal', 'normal')], 20, ('Habitaciones', 'Puerta', 'Novedad'))
    desp = []
    for s in range(1, 21):
        A, B, _, _ = S.simular('normal', 'normal', s)
        desp += [d for P in (A, B) for d, t in P.eventos if t.startswith('Tula') and 61 <= d <= 75]
    print(f'Vueltas tras el parón (40 en 20 partidas) con escena de Tula: {len(desp)}/40 · días: {sorted(desp)}')

elif modo == 'asimetrica':
    C.PERFILES['cuarenta'] = dict(salidas=8.0, km=(4.0, 6.0), abrir=0.85, noche=0.25, lenta=0.05)
    C.PERFILES['tres'] = dict(salidas=1.2, km=(2.0, 3.0), abrir=0.40, noche=0.25, lenta=0.30)
    C.MES_EN_BLANCO.update(cuarenta=0.0, tres=0.0)
    resumen([('cuarenta', 'tres')], 20, ('###', 'Habitaciones', 'Puerta', 'Novedad', 'Compartido'))
