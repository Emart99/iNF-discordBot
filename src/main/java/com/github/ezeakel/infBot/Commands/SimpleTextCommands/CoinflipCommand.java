package com.github.ezeakel.infBot.Commands.SimpleTextCommands;

import com.github.ezeakel.infBot.Commands.Command;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

import java.util.Random;

public class CoinflipCommand implements Command {
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("coinflip")
                .description("Coinflip, devuelve cara o cruz.")
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        int randomBetweenOneAndCero = new Random().nextInt(2);
        return event.reply(randomBetweenOneAndCero == 1 ? "cruz" : "cara");
    }
}
