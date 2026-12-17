package com.github.ezeakel.infBot.Commands.SimpleTextCommands;

import com.github.ezeakel.infBot.Commands.Command;
import discord4j.core.event.domain.message.MessageCreateEvent;
import discord4j.core.object.entity.Message;
import discord4j.gateway.GatewayClient;
import reactor.core.publisher.Mono;

public class PingCommand implements Command {
    @Override
    public Mono<Void> execute(MessageCreateEvent event) {
        final long ping = event.getClient().getGatewayClient(event.getShardInfo().getIndex())
                .map(GatewayClient::getResponseTime)
                .map(responseTime -> responseTime.toMillis())
                .orElse(0L);
        return Mono.justOrEmpty(event.getMessage())
                .flatMap(Message::getChannel)
                .flatMap(messageChannel ->  messageChannel.createMessage("Pong: " + ping + "ms"))
                .then();
    }
}
