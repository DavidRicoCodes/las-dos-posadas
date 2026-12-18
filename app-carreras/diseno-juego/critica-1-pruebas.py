#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Pruebas de la crítica 1 sobre simulacion.py (no lo modifica: lo importa y parchea en memoria).

Uso (desde esta carpeta; en Windows conviene PYTHONIOENCODING=utf-8):
  python critica-1-pruebas.py primer_dia    # estado tras el día 1 y el día 7, y primeras salidas < 3 km
  python critica-1-pruebas.py huecos        # vueltas tras >=10 días sin salir y días de lazo por perfil
  python critica-1-pruebas.py mes_cero      # pareja normal sin correr del 5 de febrero al 7 de marzo + cuándo llega Tula
  python critica-1-pruebas.py asimetrica    # una corre ~40 km al mes y la otra ~3
  python critica-1-pruebas.py mucho         # las dos corren 60-70 km al mes (añade --solo-v1 para sin actualizaciones)
  python critica-1-pruebas.py sin_regalo    # «mucho» y «normal» sin las 60 monedas por echar raíces
  python critica-1-pruebas.py banco         # % de aperturas con alguien esperando sin cuarto (base)
  python critica-1-pruebas.py banco_var     # lo mismo con H2 a la 1.ª salida, H3 a 6 km y H4 a 14 km
  python critica-1-pruebas.py deseo3        # con la regla del GDD: +3 mientras el objeto del deseo siga en el cuarto
  python critica-1-pruebas.py graduacion    # variante descartada: de casa se muda sola al barrio (la posada se vacía)
