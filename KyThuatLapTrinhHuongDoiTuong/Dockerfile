FROM node:24-alpine AS frontend
WORKDIR /web
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM eclipse-temurin:21-jdk-alpine AS backend
WORKDIR /app
COPY backend/ ./
COPY --from=frontend /web/dist/ src/main/resources/static/
RUN chmod +x gradlew && ./gradlew --no-daemon bootJar

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S sporthub && adduser -S sporthub -G sporthub
COPY --from=backend /app/build/libs/sporthub.jar app.jar
USER sporthub
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
