FROM node:22-alpine AS frontend
WORKDIR /build
COPY app_frontend/package*.json ./
RUN npm ci --no-fund --no-audit
COPY app_frontend/ ./
ARG VITE_DEMO_MODE=false
ENV VITE_DEMO_MODE=$VITE_DEMO_MODE
RUN npm test && npm run build

FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /build
COPY app_backend/pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY app_backend/src ./src
# PostgreSQL Testcontainers run separately with Docker access.
RUN mvn -B -ntp verify

FROM eclipse-temurin:21-jre-jammy
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl nginx \
    && ln -sf /dev/stderr /var/log/nginx/error.log \
    && groupadd --gid 10001 garage \
    && useradd --uid 10001 --gid garage --no-create-home --shell /usr/sbin/nologin garage \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=backend /build/target/*.jar /app/app.jar
COPY --from=frontend /build/dist /usr/share/nginx/html
COPY app_frontend/nginx.conf /etc/nginx/nginx.conf
COPY docker-entrypoint.sh /app/docker-entrypoint.sh
RUN sed -i 's/\r$//' /app/docker-entrypoint.sh
ENV SERVER_ADDRESS=127.0.0.1 PORT=8081
USER garage
EXPOSE 8080
ENTRYPOINT ["/bin/bash", "/app/docker-entrypoint.sh"]
