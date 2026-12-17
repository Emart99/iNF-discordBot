package com.github.ezeakel.infBot.Commands.SimpleTextCommands;

import com.github.ezeakel.infBot.Commands.Command;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.discordjson.json.ApplicationCommandRequest;
import discord4j.gateway.GatewayClient;
import reactor.core.publisher.Mono;

public class PingCommand implements Command {
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("ping")
                .description("Retorna la latencia del bot con Discord en ms.")
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        final long ping = event.getClient().getGatewayClient(event.getShardInfo().getIndex())
                .map(GatewayClient::getResponseTime)
                .map(responseTime -> responseTime.toMillis())
                .orElse(0L);
        return event.reply("Pong: " + ping + "ms");
    }
}
