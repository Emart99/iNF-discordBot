package com.github.ezeakel.infBot.Commands.ComplexAudioCommands;

import com.github.ezeakel.infBot.Audio.AudioLoadResultHandlerImplementation;
import com.github.ezeakel.infBot.Commands.Command;
import com.github.ezeakel.infBot.Commands.ComplexAudioCommand;
import com.github.ezeakel.infBot.Utils.UrlManager;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import discord4j.core.event.domain.message.MessageCreateEvent;
import discord4j.core.object.VoiceState;
import discord4j.core.object.entity.Member;
import discord4j.core.object.entity.Message;
import discord4j.core.object.entity.channel.Channel;
import discord4j.voice.AudioProvider;
import reactor.core.publisher.Mono;

import java.util.Arrays;

public class PlayCommand extends ComplexAudioCommand {
    public PlayCommand(
            AudioProvider provider,
            AudioPlayerManager playerManager,
            AudioLoadResultHandlerImplementation scheduler){
        super(provider,playerManager,scheduler);
    }
    @Override
    public Mono<Void> execute(MessageCreateEvent event) {
        Mono<Void> playSong = Mono.justOrEmpty(event.getMessage().getContent())
                .map(content -> content.replace("*play ",""))
                .map(content -> {
                    scheduler.load(UrlManager.verifyUrl(content) ? content : "ytsearch:" + content, event, 1);
                    return Mono.empty();
                })
                .doOnError(e -> System.out.println(e.getMessage()))
                .onErrorResume(e -> Mono.empty())
                .then();

        return super.execute(event).then(playSong);
    }
}
