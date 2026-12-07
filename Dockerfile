FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY Backend/pom.xml Backend/
COPY Backend/rest-api/pom.xml Backend/rest-api/
COPY Backend/server/pom.xml Backend/server/
RUN mvn -B -q dependency:go-offline -pl Backend/server -am || true
COPY Backend Backend
RUN mvn -B -q package -DskipTests -pl Backend/server -am

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S airport && adduser -S airport -G airport
USER airport
COPY --from=build /app/Backend/server/target/airport-si.jar app.jar
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health/readiness || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
