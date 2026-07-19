# syntax=docker/dockerfile:1

# ---------------------------------------------------------------------------
# Stage 1 — build the WAR (no local Maven/JDK required)
# ---------------------------------------------------------------------------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Cache dependencies separately from source so code changes don't re-download.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------------------------------------------------------------------------
# Stage 2 — runtime (Tomcat 10.1 = Servlet 6.0 / Jakarta EE 10)
# ---------------------------------------------------------------------------
FROM tomcat:10.1-jdk17-temurin

# curl is used by the container healthcheck below.
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# Drop Tomcat's bundled apps and deploy our WAR as ROOT so contextPath stays "/".
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/cashew-supply-chain.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

HEALTHCHECK --interval=15s --timeout=5s --start-period=60s --retries=5 \
    CMD curl -f http://localhost:8080/api/health || exit 1

# Inherits the base image's CMD ["catalina.sh", "run"].
