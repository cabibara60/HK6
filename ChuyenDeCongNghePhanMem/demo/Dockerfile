FROM node:22-alpine AS frontend
WORKDIR /frontend
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-21-alpine AS backend
WORKDIR /backend
COPY backend/pom.xml ./
COPY backend/settings.xml ./settings.xml
COPY backend/src ./src
COPY --from=frontend /frontend/dist ./src/main/resources/static
RUN --mount=type=cache,target=/root/.m2 mvn -s settings.xml -B -ntp package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
ENV SERVER_ADDRESS=0.0.0.0
COPY --from=backend /backend/target/room-booking-demo-1.0.0.jar app.jar
EXPOSE 8080
USER 10001:10001
ENTRYPOINT ["java", "-jar", "app.jar"]
