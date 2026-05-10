# Stage 1: Build
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copia solo il pom per scaricare le dipendenze (cache optimization)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia i sorgenti e compila il JAR
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Crea una directory per il database SQLite (opzionale per la persistenza)
RUN mkdir -p /app/db && chown -R 1000:1000 /app

# Copia il JAR compilato dallo stage precedente
COPY --from=build /app/target/VotazioneV3-0.0.1-SNAPSHOT.jar app.jar

# Espone la porta configurata in application.properties
EXPOSE 8080

# Configurazione ambiente
ENV SPRING_DATASOURCE_URL=jdbc:sqlite:/app/db/votazione.db

# Esecuzione dell'applicazione
ENTRYPOINT ["java", "-jar", "app.jar"]
