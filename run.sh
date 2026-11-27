#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

if [ ! -f out/com/kelompok3/rentalcamping/main/Main.class ]; then
  echo "Belum terkompilasi. Jalankan ./build.sh terlebih dahulu." >&2
  exit 1
fi

if ! command -v java >/dev/null 2>&1; then
  echo "java tidak ditemukan. Pasang JDK 17 atau lebih baru terlebih dahulu." >&2
  exit 1
fi

# Workaround untuk compositor tiling non-reparenting (niri, sway, i3, awesome, dll.).
# Tanpa ini jendela Swing dapat tampil kosong meski aplikasi berjalan normal.
export _JAVA_AWT_WM_NONREPARENTING=1

java -cp out com.kelompok3.rentalcamping.main.Main
