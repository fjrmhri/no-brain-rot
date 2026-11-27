#!/usr/bin/env bash
set -e
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
jdk_valid() { [ -n "$1" ] && [ -x "$1/bin/java" -o -x "$1/bin/java.exe" ]; }
if ! jdk_valid "$(cygpath -u "${JAVA_HOME:-}" 2>/dev/null)"; then
  for k in "/c/Program Files/Android/Android Studio/jbr" "$(cygpath -u "${LOCALAPPDATA:-}")/Programs/Android Studio/jbr" "/d/Android/Android Studio/jbr"; do
    if jdk_valid "$k"; then export JAVA_HOME="$(cygpath -w "$k")"; break; fi
  done
fi
cd "$ROOT"
exec ./gradlew "$@"
