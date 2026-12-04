#!/bin/bash
# Kompajlira i pokreće PawPal Kartoteku (plain Java, JAR-ovi iz lib/).
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
if [ "$1" != "--no-run" ]; then
  java -cp "out:lib/*" Main
fi
