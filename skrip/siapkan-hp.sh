#!/usr/bin/env bash
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
A() { bash "$ROOT/skrip/adb.sh" "$@"; }
KOMPONEN="com.fjrmhri.nobrainrot/com.fjrmhri.nobrainrot.layanan.LayananPenjaga"
SAAT_INI="$(A shell settings get secure enabled_accessibility_services | tr -d '\r')"
if [ -z "$SAAT_INI" ] || [ "$SAAT_INI" = "null" ]; then
  BARU="$KOMPONEN"
elif echo ":$SAAT_INI:" | grep -q ":$KOMPONEN:"; then
  BARU="$SAAT_INI"
else
  BARU="$SAAT_INI:$KOMPONEN"
fi
A shell settings put secure enabled_accessibility_services "$BARU" && echo "aksesibilitas: $BARU"
A shell settings put secure accessibility_enabled 1 && echo "accessibility_enabled: 1"
A shell pm grant com.fjrmhri.nobrainrot android.permission.POST_NOTIFICATIONS && echo "notifikasi: diizinkan"
A shell dumpsys deviceidle whitelist +com.fjrmhri.nobrainrot
