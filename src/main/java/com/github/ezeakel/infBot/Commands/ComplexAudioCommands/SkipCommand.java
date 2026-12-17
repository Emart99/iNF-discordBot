package com.github.ezeakel.infBot.Commands.ComplexAudioCommands;

import com.github.ezeakel.infBot.Audio.GuildMusic;
import com.github.ezeakel.infBot.Audio.MusicManager;
import com.github.ezeakel.infBot.Commands.AudioCommand;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

public class SkipCommand extends AudioCommand {
    public SkipCommand(MusicManager musicManager) {
        super(musicManager);
    }
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("skip")
                .description("Saltea al siguiente tema de la cola.")
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        final GuildMusic music = music(event);
        if (!music.isPlaying()) {
            return event.reply("No hay nada sonando").withEphemeral(true);
        }
        music.skip();
        return event.reply("⏭️ Salteado");
    }
}
