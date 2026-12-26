# ---------- Etapa 1: compilar ----------
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
# El pom se copia antes que el código: si no cambia, Docker reutiliza las dependencias en caché.
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src ./src
# Los tests ya se han ejecutado en el pipeline, antes de construir la imagen.
RUN mvn -B -ntp clean package -Dmaven.test.skip=true

# ---------- Etapa 2: ejecutar (solo JRE, sin Maven ni código fuente) ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# Parches de seguridad del sistema publicados despues de la imagen base.
RUN apk upgrade --no-cache
# Usuario sin privilegios. UID numérico para que Kubernetes pueda aplicar runAsNonRoot.
RUN addgroup -g 10001 app && adduser -D -u 10001 -G app app \
    && mkdir -p /app/uploads && chown app:app /app/uploads
COPY --from=build /app/target/*.jar app.jar
USER 10001:10001
EXPOSE 8080
# La JVM ajusta su memoria al límite del contenedor.
# Las subastas cierran en hora de España; sin esto el contenedor usaría UTC.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-Duser.timezone=Europe/Madrid", "-jar", "app.jar"]
