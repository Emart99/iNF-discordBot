package com.github.ezeakel.infBot.Commands.SimpleTextCommands;

import com.github.ezeakel.infBot.Commands.Command;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandOption;
import discord4j.discordjson.json.ApplicationCommandOptionData;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class CoinflipV2Command implements Command {
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("coinflipv2")
                .description("Elige al azar entre las opciones que le pases.")
                .addOption(ApplicationCommandOptionData.builder()
                        .name("opciones")
                        .description("Al menos 2 opciones separadas por espacio, ej: pizza empanadas")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build())
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        final List<String> optionsToRandomize = Arrays.stream(event.getOptionAsString("opciones").orElse("").split("\\s+"))
                .filter(option -> !option.isBlank())
                .toList();
        if (optionsToRandomize.size() < 2) {
            return event.reply("Error, cantidad de opciones invalidas, requiere al menos 2").withEphemeral(true);
        }
        return event.reply(optionsToRandomize.get(ThreadLocalRandom.current().nextInt(optionsToRandomize.size())));
    }
}
