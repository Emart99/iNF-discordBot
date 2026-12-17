package com.github.ezeakel.infBot.Utils;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.IOException;

import static java.lang.ProcessBuilder.Redirect.DISCARD;

@Component
@Profile("!docker")
public class YtCipherContainer {
    private static final String CONTAINER_NAME = "yt-cipher";

    @PostConstruct
    public void start() throws InterruptedException {
        if (!isDockerRunning() && run("open", "-a", "Docker")) {
            System.out.println("Esperando a que levante Docker...");
            for (int i = 0; i < 90 && !isDockerRunning(); i++) {
                Thread.sleep(1000);
            }
        }
        if (run("docker", "start", CONTAINER_NAME)
                || run("docker", "run", "-d", "--name", CONTAINER_NAME, "-p", "8001:8001", "ghcr.io/kikkia/yt-cipher:master")) {
            System.out.println("yt-cipher levantado");
        } else {
            System.out.println("No se pudo levantar yt-cipher, la musica de youtube puede fallar");
        }
    }

    @PreDestroy
    public void stop() {
        run("docker", "stop", "-t", "1", CONTAINER_NAME);
    }

    private boolean isDockerRunning() {
        return run("docker", "info");
    }

    private boolean run(String... command) {
        try {
            return new ProcessBuilder(command).redirectOutput(DISCARD).redirectError(DISCARD).start().waitFor() == 0;
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }
}
