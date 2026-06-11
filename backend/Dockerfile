FROM eclipse-temurin:17-jre
WORKDIR /app

# Use host-built jar to avoid Maven network issues inside Docker build.
COPY target/*.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
