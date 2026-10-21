FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
ARG SERVICE=notification-service
ARG APP_PORT=8083

COPY . .
RUN mvn -B -pl apps/${SERVICE} -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
ARG SERVICE=notification-service
ARG APP_PORT=8083

COPY --from=build /workspace/apps/${SERVICE}/target/${SERVICE}-1.0-SNAPSHOT.jar app.jar

EXPOSE ${APP_PORT}
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
