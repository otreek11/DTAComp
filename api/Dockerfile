# syntax=docker/dockerfile:1

# ---------- build ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -q -B dependency:go-offline

COPY src/ src/
RUN ./mvnw -q -B package -DskipTests && cp target/*.jar app.jar

# ---------- runtime ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Pré-cria os diretórios de volumes (imagens e pdf) com permissão do usuário não-root
RUN groupadd --system app && useradd --system --gid app --home /app app \
    && mkdir -p /app/storage/imagens /app/storage/pdf \
    && chown -R app:app /app
USER app

COPY --from=build --chown=app:app /workspace/app.jar app.jar

ENV PORT=8080 \
    STORAGE_ROOT=/app/storage \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
