#!/usr/bin/env bash
set -e
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
NAMA="${1:?nama screenshot}"
mkdir -p "$ROOT/.uji"
bash "$ROOT/skrip/adb.sh" shell screencap -p /sdcard/nbr.png
bash "$ROOT/skrip/adb.sh" pull /sdcard/nbr.png "$(cygpath -w "$ROOT/.uji/$NAMA.png")" >/dev/null
bash "$ROOT/skrip/adb.sh" shell rm /sdcard/nbr.png
echo "$ROOT/.uji/$NAMA.png"
