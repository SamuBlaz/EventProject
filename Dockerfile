# Etapa 1: compilar
FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn/ .mvn/
COPY src ./src
RUN chmod +x mvnw && ./mvnw package -DskipTests -B

# Etapa 2: ejecutar
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
