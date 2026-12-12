# ---- Build stage: compile the Spring Boot JAR ----
FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app

# Copy the Maven wrapper first for better layer caching
COPY .mvn/ .mvn/
COPY mvnw mvnw.cmd pom.xml ./
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

# Copy sources and build (skip tests; run them in CI)
COPY src/ src/
RUN ./mvnw -B package -DskipTests

# ---- Runtime stage: slim JRE image ----
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
USER spring

COPY --from=build /app/target/expense-tracker-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
