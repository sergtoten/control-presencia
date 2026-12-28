#!/bin/sh
# Initial demo data. Fictional people, created through the API as a user would.
# If the demo organization already exists, it does nothing.
set -eu

API="${API_URL:-http://nginx/api}"
PASSWORD="${DEMO_PASSWORD:?DEMO_PASSWORD is missing}"
ORG_NAME="Empresa Demo"

field() { sed -n "s/.*\"$1\":\"\([^\"]*\)\".*/\1/p"; }
day() { date -u -d "@$(( $(date +%s) + $1 * 86400 ))" +%F; }

# request METHOD PATH [field=value...] ; fails if the server does not answer 2xx
request() {
    method=$1; path=$2; shift 2
    count=$#
    while [ $count -gt 0 ]; do
        set -- "$@" --data-urlencode "$1"
        shift
        count=$((count - 1))
    done
    curl -sS --fail-with-body -X "$method" -H "Authorization: Bearer ${TOKEN:-}" "$@" "$API$path"
}

# wait_for METHOD PATH ; until the service behind the route answers. nginx gives 502 while it is starting.
wait_for() {
    tries=0
    while :; do
        code=$(curl -s -o /dev/null -w '%{http_code}' -X "$1" -H "Authorization: Bearer ${TOKEN:-}" "$API$2") || true
        case $code in 2??|400|403|404) return ;; esac
        tries=$((tries + 1)); [ $tries -lt 90 ] || { echo "The API is not responding: $2"; exit 1; }
        sleep 2
    done
}

echo "Waiting for the API..."
wait_for POST /register
wait_for POST /login

# person DNI "Name" email -> leaves the personId in PERSON and the session in SESSION
person() {
    curl -s -o /dev/null "$API/register" --data-urlencode "dni=$1" --data-urlencode "name=$2" \
        --data-urlencode "email=$3" --data-urlencode "password=$PASSWORD"
    login=$(curl -sS --fail-with-body "$API/login" --data-urlencode "identifier=$1" --data-urlencode "password=$PASSWORD")
    PERSON=$(echo "$login" | field personId)
    SESSION=$(echo "$login" | field token)
}

person 20000001Y "Alicia Administradora" alicia@ejemplo.test; ADMIN=$PERSON; TOKEN=$SESSION
NOBODY=00000000-0000-0000-0000-000000000000
for path in /organizations "/organizations/$NOBODY/schedules" "/organizations/$NOBODY/employees" \
    "/organizations/$NOBODY/people/$NOBODY/incidents"; do
    wait_for GET "$path"
done
if request GET /organizations | grep -q "\"name\":\"$ORG_NAME\""; then
    echo "Demo data was already loaded."
    exit 0
fi

person 20000002F "Ramon Responsable" ramon@ejemplo.test;  MANAGER=$PERSON
person 20000003P "Olga Oficina"      olga@ejemplo.test;   OFFICE=$PERSON
person 20000004D "Rafa Restaurante"  rafa@ejemplo.test;   RESTAURANT=$PERSON
person 20000005X "Tania Turnos"      tania@ejemplo.test;  SHIFTS=$PERSON
person 20000006B "Gael Guardias"     gael@ejemplo.test;   GUARD=$PERSON

ORG=$(request POST /organizations "name=$ORG_NAME" | field organizationId)
O="/organizations/$ORG"

request POST "$O/members" dni=20000002F role=MANAGER >/dev/null
for dni in 20000003P 20000004D 20000005X 20000006B; do
    request POST "$O/members" "dni=$dni" role=EMPLOYEE >/dev/null
done

# record PERSON position workplace contract ; the employee number is assigned by the system
record() {
    request PUT "$O/employees/$1" "position=$2" "workplace=$3" "contractType=$4" hireDate=2026-01-12 >/dev/null
}
record "$ADMIN"      "Directora"           "Oficina central"  Indefinido
record "$MANAGER"    "Jefe de equipo"      "Oficina central"  Indefinido
record "$OFFICE"     "Administrativa"      "Oficina central"  Indefinido
record "$RESTAURANT" "Camarero"            "Restaurante"      Temporal
record "$SHIFTS"     "Enfermera"           "Hospital"         Indefinido
record "$GUARD"      "Medico de guardia"   "Hospital"         Interinidad

WEEKDAYS='["MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY"]'
# schedule name type days slots -> scheduleId
schedule() {
    request POST "$O/schedules" "name=$1" "type=$2" "days=$3" "slots=$4" | field scheduleId
}
S_OFFICE=$(schedule "Oficina" CONTINUOUS "$WEEKDAYS" '[{"start":"08:00","end":"15:00"}]')
S_SPLIT=$(schedule "Restaurante" SPLIT '["TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY"]' \
    '[{"start":"10:00","end":"14:00"},{"start":"17:00","end":"21:00"}]')
S_SHIFTS=$(schedule "Hospital turnos" SHIFTS '[]' \
    '[{"name":"Manana","start":"07:00","end":"15:00"},{"name":"Tarde","start":"15:00","end":"23:00"},{"name":"Noche","start":"23:00","end":"07:00"}]')
S_GUARD=$(schedule "Hospital guardia" ON_CALL '[]' '[{"start":"08:00","end":"08:00"}]')

FROM=$(day -7); TO=$(day 60)
assign() { request POST "$O/schedules/$1/assignments" "assignments=$2" >/dev/null; }
period() { echo "{\"personId\":\"$1\",\"from\":\"$FROM\",\"to\":\"$TO\"}"; }
assign "$S_OFFICE" "[$(period "$ADMIN"),$(period "$MANAGER"),$(period "$OFFICE")]"
assign "$S_SPLIT" "[$(period "$RESTAURANT")]"

# Shifts: rotates morning, evening and night, two days each, then two off.
list=""; offset=-7
while [ $offset -le 30 ]; do
    case $(( (offset + 8) % 8 )) in
        0|1) shift_name=Manana ;; 2|3) shift_name=Tarde ;; 4|5) shift_name=Noche ;; *) shift_name="" ;;
    esac
    [ -n "$shift_name" ] && list="$list{\"personId\":\"$SHIFTS\",\"date\":\"$(day $offset)\",\"shift\":\"$shift_name\"},"
    offset=$((offset + 1))
done
assign "$S_SHIFTS" "[${list%,}]"

# 24 h on-call duty every four days.
list=""; offset=-7
while [ $offset -le 30 ]; do
    list="$list{\"personId\":\"$GUARD\",\"date\":\"$(day $offset)\"},"
    offset=$((offset + 4))
done
assign "$S_GUARD" "[${list%,}]"

request POST "$O/exceptions" date=2027-01-01 'slots=[]' >/dev/null
request POST "$O/people/$OFFICE/incidents" "date=$(day -1)" type=JUSTIFIED_ABSENCE "description=Cita medica" >/dev/null

echo "Demo data loaded."
