#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1; then
  echo "javac tidak ditemukan. Pasang JDK 17 atau lebih baru terlebih dahulu." >&2
  exit 1
fi

# Tolak JDK yang terlalu lama dengan pesan yang jelas (bukan error javac yang membingungkan).
JAVAC_VER="$(javac -version 2>&1 | awk '{print $2}')"
JAVAC_MAJOR="$(printf '%s' "$JAVAC_VER" | awk -F'[._-]' '{ if ($1 == 1) print $2; else print $1 }')"
case "$JAVAC_MAJOR" in
  ''|*[!0-9]*) JAVAC_MAJOR=0 ;;
esac
if [ "$JAVAC_MAJOR" -lt 17 ]; then
  echo "JDK terpasang versi $JAVAC_VER, proyek ini butuh JDK 17 atau lebih baru." >&2
  echo "Perbarui JDK lalu jalankan ./build.sh lagi." >&2
  exit 1
fi

rm -rf out docs/javadoc
mkdir -p out docs/javadoc
find src -name '*.java' | sort > sources.txt

# --release 17: hasil kompilasi tetap kompatibel dengan JDK 17 sampai JDK terbaru.
javac --release 17 -encoding UTF-8 -d out @sources.txt
mkdir -p out/com/kelompok3/rentalcamping/resources
cp src/com/kelompok3/rentalcamping/resources/*.png out/com/kelompok3/rentalcamping/resources/
javadoc -encoding UTF-8 -charset UTF-8 -quiet -Xdoclint:none -d docs/javadoc @sources.txt

echo "Build selesai. Jalankan dengan: ./run.sh"
