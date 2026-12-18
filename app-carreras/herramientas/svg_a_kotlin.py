"""
Pasa el arte en SVG (el que dibuja el asistente de arte) a datos de Kotlin para el Canvas de Compose.

No mete imágenes en la app: cada trazo del SVG se queda como su `d` (los rect y las elipses se pasan a
`d`), con su relleno, su línea, su opacidad y su desplazamiento. En la app se leen con PathParser y se
pintan con el grosor de línea que toque (de cerca o de lejos), así que la línea sigue siendo línea.

Uso (desde app-carreras):
    python -I herramientas/svg_a_kotlin.py diseno-juego app/src/main/java/posadas/app/ui/arte/ArteCuarto.kt

Qué se pasa y con qué nombre está en ENCARGO, abajo. Solo entiende lo que usa el contrato de arte:
path, rect (con rx), ellipse, g (id, opacity, transform translate/rotate, clip-path) y pattern.
"""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

NS = "{http://www.w3.org/2000/svg}"

# (constante de Kotlin, archivo, "pattern" o "g", id, trozo [desde, hasta) de los trazos del grupo)
ENCARGO = [
    ("MOTIVO_FLORES", "amueblado.svg", "pattern", "flores", None),
    ("MOTIVO_TABLAS", "amueblado.svg", "pattern", "tablas", None),
    ("MOTIVO_RAYAS", "rayas.svg", "pattern", "rayas", None),
    ("MOTIVO_VICHY", "vichy.svg", "pattern", "vichy", None),
    ("MOTIVO_HIDRAULICA", "hidraulica.svg", "pattern", "hidraulica", None),
    ("MOTIVO_ESPARTO", "esparto.svg", "pattern", "esparto", None),
    ("LUZ_MANANA", "escena-manana.svg", "g", "luz-ventana", None),
    ("LUZ_TARDE", "escena-tarde.svg", "g", "luz-ventana", None),
    ("PINAR_MANANA", "ventana-manana.svg", "g", "pinar", None),
    ("PINAR_TARDE", "ventana-tarde.svg", "g", "pinar", None),
    ("PINAR_NOCHE", "ventana-noche.svg", "g", "pinar", None),
    ("MESILLA", "amueblado.svg", "g", "mesilla", None),
    ("CAMA_ATRAS", "amueblado.svg", "g", "cama", (0, 4)),
    ("COLCHA_RETALES", "amueblado.svg", "g", "cama", (4, 10)),
    ("CAMA_DELANTE", "amueblado.svg", "g", "cama", (10, 11)),
    ("CUADRO_TULIPAN", "amueblado.svg", "g", "cuadros", (0, 5)),
    ("CUADRO_SETA", "amueblado.svg", "g", "cuadros", (5, None)),
    ("MACETA", "amueblado.svg", "g", "maceta", None),
    ("FAROLILLO", "amueblado.svg", "g", "farolillo", (1, None)),  # sin el cordón: lo pone el techo
    ("ALFOMBRA_FLECOS", "amueblado.svg", "g", "alfombra", None),
]


def num(s):
    return float(s) if s not in (None, "") else 0.0


def f(x):
    """Un número corto para el `d`."""
    t = f"{x:.2f}".rstrip("0").rstrip(".")
    return "0" if t in ("-0", "") else t


def rect_d(e):
    x, y, w, h, rx = (num(e.get(k)) for k in ("x", "y", "width", "height", "rx"))
    if rx <= 0:
        return f"M{f(x)} {f(y)}H{f(x + w)}V{f(y + h)}H{f(x)}Z"
    r = min(rx, w / 2, h / 2)
    return (f"M{f(x + r)} {f(y)}H{f(x + w - r)}A{f(r)} {f(r)} 0 0 1 {f(x + w)} {f(y + r)}"
            f"V{f(y + h - r)}A{f(r)} {f(r)} 0 0 1 {f(x + w - r)} {f(y + h)}"
            f"H{f(x + r)}A{f(r)} {f(r)} 0 0 1 {f(x)} {f(y + h - r)}"
            f"V{f(y + r)}A{f(r)} {f(r)} 0 0 1 {f(x + r)} {f(y)}Z")


