# Stage 1: Build
FROM maven:3.9.11-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src src
RUN mvn -B -q -DskipTests package

# Stage 2: Lightweight runtime
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

RUN useradd --system --uid 10001 recall \
    && mkdir -p /var/cache/recall/onnx \
                /var/cache/recall/djl \
    && chown -R recall:recall /var/cache/recall

COPY --from=build --chown=recall:recall \
    /workspace/target/recall-backend-*.jar app.jar

ENV EMBEDDING_CACHE_DIR=/var/cache/recall/onnx \
    DJL_CACHE_DIR=/var/cache/recall/djl \
    JAVA_TOOL_OPTIONS="-Xms32m -Xmx256m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xss512k"

USER recall

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]