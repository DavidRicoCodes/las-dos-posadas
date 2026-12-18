"""
Pasa una capa del icono adaptable (SVG de 108 × 108 con un g «icono», como los del lote 31) a un
vector drawable de Android. Usa la misma lectura de trazos que svg_a_kotlin.py.

Uso (desde app-carreras):
    python -I herramientas/svg_a_vector.py diseno-juego/arte/lote-31/icono-frente.svg app/src/main/res/drawable/ic_launcher_frente.xml
"""
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from svg_a_kotlin import NS, trazos, num  # noqa: E402


def hexa(c):
    return "#" + c[4:] if c != "0" else None


def main(svg, salida):
    raiz = ET.parse(svg).getroot()
    grupo = next(e for e in raiz.iter() if e.tag == NS + "g" and e.get("id") == "icono")
    ancho = num(raiz.get("stroke-width") or 1)
    _, _, w, h = raiz.get("viewBox").split()
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           f"<!-- GENERADO por herramientas/svg_a_vector.py desde {Path(svg).as_posix().split('diseno-juego/')[-1]}. No lo edites a mano. -->",
           '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
           f'    android:width="{w}dp" android:height="{h}dp" android:viewportWidth="{w}" android:viewportHeight="{h}">']
    for t in trazos(grupo):
        if t["ops"]:
            raise SystemExit(f"{svg}: el icono no puede llevar transform")
        attrs = [f'android:pathData="{t["d"]}"']
        if hexa(t["relleno"]):
            attrs.append(f'android:fillColor="{hexa(t["relleno"])}"')
            if t["parImpar"]:
                attrs.append('android:fillType="evenOdd"')
        if hexa(t["linea"]):
            attrs += [f'android:strokeColor="{hexa(t["linea"])}"', f'android:strokeWidth="{ancho:g}"',
                      'android:strokeLineCap="round"', 'android:strokeLineJoin="round"']
        if t["alfa"] != 1:
            attrs.append(f'android:fillAlpha="{t["alfa"]:g}" android:strokeAlpha="{t["alfa"]:g}"')
        out.append("    <path " + "\n        ".join(attrs) + " />")
    out.append("</vector>")
    Path(salida).write_text("\n".join(out) + "\n", encoding="utf-8")
    print(f"{svg} -> {salida}")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
