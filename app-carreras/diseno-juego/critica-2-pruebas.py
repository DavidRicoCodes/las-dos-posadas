#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Pruebas de la crítica 2 sobre simulacion.py v2 (lo importa y parchea en memoria; no lo modifica).

Uso (desde esta carpeta; en Windows: PYTHONIOENCODING=utf-8):
  python critica-2-pruebas.py azar        # ¿la simulación da lo mismo dos veces? (PYTHONHASHSEED)
  python critica-2-pruebas.py lista       # lista de espera: 3, 5 y desbordamiento directo
  python critica-2-pruebas.py umbral      # UMBRAL_ENCANTADO 10 frente a 11 y 12
  python critica-2-pruebas.py humana      # la jugadora dice «todavía no» más a menudo
  python critica-2-pruebas.py v1          # lo que se vive del 6 de enero al 1 de febrero
  python critica-2-pruebas.py caprichos   # los «de casa» siguen pidiendo cada 10 días (propina 10)
  python critica-2-pruebas.py todo        # unos 13 minutos

Resultados con PYTHONHASHSEED=0 y 20 semillas: ver critica-2.md, sección 1.
"""
import os
import statistics
import subprocess
import sys
from collections import Counter

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import simulacion as S  # noqa: E402

C = S.C
SEM = 20
modo = sys.argv[1] if len(sys.argv) > 1 else 'todo'


def med(xs):
    return statistics.mean(xs) if xs else 0.0


def correr(pa, pb, n=SEM):
    return [S.simular(pa, pb, s) for s in range(1, n + 1)]


def encant_mes(res, nom, mes):
    return med([r[3][(nom, mes)]['encantados'] for r in res]) * 100


def fila(res, nom='Mei'):
    P = lambda r: r[0] if nom == 'Mei' else r[1]
    ganado = med([sum(r[3][(nom, m)]['ganado'] for m in range(12)) for r in res])
    saldo = med([r[3][(nom, 11)]['saldo'] for r in res])
    casitas = med([P(r).vecinos for r in res])
    vuelven = med([P(r).vuelven for r in res])
    postal = med([r[2].se_van_con_postal for r in res])
    deseos = med([P(r).deseos_ok for r in res])
    return (f'ganado/año {ganado:6.0f} · saldo dic {saldo:4.0f} · encant mar/jun/dic '
            f'{encant_mes(res, nom, 2):3.0f}/{encant_mes(res, nom, 5):3.0f}/{encant_mes(res, nom, 11):3.0f} % · '
            f'casitas {casitas:4.1f} · vuelven de la lista {vuelven:3.1f} · se van con postal {postal:4.1f} · deseos {deseos:4.0f}')


# ---------------------------------------------------------------------------
if modo in ('azar', 'todo'):
    print('\n== azar: la misma orden con PYTHONHASHSEED distinto (escenario normal, salida estándar)')
    aqui = os.path.dirname(os.path.abspath(__file__))
    for hs in ('0', '1', '2'):
        env = dict(os.environ, PYTHONHASHSEED=hs, PYTHONIOENCODING='utf-8')
        out = subprocess.run([sys.executable, os.path.join(aqui, 'simulacion.py'), '--semillas', '10'],
                             capture_output=True, text=True, encoding='utf-8', env=env).stdout
        bloque = out.split('### Escenario normal')[1]
        jun = [l for l in bloque.splitlines() if l.startswith('jun')][0]
        dic = [l for l in bloque.splitlines() if l.startswith('dic')][0]
        print(f'  PYTHONHASHSEED={hs}\n    {jun}\n    {dic}')

# ---------------------------------------------------------------------------
if modo in ('lista', 'todo'):
    print('\n== lista de espera')
    orig_max = C.LISTA_ESPERA_MAX
    for n in (3, 5):
        C.LISTA_ESPERA_MAX = n
        for pa, pb in (('normal', 'normal'), ('animado', 'flojo')):
            res = correr(pa, pb)
            for nom in (['Mei'] if pa == pb else ['Mei', 'Cristina']):
                print(f'  lista {n} · {pa}+{pb} · {nom}: {fila(res, nom)}')
    C.LISTA_ESPERA_MAX = orig_max

    # ¿Cuántas veces, cuando llega alguien sin cuarto, la OTRA posada tiene un cuarto libre?
    orig_llega = S.Posada.llega
    cont = Counter()

    def llega_directo(self, g, dia, otra):
        if self.libres() > len(self.banco):
            return orig_llega(self, g, dia, otra)
        cont['sin_cuarto'] += 1
        if otra.libres() > len(otra.banco):
            cont['otra_tiene'] += 1
            otra.banco.append(g)          # «venía hacia aquí»: pasa la noche de paso y al día siguiente se muda
            otra.vuelven += 1
            return
        return orig_llega(self, g, dia, otra)

    S.Posada.llega = llega_directo
    for pa, pb in (('normal', 'normal'), ('animado', 'flojo'), ('flojo', 'flojo')):
        cont.clear()
        res = correr(pa, pb)
        print(f'  desbordamiento directo · {pa}+{pb}: llegadas sin cuarto {cont["sin_cuarto"] / SEM:5.1f}/año, '
              f'la otra tenía cuarto {cont["otra_tiene"] / SEM:4.1f}/año')
        for nom in (['Mei'] if pa == pb else ['Mei', 'Cristina']):
            print(f'     {nom}: {fila(res, nom)}')
    S.Posada.llega = orig_llega

# ---------------------------------------------------------------------------
if modo in ('umbral', 'todo'):
    print('\n== UMBRAL_ENCANTADO')
    orig = C.UMBRAL_ENCANTADO
    for u in (10, 11, 12):
        C.UMBRAL_ENCANTADO = u
        for pa, pb in (('flojo', 'flojo'), ('normal', 'normal'), ('animado', 'animado')):
            res = correr(pa, pb)
            print(f'  umbral {u} · {pa:7}: {fila(res)}')
    C.UMBRAL_ENCANTADO = orig

# ---------------------------------------------------------------------------
if modo in ('humana', 'todo'):
    print('\n== jugadora que se encariña: acepta la mudanza con probabilidad p')
    orig = C.PROB_ACEPTAR_MUDANZA
    for p in (0.75, 0.4, 0.15):
        C.PROB_ACEPTAR_MUDANZA = p
        for pa in ('normal', 'animado'):
            res = correr(pa, pa)
            print(f'  p={p:4} · {pa:7}: {fila(res)}')
    C.PROB_ACEPTAR_MUDANZA = orig

# ---------------------------------------------------------------------------
if modo in ('v1', 'todo'):
    print('\n== la v1: del 6 de enero al 31 de enero (26 días), lo que vive cada perfil')
    orig = C.DIAS
    C.DIAS = C.DIA_V11
    for pa in ('flojo', 'normal', 'animado'):
        res = correr(pa, pa, 30)
        A = [r[0] for r in res]
        sal = med([a.salidas for a in A])
        habs = med([len(a.habs) for a in A])
        paso = med([a.de_paso_n for a in A])
        deseos = med([a.deseos_ok for a in A])
        ab = med([a.dias_abiertos for a in A])
        ropa = med([len(a.ropa) for a in A])
        cero = sum(1 for a in A if a.salidas == 0)
        nov = med([len([d for d in a.novedades if d > 0]) for a in A])
        lista = med([r[2].se_van_con_postal + len(r[2].lista_espera) for r in res])
        km = med([a.km_cordon for a in A])
        print(f'  {pa:7}: salidas {sal:3.1f} (sin ninguna: {cero}/30) · km cordones {km:4.1f} · habitaciones {habs:3.1f} · '
              f'de paso {paso:3.1f} · a la lista o fuera {lista:3.1f} · deseos {deseos:4.1f} · ropa {ropa:3.1f} · '
              f'días con estreno {nov:3.1f} · días que abre {ab:4.1f}')
    C.DIAS = orig

# ---------------------------------------------------------------------------
if modo in ('caprichos', 'todo'):
    # Propuesta de la crítica 2: los «de casa» siguen pidiendo, más despacio («caprichos»):
    # un deseo cada CAPRICHO_ESPERA días, con propina CAPRICHO_PROPINA y sin amistad.
    # Se mide junto con la jugadora que se encariña (dice «todavía no» a menudo).
    import inspect
    import textwrap
    CAPRICHO_ESPERA, CAPRICHO_PROPINA = 10, 10
    src = textwrap.dedent(inspect.getsource(S.simular))
    viejo = "g.deseo = None          # los «de casa» ya no piden"
    assert viejo in src
    nuevo = ("if g.deseo is None and d >= max(g.espera_hasta, g.dia_5c + CAPRICHO_ESPERA):\n"
             "                        P.nuevo_deseo(g, d)")
    ns = dict(S.__dict__)
    ns['CAPRICHO_ESPERA'] = CAPRICHO_ESPERA
    exec(src.replace(viejo, nuevo), ns)
    sim_caprichos = ns['simular']
    orig_cumplir = S.Posada.cumplir_deseo

    def cumplir_capricho(self, g, dia, item, de_su_estilo):
        de_casa = g.corazones() >= 5
        antes = self.monedas
        orig_cumplir(self, g, dia, item, de_su_estilo)
        if de_casa:
            ajuste = CAPRICHO_PROPINA - (self.monedas - antes)
            self.monedas += ajuste
            self.ganado += ajuste
            g.espera_hasta = dia + CAPRICHO_ESPERA

    print(f'\n== caprichos de casa (cada {CAPRICHO_ESPERA} días, propina {CAPRICHO_PROPINA}) frente a «ya no piden»')
    orig_p = C.PROB_ACEPTAR_MUDANZA
    for p in (0.75, 0.15):
        C.PROB_ACEPTAR_MUDANZA = p
        for pa in ('normal', 'animado'):
            base_res = [S.simular(pa, pa, s) for s in range(1, SEM + 1)]
            S.Posada.cumplir_deseo = cumplir_capricho
            cap_res = [sim_caprichos(pa, pa, s) for s in range(1, SEM + 1)]
            S.Posada.cumplir_deseo = orig_cumplir
            print(f'  p={p:4} · {pa:7} · ya no piden : {fila(base_res)}')
            print(f'  p={p:4} · {pa:7} · caprichos   : {fila(cap_res)}')
    C.PROB_ACEPTAR_MUDANZA = orig_p
