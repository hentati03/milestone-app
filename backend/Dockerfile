# Compilation
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src src
# Les tests utilisent Testcontainers, donc Docker : ils se lancent hors de l'image avec « mvn test ».
RUN mvn -q -B package -DskipTests

# Exécution
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S milestone && adduser -S milestone -G milestone
COPY --from=build /app/target/milestone-*.jar app.jar
USER milestone
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
