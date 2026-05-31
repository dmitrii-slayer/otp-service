FROM maven:3.9.9-eclipse-temurin-21-alpine

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

RUN rm -rf src

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "target/otp-service-1.0-SNAPSHOT.jar"]