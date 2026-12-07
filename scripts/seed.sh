#!/usr/bin/env bash
# PGConnect Demo Seed Script (Postgres-backed)
# Seeds realistic PG data for testing all roles. Uses demo login codes.
# Usage: bash scripts/seed.sh  (backend must be up)
#        BASE_URL=http://localhost:8081/api/v1 bash scripts/seed.sh
set -e

RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'; NC='\033[0m'

# Resolve base URL: env override, else try 8080 then 8081
if [ -z "${BASE_URL:-}" ]; then
  for p in 8080 8081; do
    if curl -s "http://localhost:$p/actuator/health/liveness" >/dev/null 2>&1; then
      BASE_URL="http://localhost:$p/api/v1"; break
    fi
  done
fi
: "${BASE_URL:=http://localhost:8080/api/v1}"
echo "Using BASE_URL=$BASE_URL"

# Wait for backend
echo -e "${YELLOW}Waiting for backend...${NC}"
for i in $(seq 1 30); do
  if curl -s "${BASE_URL%/api/v1}/actuator/health/liveness" >/dev/null 2>&1; then
    echo -e "${GREEN}Backend ready${NC}"; break
  fi
  [ "$i" = "30" ] && { echo -e "${RED}Backend not ready${NC}"; exit 1; }
  sleep 1
done

py() { python -c "import sys,json; print(json.load(sys.stdin)$1)"; }

echo -e "${YELLOW}Seeding demo users via login codes...${NC}"
OWNER_TOKEN=$(curl -s -X POST "$BASE_URL/auth/login-with-code" -H "Content-Type: application/json" -d '{"code":"OWN1001","role":"OWNER"}' | py "['accessToken']")
CTK_TOKEN=$(curl -s -X POST "$BASE_URL/auth/login-with-code" -H "Content-Type: application/json" -d '{"code":"CTK2001","role":"CARETAKER"}' | py "['accessToken']")
RES1_TOKEN=$(curl -s -X POST "$BASE_URL/auth/login-with-code" -H "Content-Type: application/json" -d '{"code":"PG12345","role":"RESIDENT"}' | py "['accessToken']")
RES2_TOKEN=$(curl -s -X POST "$BASE_URL/auth/login-with-code" -H "Content-Type: application/json" -d '{"code":"PG12346","role":"RESIDENT"}' | py "['accessToken']")

RES1_ID=$(echo "$RES1_TOKEN" | python -c "import sys,base64,json; t=sys.stdin.read().strip().split('.')[1]; t+='='*(-len(t)%4); print(json.loads(base64.urlsafe_b64decode(t))['sub'])")
RES2_ID=$(echo "$RES2_TOKEN" | python -c "import sys,base64,json; t=sys.stdin.read().strip().split('.')[1]; t+='='*(-len(t)%4); print(json.loads(base64.urlsafe_b64decode(t))['sub'])")
echo -e "${GREEN}Tokens obtained${NC}"

# Idempotency guard: if the DB already has users, seeding already ran.
# (psql is available in the seed container image.)
if command -v psql >/dev/null 2>&1 && [ -n "${PGHOST:-}" -o -n "${DB_HOST:-}" ]; then
  :
fi
# Best-effort guard via the API: if resident login returns an existing allocation, skip.
# (Resident pgIds may be empty even after seeding, so we instead check rooms via owner.)
# Simpler robust guard: skip if the backend already reports seeded notices.
NOTICE_COUNT=$(curl -s "$BASE_URL/notices" -H "Authorization: Bearer $OWNER_TOKEN" 2>/dev/null | python -c "import sys,json; d=json.load(sys.stdin); print(len(d) if isinstance(d,list) else 0)" 2>/dev/null || echo 0)
if [ "${NOTICE_COUNT:-0}" -gt 0 ] 2>/dev/null; then
  echo -e "${YELLOW}Seed data already present ($NOTICE_COUNT notices). Skipping.${NC}"
  exit 0
fi

echo -e "${YELLOW}Creating PG 'Sunrise Heights'...${NC}"
PG_CREATE=$(curl -s -X POST "$BASE_URL/auth/pgs" -H "Authorization: Bearer $OWNER_TOKEN" -H "Content-Type: application/json" -d '{"name":"Sunrise Heights"}')
PG_ID=$(echo "$PG_CREATE" | py "['id']")
echo -e "${GREEN}PG: $PG_ID${NC}"

echo -e "${YELLOW}Seeding 6 rooms (2 beds each)...${NC}"
ROOMS=("101" "102" "201" "202" "203" "204")
declare -A ROOM_ID
for rn in "${ROOMS[@]}"; do
  floor=$((rn/100))
  RC=$(curl -s -X POST "$BASE_URL/pgs/$PG_ID/rooms" -H "Authorization: Bearer $OWNER_TOKEN" -H "Content-Type: application/json" \
    -d "{\"roomNumber\":\"$rn\",\"floor\":\"$floor\",\"type\":\"Standard\",\"amenities\":[\"WiFi\"],\"beds\":[{\"label\":\"Bed A\",\"status\":\"available\"},{\"label\":\"Bed B\",\"status\":\"available\"}]}")
  rid=$(echo "$RC" | py "['id']")
  ROOM_ID[$rn]=$rid
  echo "  Room $rn -> $rid"
done

echo -e "${YELLOW}Marking maintenance beds...${NC}"
# Room 102 Bed B maintenance; Room 203 Bed A maintenance
curl -s -X PATCH "$BASE_URL/pgs/$PG_ID/rooms/${ROOM_ID[102]}/beds/Bed%20B" -H "Authorization: Bearer $OWNER_TOKEN" -H "Content-Type: application/json" -d '{"status":"maintenance"}' >/dev/null
curl -s -X PATCH "$BASE_URL/pgs/$PG_ID/rooms/${ROOM_ID[203]}/beds/Bed%20A" -H "Authorization: Bearer $OWNER_TOKEN" -H "Content-Type: application/json" -d '{"status":"maintenance"}' >/dev/null
echo -e "${GREEN}Maintenance beds set${NC}"

echo -e "${YELLOW}Allocating residents...${NC}"
# Aarav -> Room 204 Bed A
ALLOC1_RESP=$(curl -s -X POST "$BASE_URL/pgs/$PG_ID/allocations" -H "Authorization: Bearer $OWNER_TOKEN" -H "Content-Type: application/json" \
  -d "{\"residentId\":\"$RES1_ID\",\"roomId\":\"${ROOM_ID[204]}\",\"bedLabel\":\"Bed A\",\"rentPaise\":1150000,\"depositPaise\":500000}")
ALLOC1_ID=$(echo "$ALLOC1_RESP" | python -c "import sys,json; print(json.load(sys.stdin)['id'])")
# Priya -> Room 102 Bed A
ALLOC2_RESP=$(curl -s -X POST "$BASE_URL/pgs/$PG_ID/allocations" -H "Authorization: Bearer $OWNER_TOKEN" -H "Content-Type: application/json" \
  -d "{\"residentId\":\"$RES2_ID\",\"roomId\":\"${ROOM_ID[102]}\",\"bedLabel\":\"Bed A\",\"rentPaise\":1150000,\"depositPaise\":500000}")
ALLOC2_ID=$(echo "$ALLOC2_RESP" | python -c "import sys,json; print(json.load(sys.stdin)['id'])")
echo -e "${GREEN}Allocations done${NC}"

echo -e "${YELLOW}Seeding payments...${NC}"
# Aarav pending bill
PAY1=$(curl -s -X POST "$BASE_URL/pgs/$PG_ID/payments" -H "Authorization: Bearer $OWNER_TOKEN" -H "Content-Type: application/json" \
  -d "{\"residentId\":\"$RES1_ID\",\"allocationId\":\"$ALLOC1_ID\",\"period\":\"2026-12\",\"items\":[{\"type\":\"rent\",\"amountPaise\":1150000}],\"totalPaise\":1150000,\"dueDate\":\"2026-12-10T00:00:00Z\"}")
PID1=$(echo "$PAY1" | python -c "import sys,json; print(json.load(sys.stdin)['id'])")
# Priya paid bill
PAY2=$(curl -s -X POST "$BASE_URL/pgs/$PG_ID/payments" -H "Authorization: Bearer $OWNER_TOKEN" -H "Content-Type: application/json" \
  -d "{\"residentId\":\"$RES2_ID\",\"allocationId\":\"$ALLOC2_ID\",\"period\":\"2026-12\",\"items\":[{\"type\":\"rent\",\"amountPaise\":1150000}],\"totalPaise\":1150000,\"dueDate\":\"2026-12-10T00:00:00Z\"}")
PID2=$(echo "$PAY2" | python -c "import sys,json; print(json.load(sys.stdin)['id'])")
curl -s -X POST "$BASE_URL/payments/$PID2/cash" -H "Authorization: Bearer $OWNER_TOKEN" >/dev/null
echo -e "${GREEN}Payments seeded (Aarav pending, Priya paid)${NC}"

echo -e "${YELLOW}Seeding complaints...${NC}"
RT1="$RES1_TOKEN"; RT2="$RES2_TOKEN"
curl -s -X POST "$BASE_URL/complaints?description=AC+water+leakage+in+Room+204&priority=high" -H "Authorization: Bearer $RT1" >/dev/null
curl -s -X POST "$BASE_URL/complaints?description=Wi-Fi+not+working+in+Room+203&priority=medium" -H "Authorization: Bearer $RT1" >/dev/null
curl -s -X POST "$BASE_URL/complaints?description=Bathroom+tap+leaking+in+Room+102&priority=low" -H "Authorization: Bearer $RT1" >/dev/null
curl -s -X POST "$BASE_URL/complaints?description=Electrical+sparking+from+switch+Room+101&priority=high" -H "Authorization: Bearer $RT2" >/dev/null
echo -e "${GREEN}Complaints seeded${NC}"

echo -e "${YELLOW}Seeding notices...${NC}"
curl -s -X POST "$BASE_URL/notices" -H "Authorization: Bearer $OWNER_TOKEN" -H "Content-Type: application/json" \
  -d '{"title":"Monthly Rent Due","body":"Rent for December 2026 is due by the 5th. Please pay on time.","type":"announcement","audience":"all"}' >/dev/null
curl -s -X POST "$BASE_URL/notices" -H "Authorization: Bearer $OWNER_TOKEN" -H "Content-Type: application/json" \
  -d '{"title":"Maintenance Schedule","body":"Water supply maintenance Saturday 10 AM - 2 PM.","type":"alert","audience":"all"}' >/dev/null
curl -s -X POST "$BASE_URL/notices" -H "Authorization: Bearer $OWNER_TOKEN" -H "Content-Type: application/json" \
  -d '{"title":"Safety Reminder","body":"Turn off electrical appliances when not in use.","type":"rule","audience":"all"}' >/dev/null
echo -e "${GREEN}Notices seeded${NC}"

echo ""
echo -e "${GREEN}=== SEED COMPLETE ===${NC}"
echo "  Owner:      OWN1001  (Sunrise Heights, PG_ID=$PG_ID)"
echo "  Caretaker:  CTK2001"
echo "  Resident 1: PG12345  (Room 204 Bed A, rent pending)"
echo "  Resident 2: PG12346  (Room 102 Bed A, rent paid)"
echo "  Rooms: 6 x 2 beds; maintenance: 102-B, 203-A"
  echo "  Notices: 3 seeded"
echo "  Next: start backend + app, or run seed again (idempotent-ish)"