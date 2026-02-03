FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
# Copiamos solo lo necesario para descargar dependencias (optimiza caché)
COPY pom.xml .
COPY src ./src
# Compilamos y generamos el .jar
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jdk
# Install curl for health checks
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY target/*.jar app.jar
# Use a more secure random number generator configuration
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]