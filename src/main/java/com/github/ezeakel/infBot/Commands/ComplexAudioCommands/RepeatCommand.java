package com.github.ezeakel.infBot.Commands.ComplexAudioCommands;

import com.github.ezeakel.infBot.Audio.MusicManager;
import com.github.ezeakel.infBot.Commands.AudioCommand;
import com.github.ezeakel.infBot.Utils.UrlManager;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandOption;
import discord4j.discordjson.json.ApplicationCommandOptionData;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

public class RepeatCommand extends AudioCommand {
    public RepeatCommand(MusicManager musicManager) {
        super(musicManager);
    }
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("repeat")
                .description("Agrega un tema a la cola N veces.")
                .addOption(ApplicationCommandOptionData.builder()
                        .name("veces")
                        .description("Cantidad de repeticiones")
                        .type(ApplicationCommandOption.Type.INTEGER.getValue())
                        .required(true)
                        .minValue(1.0)
                        .maxValue(50.0)
                        .build())
                .addOption(songOption())
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        final String song = event.getOptionAsString("cancion").orElseThrow();
        final int times = event.getOptionAsLong("veces").orElseThrow().intValue();
        return joinAndThen(event, () -> music(event).load(UrlManager.verifyUrl(song) ? song : "ytsearch:" + song, event, times));
    }
}
