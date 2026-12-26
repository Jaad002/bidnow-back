#!/usr/bin/env bash
# Prueba el chart en un Kubernetes (k3s) temporal dentro de Docker.
# Uso, desde la raiz del repo en Linux o WSL:  ./deploy/local/probar.sh <imagen:etiqueta>
# Anade --mantener para dejar el cluster encendido y poder explorarlo.
set -euo pipefail

IMAGE=${1:?Indica la imagen, por ejemplo bidnow-backend:ci-test}
KEEP=${2:-}
CLUSTER=bidnow-k3s
ROOT=$(cd "$(dirname "$0")/../.." && pwd)
K="docker exec -i $CLUSTER kubectl"

cleanup() { [ "$KEEP" = "--mantener" ] || docker rm -fv "$CLUSTER" >/dev/null 2>&1 || true; }
trap cleanup EXIT

docker rm -fv "$CLUSTER" >/dev/null 2>&1 || true
docker run -d --privileged --name "$CLUSTER" rancher/k3s:v1.37.4-k3s1 server >/dev/null

echo "==> Esperando al cluster"
for _ in $(seq 60); do $K get crd ingressroutes.traefik.io >/dev/null 2>&1 && break; sleep 2; done

echo "==> Cargando imagenes"
docker image inspect mysql:8.0 mongo:7 >/dev/null 2>&1 || { docker pull -q mysql:8.0; docker pull -q mongo:7; }
docker save "$IMAGE" mysql:8.0 mongo:7 | docker exec -i "$CLUSTER" ctr -n k8s.io images import - >/dev/null

echo "==> Creando secretos de un solo uso y bases de datos"
$K create secret generic bidnow-secrets \
  --from-literal=DB_PASSWORD="$(openssl rand -hex 16)" \
  --from-literal=JWT_SECRET="$(openssl rand -base64 32)" \
  --from-literal=SENDGRID_API_KEY=dummy \
  --from-literal=EMAIL_FROM=bidnow@example.com \
  --from-literal=SPRING_DATA_MONGODB_URI=mongodb://mongo:27017/chat >/dev/null
$K apply -f - < "$ROOT/deploy/local/databases.yaml" >/dev/null
$K wait --for=condition=available deployment/mysql deployment/mongo --timeout=120s

echo "==> Desplegando BidNow"
docker run --rm -v "$ROOT/deploy/chart:/chart:ro" alpine/helm:4.2.4 template bidnow /chart \
  -f /chart/values-local.yaml \
  --set "image.repository=${IMAGE%:*},image.tag=${IMAGE##*:}" | $K apply -f -
$K rollout status deployment/bidnow --timeout=240s || { $K get pods; $K logs deployment/bidnow --tail=40; exit 1; }

echo "==> Comprobando a traves del Ingress"
IP=$(docker inspect -f '{{range .NetworkSettings.Networks}}{{.IPAddress}}{{end}}' "$CLUSTER")
for _ in $(seq 30); do curl -fsS -o /dev/null -H 'X-Bidnow-Env: local' "http://$IP/v1/articles" 2>/dev/null && break; sleep 2; done
python3 "$ROOT/scripts/smoke.py" "http://$IP" --header 'X-Bidnow-Env: local'
