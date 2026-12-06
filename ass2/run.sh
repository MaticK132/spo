#!/bin/bash
# Prevede simulator SIC/XE in ga požene.
# Uporaba: ./run.sh [-r] program.obj

set -e

DIR="$(dirname "$0")"      # mapa, v kateri je ta skripta (ass2)

javac -encoding UTF-8 -d "$DIR/out" "$DIR"/src/sic/*.java
java -cp "$DIR/out" sic.Main "$@"