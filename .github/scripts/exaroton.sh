#!/usr/bin/env bash
# Despliega el mod en un servidor exaroton y verifica que cargue.
# Requiere: EXAROTON_TOKEN. Opcionales: EXAROTON_SERVER_ID, SERVER_NAME, INSTALL_SOFTWARE, KEEP_RUNNING.
# Uso: exaroton.sh <jar-del-mod> <version-minecraft> <version-fabric-api>
set -euo pipefail
JAR="$1"; MC="$2"; FAPI="$3"
API="https://api.exaroton.com/v1"
SERVER_NAME="${SERVER_NAME:-empanadaland-gHIC}"
SUMMARY="${GITHUB_STEP_SUMMARY:-/dev/stdout}"
: "${EXAROTON_TOKEN:?Falta el secreto EXAROTON_TOKEN}"
echo "::add-mask::$EXAROTON_TOKEN"

api() { # metodo ruta [args curl...]
  local m="$1" p="$2" out code; shift 2
  out=$(mktemp)
  code=$(curl -sS -o "$out" -w '%{http_code}' -X "$m" -H "Authorization: Bearer $EXAROTON_TOKEN" "$@" "$API$p") || { echo "::error::curl falló en $m $p" >&2; return 1; }
  if [ "$code" -ge 400 ]; then echo "::error::exaroton $m $p -> HTTP $code: $(head -c 400 "$out")" >&2; return 1; fi
  cat "$out"
}
status() { api GET "/servers/$ID" | jq -r '.data.status'; }
wait_status() { # estado_deseado timeout_s
  local t=0; while [ "$t" -lt "$2" ]; do
    s=$(status); [ "$s" = "$1" ] && return 0
    [ "$s" = 7 ] && { echo "El servidor se cayó (CRASHED)"; return 2; }
    sleep 10; t=$((t+10)); done; return 1; }
fail() { echo "❌ $*" | tee -a "$SUMMARY"; exit 1; }

# 1. Resolver servidor
ID="${EXAROTON_SERVER_ID:-}"
if [ -z "$ID" ]; then
  ID=$(api GET /servers/ | jq -r --arg n "$SERVER_NAME" '.data[] | select(.name==$n or (.address|ascii_downcase|startswith(($n|ascii_downcase)+"."))) | .id' | head -1)
fi
[ -n "$ID" ] || fail "No encontré un servidor llamado '$SERVER_NAME'. Créalo en exaroton (Fabric $MC) o define EXAROTON_SERVER_ID."
echo "::add-mask::$ID"
INFO=$(api GET "/servers/$ID")
SW=$(echo "$INFO" | jq -c '.data.software')
echo "Software actual: $SW"

# 2. Comprobar/instalar Fabric $MC
if ! echo "$SW" | grep -qi fabric || ! echo "$SW" | grep -q "$MC"; then
  if [ "${INSTALL_SOFTWARE:-false}" = true ]; then
    SID=$(api GET /software/ | jq -r --arg v "$MC" '[.data[] | select((tostring|test("fabric";"i")) and (tostring|test($v)))][0].id // empty')
    [ -n "$SID" ] || { api GET /software/ | jq -r '.data[] | "\(.id) \(.name)"' | grep -i fabric | head -20; fail "exaroton no ofrece Fabric $MC todavía."; }
    echo "Instalando software $SID"; api POST "/servers/$ID/software/$SID/" -H 'Content-Type: application/json' -d '{"reinstall":false}' >/dev/null
    sleep 20
  else
    fail "El servidor no es Fabric $MC (es $SW). Cámbialo en el panel o ejecuta con install_software=true."
  fi
fi

# 3. Fabric API desde el Maven oficial de Fabric
FAPI_URL="https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/${FAPI//+/%2B}/fabric-api-${FAPI//+/%2B}.jar"
curl -sSL --fail-with-body -A "empanadaland-ci" -o fabric-api.jar "$FAPI_URL" || fail "No pude descargar Fabric API $FAPI ($FAPI_URL)."

# 4. Detener, subir mods
S=$(status)
if [ "$S" != 0 ] && [ "$S" != 7 ]; then
  api GET "/servers/$ID/stop/" >/dev/null || true
  wait_status 0 300 || fail "El servidor no se detuvo."
fi
echo "eula=true" | api PUT "/servers/$ID/files/data/eula.txt/" -H "Content-Type: application/octet-stream" --data-binary @- >/dev/null || echo "::warning::No pude escribir eula.txt (se acepta desde el panel de exaroton)"
for old in $(api GET "/servers/$ID/files/info/mods/" | jq -r '.data.children[]? | select(.name|test("^(empanadaland|fabric-api)")) | .name'); do
  api DELETE "/servers/$ID/files/data/mods/$old/" >/dev/null
done
api PUT "/servers/$ID/files/data/mods/$(basename "$JAR")/" -H 'Content-Type: application/octet-stream' --data-binary @"$JAR" >/dev/null
api PUT "/servers/$ID/files/data/mods/fabric-api.jar/" -H 'Content-Type: application/octet-stream' --data-binary @fabric-api.jar >/dev/null

# 5. Arrancar y esperar
api GET "/servers/$ID/start/" >/dev/null
RC=0; wait_status 1 480 || RC=$?
sleep 5
api GET "/servers/$ID/logs/" | jq -r '.data.content // .data' > server.log || true
if [ "${KEEP_RUNNING:-false}" != true ] && [ "$(status)" = 1 ]; then api GET "/servers/$ID/stop/" >/dev/null || true; fi

# 6. Evaluar
OK=1
{
  echo "## Despliegue en exaroton (Fabric $MC)"
  [ "$RC" = 0 ] && echo "- ✅ El servidor arrancó (ONLINE)" || { echo "- ❌ El servidor no llegó a ONLINE (código $RC)"; OK=0; }
  grep -q "Empanadaland .* cargado" server.log && echo "- ✅ $(grep -m1 'Empanadaland .* cargado' server.log | sed 's/^.*\] //')" || { echo "- ❌ No aparece el mensaje de carga del mod"; OK=0; }
  ERR=$(grep -vE "server.properties|NoSuchFileException|UnixException|^\s+at " server.log | grep -E "Couldn't parse|Failed to load|Parsing error|Error loading|Exception|ERROR" || true)
  [ -z "$ERR" ] && echo "- ✅ Sin errores en el log" || { OK=0; echo "- ❌ Errores en el log:"; echo '```'; echo "$ERR" | head -30; echo '```'; }
  echo; echo "<details><summary>Log del servidor</summary>"; echo; echo '```'; tail -n 150 server.log; echo '```'; echo "</details>"
} | tee -a "$SUMMARY"
[ "$OK" = 1 ]
