# syntax=docker/dockerfile:1
# Build context is the "src" folder (see docker-compose.yml), same as the original layout.

FROM eclipse-temurin:21-jre AS base
RUN useradd --create-home --shell /usr/sbin/nologin app && mkdir /data && chown app /data
USER app
WORKDIR /app
EXPOSE 8080
EXPOSE 8081
EXPOSE 9090

FROM maven:3.9-eclipse-temurin-21 AS build
ARG SKIP_TESTS=true
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -pl services/discount/discount-grpc -am compile -DskipTests=$SKIP_TESTS

FROM build AS publish
ARG SKIP_TESTS=true
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -pl services/discount/discount-grpc -am package -DskipTests=$SKIP_TESTS

FROM base AS final
WORKDIR /app
COPY --from=publish /src/services/discount/discount-grpc/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
