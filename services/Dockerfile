# syntax=docker/dockerfile:1
# Imagem das peças simuladas. Contexto = raiz do repositório (os serviços compilam os .avsc de contracts/avro).
#   docker build -f services/Dockerfile --build-arg SERVICE=ms-core-ledger .
FROM maven:3.10.2-eclipse-temurin-27 AS build
ARG SERVICE
WORKDIR /build
COPY contracts/avro contracts/avro
COPY services/${SERVICE} services/${SERVICE}
RUN --mount=type=cache,target=/root/.m2 mvn -B -q -f services/${SERVICE}/pom.xml -Dmaven.test.skip=true package \
 && cp services/${SERVICE}/target/app.jar /build/app.jar

FROM eclipse-temurin:21-jre-alpine
RUN apk upgrade --no-cache && addgroup -S pix && adduser -S pix -G pix
WORKDIR /app
COPY --from=build /build/app.jar app.jar
USER pix
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
