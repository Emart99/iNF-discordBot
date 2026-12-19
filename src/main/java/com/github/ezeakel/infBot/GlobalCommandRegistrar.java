package com.github.ezeakel.infBot;

import com.github.ezeakel.infBot.Audio.MusicManager;
import com.github.ezeakel.infBot.Audio.XAudioSourceManager;
import com.github.ezeakel.infBot.Commands.Command;
import com.github.ezeakel.infBot.Commands.ComplexAudioCommands.*;
import com.github.ezeakel.infBot.Commands.InformativeCommands.HelpCommand;
import com.github.ezeakel.infBot.Commands.SimpleAudioCommands.AutoplayCommand;
import com.github.ezeakel.infBot.Commands.SimpleAudioCommands.PauseCommand;
import com.github.ezeakel.infBot.Commands.SimpleAudioCommands.ResumeCommand;
import com.github.ezeakel.infBot.Commands.SimpleAudioCommands.StopCommand;
import com.github.ezeakel.infBot.Commands.SimpleTextCommands.*;
import com.github.ezeakel.infBot.Listeners.BotLeavingListener;
import com.github.ezeakel.infBot.Listeners.InteractionListener;
import com.github.ezeakel.infBot.ScheduledTasks.NosVamosLevanthunderScheduled;
import com.github.ezeakel.infBot.Utils.MemeApiConsumer;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.source.AudioSourceManagers;
import com.sedmelluq.discord.lavaplayer.tools.io.HttpClientTools;
import com.sedmelluq.discord.lavaplayer.track.playback.NonAllocatingAudioFrameBuffer;
import dev.lavalink.youtube.YoutubeAudioSourceManager;
import dev.lavalink.youtube.YoutubeSourceOptions;
import dev.lavalink.youtube.clients.MWeb;
import dev.lavalink.youtube.clients.Music;
import dev.lavalink.youtube.clients.Tv;
import dev.lavalink.youtube.clients.TvHtml5Simply;
import dev.lavalink.youtube.clients.Web;
import discord4j.core.GatewayDiscordClient;
import discord4j.discordjson.json.ApplicationCommandRequest;
import discord4j.rest.RestClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GlobalCommandRegistrar {
    private final RestClient client;
    private final GatewayDiscordClient discordClient;
    private final String youtubeRefreshToken;
    private final String youtubeCipherUrl;
    public GlobalCommandRegistrar(RestClient client, GatewayDiscordClient discordClient, String youtubeRefreshToken, String youtubeCipherUrl) {
        this.client = client;
        this.discordClient = discordClient;
        this.youtubeRefreshToken = youtubeRefreshToken;
        this.youtubeCipherUrl = youtubeCipherUrl;
    }

    public void run() {
        HttpClientTools.setDefaultRequestTimeout(10000, 10000, 20000);
        final AudioPlayerManager playerManager = new DefaultAudioPlayerManager();
        // This is an optimization strategy that Discord4J can utilize.
        // It is not important to understand
        playerManager.getConfiguration().setFrameBufferFactory(NonAllocatingAudioFrameBuffer::new);
        final YoutubeSourceOptions youtubeOptions = new YoutubeSourceOptions()
                .setRemoteCipher(youtubeCipherUrl.isBlank() ? null : youtubeCipherUrl, null, null);
        final YoutubeAudioSourceManager youtube = new YoutubeAudioSourceManager(youtubeOptions, new Music(), new Tv(), new Web(), new MWeb(), new TvHtml5Simply());
        youtube.useOauth2(youtubeRefreshToken.isBlank() ? null : youtubeRefreshToken, false);
        playerManager.registerSourceManager(youtube);
        playerManager.registerSourceManager(new XAudioSourceManager());
        // Allow playerManager to parse remote sources like YouTube links
        AudioSourceManagers.registerRemoteSources(playerManager, com.sedmelluq.discord.lavaplayer.source.youtube.YoutubeAudioSourceManager.class);
        final MusicManager musicManager = new MusicManager(playerManager, discordClient);
        MemeApiConsumer memeApiConsumer = new MemeApiConsumer();

        final Map<String, Command> commands = new LinkedHashMap<>();
        for (Command command : List.<Command>of(
                new PlayCommand(musicManager),
                new RepeatCommand(musicManager),
                new SkipCommand(musicManager),
                new SeekCommand(musicManager),
                new ShuffleCommand(musicManager),
                new PauseCommand(musicManager),
                new ResumeCommand(musicManager),
                new StopCommand(musicManager),
                new AutoplayCommand(musicManager),
                new PingCommand(),
                new CoinflipCommand(),
                new CoinflipV2Command(),
                new MemeCommand(memeApiConsumer),
                new PeroWnCommand(),
                new BalduCommand(),
                new FuckThatCommand(),
                new GodNoCommand())) {
            commands.put(command.definition().name(), command);
        }
        commands.put("help", new HelpCommand(commands.values()));

        client.getApplicationService()
                .bulkOverwriteGlobalApplicationCommand(client.getApplicationId().block(), commands.values().stream()
                        .<ApplicationCommandRequest>map(command -> ApplicationCommandRequest.builder().from(command.definition()).dmPermission(false).build())
                        .toList())
                .blockLast();

        new InteractionListener(commands, musicManager, discordClient).handle();
        new BotLeavingListener(discordClient, musicManager).handle();
        //new NosVamosLevanthunderScheduled().execute(discordClient);
        discordClient.onDisconnect().block();

    }
}
