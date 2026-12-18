package com.github.ezeakel.infBot.Commands;

import com.github.ezeakel.infBot.Audio.GuildMusic;
import com.github.ezeakel.infBot.Audio.MusicManager;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.VoiceState;
import discord4j.core.object.command.ApplicationCommandOption;
import discord4j.core.object.entity.Member;
import discord4j.discordjson.json.ApplicationCommandOptionData;
import reactor.core.publisher.Mono;

import java.time.Duration;

public abstract class AudioCommand implements Command {
    private static final Duration JOIN_TIMEOUT = Duration.ofSeconds(30);
    public final MusicManager musicManager;
    public AudioCommand(MusicManager musicManager){
        this.musicManager = musicManager;
    }

    public GuildMusic music(ChatInputInteractionEvent event){
        return musicManager.get(event.getInteraction().getGuildId().orElseThrow());
    }

    public Mono<Void> joinAndThen(ChatInputInteractionEvent event, Runnable action){
        return event.deferReply().then(Mono.justOrEmpty(event.getInteraction().getMember())
                .flatMap(Member::getVoiceState)
                .flatMap(VoiceState::getChannel)
                .flatMap(channel -> channel.join().withProvider(music(event).getProvider()).withTimeout(JOIN_TIMEOUT))
                .map(connection -> {
                    action.run();
                    return true;
                })
                .switchIfEmpty(event.editReply("Tenes que estar en un canal de voz").thenReturn(false))
                .onErrorResume(e -> event.editReply("No me pude conectar al canal de voz, proba de nuevo").thenReturn(false))
                .then());
    }

    public static ApplicationCommandOptionData songOption(){
        return ApplicationCommandOptionData.builder()
                .name("cancion")
                .description("Link o nombre del tema")
                .type(ApplicationCommandOption.Type.STRING.getValue())
                .required(true)
                .autocomplete(true)
                .build();
    }
}
