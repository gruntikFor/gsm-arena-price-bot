FROM gradle:7.6-jdk17 AS build
WORKDIR /app
COPY . .
RUN gradle clean && gradle build --no-daemon -x detekt

FROM amazoncorretto:17.0.18-al2023
COPY --from=build /app/build/libs /app
WORKDIR /app
run chmod +x gsm-arena-bot.jar
ENTRYPOINT ["java", "-jar", "gsm-arena-bot.jar", "--spring.profiles.active=docker"]