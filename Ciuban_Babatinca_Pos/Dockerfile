#################################################################
# 1. Phase: Build mit Maven                                    #
#################################################################
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app

# 1.1. pom.xml und Quellcode kopieren
COPY pom.xml .
COPY src ./src

# 1.2. Projekt bauen und Jar erzeugen (Tests überspringen)
RUN mvn clean package -DskipTests

#################################################################
# 2. Phase: Laufzeit‐Image, nur das fertige JAR                #
#################################################################
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

# 2.1. Nur das erzeugte JAR aus der builder‐Stage übernehmen
COPY --from=builder /app/target/Ciuban_Babatinca_Pos-0.0.1-SNAPSHOT.jar ./app.jar

# 2.2. Port freigeben (Spring Boot läuft auf 8080)
EXPOSE 8080

# 2.3. Anwendung starten
ENTRYPOINT ["java", "-jar", "app.jar"]
