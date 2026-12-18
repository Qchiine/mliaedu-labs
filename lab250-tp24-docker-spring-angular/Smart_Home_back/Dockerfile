# Etape 1 : construction du jar avec Maven et JDK 17
FROM maven:3.8.4-openjdk-17 AS builder
WORKDIR /app

# Les dependances sont resolues avant la copie des sources : tant que le
# pom.xml ne change pas, ce cache est reutilise d une construction a l autre.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

# Etape 2 : image finale, sans Maven ni code source
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=builder /app/target/*.jar app.jar
USER app
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]