package com.github.ezeakel.infBot.Commands;

import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

public interface Command {
    ApplicationCommandRequest definition();
    Mono<Void> execute(ChatInputInteractionEvent event);
}
