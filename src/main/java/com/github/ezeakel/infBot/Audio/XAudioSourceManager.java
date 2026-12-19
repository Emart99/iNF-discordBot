package com.github.ezeakel.infBot.Audio;

import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.source.AudioSourceManager;
import com.sedmelluq.discord.lavaplayer.source.http.HttpAudioSourceManager;
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
import com.sedmelluq.discord.lavaplayer.track.AudioItem;
import com.sedmelluq.discord.lavaplayer.track.AudioReference;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import com.sedmelluq.discord.lavaplayer.track.AudioTrackInfo;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import static com.sedmelluq.discord.lavaplayer.tools.FriendlyException.Severity.COMMON;

public class XAudioSourceManager implements AudioSourceManager {
    private static final Pattern TWEET = Pattern.compile("^https?://(www\\.|mobile\\.)?(x|twitter)\\.com/[^/]+/status/\\d+.*");
    private static final Path COOKIES = Path.of("secrets", "x-cookies.txt");
    private final HttpAudioSourceManager http = new HttpAudioSourceManager();

    public static boolean isTweet(String url) {
        return url != null && TWEET.matcher(url).matches();
    }

    @Override
    public String getSourceName() {
        return "x";
    }

    @Override
    public AudioItem loadItem(AudioPlayerManager manager, AudioReference reference) {
        if (!isTweet(reference.identifier)) {
            return null;
        }
        final List<String> lines = resolve(reference.identifier);
        final String title = lines.get(0);
        return http.loadItem(manager, new AudioReference(lines.get(lines.size() - 1), title.length() > 100 ? title.substring(0, 97) + "..." : title));
    }

    private static List<String> resolve(String url) {
        final Process process;
        try {
            final List<String> command = new ArrayList<>(List.of("yt-dlp", "--no-warnings", "--no-playlist", "-f", "b[ext=mp4]", "--print", "title", "--print", "urls"));
            if (Files.isRegularFile(COOKIES)) {
                command.addAll(List.of("--cookies", COOKIES.toString()));
            }
            command.add(url);
            process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .start();
        } catch (IOException e) {
            throw new FriendlyException("yt-dlp no esta instalado", COMMON, e);
        }
        try {
            if (!process.waitFor(30, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new FriendlyException("X tardo demasiado en responder", COMMON, null);
            }
            final List<String> lines = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).lines().filter(line -> !line.isBlank()).toList();
            if (process.exitValue() != 0 || lines.size() < 2 || !lines.get(lines.size() - 1).startsWith("http")) {
                throw new FriendlyException(lines.isEmpty() ? "No encontre video en ese post" : lines.get(lines.size() - 1), COMMON, null);
            }
            return lines;
        } catch (IOException | InterruptedException e) {
            process.destroyForcibly();
            throw new FriendlyException("No pude leer el video de X", COMMON, e);
        }
    }

    @Override
    public boolean isTrackEncodable(AudioTrack track) {
        return false;
    }

    @Override
    public void encodeTrack(AudioTrack track, DataOutput output) {
    }

    @Override
    public AudioTrack decodeTrack(AudioTrackInfo trackInfo, DataInput input) {
        return null;
    }

    @Override
    public void shutdown() {
        http.shutdown();
    }

    public static void main(String[] args) {
        assert isTweet("https://x.com/user/status/1234567890");
        assert isTweet("https://twitter.com/user/status/1234567890?s=20");
        assert isTweet("https://mobile.twitter.com/user/status/1234567890/video/1");
        assert !isTweet("https://x.com/user");
        assert !isTweet("https://www.youtube.com/watch?v=abc");
        assert !isTweet("ytsearch:x.com/user/status/1");
        System.out.println("ok");
    }
}
