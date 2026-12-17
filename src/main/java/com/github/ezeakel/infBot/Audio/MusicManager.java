package com.github.ezeakel.infBot.Audio;

import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.FunctionalResultHandler;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import discord4j.common.util.Snowflake;
import discord4j.core.GatewayDiscordClient;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class MusicManager {
    private final AudioPlayerManager playerManager;
    private final GatewayDiscordClient client;
    private final Map<Snowflake, GuildMusic> guilds = new ConcurrentHashMap<>();

    public MusicManager(AudioPlayerManager playerManager, GatewayDiscordClient client) {
        this.playerManager = playerManager;
        this.client = client;
    }

    public GuildMusic get(Snowflake guildId) {
        return guilds.computeIfAbsent(guildId, id -> new GuildMusic(playerManager, client, id));
    }

    public Mono<List<AudioTrack>> search(String query) {
        return Mono.fromCallable(() -> {
            final List<AudioTrack> results = new ArrayList<>();
            playerManager.loadItem("ytsearch:" + query, new FunctionalResultHandler(results::add, playlist -> results.addAll(playlist.getTracks()), null, null))
                    .get(2500, TimeUnit.MILLISECONDS);
            return results;
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
