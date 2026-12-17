# Stage 1: build the jar
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Dependencies are cached until pom.xml changes
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
# Tests need running databases, so they are skipped here
RUN mvn -B -q clean package -DskipTests

# Stage 2: run it on a Java runtime only
FROM eclipse-temurin:17-jre
WORKDIR /app

RUN useradd --system --no-create-home spring
COPY --from=build /app/target/*.jar app.jar
USER spring

EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
