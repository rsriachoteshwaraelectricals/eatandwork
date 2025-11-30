FROM openjdk:21-jdk-slim
WORKDIR /app
COPY build/libs/auth-service-1.0.0.jar auth-service.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "auth-service.jar"]