# BidNow

Casa de subastas de segunda mano: publicas un artículo, la gente puja y, al terminar, el
vendedor y el ganador reciben el contacto del otro. También es un proyecto para aprender
DevOps, de la primera línea de código al servidor.

Aquí está el **back** (la API). La web está en [`bidnow-front`](https://github.com/Jaad002/bidnow-front) y la infraestructura, en [`bidnow-infra`](https://github.com/Jaad002/bidnow-infra).

## Qué hace

- Artículos con foto, categorías, búsqueda y edición. Con pujas, las reglas de la venta ya no cambian.
- Pujas simultáneas seguras: si dos personas pujan a la vez, van en fila y gana la más alta.
- Las subastas se cierran solas y se avisa por correo a quien gana, vende o es superado.
- El precio cambia al instante para todos los que miran la subasta, hayan entrado o no.
- Chat en directo por subasta, para el vendedor y quienes han pujado.
- Administradores que retiran anuncios y bloquean a usuarios.
- Cuentas con email o Google, recuperación de contraseña por correo y freno a quien prueba contraseñas sin parar.

## Con qué está hecho

| Pieza | Tecnología |
|---|---|
| API | Java 21, Spring Boot 4 |
| Datos | MySQL para subastas y cuentas; MongoDB para el chat. En local, H2 en memoria |
| Entrega | Docker, Helm, GitHub Actions y Argo CD |
| Servidor | Kubernetes (k3s) en AWS, creado con Terraform y Ansible |

## Ponerla en marcha

Hace falta Java 21. Para el chat, además, MongoDB:

```bash
docker run --rm -p 27017:27017 mongo:7
```

```bash
cd back-endArqHexagonal
SENDGRID_API_KEY=dummy ./mvnw spring-boot:run    # http://localhost:8080
```

Con esa clave de mentira todo funciona menos el envío de correos. La API se puede explorar en
`http://localhost:8080/swagger-ui/index.html`.

## Administradores

Se registra la cuenta en la web, se pone su correo en la variable `APP_ADMIN_EMAILS` (varios, separados
por comas) y se reinicia. En ese orden: así nadie se hace administrador registrándose con ese correo.
En local hace falta MySQL para probarlo: H2 empieza vacía en cada arranque y la cuenta aún no existiría.

## Tests

```bash
SENDGRID_API_KEY=dummy ./mvnw verify
```

El informe de cobertura queda en `target/site/jacoco/index.html`. Si cambias la API, actualiza
también su contrato (`src/main/resources/openapi.yaml`), porque un test los compara:

```bash
SENDGRID_API_KEY=dummy ./mvnw test -Dtest=OpenApiContractTest -Dopenapi.update=true
```

## Cómo está organizado el código

Arquitectura hexagonal: las reglas de las subastas no saben nada de la base de datos ni de la web.

| Paquete | Contenido |
|---|---|
| `domain` | Los conceptos (artículo, puja, usuario) y los puertos, que dicen qué se necesita |
| `application` | Los casos de uso: una clase por cosa que se puede hacer |
| `infra` | Lo de fuera: API, base de datos, correo, fotos, seguridad |

## Más información

- [Guía de DevOps](docs/devops/README.md): ramas, versiones, calidad y despliegue.
- [Chart de Helm](deploy/chart): cómo se instala en Kubernetes.
