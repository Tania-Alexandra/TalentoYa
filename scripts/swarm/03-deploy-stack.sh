#!/usr/bin/env bash
set -euo pipefail

# Despliega el stack 'talentoya' en Docker Swarm.
# Uso:
#   ./scripts/swarm/03-deploy-stack.sh [STACK_NAME]

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "${SCRIPT_DIR}/../.." && pwd)"
cd "${ROOT_DIR}"

STACK_NAME="${1:-talentoya}"
export DOCKER_REGISTRY="${DOCKER_REGISTRY:-duoc}"
export IMAGE_TAG="${IMAGE_TAG:-1.0.0}"

if [[ -f .env ]]; then
  while IFS='=' read -r name value; do
    value="${value%$'\r'}"
    if [[ "${name}" =~ ^[A-Za-z_][A-Za-z0-9_]*$ && -z "${!name:-}" ]]; then
      export "${name}=${value}"
    fi
  done < .env
fi

if [[ -z "${POSTGRES_PASSWORD:-}" ]]; then
  echo "Configura POSTGRES_PASSWORD en .env antes de desplegar." >&2
  exit 1
fi

# Si se usan imagenes locales ('duoc'), evita consultar un registry remoto.
if [[ -n "${RESOLVE_IMAGE:-}" ]]; then
  RESOLVE_FLAG="${RESOLVE_IMAGE}"
elif [[ "${DOCKER_REGISTRY}" == "duoc" ]]; then
  RESOLVE_FLAG="never"
else
  RESOLVE_FLAG="changed"
fi

echo "Desplegando stack '${STACK_NAME}' en Docker Swarm (resolve-image=${RESOLVE_FLAG})..."
docker stack deploy -c docker-compose.yml -c docker-compose.local-postgres.yml --resolve-image "${RESOLVE_FLAG}" "${STACK_NAME}"

echo ""
echo "=== Servicios del stack '${STACK_NAME}' ==="
docker stack services "${STACK_NAME}"

echo ""
echo "=== Tareas (contenedores) desplegadas ==="
docker stack ps "${STACK_NAME}" --no-trunc
