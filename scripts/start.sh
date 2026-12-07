#!/usr/bin/env bash
set -e
cd "$(dirname "$0")/.."

# Check Docker
if ! docker info >/dev/null 2>&1; then
  echo "ERROR: Docker is not running. Start Docker first."; exit 1
fi

# Port conflict check
for port in 8081 5432; do
  if (echo > /dev/tcp/localhost/$port) 2>/dev/null; then
    echo "ERROR: Port $port is already in use."; exit 1
  fi
done

echo "Starting PGConnect (db + backend)..."
docker compose up -d --build --remove-orphans

echo "Waiting for backend..."
for i in $(seq 1 60); do
  if curl -s http://localhost:8081/actuator/health/liveness >/dev/null 2>&1; then
    echo "Backend healthy."; break
  fi
  [ "$i" = "60" ] && { echo "ERROR: Backend not healthy."; exit 1; }
  sleep 2
done

# Seed if DB empty
USERS=$(docker compose exec -T db psql -U pgconnect -d pgconnect -tAc "SELECT count(*) FROM users;" 2>/dev/null | tr -d ' \n' || echo 0)
if [ "$USERS" = "0" ]; then
  echo "Seeding demo data..."
  docker compose --profile seed run --rm seed
  echo "Seed done."
else
  echo "DB already has data ($USERS users). Skipping seed."
fi

echo ""
echo "Backend ready at http://localhost:8081, emulator URL http://10.0.2.2:8081. Now press Run in Android Studio."
