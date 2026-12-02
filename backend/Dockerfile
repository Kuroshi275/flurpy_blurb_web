# ---------- Етап 1: збірка jar ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# Спершу лише pom.xml - залежності кешуються і не завантажуються при кожній зміні коду
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests

# ---------- Етап 2: легкий образ лише з JRE ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /app/target/flurpy-backend.jar app.jar
USER app
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=postgres,prod
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
