#!/usr/bin/env bash
# Compiles and runs LIFE-LINK without Maven (macOS / Linux).
# Put mysql-connector-j-<version>.jar in the lib/ folder first.
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
javac -encoding UTF-8 -d out -cp "lib/*" $(find src/main/java -name "*.java")
java -cp "out:lib/*" com.lifelink.Main
