package com.github.ezeakel.infBot;

import com.github.ezeakel.infBot.Audio.AudioLoadResultHandlerImplementation;
import com.github.ezeakel.infBot.Audio.LavaPlayerAudioProvider;
import com.github.ezeakel.infBot.Audio.TrackScheduler;
import com.github.ezeakel.infBot.Commands.Command;
import com.github.ezeakel.infBot.Commands.ComplexAudioCommands.*;
import com.github.ezeakel.infBot.Commands.InformativeCommands.HelpCommand;
import com.github.ezeakel.infBot.Commands.SimpleAudioCommands.PauseCommand;
import com.github.ezeakel.infBot.Commands.SimpleAudioCommands.ResumeCommand;
import com.github.ezeakel.infBot.Commands.SimpleAudioCommands.StopCommand;
import com.github.ezeakel.infBot.Commands.SimpleTextCommands.*;
import com.github.ezeakel.infBot.Listeners.BotLeavingListener;
import com.github.ezeakel.infBot.Listeners.CommandListener;
import com.github.ezeakel.infBot.ScheduledTasks.NosVamosLevanthunderScheduled;
import com.github.ezeakel.infBot.Utils.MemeApiConsumer;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.source.AudioSourceManagers;
import com.sedmelluq.discord.lavaplayer.track.playback.NonAllocatingAudioFrameBuffer;
import dev.lavalink.youtube.YoutubeAudioSourceManager;
import dev.lavalink.youtube.YoutubeSourceOptions;
import dev.lavalink.youtube.clients.Music;
import dev.lavalink.youtube.clients.Tv;
import dev.lavalink.youtube.clients.Web;
import discord4j.core.GatewayDiscordClient;
import discord4j.rest.RestClient;
import discord4j.voice.AudioProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;

@Component
public class GlobalCommandRegistrar implements ApplicationRunner {
    private static final HashMap<String, Command> commands = new HashMap<>();
    private final RestClient client;
    private final GatewayDiscordClient discordClient;
    private final String youtubeRefreshToken;
    private final String youtubeCipherUrl;
    public GlobalCommandRegistrar(RestClient client, GatewayDiscordClient discordClient, @Value("${YOUTUBE_REFRESH_TOKEN:}") String youtubeRefreshToken, @Value("${YOUTUBE_CIPHER_URL:}") String youtubeCipherUrl) {
        this.client = client;
        this.discordClient = discordClient;
        this.youtubeRefreshToken = youtubeRefreshToken;
        this.youtubeCipherUrl = youtubeCipherUrl;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        final AudioPlayerManager playerManager = new DefaultAudioPlayerManager();
        // This is an optimization strategy that Discord4J can utilize.
        // It is not important to understand
        playerManager.getConfiguration().setFrameBufferFactory(NonAllocatingAudioFrameBuffer::new);
        final YoutubeSourceOptions youtubeOptions = new YoutubeSourceOptions()
                .setRemoteCipher(youtubeCipherUrl.isBlank() ? null : youtubeCipherUrl, null, null);
        final YoutubeAudioSourceManager youtube = new YoutubeAudioSourceManager(youtubeOptions, new Music(), new Tv(), new Web());
        youtube.useOauth2(youtubeRefreshToken.isBlank() ? null : youtubeRefreshToken, false);
        playerManager.registerSourceManager(youtube);
        // Allow playerManager to parse remote sources like YouTube links
        AudioSourceManagers.registerRemoteSources(playerManager, com.sedmelluq.discord.lavaplayer.source.youtube.YoutubeAudioSourceManager.class);
        // Create an AudioPlayer so Discord4J can receive audio data
        final AudioPlayer player = playerManager.createPlayer();
        // We will be creating LavaPlayerAudioProvider in the next step
        AudioProvider provider = new LavaPlayerAudioProvider(player);
        TrackScheduler scheduler = new TrackScheduler(player, discordClient);
        player.addListener(scheduler);
        final AudioLoadResultHandlerImplementation audioLoadResult = new AudioLoadResultHandlerImplementation(player,playerManager,scheduler);
        MemeApiConsumer memeApiConsumer = new MemeApiConsumer();

        commands.put("play", new PlayCommand(provider,playerManager,audioLoadResult));
        commands.put("repeat", new RepeatCommand(provider,playerManager,audioLoadResult));
        commands.put("skip", new SkipCommand(provider,playerManager,audioLoadResult));
        commands.put("seek", new SeekCommand(provider,playerManager,audioLoadResult));
        commands.put("shuffle", new ShuffleCommand(provider,playerManager,audioLoadResult));
        commands.put("stop", new StopCommand(player,discordClient,audioLoadResult));
        commands.put("pause", new PauseCommand(player));
        commands.put("resume", new ResumeCommand(player));
        commands.put("help", new HelpCommand());
        commands.put("ping", new PingCommand());
        commands.put("perown", new PeroWnCommand());
        commands.put("godno", new GodNoCommand());
        commands.put("baldu", new BalduCommand());
        commands.put("fuckthat", new FuckThatCommand());
        commands.put("coinflip", new CoinflipCommand());
        commands.put("meme", new MemeCommand(memeApiConsumer));
        commands.put("coinflipv2", new CoinflipV2Command());

        new CommandListener(commands,discordClient).handle();
        new BotLeavingListener(discordClient,player,audioLoadResult).handle();
        //new NosVamosLevanthunderScheduled().execute(discordClient);
        discordClient.onDisconnect().block();

    }
}
