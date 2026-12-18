package com.github.ezeakel.infBot.Audio;

import com.github.ezeakel.infBot.Utils.TimeParser;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.FunctionalResultHandler;
import com.sedmelluq.discord.lavaplayer.player.event.AudioEventAdapter;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
import com.sedmelluq.discord.lavaplayer.track.AudioTrackEndReason;
import discord4j.common.util.Snowflake;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.object.component.ActionRow;
import discord4j.core.object.component.Button;
import discord4j.core.object.emoji.Emoji;
import discord4j.core.object.entity.channel.MessageChannel;
import discord4j.core.spec.EmbedCreateSpec;
import discord4j.core.spec.MessageCreateSpec;
import discord4j.voice.VoiceConnection;
import reactor.core.Disposable;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

public final class TrackScheduler extends AudioEventAdapter {
    public static final String PAUSE_BUTTON = "music:pause";
    public static final String SKIP_BUTTON = "music:skip";
    public static final String SHUFFLE_BUTTON = "music:shuffle";
    public static final String STOP_BUTTON = "music:stop";
    private static final int AUTOPLAY_HISTORY = 25;
    private static final Duration IDLE_DISCONNECT = Duration.ofMinutes(5);

    private final AudioPlayer player;
    private final AudioPlayerManager playerManager;
    private final BlockingQueue<AudioTrack> queue;
    private final Deque<String> recentlyPlayed = new ConcurrentLinkedDeque<>();
    private final GatewayDiscordClient client;
    private final Snowflake guildId;
    private volatile Snowflake channelId;
    private volatile boolean autoplay = false;
    private volatile Disposable idleDisconnect;

    public TrackScheduler(AudioPlayer player, AudioPlayerManager playerManager, GatewayDiscordClient client, Snowflake guildId) {
        this.player = player;
        this.playerManager = playerManager;
        this.queue = new LinkedBlockingQueue<>();
        this.client = client;
        this.guildId = guildId;
    }

    public void queue(AudioTrack track) {
        if (!player.startTrack(track, true)) {
            queue.offer(track);
        }
    }
    public void destroyQueue(){
        queue.clear();
    }

    public void nextTrack() {

        player.startTrack(queue.poll(),false);

    }
    public void skip(){
        final AudioTrack current = player.getPlayingTrack();
        if (queue.isEmpty() && autoplay && current != null) {
            player.stopTrack();
            autoplayFrom(current);
        } else {
            nextTrack();
        }
    }
    public void shuffleQueue(){
        var queueToArrayList =  new ArrayList<AudioTrack>();
        queue.drainTo(queueToArrayList);
        Collections.shuffle(queueToArrayList);
        queueToArrayList.forEach(track -> this.queue(track));
    }
    public boolean toggleAutoplay(){
        autoplay = !autoplay;
        return autoplay;
    }
    private void autoplayFrom(AudioTrack track){
        if (track.getSourceManager() == null || !"youtube".equals(track.getSourceManager().getSourceName())) {
            return;
        }
        final String id = track.getIdentifier();
        playerManager.loadItem("https://www.youtube.com/watch?v=" + id + "&list=RD" + id, new FunctionalResultHandler(null, playlist -> {
            final List<AudioTrack> candidates = playlist.getTracks().stream()
                    .filter(candidate -> !recentlyPlayed.contains(candidate.getIdentifier()))
                    .limit(5)
                    .toList();
            if (!candidates.isEmpty()) {
                queue(candidates.get(ThreadLocalRandom.current().nextInt(candidates.size())));
            }
        }, null, null));
    }
    @Override
    public void onTrackEnd(AudioPlayer player, AudioTrack track, AudioTrackEndReason endReason) {
        if (endReason == AudioTrackEndReason.LOAD_FAILED && track.getUserData() == null) {
            final AudioTrack retry = track.makeClone();
            retry.setUserData(Boolean.TRUE);
            player.startTrack(retry, false);
            return;
        }
        if (endReason.mayStartNext){
            if (queue.isEmpty() && autoplay) {
                autoplayFrom(track);
            } else {
                nextTrack();
            }
        }
        if(player.getPlayingTrack() == null){
            scheduleIdleDisconnect();
        }
    }
    private void scheduleIdleDisconnect(){
        cancelIdleDisconnect();
        idleDisconnect = Mono.delay(IDLE_DISCONNECT)
                .filter(ignore -> player.getPlayingTrack() == null)
                .flatMap(ignore -> client.getVoiceConnectionRegistry().getVoiceConnection(guildId))
                .flatMap(VoiceConnection::disconnect)
                .subscribe();
    }
    private void cancelIdleDisconnect(){
        final Disposable pending = idleDisconnect;
        if (pending != null) {
            pending.dispose();
        }
    }
    @Override
    public void onTrackException(AudioPlayer player, AudioTrack track, FriendlyException exception) {
        if (track.getUserData() == null || channelId == null) {
            return;
        }
        client.getChannelById(channelId)
                .ofType(MessageChannel.class)
                .flatMap(channel -> channel.createMessage("No pude reproducir " + track.getInfo().title + ": " + exception.getMessage()))
                .subscribe();
    }
    @Override
    public void onTrackStart(AudioPlayer player, AudioTrack track){
        cancelIdleDisconnect();
        recentlyPlayed.addLast(track.getIdentifier());
        if (recentlyPlayed.size() > AUTOPLAY_HISTORY) {
            recentlyPlayed.pollFirst();
        }
        if (channelId == null) {
            return;
        }
        EmbedCreateSpec.Builder builder = EmbedCreateSpec.builder();
        builder.author(track.getInfo().author,null,null);
        builder.thumbnail("https://cdn.discordapp.com/emojis/689959593698394198.webp?size=96&quality=lossless");
        builder.title(track.getInfo().title);
        builder.url(track.getInfo().uri);
        builder.addField("duracion: ", TimeParser.fromLongToHoursMinutesSeconds(track.getDuration()),true);
        builder.timestamp(Instant.now());
        if (autoplay) {
            builder.footer("Autoplay activado", null);
        }
        final MessageCreateSpec message = MessageCreateSpec.builder()
                .addEmbed(builder.build())
                .addComponent(ActionRow.of(
                        Button.secondary(PAUSE_BUTTON, Emoji.unicode("⏯️")),
                        Button.secondary(SKIP_BUTTON, Emoji.unicode("⏭️")),
                        Button.secondary(SHUFFLE_BUTTON, Emoji.unicode("🔀")),
                        Button.danger(STOP_BUTTON, Emoji.unicode("⏹️"))))
                .build();
        client.getChannelById(channelId)
                .ofType(MessageChannel.class)
                .flatMap(channel -> channel.createMessage(message))
                .subscribe();
    }


    public void setChannel(Snowflake channelId){
        this.channelId = channelId;
    }
}
