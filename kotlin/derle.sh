#!/usr/bin/env bash
# Gradle olmadan, yalnızca kotlinc ile derler ve çalıştırır.
# Kullanım:  ./derle.sh --demo     |   ./derle.sh --ai-demo   |   ./derle.sh   (etkileşimli menü)
set -e
cd "$(dirname "$0")"
mkdir -p build-kotlinc
kotlinc $(find src/main -name "*.kt") -include-runtime -d build-kotlinc/ucak.jar
java -jar build-kotlinc/ucak.jar "$@"
