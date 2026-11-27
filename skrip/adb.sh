#!/usr/bin/env bash
ADB="$(command -v adb 2>/dev/null)"
if [ -z "$ADB" ]; then
  for k in "$(cygpath -u "${LOCALAPPDATA:-}")/Android/Sdk/platform-tools/adb.exe" "$(cygpath -u "${ANDROID_HOME:-}" 2>/dev/null)/platform-tools/adb.exe"; do
    if [ -x "$k" ]; then ADB="$k"; break; fi
  done
fi
[ -z "$ADB" ] && { echo "adb tidak ditemukan" >&2; exit 2; }
if [ -z "$ANDROID_SERIAL" ]; then
  mapfile -t PERANGKAT < <("$ADB" devices | awk 'NR>1 && $2=="device" {print $1}')
  if [ "${#PERANGKAT[@]}" -eq 1 ]; then
    export ANDROID_SERIAL="${PERANGKAT[0]}"
  elif [ "${#PERANGKAT[@]}" -gt 1 ]; then
    for p in "${PERANGKAT[@]}"; do
      if [ "$("$ADB" -s "$p" shell getprop ro.product.brand | tr -d '\r')" = "vivo" ]; then export ANDROID_SERIAL="$p"; break; fi
    done
  fi
  [ -z "$ANDROID_SERIAL" ] && { echo "HP tidak terhubung" >&2; exit 3; }
fi
MSYS_NO_PATHCONV=1 exec "$ADB" "$@"
