#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1; then
  echo "javac tidak ditemukan. Pasang JDK 17 atau lebih baru terlebih dahulu." >&2
  exit 1
fi

rm -rf out docs/javadoc
mkdir -p out docs/javadoc
find src -name '*.java' | sort > sources.txt

javac -encoding UTF-8 -d out @sources.txt
mkdir -p out/com/kelompok3/rentalcamping/resources
cp src/com/kelompok3/rentalcamping/resources/*.png out/com/kelompok3/rentalcamping/resources/
javadoc -encoding UTF-8 -charset UTF-8 -quiet -Xdoclint:none -d docs/javadoc @sources.txt

echo "Build selesai. Jalankan dengan: ./run.sh"
