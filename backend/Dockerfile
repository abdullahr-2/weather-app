# ---- Build stage: compile the Spring Boot jar with the Maven wrapper ----
FROM eclipse-temurin:25-jdk AS build
WORKDIR /src

# Copy only the build files first so dependencies are cached between builds
# (they're re-downloaded only when pom.xml changes, not on every code change).
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline

COPY src src
# Tests run locally (./mvnw test); skipping them here keeps the image build fast.
RUN ./mvnw -q -B package -DskipTests

# ---- Run stage: just a JRE and the jar (smaller image, no build tools) ----
FROM eclipse-temurin:25-jre
WORKDIR /app

# Don't run as root. /app/data holds the H2 database file (mounted as a volume).
RUN useradd --system --no-create-home app && mkdir -p /app/data && chown app /app/data
COPY --from=build /src/target/*.jar app.jar
USER app

EXPOSE 8080
# Exec form: Java is PID 1 and receives SIGTERM from "docker compose down",
# so Spring shuts down gracefully and H2 writes everything to disk.
ENTRYPOINT ["java", "-jar", "app.jar"]
