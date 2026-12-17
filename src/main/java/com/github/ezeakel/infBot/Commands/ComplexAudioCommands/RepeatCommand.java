package com.github.ezeakel.infBot.Commands.ComplexAudioCommands;

import com.github.ezeakel.infBot.Audio.AudioLoadResultHandlerImplementation;
import com.github.ezeakel.infBot.Commands.Command;
import com.github.ezeakel.infBot.Commands.ComplexAudioCommand;
import com.github.ezeakel.infBot.Utils.UrlManager;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import discord4j.core.event.domain.message.MessageCreateEvent;
import discord4j.core.object.entity.Message;
import discord4j.core.object.emoji.Emoji;
import discord4j.voice.AudioProvider;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class RepeatCommand extends ComplexAudioCommand {
    public RepeatCommand(AudioProvider provider, AudioPlayerManager playerManager, AudioLoadResultHandlerImplementation scheduler) {
        super(provider, playerManager, scheduler);
    }
    @Override
    public Mono<Void> execute(MessageCreateEvent event) {
        try {
            final List<String> message = Arrays.asList(event.getMessage().getContent().split(" "));
            final String urlOrSomethingToPlay = String.join(" ", message.subList(2, message.size()));
            final Integer numberOfRepeat = Integer.valueOf(message.get(1));
            if (numberOfRepeat < 1) {
                throw new IllegalArgumentException();
            }
            final String identifier = UrlManager.verifyUrl(urlOrSomethingToPlay) ? urlOrSomethingToPlay.replace(" ", "") : "ytsearch:" + urlOrSomethingToPlay;
            Mono<Void> loadItemsMono = Mono.fromRunnable(() -> scheduler.load(identifier, event, numberOfRepeat));
            return super.execute(event).then(loadItemsMono);
        }
        catch (Exception e){
            return Mono.justOrEmpty(event.getMessage())
                    .flatMap(Message::getChannel)
                    .flatMap(channel -> channel.createMessage("Algo salio mal: parametros invalidos")).then();
        }
    }
}
