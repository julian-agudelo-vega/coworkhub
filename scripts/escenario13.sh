#!/usr/bin/env bash
# Escenario 13: dos solicitudes simultáneas para la misma sala y horario.
# Resultado esperado: una 201 y la otra 409 RN-01.  Uso: bash scripts/escenario13.sh
BASE=${1:-http://localhost:8080}
TOKEN=$(curl -s -X POST "$BASE/auth/login" -H 'Content-Type: application/json' \
  -d '{"usuario":"recepcion","contrasena":"Recepcion123*"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')
HOY=$(curl -s "$BASE/actuator/info" | sed -E 's/.*"hoy":"([0-9-]+)".*/\1/')
DIA=$(date -d "$HOY + 2 days" +%F 2>/dev/null || date -j -v+2d -f %F "$HOY" +%F)
BODY="{\"miembroId\":3,\"salaId\":4,\"inicio\":\"${DIA}T15:00:00\",\"fin\":\"${DIA}T16:00:00\",\"asistentes\":1}"
for i in 1 2; do
  curl -s -o /dev/stdout -w "  -> HTTP %{http_code}\n" -X POST "$BASE/api/reservas" \
    -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' -d "$BODY" &
done
wait
