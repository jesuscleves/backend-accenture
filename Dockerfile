# Imagen con Maven y Java para compilar la aplicacion.
FROM maven:3.9.9-eclipse-temurin-21 AS build

# Carpeta de trabajo dentro del contenedor de build.
WORKDIR /workspace
# Primero se copia el pom para aprovechar cache de dependencias.
COPY pom.xml .
# Descarga dependencias antes de copiar el codigo.
RUN mvn -q -DskipTests dependency:go-offline

# Copia el codigo fuente y genera el jar.
COPY src src
RUN mvn -q clean package

# Imagen liviana solo para ejecutar la aplicacion.
FROM eclipse-temurin:21-jre

# Carpeta donde queda el jar final.
WORKDIR /app
# Copia el jar creado en la etapa anterior.
COPY --from=build /workspace/target/franchise-api-0.0.1-SNAPSHOT.jar app.jar

# Puerto interno de la aplicacion.
EXPOSE 8080
# Comando que inicia Spring Boot.
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
