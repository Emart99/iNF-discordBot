package com.github.ezeakel.infBot.Commands.ComplexAudioCommands;

import com.github.ezeakel.infBot.Audio.MusicManager;
import com.github.ezeakel.infBot.Commands.AudioCommand;
import com.github.ezeakel.infBot.Utils.UrlManager;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

public class PlayCommand extends AudioCommand {
    public PlayCommand(MusicManager musicManager) {
        super(musicManager);
    }
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("play")
                .description("Reproduce un tema de youtube por link o nombre, si ya hay algo sonando lo agrega a la cola.")
                .addOption(songOption())
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        final String song = event.getOptionAsString("cancion").orElseThrow();
        return joinAndThen(event, () -> music(event).load(UrlManager.verifyUrl(song) ? song : "ytsearch:" + song, event, 1));
    }
}
