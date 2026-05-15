FROM gradle:8.5-jdk17 AS build
COPY . /app
WORKDIR /app
RUN gradle build --no-daemon -x test
FROM openjdk:17-slim
COPY --from=build /app/build/libs/*.jar /app.jar
COPY --from=build /app/uploads /uploads
EXPOSE 8080
CMD ["java", "-jar", "/app.jar"]
