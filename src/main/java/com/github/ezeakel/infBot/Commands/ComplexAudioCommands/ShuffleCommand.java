package com.github.ezeakel.infBot.Commands.ComplexAudioCommands;

import com.github.ezeakel.infBot.Audio.MusicManager;
import com.github.ezeakel.infBot.Commands.AudioCommand;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

public class ShuffleCommand extends AudioCommand {
    public ShuffleCommand(MusicManager musicManager) {
        super(musicManager);
    }
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("shuffle")
                .description("Randomiza la cola.")
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        if (!music(event).shuffle()) {
            return event.reply("Error, no se puede mezclar una cola vacia").withEphemeral(true);
        }
        return event.reply("🔀 Cola mezclada");
    }
}
