package com.github.ezeakel.infBot.Commands.SimpleAudioCommands;

import com.github.ezeakel.infBot.Audio.MusicManager;
import com.github.ezeakel.infBot.Commands.AudioCommand;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

public class StopCommand extends AudioCommand {
    public StopCommand(MusicManager musicManager) {
        super(musicManager);
    }
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("stop")
                .description("Borra la cola y desconecta al bot del canal.")
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event){
        return event.reply("⏹️ Chau").then(music(event).stop());
    }
}
