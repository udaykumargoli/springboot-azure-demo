# Build the executable Spring Boot JAR
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

# Run the JAR on a smaller Java runtime image
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/employee-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENV PORT=8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
