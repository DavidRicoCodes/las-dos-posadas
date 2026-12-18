#!/bin/sh
# Genera las trazas de paridad en juego/src/test/resources/trazas (desde la carpeta juego/herramientas).
set -e
export PYTHONIOENCODING=utf-8
DEST=../src/test/resources/trazas
mkdir -p $DEST
for s in 1 2 3 4 5; do python simulacion_traza.py --traza normal --semilla $s --dias 26 --solo-v1 > $DEST/normal-$s.json; done
python simulacion_traza.py --traza flojo --semilla 2 --dias 26 --solo-v1 > $DEST/flojo-2.json
python simulacion_traza.py --traza animado --semilla 1 --dias 26 --solo-v1 > $DEST/animado-1.json
python simulacion_traza.py --traza animado --semilla 3 --dias 26 --solo-v1 > $DEST/animado-3.json
