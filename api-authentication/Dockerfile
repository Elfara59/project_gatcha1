# Étape 1 : Construction (Build)
# On utilise une image Maven officielle fiable
FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Étape 2 : Exécution
# CHANGEMENT ICI : On utilise la version standard (plus sûre que Alpine sur Mac)
FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java","-jar","app.jar"]