# BidNow back: pruebas y despliegue

La infraestructura (Terraform, Ansible, Argo CD) y la guía de puesta en marcha están en el
repositorio [`bidnow-infra`](https://github.com/Jaad002/bidnow-infra).

## Qué hay aquí

| Archivo | Para qué |
|---|---|
| `.github/workflows/ci.yml` | Comprueba cada pull request: tests, seguridad, chart e imagen |
| `.github/workflows/cd.yml` | Al fusionar en `main`: repite el CI, publica la imagen y la lleva a staging |
| `.github/workflows/produccion.yml` | Botón para pasar a producción o volver atrás |
| `deploy/chart/` | Cómo se ejecuta BidNow en Kubernetes (Helm) |
| `deploy/gitops.sh` | Escribe en la rama `gitops`, que vigila Argo CD |
| `scripts/smoke.py` | Comprueba la aplicación tras desplegar |

## Probar en local (gratis)

En WSL, con Docker encendido:

```bash
docker build -t bidnow-backend:local back-endArqHexagonal
bash deploy/local/probar.sh bidnow-backend:local
```

Crea un Kubernetes temporal, despliega BidNow con sus bases de datos, lo comprueba y lo borra.
Con `--mantener` lo deja encendido; se explora con `docker exec bidnow-k3s kubectl get pods`.

## Cambiar la API

Primero `openapi.yaml`, luego los tests y el código. `OpenApiContractTest` falla si no coinciden.
