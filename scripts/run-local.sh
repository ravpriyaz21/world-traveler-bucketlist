#!/usr/bin/env bash
set -euo pipefail

# ------------------------------------------------------------
# Resolve project root (script may be called from anywhere)
# ------------------------------------------------------------
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

cd "$PROJECT_ROOT"

# ------------------------------------------------------------
# Load .env
# ------------------------------------------------------------
ENV_FILE="$PROJECT_ROOT/.env"

if [[ ! -f "$ENV_FILE" ]]; then
  echo "❌ ERROR: .env file not found at $ENV_FILE"
  echo "👉 Copy .env.example to .env and fill required values."
  exit 1
fi

# Fix Windows CRLF if present (safe no-op on Linux)
sed -i 's/\r$//' "$ENV_FILE"

set -a
source "$ENV_FILE"
set +a

# ------------------------------------------------------------
# Required env vars validation
# ------------------------------------------------------------
REQUIRED_VARS=(
  DB_HOST
  DB_PORT
  DB_NAME
  DB_USER
  DB_PASS
  JWT_SECRET
)

MISSING=false
for VAR in "${REQUIRED_VARS[@]}"; do
  if [[ -z "${!VAR:-}" ]]; then
    echo "❌ ERROR: Required env var '$VAR' is not set"
    MISSING=true
  fi
done

if [[ "$MISSING" == true ]]; then
  echo "👉 Fix .env and retry."
  exit 1
fi

# ------------------------------------------------------------
# Defaults
# ------------------------------------------------------------
APP_PORT="${APP_PORT:-8080}"
LOG_PATH="${LOG_PATH:-$PROJECT_ROOT/logs}"

mkdir -p "$LOG_PATH"

# ------------------------------------------------------------
# Startup summary (sanitized)
# ------------------------------------------------------------
echo "--------------------------------------------------"
echo "🚀 Starting World Traveler Bucketlist (local)"
echo "--------------------------------------------------"
echo "APP_PORT      : $APP_PORT"
echo "DB_HOST       : $DB_HOST"
echo "DB_PORT       : $DB_PORT"
echo "DB_NAME       : $DB_NAME"
echo "DB_USER       : $DB_USER"
echo "LOG_PATH      : $LOG_PATH"
echo "JWT_SECRET    : [HIDDEN]"
echo "--------------------------------------------------"

# ------------------------------------------------------------
# Verify backend jar exists
# ------------------------------------------------------------
JAR_FILE="$(ls backend/target/*.jar 2>/dev/null || true)"

if [[ -z "$JAR_FILE" ]]; then
  echo "❌ ERROR: Backend jar not found in backend/target/"
  echo "👉 Run: bash scripts/build-all.sh"
  exit 1
fi

# ------------------------------------------------------------
# Run application
# ------------------------------------------------------------
exec java \
  -Dserver.port="$APP_PORT" \
  -Dlogging.file.path="$LOG_PATH" \
  -jar "$JAR_FILE"