package com.github.ezeakel.infBot.Commands.SimpleTextCommands;

import com.github.ezeakel.infBot.Commands.Command;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

public class BalduCommand implements Command {
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("baldu")
                .description("Baldu la leyenda.")
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        return event.reply("https://i.imgur.com/m60bqP3.gif");
    }
}
