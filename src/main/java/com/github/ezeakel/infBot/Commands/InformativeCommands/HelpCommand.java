package com.github.ezeakel.infBot.Commands.InformativeCommands;

import com.github.ezeakel.infBot.Commands.Command;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.spec.EmbedCreateSpec;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

import java.util.Collection;

public class HelpCommand implements Command {
    private final Collection<Command> commands;
    public HelpCommand(Collection<Command> commands){
        this.commands = commands;
    }
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("help")
                .description("Lista de comandos disponibles.")
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        EmbedCreateSpec.Builder builder = EmbedCreateSpec.builder();
        builder.title("Comandos disponibles");
        commands.forEach(command -> builder.addField("/" + command.definition().name(), command.definition().description().get(), false));
        return event.reply().withEmbeds(builder.build());
    }
}
