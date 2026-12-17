package com.github.ezeakel.infBot.Audio;

import com.sedmelluq.discord.lavaplayer.player.AudioLoadResultHandler;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
import com.sedmelluq.discord.lavaplayer.track.AudioPlaylist;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import discord4j.core.event.domain.message.MessageCreateEvent;

public class AudioLoadResultHandlerImplementation {
    private final AudioPlayer player;
    private final AudioPlayerManager playerManager;
    private final TrackScheduler scheduler ;
    public AudioLoadResultHandlerImplementation(final AudioPlayer player, AudioPlayerManager playerManager, TrackScheduler scheduler){
        this.player = player;
        this.playerManager = playerManager;
        this.scheduler = scheduler;
    }

    public void destroyQueue(){
        this.scheduler.destroyQueue();
    }
    public void load(String identifier, MessageCreateEvent event, int times){
        playerManager.loadItem(identifier, new AudioLoadResultHandler() {
            @Override
            public void trackLoaded(final AudioTrack track) {
                scheduler.setChannel(event);
                reply(event, times > 1
                        ? track.getInfo().title + " agregado a la cola " + times + " veces"
                        : track.getInfo().title + " agregado a la cola");
                scheduler.queue(track);
                for (int i = 1; i < times; i++) {
                    scheduler.queue(track.makeClone());
                }
            }
            @Override
            public void playlistLoaded(final AudioPlaylist playlist) {
                if (playlist.isSearchResult()) {
                    trackLoaded(playlist.getTracks().get(0));
                    return;
                }
                scheduler.setChannel(event);
                reply(event, playlist.getTracks().size() + " canciones agregadas al cola");
                for(AudioTrack track : playlist.getTracks()){
                    scheduler.queue(track);
                }
            }
            @Override
            public void noMatches(){
                reply(event, "Cancion no encontrada");
            }
            @Override
            public void loadFailed(FriendlyException e) {reply(event, "No es posible reproducir: " + e.getMessage());}
        });
    }
    private void reply(MessageCreateEvent event, String message){
        event.getMessage().getChannel().flatMap(channel -> channel.createMessage(message)).block();
    }
    public void shufflePlaylist(){
        if(!isPlaying()){
            throw new NullPointerException();
        }
        scheduler.shuffleQueue();
    }
    public void nextTrack(){
        scheduler.nextTrack();
    }

    public void seek(Long time){
        final long trackTotalDuration  = player.getPlayingTrack().getDuration() ;
        if(trackTotalDuration - time > 0 ){
            player.getPlayingTrack().setPosition(time);
        }
        else {
            throw new FriendlyException("Value not valid", FriendlyException.Severity.COMMON,new Throwable());
        }
    }

    public Boolean isPlaying(){
        return player.getPlayingTrack() != null;
    }


}
