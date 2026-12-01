# Imagen del BackEnd (Spring Boot + Java 17) para desplegar en Render como "Web Service" con Docker.
# Etapa 1: compila el .jar con Maven. Etapa 2: imagen ligera solo con Java para ejecutarlo.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
# Limita la memoria de Maven para que no se agote en el plan gratuito de Render
ENV MAVEN_OPTS="-Xmx384m"
COPY pom.xml .
COPY src ./src
# Las pruebas se omiten aquí (se corren en local con ./mvnw test); la base de datos no existe durante la construcción
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Render define PORT; la aplicación lo lee en server.port. Memoria limitada del plan gratuito (512 MB).
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
