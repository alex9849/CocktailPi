# CocktailPi demo image: runs CocktailPi in demo mode (no GPIO access, pumps are simulated).
# Published as alex9849/cocktailpi on Docker Hub and used for the public demo (see render.yaml).
#
# Build from the repository root:
#   docker build -f script/demo/Dockerfile --build-arg VERSION=1.2.3 -t alex9849/cocktailpi .
# Run:
#   docker run -p 8080:8080 alex9849/cocktailpi

# ---- Build: frontend + backend -> server.jar ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY . .
# Optional: version shown in the UI (defaults to the version in the pom)
ARG VERSION=
RUN if [ -n "$VERSION" ]; then \
        mvn -B -q versions:set -DnewVersion="$VERSION" -DgenerateBackupPoms=false; \
    fi \
    && mvn -B -P prod -DskipTests package

# ---- Runtime ----
FROM eclipse-temurin:21-jre
# python3 + venv are needed for "execute python" event actions
RUN apt-get update \
    && apt-get install -y --no-install-recommends python3 python3-venv python3-pip \
    && rm -rf /var/lib/apt/lists/*

ENV TZ=Europe/Berlin
# Keep memory usage low enough for small (512 MB) free hosting instances.
# MALLOC_ARENA_MAX limits glibc malloc arenas (saves ~120 MB of native memory).
ENV MALLOC_ARENA_MAX=2
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60 -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:ReservedCodeCacheSize=48m -Xss512k"

WORKDIR /app
COPY --from=build /src/backend/target/server.jar /app/server.jar
# Overrides the bundled config (demo mode, port from $PORT)
COPY script/demo/application.properties /app/application.properties

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/server.jar"]