def elipse_d(e):
    cx, cy, rx, ry = (num(e.get(k)) for k in ("cx", "cy", "rx", "ry"))
    return (f"M{f(cx - rx)} {f(cy)}A{f(rx)} {f(ry)} 0 1 0 {f(cx + rx)} {f(cy)}"
            f"A{f(rx)} {f(ry)} 0 1 0 {f(cx - rx)} {f(cy)}Z")


def color(v):
    if not v or v == "none" or v.startswith("url("):
        return "0"
    v = v.strip().lstrip("#")
    if len(v) == 3:
        v = "".join(c * 2 for c in v)
    return f"0xFF{v.upper()}"


def transformada(t, ops):
    """Las transformaciones de un grupo, añadidas en orden a las de fuera (translate y rotate)."""
    ops = list(ops)
    for op, args in re.findall(r"(translate|rotate)\(([^)]*)\)", t or ""):
        a = [float(x) for x in re.split(r"[ ,]+", args.strip()) if x]
        if op == "translate":
            ops.append(("t", a[0], a[1] if len(a) > 1 else 0.0))
        elif len(a) == 3:  # rotate(a cx cy) = translate(cx cy) rotate(a) translate(-cx -cy)
            ops += [("t", a[1], a[2]), ("r", a[0]), ("t", -a[1], -a[2])]
        else:
            ops.append(("r", a[0]))
    return ops


def trazos(nodo, alfa=1.0, ops=()):
    """Los trazos de [nodo], aplanados, en orden de pintado."""
    out = []
    for e in nodo:
        tag = e.tag.replace(NS, "")
        if tag == "g":
            a = alfa * num(e.get("opacity") or 1)
            out += trazos(e, a, transformada(e.get("transform"), ops))
            continue
        if tag == "path":
            d = e.get("d")
        elif tag == "rect":
            d = rect_d(e)
        elif tag == "ellipse":
            d = elipse_d(e)
        else:
            continue
        out.append(dict(d=" ".join(d.split()), relleno=color(e.get("fill")), linea=color(e.get("stroke")),
                        alfa=alfa * num(e.get("opacity") or 1), ops=transformada(e.get("transform"), ops),
                        parImpar=e.get("fill-rule") == "evenodd", raya=e.get("stroke-dasharray") is not None))
    return out


def kotlin_trazo(t):
    extra = []
    if t["linea"] != "0": extra.append(f"linea = {t['linea']}")
    if t["alfa"] != 1: extra.append(f"alfa = {f(t['alfa'])}f")
    if t["ops"]:
        cifras = []
        for o in t["ops"]:
            cifras += ["0f", f"{f(o[1])}f", f"{f(o[2])}f"] if o[0] == "t" else ["1f", f"{f(o[1])}f", "0f"]
        extra.append("mueve = floatArrayOf(" + ", ".join(cifras) + ")")
    if t["parImpar"]: extra.append("parImpar = true")
    if t["raya"]: extra.append("discontinua = true")
    return f'        T("{t["d"]}", {t["relleno"]}' + "".join(", " + x for x in extra) + "),"


# Lo del lote 0 que ya tiene pieza o capa en el catálogo: id del juego -> constante.
MOTIVOS_LOTE0 = {"piso_tarima": "MOTIVO_TABLAS", "papel_marinero": "MOTIVO_RAYAS", "papel_vichy": "MOTIVO_VICHY",
                 "piso_hidraulica": "MOTIVO_HIDRAULICA", "piso_esparto": "MOTIVO_ESPARTO"}
VISTAS_LOTE0 = {"vista_pinar": ["PINAR_MANANA", "PINAR_TARDE", "PINAR_NOCHE"]}
PIEZAS_LOTE0 = {"farolillo_papel": "FAROLILLO", "maceta": "MACETA", "cuadro_flores": "CUADRO_TULIPAN",
                "alfombra_oriente": "ALFOMBRA_FLECOS", "colcha_retales": "COLCHA_RETALES", "cuadro_seta": "CUADRO_SETA"}
HORAS = ["manana", "tarde", "noche"]


