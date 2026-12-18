FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN ./gradlew dependencies --no-daemon -q -Dorg.gradle.jvmargs=-Xmx512m
COPY src src
RUN ./gradlew installDist --no-daemon -q -Dorg.gradle.jvmargs=-Xmx512m

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/install/Discord4jTest .
ENTRYPOINT ["bin/Discord4jTest"]
