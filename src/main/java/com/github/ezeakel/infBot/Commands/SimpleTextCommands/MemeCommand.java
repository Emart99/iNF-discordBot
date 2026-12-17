package com.github.ezeakel.infBot.Commands.SimpleTextCommands;

import com.github.ezeakel.infBot.Commands.Command;
import com.github.ezeakel.infBot.Utils.MemeApiConsumer;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

public class MemeCommand implements Command {
    MemeApiConsumer memeApiConsumer;
    public MemeCommand(MemeApiConsumer memeApi){
        memeApiConsumer = memeApi;
    }
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("meme")
                .description("Random meme.")
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        return event.deferReply().then(Mono.fromCallable(() -> memeApiConsumer.getMeme("https://meme-api.com/gimme"))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(memeLink -> event.editReply(memeLink))
                .onErrorResume(e -> event.editReply("No pude conseguir un meme"))
                .then());
    }
}
