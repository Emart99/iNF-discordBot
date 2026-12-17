package com.github.ezeakel.infBot.Commands.SimpleAudioCommands;

import com.github.ezeakel.infBot.Audio.MusicManager;
import com.github.ezeakel.infBot.Commands.AudioCommand;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

public class ResumeCommand extends AudioCommand {
    public ResumeCommand(MusicManager musicManager) {
        super(musicManager);
    }
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("resume")
                .description("Reproduce un tema previamente pausado.")
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        music(event).setPaused(false);
        return event.reply("▶️ Reanudado");
    }
}
