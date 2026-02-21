FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

COPY target/savings-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 5477

ENTRYPOINT ["java","-jar","app.jar"]