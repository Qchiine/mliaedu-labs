# Image de construction commune au trois instances book-service
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app && apk add --no-cache wget
COPY --from=builder /app/target/*.jar app.jar
USER app
EXPOSE 8081 8083 8084
ENTRYPOINT ["java", "-jar", "app.jar"]