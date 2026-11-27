# ---------- Etapa 1: compilar el .war con Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Primero solo el pom para aprovechar la caché de capas de Docker
COPY pom.xml .
RUN mvn -B -q dependency:go-offline || true

COPY src ./src
# Los tests se ejecutan con "mvn test" en local; aquí solo empaquetamos
RUN mvn -B -q clean package -DskipTests

# ---------- Etapa 2: desplegar en Tomcat ----------
FROM tomcat:10.1-jdk17
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /build/target/ROOT.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
