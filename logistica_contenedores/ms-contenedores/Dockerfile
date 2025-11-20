# Etapa 1: Build
FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /app

# Copiar pom.xml del parent y del módulo
COPY pom.xml ./pom.xml
COPY ms-contenedores/pom.xml ./ms-contenedores/pom.xml
COPY ms-contenedores/src ./ms-contenedores/src

# Compilar el proyecto
WORKDIR /app/ms-contenedores
RUN mvn clean package spring-boot:repackage -DskipTests

# Etapa 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copiar el JAR compilado
COPY --from=build /app/ms-contenedores/target/*.jar app.jar

# Exponer el puerto
EXPOSE 8082

# Variables de entorno para timezone
ENV TZ=UTC
ENV JAVA_OPTS="-Duser.timezone=UTC"

# Ejecutar la aplicación
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
