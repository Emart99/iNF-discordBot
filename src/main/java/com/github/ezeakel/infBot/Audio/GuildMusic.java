package com.github.ezeakel.infBot.Audio;

import com.sedmelluq.discord.lavaplayer.player.AudioLoadResultHandler;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
import com.sedmelluq.discord.lavaplayer.track.AudioPlaylist;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import discord4j.common.util.Snowflake;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.voice.AudioProvider;
import discord4j.voice.VoiceConnection;
import reactor.core.publisher.Mono;

public class GuildMusic {
    private final AudioPlayerManager playerManager;
    private final AudioPlayer player;
    private final TrackScheduler scheduler;
    private final AudioProvider provider;
    private final GatewayDiscordClient client;
    private final Snowflake guildId;

    public GuildMusic(AudioPlayerManager playerManager, GatewayDiscordClient client, Snowflake guildId) {
        this.playerManager = playerManager;
        this.client = client;
        this.guildId = guildId;
        // Create an AudioPlayer so Discord4J can receive audio data
        this.player = playerManager.createPlayer();
        this.scheduler = new TrackScheduler(player, playerManager, client, guildId);
        this.player.addListener(scheduler);
        // We will be creating LavaPlayerAudioProvider in the next step
        this.provider = new LavaPlayerAudioProvider(player);
    }

    public AudioProvider getProvider() {
        return provider;
    }

    public void load(String identifier, ChatInputInteractionEvent event, int times) {
        final Snowflake channelId = event.getInteraction().getChannelId();
        playerManager.loadItem(identifier, new AudioLoadResultHandler() {
            @Override
            public void trackLoaded(final AudioTrack track) {
                scheduler.setChannel(channelId);
                reply(event, times > 1
                        ? track.getInfo().title + " agregado a la cola " + times + " veces"
                        : track.getInfo().title + " agregado a la cola");
                scheduler.queue(track);
                for (int i = 1; i < times; i++) {
                    scheduler.queue(track.makeClone());
                }
            }

            @Override
            public void playlistLoaded(final AudioPlaylist playlist) {
                if (playlist.isSearchResult()) {
                    trackLoaded(playlist.getTracks().get(0));
                    return;
                }
                scheduler.setChannel(channelId);
                reply(event, playlist.getTracks().size() + " canciones agregadas al cola");
                for (AudioTrack track : playlist.getTracks()) {
                    scheduler.queue(track);
                }
            }

            @Override
            public void noMatches() {
                reply(event, "Cancion no encontrada");
            }

            @Override
            public void loadFailed(FriendlyException e) {
                reply(event, "No es posible reproducir: " + e.getMessage());
            }
        });
    }

    private void reply(ChatInputInteractionEvent event, String message) {
        event.editReply(message).subscribe();
    }

    public boolean isPlaying() {
        return player.getPlayingTrack() != null;
    }

    public void skip() {
        scheduler.skip();
    }

    public boolean shuffle() {
        if (!isPlaying()) {
            return false;
        }
        scheduler.shuffleQueue();
        return true;
    }

    public boolean seek(long time) {
        final AudioTrack track = player.getPlayingTrack();
        if (track == null || time >= track.getDuration()) {
            return false;
        }
        track.setPosition(time);
        return true;
    }

    public void setPaused(boolean paused) {
        if (isPlaying()) {
            player.setPaused(paused);
        }
    }

    public boolean togglePause() {
        player.setPaused(!player.isPaused());
        return player.isPaused();
    }

    public boolean toggleAutoplay() {
        return scheduler.toggleAutoplay();
    }

    public void clear() {
        scheduler.destroyQueue();
        player.stopTrack();
        player.setPaused(false);
    }

    public Mono<Void> stop() {
        clear();
        return client.getVoiceConnectionRegistry().getVoiceConnection(guildId)
                .flatMap(VoiceConnection::disconnect);
    }
}
