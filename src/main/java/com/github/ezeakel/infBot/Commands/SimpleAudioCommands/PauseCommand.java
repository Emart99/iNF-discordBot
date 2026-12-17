package com.github.ezeakel.infBot.Commands.SimpleAudioCommands;

import com.github.ezeakel.infBot.Audio.MusicManager;
import com.github.ezeakel.infBot.Commands.AudioCommand;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

public class PauseCommand extends AudioCommand {
    public PauseCommand(MusicManager musicManager){
        super(musicManager);
    }
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("pause")
                .description("Pausa el tema que se esta reproduciendo.")
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        music(event).setPaused(true);
        return event.reply("⏸️ Pausado");
    }
}
