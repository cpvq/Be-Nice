package com.benice.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class BeNiceConfig {

    public enum Mode {
        /** Refuse to send the message at all, show a local warning. */
        BLOCK,
        /** Pop up a yes/no confirmation before sending as-is. */
        CONFIRM,
        /** Automatically censor the flagged words and send the rest. */
        CENSOR
    }

    public boolean filterOutgoing = true;
    public boolean filterIncoming = true;
    public Mode outgoingMode = Mode.CONFIRM;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path path;
    private static BeNiceConfig instance;

    public static BeNiceConfig get() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    private static Path configPath() {
        if (path == null) {
            path = FabricLoader.getInstance().getConfigDir().resolve("benice.json");
        }
        return path;
    }

    public static void load() {
        Path p = configPath();
        if (Files.exists(p)) {
            try (Reader reader = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
                instance = GSON.fromJson(reader, BeNiceConfig.class);
            } catch (IOException | RuntimeException e) {
                instance = new BeNiceConfig();
            }
        } else {
            instance = new BeNiceConfig();
        }
        if (instance == null) {
            instance = new BeNiceConfig();
        }
        save();
    }

    public static void save() {
        Path p = configPath();
        try {
            Files.createDirectories(p.getParent());
            try (Writer writer = Files.newBufferedWriter(p, StandardCharsets.UTF_8)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException ignored) {
            // Non-fatal: config just won't persist this run.
        }
    }
}
