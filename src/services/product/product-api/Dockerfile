
# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /workspace

# Copy the complete Maven multi-module project
COPY . .

# Build product-api and its required Maven modules
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -pl services/product/product-api -am clean package -DskipTests


# Stage 2: Runtime
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copy generated JAR
COPY --from=build /workspace/services/product/product-api/target/*.jar app.jar

# Start application
ENTRYPOINT ["java", "-jar", "app.jar"]
