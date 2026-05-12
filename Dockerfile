# =====================================================
# Multi-stage Dockerfile for Photos_app (O8 - 4 points)
# =====================================================

# ---- Stage 1: build ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# Copy gradle wrapper + build files first (so layer is cached)
COPY gradle gradle
COPY gradlew settings.gradle build.gradle ./
RUN chmod +x gradlew && ./gradlew --no-daemon dependencies || true

# Now copy sources and build
COPY src src
RUN ./gradlew --no-daemon clean bootJar -x test

# ---- Stage 2: runtime ----
FROM eclipse-temurin:21-jre
WORKDIR /app

# Add a non-root user
RUN useradd -ms /bin/bash photos && mkdir -p /app/uploads && chown -R photos:photos /app
USER photos

COPY --from=build /workspace/build/libs/*.jar app.jar

EXPOSE 8080
ENV JAVA_OPTS=""

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
