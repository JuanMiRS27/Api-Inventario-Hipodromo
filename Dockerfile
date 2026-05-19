FROM eclipse-temurin:17-jdk-jammy

WORKDIR /app
COPY .mvn .mvn
COPY mvnw mvnw
COPY pom.xml pom.xml
RUN chmod +x mvnw && ./mvnw -q -DskipTests dependency:go-offline

COPY src src
RUN ./mvnw -q -DskipTests clean package

EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/target/api-inventario-0.0.1-SNAPSHOT.jar"]
