# Build stage
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn --batch-mode --no-transfer-progress clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 javapulse
COPY --from=build /workspace/target/javapulse-0.1.0-SNAPSHOT.jar app.jar
USER javapulse
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