"""
import os
import statistics
import sys
from collections import defaultdict

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import simulacion as S  # noqa: E402

C = S.C
modo = sys.argv[1] if len(sys.argv) > 1 else 'primer_dia'
solo_v1 = '--solo-v1' in sys.argv
orig_gen = S.generar_salidas


def resumen(escenarios, semillas):
    S.ESCENARIOS = escenarios
    S.resumen(semillas, solo_v1)


def contar_banco(variante):
    if variante:
        nuevo = []
        for km, t, d in C.OJALES:
            if t == 'hab' and d == 2:
                km = 1
            elif t == 'hab' and d == 3:
                km = 6
            elif t == 'hab' and d == 4:
                km = 14
            elif t == 'pagina' and km == 14:
                km = 10
            nuevo.append((km, t, d))
        C.OJALES = sorted(nuevo, key=lambda x: x[0])
    orig_abrir = S.Posada.abrir_app
    stats = {}

    def abrir(self, dia, otra):
        orig_abrir(self, dia, otra)
        s = stats.setdefault((self.perfil, 'primeros 60 días' if dia < 60 else 'resto del año'), [0, 0])
        s[1] += 1
        if self.banco:
            s[0] += 1
    S.Posada.abrir_app = abrir
    for perf in ('flojo', 'normal', 'animado'):
        for sd in range(1, 21):
            S.simular(perf, perf, sd)
    for k, (a, b) in sorted(stats.items()):
        print(k, f'aperturas con alguien esperando sin cuarto: {100 * a / b:.0f}%')


if modo == 'primer_dia':
    for perf, off in (('normal', 3), ('flojo', 4)):
        dias, cortas = [], 0
        for s in range(1, 201):
            sal = orig_gen(perf, S.random.Random(s * 13 + off))
            if not sal:
                continue
            d0 = min(sal)
            dias.append(d0)
            cortas += sal[d0][0][0] < 3.0
        print(f'{perf}: primera salida el día {statistics.median(dias)} (mediana) · '
              f'primera salida de menos de 3 km (no abre la H2): {cortas}/{len(dias)}')
    for dias in (1, 7):
        C.DIAS = dias
        res = [S.simular('normal', 'normal', s) for s in range(1, 31)]
        print(f'--- Tras {dias} día(s), pareja normal (30 partidas)')
        for idx, nom in ((0, 'Mei'), (1, 'Cristina')):
            P = [r[idx] for r in res]
            print(f'{nom}: habitaciones {statistics.mean(len(p.habs) for p in P):.1f} · '
                  f'monedas {statistics.mean(p.monedas for p in P):.0f} · '
                  f'residentes {statistics.mean(len(p.residentes) for p in P):.1f} · '
                  f'esperando en el banco {sum(1 for p in P if p.banco)}/30 partidas')

elif modo == 'huecos':
    for perfil in ('flojo', 'normal', 'animado'):
        n, prim, lazos = [], [], []
        for s in range(1, 201):
            a = orig_gen(perfil, S.random.Random(s * 13 + 3))
            b = orig_gen(perfil, S.random.Random(s * 13 + 4))
            ds = sorted(a)
            v = [y for x, y in zip(ds, ds[1:]) if y - x >= C.DIAS_CALMA_TULA]
            n.append(len(v))
            prim.append(v[0] if v else 999)
            lazos.append(len(set(a) & set(b)))
        print(f'{perfil}: vueltas tras >={C.DIAS_CALMA_TULA} días sin salir al año {statistics.median(n)} · '
              f'la primera, día {statistics.median(prim)} · días de lazo al año {statistics.median(lazos)}')

elif modo == 'mes_cero':
    def gen(perfil, rng):
        s = orig_gen(perfil, rng)
        return defaultdict(list, {d: v for d, v in s.items() if not (30 <= d < 61)})
    S.generar_salidas = gen
    resumen([('normal', 'normal')], 20)
    tula = []
    for s in range(1, 21):
        A, B, _, _ = S.simular('normal', 'normal', s)
        tula += [d for P in (A, B) for d, t in P.eventos if 'tula' in t]
    print('Día en que llega Tula (el parón es del 30 al 60):', sorted(tula))

elif modo == 'asimetrica':
    C.PERFILES['cuarenta'] = dict(salidas=8.0, km=(4.0, 6.0), abrir=0.85, noche=0.25, lenta=0.05)
    C.PERFILES['tres'] = dict(salidas=1.2, km=(2.0, 3.0), abrir=0.40, noche=0.25, lenta=0.30)
    C.MES_EN_BLANCO.update(cuarenta=0.0, tres=0.0)
    resumen([('cuarenta', 'tres')], 20)

elif modo in ('mucho', 'sin_regalo'):
    C.PERFILES['mucho'] = dict(salidas=12.0, km=(4.0, 7.0), abrir=0.9, noche=0.25, lenta=0.05)
    C.MES_EN_BLANCO['mucho'] = 0.0
    if modo == 'sin_regalo':
        C.REGALO_5_CORAZONES = 0
        resumen([('mucho', 'mucho'), ('normal', 'normal')], 10)
    else:
        resumen([('mucho', 'mucho')], 15)

elif modo == 'banco':
    contar_banco(False)

elif modo == 'banco_var':
    contar_banco(True)

elif modo == 'deseo3':
    orig_cumplir, orig_puntos = S.Posada.cumplir_deseo, S.Posada.puntos

    def cumplir(self, g, dia):
        g.ultimo = g.deseo
        orig_cumplir(self, g, dia)

    def puntos(self, hab, g, muebles=None, deseo=True):
        p = orig_puntos(self, hab, g, muebles, deseo)
        s = {S.base(m) for m in (hab.muebles if muebles is None else muebles)}
        if deseo and not g.deseo and getattr(g, 'ultimo', None) in s:
            p += 3
        return p
    S.Posada.cumplir_deseo, S.Posada.puntos = cumplir, puntos
    resumen([('normal', 'normal'), ('flojo', 'flojo')], 15)

elif modo == 'graduacion':
    orig_abrir = S.Posada.abrir_app

    def abrir(self, dia, otra):
        for g in list(self.residentes):
            if g.corazones() >= 5:
                self.echar_raices(g, dia)
        orig_abrir(self, dia, otra)
    S.Posada.abrir_app = abrir
    resumen([('normal', 'normal'), ('flojo', 'flojo')], 15)
