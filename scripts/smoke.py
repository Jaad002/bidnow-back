#!/usr/bin/env python3
"""Prueba rapida tras un despliegue: ¿responde la API y esta cerrado lo que debe estarlo?

Uso: python3 scripts/smoke.py https://mi-dominio [--header 'Nombre: valor']
Solo usa la biblioteca estandar, para poder ejecutarlo en cualquier sitio.
"""
import argparse
import sys
import urllib.error
import urllib.request

# ruta -> codigos aceptados
CHECKS = {
    "/v1/articles": {200, 204},  # publica (204: aun no hay articulos)
    "/ws/info": {200},           # chat
    "/v1/bid": {401, 403},       # exige sesion
    "/actuator/prometheus": {403, 404},  # las metricas no se publican
}


def status(url: str, headers: dict[str, str]) -> int | str:
    try:
        with urllib.request.urlopen(urllib.request.Request(url, headers=headers), timeout=10) as r:
            return r.status
    except urllib.error.HTTPError as e:
        return e.code
    except OSError as e:
        return str(e)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("base_url")
    parser.add_argument("--header", action="append", default=[], metavar="'Nombre: valor'")
    args = parser.parse_args()
    headers = {k.strip(): v.strip() for k, v in (h.split(":", 1) for h in args.header)}

    failed = 0
    for path, accepted in CHECKS.items():
        got = status(args.base_url.rstrip("/") + path, headers)
        ok = got in accepted
        failed += not ok
        print(f"{'OK   ' if ok else 'FALLO'} {path} -> {got}")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
