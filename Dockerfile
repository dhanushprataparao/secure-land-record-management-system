# Stage 1: Build the JAR using pre-installed Maven 3.9 + Java 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run the compiled application
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN mkdir -p /tmp/uploads/documents
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENV PORT=8080
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
