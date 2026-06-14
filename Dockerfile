# ============================================================================
# Shared Dockerfile for all ITSM Platform services
# ============================================================================
# Each service passes SERVICE_NAME as a build arg.
# The JAR must already exist at target/${SERVICE_NAME}-1.0.0-SNAPSHOT.jar
# ============================================================================

FROM eclipse-temurin:21-jre-alpine

ARG SERVICE_NAME
ENV SERVICE_NAME=${SERVICE_NAME}

RUN addgroup -S itsm && adduser -S itsm -G itsm

RUN mkdir -p /app && chown itsm:itsm /app

WORKDIR /app

# Copy the pre-built JAR from the service's target directory
COPY target/${SERVICE_NAME}-1.0.0-SNAPSHOT.jar /app/app.jar

# Ensure itsm user owns the jar
RUN chown itsm:itsm /app/app.jar

USER itsm

# Health check via Actuator
HEALTHCHECK --interval=15s --timeout=5s --retries=5 --start-period=60s \
  CMD wget -qO- http://localhost:${SERVER_PORT:-8080}/actuator/health || exit 1

ENTRYPOINT ["java", \
  "-XX:+UseZGC", \
  "-XX:MaxRAMPercentage=70.0", \
  "-XX:+ExitOnOutOfMemoryError", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "/app/app.jar"]
