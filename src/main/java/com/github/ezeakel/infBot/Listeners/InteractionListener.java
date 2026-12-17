package com.github.ezeakel.infBot.Listeners;

import com.github.ezeakel.infBot.Audio.GuildMusic;
import com.github.ezeakel.infBot.Audio.MusicManager;
import com.github.ezeakel.infBot.Audio.TrackScheduler;
import com.github.ezeakel.infBot.Commands.Command;
import com.github.ezeakel.infBot.Utils.UrlManager;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.event.domain.interaction.ButtonInteractionEvent;
import discord4j.core.event.domain.interaction.ChatInputAutoCompleteEvent;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.command.ApplicationCommandInteractionOptionValue;
import discord4j.discordjson.json.ApplicationCommandOptionChoiceData;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

public class InteractionListener {
    private final Map<String, Command> commands;
    private final MusicManager musicManager;
    private final GatewayDiscordClient client;
    public InteractionListener(Map<String, Command> commands, MusicManager musicManager, GatewayDiscordClient client) {
        this.commands = commands;
        this.musicManager = musicManager;
        this.client = client;
    }
    public void handle() {
        client.on(ChatInputInteractionEvent.class, this::execute).subscribe();
        client.on(ChatInputAutoCompleteEvent.class, this::autocomplete).subscribe();
        client.on(ButtonInteractionEvent.class, this::button).subscribe();
    }

    private Mono<Void> execute(ChatInputInteractionEvent event) {
        final Command command = commands.get(event.getCommandName());
        if (command == null || event.getInteraction().getGuildId().isEmpty()) {
            return Mono.empty();
        }
        return Mono.defer(() -> command.execute(event))
                .onErrorResume(e -> {
                    System.out.println("Error ejecutando /" + event.getCommandName() + ": " + e);
                    return Mono.empty();
                });
    }

    private Mono<Void> autocomplete(ChatInputAutoCompleteEvent event) {
        final String query = event.getFocusedOption().getValue()
                .map(ApplicationCommandInteractionOptionValue::asString)
                .orElse("");
        if (query.length() < 3 || UrlManager.verifyUrl(query)) {
            return event.respondWithSuggestions(List.of());
        }
        return musicManager.search(query)
                .map(tracks -> tracks.stream()
                        .filter(track -> track.getInfo().uri.length() <= 100)
                        .limit(10)
                        .<ApplicationCommandOptionChoiceData>map(track -> ApplicationCommandOptionChoiceData.builder()
                                .name(truncate(track.getInfo().title))
                                .value(track.getInfo().uri)
                                .build())
                        .toList())
                .onErrorReturn(List.of())
                .flatMap(event::respondWithSuggestions)
                .onErrorResume(e -> Mono.empty());
    }

    private Mono<Void> button(ButtonInteractionEvent event) {
        if (event.getInteraction().getGuildId().isEmpty()) {
            return Mono.empty();
        }
        final GuildMusic music = musicManager.get(event.getInteraction().getGuildId().get());
        final String user = event.getInteraction().getUser().getUsername();
        return switch (event.getCustomId()) {
            case TrackScheduler.PAUSE_BUTTON -> event.reply(music.togglePause() ? "⏸️ " + user + " pauso" : "▶️ " + user + " reanudo");
            case TrackScheduler.SKIP_BUTTON -> {
                music.skip();
                yield event.reply("⏭️ " + user + " salteo el tema");
            }
            case TrackScheduler.SHUFFLE_BUTTON -> event.reply(music.shuffle() ? "🔀 " + user + " mezclo la cola" : "No hay nada sonando").withEphemeral(!music.isPlaying());
            case TrackScheduler.STOP_BUTTON -> event.reply("⏹️ " + user + " paro la musica").then(music.stop());
            default -> Mono.empty();
        };
    }

    private static String truncate(String text) {
        return text.length() > 100 ? text.substring(0, 97) + "..." : text;
    }
}
