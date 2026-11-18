FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src ./src
# H2 integration tests run here. PostgreSQL tests require a Docker host and are
# run separately on the developer machine; no Docker socket enters this image.
RUN mvn -B -ntp verify

FROM eclipse-temurin:21-jre-jammy AS runtime
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && groupadd --gid 10001 garage \
    && useradd --uid 10001 --gid garage --no-create-home --shell /usr/sbin/nologin garage
WORKDIR /app
COPY --from=build --chown=garage:garage /build/target/*.jar app.jar
USER garage
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
