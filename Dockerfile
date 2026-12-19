FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN ./gradlew dependencies --no-daemon -q -Dorg.gradle.jvmargs=-Xmx512m
COPY src src
RUN ./gradlew installDist --no-daemon -q -Dorg.gradle.jvmargs=-Xmx512m
ADD https://github.com/yt-dlp/yt-dlp/releases/latest/download/yt-dlp_linux /yt-dlp
RUN chmod +x /yt-dlp

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/install/Discord4jTest .
COPY --from=build /yt-dlp /usr/local/bin/yt-dlp
ENTRYPOINT ["bin/Discord4jTest"]
