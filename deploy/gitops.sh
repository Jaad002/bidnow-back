#!/usr/bin/env bash
# Cambia lo que hay desplegado escribiendo en la rama "gitops", que vigila Argo CD.
#
#   deploy/gitops.sh staging <repositorio-de-imagen> <etiqueta>   nueva version en staging
#   deploy/gitops.sh promover                                     lo de staging pasa a produccion
#   deploy/gitops.sh revertir                                     produccion vuelve a la version anterior
#
# Cada entorno guarda su propia copia del chart: produccion recibe exactamente lo
# que se probo en staging, y un cambio en main no la afecta hasta promoverlo.
set -euo pipefail

ACTION=${1:?Indica staging, promover o revertir}
ROOT=$(git rev-parse --show-toplevel)
WORK=$(mktemp -d)
cleanup() {
  git -C "$ROOT" worktree remove --force "$WORK" 2>/dev/null || true
  git -C "$ROOT" branch -qD gitops-nueva 2>/dev/null || true
}
trap cleanup EXIT

if git -C "$ROOT" fetch -q origin gitops 2>/dev/null; then
  git -C "$ROOT" worktree add -q --detach "$WORK" FETCH_HEAD
else
  git -C "$ROOT" worktree add -q --detach "$WORK"
  git -C "$WORK" checkout -q --orphan gitops-nueva
  git -C "$WORK" rm -rfq .
fi
cd "$WORK"

case "$ACTION" in
  staging)
    REPOSITORY=${2:?Falta el repositorio de la imagen}
    TAG=${3:?Falta la etiqueta}
    rm -rf staging
    cp -r "$ROOT/deploy/chart" staging
    printf 'image:\n  repository: "%s"\n  tag: "%s"\n' "$REPOSITORY" "$TAG" > staging/image.yaml
    MESSAGE="staging: $TAG"
    ;;
  promover)
    [ -f staging/image.yaml ] || { echo "Todavia no hay nada en staging" >&2; exit 1; }
    rm -rf production
    cp -r staging production
    MESSAGE="production: $(sed -n 's/.*tag: "\(.*\)"/\1/p' production/image.yaml)"
    ;;
  revertir)
    PREVIOUS=$(git log -2 --format=%H -- production | sed -n 2p)
    [ -n "$PREVIOUS" ] || { echo "Produccion no tiene una version anterior" >&2; exit 1; }
    rm -rf production
    git checkout -q "$PREVIOUS" -- production
    MESSAGE="production: vuelve a $(sed -n 's/.*tag: "\(.*\)"/\1/p' production/image.yaml)"
    ;;
  *) echo "Accion desconocida: $ACTION" >&2; exit 1 ;;
esac

git add -A
if git diff --cached --quiet; then echo "Sin cambios"; exit 0; fi
git -c user.name=bidnow-bot -c user.email=bidnow-bot@users.noreply.github.com commit -qm "$MESSAGE"
git push -q origin HEAD:refs/heads/gitops
echo "$MESSAGE"
