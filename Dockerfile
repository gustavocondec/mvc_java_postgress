# Etapa de construcción: compila el proyecto y empaqueta el JAR
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package spring-boot:repackage

# Etapa de ejecución: imagen mínima con el JAR compilado
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=builder /app/target/employees-mvc-1.0.0.jar app.jar

# Exponer el puerto HTTP de la aplicación web
EXPOSE 8080

ENTRYPOINT ["java","-jar","app.jar"]
