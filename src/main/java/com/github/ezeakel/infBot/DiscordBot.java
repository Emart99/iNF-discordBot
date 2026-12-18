package com.github.ezeakel.infBot;

import com.github.ezeakel.infBot.Utils.YtCipherContainer;
import discord4j.core.DiscordClientBuilder;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.object.presence.ClientActivity;
import discord4j.core.object.presence.ClientPresence;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;

public class DiscordBot {
    public static void main(String[] args) throws Exception {
        final Properties env = loadEnv();
        if (!Files.exists(Path.of("/.dockerenv"))) {
            final YtCipherContainer ytCipher = new YtCipherContainer();
            ytCipher.start();
            Runtime.getRuntime().addShutdownHook(new Thread(ytCipher::stop));
        }
        final String token = Objects.requireNonNull(env.getProperty("DISCORD_TOKEN"), "Falta DISCORD_TOKEN");
        final GatewayDiscordClient client = DiscordClientBuilder.create(token).build()
                .gateway()
                .setInitialPresence(ignore -> ClientPresence.online(ClientActivity.playing("\uD83D\uDE17\uD83D\uDC4C\uD83D\uDEAC")))
                .login()
                .block();
        new GlobalCommandRegistrar(client.getRestClient(), client, env.getProperty("YOUTUBE_REFRESH_TOKEN", ""), env.getProperty("YOUTUBE_CIPHER_URL", "")).run();
    }

    private static Properties loadEnv() throws IOException {
        final Properties env = new Properties();
        final Path file = Path.of(".env");
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                env.load(reader);
            }
        }
        env.putAll(System.getenv());
        return env;
    }
}
