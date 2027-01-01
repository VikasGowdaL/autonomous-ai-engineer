FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 appuser && mkdir -p /workspace && chown appuser:appuser /workspace
COPY --from=build /app/target/*.jar app.jar
USER appuser
EXPOSE 8080
ENV AGENT_WORKSPACE_ROOT=/workspace
ENTRYPOINT ["java","-jar","/app/app.jar"]