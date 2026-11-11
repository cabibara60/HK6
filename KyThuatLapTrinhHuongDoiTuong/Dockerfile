FROM node:24-alpine AS frontend
WORKDIR /web
COPY app_frontend/package.json app_frontend/package-lock.json ./
RUN npm ci
COPY app_frontend/ ./
RUN npm run build

FROM eclipse-temurin:21-jdk-alpine AS backend
WORKDIR /app
COPY app_backend/ ./
COPY --from=frontend /web/dist/ src/main/resources/static/
RUN --mount=type=cache,id=sporthub-gradle,target=/root/.gradle,sharing=locked \
    chmod +x gradlew && ./gradlew --no-daemon --gradle-user-home /root/.gradle bootJar

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S sporthub && adduser -S sporthub -G sporthub
COPY --from=backend /app/build/libs/sporthub.jar app.jar
USER sporthub
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
