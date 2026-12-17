package com.github.ezeakel.infBot.Listeners;

import com.github.ezeakel.infBot.Audio.MusicManager;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.event.domain.VoiceStateUpdateEvent;

public class BotLeavingListener {
    private final GatewayDiscordClient client;
    private final MusicManager musicManager;

    public BotLeavingListener(GatewayDiscordClient client, MusicManager musicManager) {
        this.client = client;
        this.musicManager = musicManager;
    }

    public void handle(){
        client.getEventDispatcher()
                .on(VoiceStateUpdateEvent.class)
                .subscribe(event -> {
                    if(event.getCurrent().getUserId().equals(client.getSelfId()) && event.isLeaveEvent()){
                        musicManager.get(event.getCurrent().getGuildId()).clear();
                    }
                });
    }



}