def dibujo_kotlin(nombre, nodo, tipo, trozo=None):
    ts = trazos(nodo)
    if trozo:
        ts = ts[trozo[0]:trozo[1]]
    cuerpo = ["    listOf("] + [kotlin_trazo(t) for t in ts] + ["    )"]
    if tipo == "pattern":
        w, h = num(nodo.get("width")), num(nodo.get("height"))
        return [f"internal val {nombre} by lazy {{ Motivo({f(w)}f, {f(h)}f, Dibujo("] + cuerpo + [")) }", ""]
    # «by lazy»: cada dibujo en su propia función (un solo inicializador estático pasa del límite de la JVM).
    return [f"internal val {nombre} by lazy {{ Dibujo("] + cuerpo + [") }", ""]


def main(diseno, salida):
    """[diseno] es app-carreras/diseno-juego: lee cuarto-pinar/ (lote 0, con ENCARGO) y arte/lote-NN/ enteros."""
    diseno = Path(diseno)
    lineas = [
        "package posadas.app.ui.arte",
        "",
        "/*",
        " * GENERADO por herramientas/svg_a_kotlin.py desde diseno-juego/cuarto-pinar/ y diseno-juego/arte/lote-NN/",
        " * (arte del asistente de arte, revisado). No lo edites a mano: cambia el SVG y vuelve a generarlo.",
        " * Unidades del cuarto: 360 × 280. Un lote posterior sustituye la pieza de uno anterior.",
        " */",
        "",
    ]
    for nombre, archivo, tipo, ident, trozo in ENCARGO:
        raiz = ET.parse(diseno / "cuarto-pinar" / archivo).getroot()
        nodo = next((e for e in raiz.iter() if e.get("id") == ident and e.tag == NS + tipo), None)
        if nodo is None:
            raise SystemExit(f"{archivo}: no hay {tipo} con id «{ident}»")
        lineas += dibujo_kotlin(nombre, nodo, tipo, trozo)
    motivos, vistas, piezas = dict(MOTIVOS_LOTE0), {k: list(v) for k, v in VISTAS_LOTE0.items()}, dict(PIEZAS_LOTE0)
    n = len(ENCARGO)
    jardin = {}
    # Solo los lotes revisados (herramientas/lotes-integrados.txt): Astra puede estar escribiendo en los demás.
    lista = Path(__file__).with_name("lotes-integrados.txt")
    integrados = [l.strip() for l in lista.read_text(encoding="utf-8").splitlines() if l.strip() and not l.startswith("#")]
    bota, personajes, caras, figuras, ropa, iconos, mundo, accesorios, asomados = {}, {}, {}, {}, {}, {}, {}, {}, {}
    for nombre_lote in integrados:
        lote = diseno / "arte" / nombre_lote
        if not lote.is_dir():
            raise SystemExit(f"{nombre_lote}: no existe")
        pre = "L" + lote.name[-2:] + "_"
        for svg in sorted(lote.glob("*.svg")):
            try:
                raiz = ET.parse(svg).getroot()
            except ET.ParseError as err:
                print(f"aviso: {svg.name} no se puede leer ({err}): no entra"); continue
            nombre = pre + svg.stem.upper().replace("-", "_")
            caja = raiz.get("viewBox", "").split()
            grupo = {e.get("id"): e for e in raiz.iter() if e.tag == NS + "g" and e.get("id")}
            if "icono" in grupo and len(caja) == 4:
                # Lote 10: iconos, pegatinas, sellos, postales y papel de carta, con su lienzo.
                lineas += dibujo_kotlin(nombre, grupo["icono"], "g"); iconos[svg.stem] = f"Lienzo({nombre}, {caja[2]}f, {caja[3]}f)"; n += 1; continue
            if lote.name == "lote-32" and len(caja) == 4 and "f1" in grupo:
                # Lote 32: el guion de la mudanza (f1-f4, 360 x 280) y Tula en el lazo (f1-f2, 244 x 72).
                base = "mudanza" if svg.stem == "guion-mudanza" else svg.stem
                for k in sorted(x for x in grupo if x.startswith("f")):
                    lineas += dibujo_kotlin(f"{nombre}_{k.upper()}", grupo[k], "g"); mundo[f"{base}-{k}"] = f"Lienzo({nombre}_{k.upper()}, {caja[2]}f, {caja[3]}f)"; n += 1
                continue
            if lote.name == "lote-32" and "maqueta" in grupo:
                continue
            if lote.name == "lote-12":
                # Lote 12: piezas sueltas de la celebración. Los guiones (f1…fN) son referencia de ritmo: no entran.
                if "pieza" in grupo and len(caja) == 4:
                    lineas += dibujo_kotlin(nombre, grupo["pieza"], "g"); mundo["c:" + svg.stem] = f"Lienzo({nombre}, {caja[2]}f, {caja[3]}f)"; n += 1
                continue
            if svg.stem.startswith("asoma-") and caja == ["0", "0", "30", "32"] and "pieza" in grupo:
                # Lotes 26, 27 y 31: quien se asoma a una ventana de la bota cerrada (30 × 32, sobre la ventana).
                lineas += dibujo_kotlin(nombre, grupo["pieza"], "g"); asomados[svg.stem[6:]] = nombre; n += 1; continue
            if lote.name == "lote-31" and svg.stem == "barra-progreso":
                # Lote 31: el cordón de la barra de km, en tres trozos (el tramo se estira entre x 20 y 129).
                for k in ("tramo", "inicio", "nudo"):
                    lineas += dibujo_kotlin(f"{nombre}_{k.upper()}", grupo[k], "g"); iconos[f"barra-progreso-{k}"] = f"Lienzo({nombre}_{k.upper()}, {caja[2]}f, {caja[3]}f)"
                n += 1; continue
            if lote.name == "lote-30":
                # Lote 30: el costurero de los ilustres (300 × 470, el lienzo del jardín), sus 20 ventanas
                # encendidas, una por mudanza, y las insignias de 16 × 16. Las maquetas de pantalla no entran.
                if svg.stem == "residencia-ventanas":
                    for k in sorted(x for x in grupo if x.startswith("ventana-")):
                        lineas += dibujo_kotlin(f"{nombre}_{k[-2:]}", grupo[k], "g"); mundo[f"costurero-{k}"] = f"Lienzo({nombre}_{k[-2:]}, {caja[2]}f, {caja[3]}f)"
                    n += 1
                elif "pieza" in grupo and len(caja) == 4 and caja[2] != "1080":
                    lineas += dibujo_kotlin(nombre, grupo["pieza"], "g"); mundo[svg.stem] = f"Lienzo({nombre}, {caja[2]}f, {caja[3]}f)"; n += 1
                continue
            if lote.name == "lote-26" and "pieza" in grupo and caja != ["0", "0", "360", "470"] and len(caja) == 4:
                # Lote 26: la vista de lejos (ventanas, cometa, camino, nubes, bandada, matas, maleta).
                lineas += dibujo_kotlin(nombre, grupo["pieza"], "g"); mundo[svg.stem] = f"Lienzo({nombre}, {caja[2]}f, {caja[3]}f)"; n += 1; continue
            if lote.name == "lote-11" and "pieza" in grupo and svg.stem != "jardin-suelo" and len(caja) == 4:
                # Lote 11: las capas del mundo (cielos, astros, loma, lazo, nubes, banderines, letrero).
                lineas += dibujo_kotlin(nombre, grupo["pieza"], "g"); mundo[svg.stem] = f"Lienzo({nombre}, {caja[2]}f, {caja[3]}f)"; n += 1; continue
            if caja == ["0", "0", "360", "470"] and "pieza" in grupo:
                lineas += dibujo_kotlin(nombre, grupo["pieza"], "g"); bota[svg.stem] = nombre; n += 1
                # Lote 25: las etapas 4 y 5 sin lo que sustituyen las versiones de la fachada
                # (el cristal y la cruz de la buhardilla; los cuatro banderines de la puntera).
                if lote.name == "lote-07" and svg.stem in ("etapa-4", "etapa-5"):
                    import copy
                    base = copy.deepcopy(grupo["pieza"])
                    for c in list(base):
                        t = c.get("transform") or ""
                        fuera = (svg.stem == "etapa-5" and c.tag == NS + "g" and t.startswith("translate(2")) or \
                                (svg.stem == "etapa-4" and ((c.tag == NS + "ellipse" and c.get("cx") == "47") or (c.get("d") or "").startswith("M47 16")))
                        if fuera:
                            base.remove(c)
                    lineas += dibujo_kotlin(nombre + "_BASE", base, "g"); bota[svg.stem + "-base"] = nombre + "_BASE"; n += 1
                continue
            if caja in (["0", "0", "56", "64"], ["0", "0", "80", "48"]):
                if "cuerpo" in grupo:
                    capas = []
                    for c in ("detras", "cuerpo", "delante"):
                        if c in grupo:
                            lineas += dibujo_kotlin(f"{nombre}_{c.upper()}", grupo[c], "g"); capas.append(f"{nombre}_{c.upper()}")
                        else:
                            capas.append("null")
                    personajes[svg.stem] = "Capas(" + ", ".join(capas) + ")"
                elif "accesorio" in grupo:
                    # Lote 19: lo que traen los huéspedes (pista de gusto, rasgo o viaje).
                    lineas += dibujo_kotlin(nombre, grupo["accesorio"], "g"); accesorios[svg.stem] = nombre
                elif "prenda" in grupo:
                    lineas += dibujo_kotlin(nombre, grupo["prenda"], "g")
                    detras = "null"
                    if "detras" in grupo:
                        lineas += dibujo_kotlin(nombre + "_DETRAS", grupo["detras"], "g"); detras = nombre + "_DETRAS"
                    ropa[svg.stem] = f"Prenda({nombre}, {detras})"
                elif "pieza" in grupo:
                    lineas += dibujo_kotlin(nombre, grupo["pieza"], "g"); figuras[svg.stem] = nombre
                elif lote.name == "lote-27" and all(k in grupo for k in ("corazon", "menta", "lavanda")):
                    # Lote 27: el complemento de la posadera, en sus tres colores («complemento-flor-menta»).
                    for k in ("corazon", "menta", "lavanda"):
                        lineas += dibujo_kotlin(f"{nombre}_{k.upper()}", grupo[k], "g"); figuras[f"{svg.stem}-{k}"] = f"{nombre}_{k.upper()}"
                else:
                    hay = [k for k in grupo if k in ("a_gusto", "contento", "encantado", "parpadeo", "dormida")]
                    if not hay:
                        print(f"aviso: {svg.name}: sin cuerpo, prenda, pieza ni caras: no entra"); continue
                    for k in hay:
                        lineas += dibujo_kotlin(f"{nombre}_{k.upper()}", grupo[k], "g"); caras[k] = f"{nombre}_{k.upper()}"
                n += 1; continue
            patron = next((e for e in raiz.iter() if e.tag == NS + "pattern" and e.get("id") == svg.stem), None)
            vista = next((e for e in raiz.iter() if e.tag == NS + "g" and e.get("id") == "vista"), None)
            pieza = next((e for e in raiz.iter() if e.tag == NS + "g" and e.get("id") == "pieza"), None)
            if patron is not None:
                lineas += dibujo_kotlin(nombre, patron, "pattern"); motivos[svg.stem] = nombre
            elif vista is not None:
                base, hora = svg.stem.rsplit("-", 1)
                lineas += dibujo_kotlin(nombre, vista, "g")
                vistas.setdefault(base, [None, None, None])[HORAS.index(hora)] = nombre
            elif pieza is not None and raiz.get("viewBox", "").split() == ["0", "0", "300", "470"] and svg.stem == "jardin-suelo":
                # Lote 11: el suelo del jardín (el resto del mundo aún no se integra).
                lineas += dibujo_kotlin(nombre, pieza, "g"); jardin["suelo"] = nombre
            elif pieza is not None and raiz.get("viewBox", "").split() == ["0", "0", "120", "120"]:
                lineas += dibujo_kotlin(nombre, pieza, "g"); jardin[svg.stem] = nombre
            elif pieza is not None and raiz.get("viewBox", "").split() == ["0", "0", "360", "280"]:
                lineas += dibujo_kotlin(nombre, pieza, "g"); piezas[svg.stem] = nombre
            elif pieza is not None:
                print(f"aviso: {svg.name} tiene un lienzo que el conversor aún no sabe colocar: no entra")
                continue
            else:
                print(f"aviso: {svg.name} no tiene pattern «{svg.stem}», ni g «vista», ni g «pieza»: no entra")
                continue
            n += 1
    for base, hs in vistas.items():
        if None in hs:
            raise SystemExit(f"{base}: faltan horas ({hs})")
    lineas += ["/** Papeles y suelos con arte: id del catálogo -> motivo. */",
               "internal val MOTIVOS: Map<String, Motivo> = mapOf("] + [f'    "{k}" to {v},' for k, v in sorted(motivos.items())] + [")", ""]
    lineas += ["/** Vistas con arte: id del catálogo -> mañana, tarde y noche. */",
               "internal val VISTAS: Map<String, List<Dibujo>> = mapOf("] + [f'    "{k}" to listOf({", ".join(v)}),' for k, v in sorted(vistas.items())] + [")", ""]
    lineas += ["/** Muebles con arte (dibujados en el primer hueco de su sitio): id del catálogo -> dibujo. */",
               "internal val PIEZAS: Map<String, Dibujo> = mapOf("] + [f'    "{k}" to {v},' for k, v in sorted(piezas.items())] + [")", ""]
    def mapa(doc, nombre_k, tipo, d):
        return [f"/** {doc} */", f"internal val {nombre_k}: Map<String, {tipo}> = mapOf("] + [f'    "{k}" to {v},' for k, v in sorted(d.items())] + [")", ""]
    lineas += mapa("La bota por fuera y el recibidor (lienzo 360 × 470, el de Escena). #C8C8C8/#A0A0A0 = color de la dueña.", "BOTA", "Dibujo", bota)
    lineas += mapa("Personajes por capas (56 × 64; Tula 80 × 48). #C8C8C8/#A0A0A0 = pelaje.", "PERSONAJES", "Capas", personajes)
    lineas += mapa("La cara común: a_gusto, contento, encantado, parpadeo y dormida.", "CARAS", "Dibujo", caras)
    lineas += mapa("Lo que va con los personajes: marcas, maleta, corona, Tula.", "FIGURAS", "Dibujo", figuras)
    lineas += mapa("La ropa (56 × 64), con lo que va detrás de la cabeza.", "ROPA_ARTE", "Prenda", ropa)
    lineas += mapa("Accesorios de los huéspedes (lote 19, 56 × 64): pistas de gusto, rasgo y viaje.", "ACCESORIOS", "Dibujo", accesorios)
    lineas += mapa("Interfaz (lote 10): iconos de 48, pegatinas de 64, sellos, postales y papel de carta.", "ICONOS", "Lienzo", iconos)
    lineas += mapa("Los asomados (lotes 26, 27 y 31; 30 × 32, sobre la ventana). #C8C8C8/#A0A0A0 = pelaje.", "ASOMADOS", "Dibujo", asomados)
    lineas += mapa("El mundo (lote 11): capas de 1020 × 470 y piezas sueltas (nubes, banderines, letrero).", "MUNDO", "Lienzo", mundo)
    lineas += ["/** Piezas del jardín (lienzo 120 × 120, casillas de 48, apoyo en y = 108). Con estados: «id-estado». */",
               "internal val JARDIN: Map<String, Dibujo> = mapOf("] + [f'    "{k}" to {v},' for k, v in sorted(jardin.items())] + [")", ""]
    Path(salida).write_text("\n".join(lineas), encoding="utf-8")
    print(f"{n} dibujos ({len(motivos)} motivos, {len(vistas)} vistas, {len(piezas)} piezas, {len(jardin)} de jardín, {len(bota)} de bota, {len(personajes)} personajes, {len(caras)} caras, {len(figuras)} figuras, {len(ropa)} prendas, {len(iconos)} iconos, {len(mundo)} del mundo, {len(accesorios)} accesorios, {len(asomados)} asomados) -> {salida}")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
