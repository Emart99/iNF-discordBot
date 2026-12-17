package com.github.ezeakel.infBot.Commands.SimpleAudioCommands;

import com.github.ezeakel.infBot.Audio.MusicManager;
import com.github.ezeakel.infBot.Commands.AudioCommand;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

public class AutoplayCommand extends AudioCommand {
    public AutoplayCommand(MusicManager musicManager) {
        super(musicManager);
    }
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("autoplay")
                .description("Activa o desactiva el autoplay: cuando se termina la cola sigue con temas parecidos.")
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        return event.reply(music(event).toggleAutoplay() ? "📻 Autoplay activado" : "Autoplay desactivado");
    }
}
