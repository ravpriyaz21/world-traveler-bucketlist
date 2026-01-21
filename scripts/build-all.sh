#!/usr/bin/env bash
set -euo pipefail

BASE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

echo "Building frontend..."
cd "${BASE_DIR}/frontend"
npm ci
npm run build

echo "Copying frontend dist into backend static..."
rm -rf "${BASE_DIR}/backend/src/main/resources/static"
mkdir -p "${BASE_DIR}/backend/src/main/resources/static"
cp -r "${BASE_DIR}/frontend/dist/"* "${BASE_DIR}/backend/src/main/resources/static/"

echo "Building backend jar..."
cd "${BASE_DIR}/backend"
mvn -q -DskipTests package

echo "Build complete. Jar is at backend/target/world-traveler-bucketlist-1.0.0.jar"