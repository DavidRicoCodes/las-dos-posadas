"""Convierte diseno-juego/arte/lote-14/textos.md (las voces de Astra, revisadas) en Textos.kt.

Cada línea «- `clave` · texto» pasa a TEXTOS["clave"] = "texto". No lo edites a mano: cambia el .md
y vuelve a generarlo con:  python -I herramientas/textos_a_kotlin.py
"""
import re
import sys
from pathlib import Path

raiz = Path(__file__).resolve().parent.parent
md = raiz / "diseno-juego" / "arte" / "lote-14" / "textos.md"
salida = raiz / "app" / "src" / "main" / "java" / "posadas" / "app" / "ui" / "Textos.kt"
textos = {}
for linea in md.read_text(encoding="utf-8").splitlines():
    m = re.match(r"^- `([a-z0-9_]+)` · (.+)$", linea.strip())
    if m:
        if m.group(1) in textos:
            sys.exit(f"clave repetida: {m.group(1)}")
        textos[m.group(1)] = m.group(2).strip()

def kt(s):
    return s.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$")

lineas = [
    "package posadas.app.ui",
    "",
    "/*",
    " * GENERADO por herramientas/textos_a_kotlin.py desde diseno-juego/arte/lote-14/textos.md.",
    " * No lo edites a mano: cambia el .md y vuelve a generarlo.",
    " */",
    "",
    "/** Las voces de la posada: cartas, cierres, postales, deseos, bienvenidas, avisos y vacíos. */",
    "internal val TEXTOS: Map<String, String> = mapOf(",
] + [f'    "{k}" to "{kt(v)}",' for k, v in textos.items()] + [")", ""]
salida.write_text("\n".join(lineas), encoding="utf-8")
print(f"{len(textos)} textos -> {salida.relative_to(raiz)}")
