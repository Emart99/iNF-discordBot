package com.github.ezeakel.infBot.Commands.ComplexAudioCommands;

import com.github.ezeakel.infBot.Audio.MusicManager;
import com.github.ezeakel.infBot.Commands.AudioCommand;
import com.github.ezeakel.infBot.Utils.TimeParser;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandOption;
import discord4j.discordjson.json.ApplicationCommandOptionData;
import discord4j.discordjson.json.ApplicationCommandRequest;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;

public class SeekCommand extends AudioCommand {
    private static final Pattern patternWithHours = Pattern.compile("\\d{2}:\\d{2}:\\d{2}");
    private static final Pattern patternWithoutHours = Pattern.compile("\\d{2}:\\d{2}");
    public SeekCommand(MusicManager musicManager) {
        super(musicManager);
    }
    @Override
    public ApplicationCommandRequest definition() {
        return ApplicationCommandRequest.builder()
                .name("seek")
                .description("Adelanta el tema actual a un momento especifico.")
                .addOption(ApplicationCommandOptionData.builder()
                        .name("tiempo")
                        .description("Formato 00:00 o 00:00:00")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build())
                .build();
    }
    @Override
    public Mono<Void> execute(ChatInputInteractionEvent event) {
        String time = event.getOptionAsString("tiempo").orElse("");
        if (patternWithoutHours.matcher(time).matches()) {
            time = "00:" + time;
        }
        if (!patternWithHours.matcher(time).matches() || !music(event).seek(TimeParser.fronStringToLong(time))) {
            return event.reply("Valor invalido, el formato debe ser 00:00 o 00:00:00, y no puede ser mayor a la duracion del tema").withEphemeral(true);
        }
        return event.reply("⏩ " + time);
    }
}
