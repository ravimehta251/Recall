FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 recall \
    && mkdir -p /var/cache/recall/onnx /var/cache/recall/djl \
    && chown -R recall:recall /var/cache/recall
COPY --from=build /workspace/target/recall-backend-*.jar app.jar
ENV EMBEDDING_CACHE_DIR=/var/cache/recall/onnx \
    DJL_CACHE_DIR=/var/cache/recall/djl
USER recall
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
