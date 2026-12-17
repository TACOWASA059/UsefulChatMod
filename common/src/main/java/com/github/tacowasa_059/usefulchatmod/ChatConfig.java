package com.github.tacowasa_059.usefulchatmod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class ChatConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static ChatConfig INSTANCE = new ChatConfig();

    public boolean displayTimestamp = true;
    public String timestampFormat = "HH:mm:ss";
    public String timestampColor = "gray";
    public String chatColor = "green";
    public String tellColor = "red";
    public boolean enableCopy = true;
    public boolean debugOutput = false;
    public boolean enableSwitchButton = true;

    private static Path path() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config/usefulchatmod.json");
    }

    public static void load() {
        try {
            if (Files.exists(path())) INSTANCE = GSON.fromJson(Files.readString(path()), ChatConfig.class);
            if (INSTANCE == null) INSTANCE = new ChatConfig();
        } catch (Exception e) {
            INSTANCE = new ChatConfig();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(path().getParent());
            Files.writeString(path(), GSON.toJson(INSTANCE));
        } catch (IOException e) {
            throw new RuntimeException("Could not save Useful Chat Mod config", e);
        }
    }

    public static ChatFormatting color(String name) {
        try {
            ChatFormatting value = ChatFormatting.valueOf(name.toUpperCase(Locale.ROOT));
            return value.isColor() ? value : ChatFormatting.WHITE;
        } catch (RuntimeException e) {
            return ChatFormatting.WHITE;
        }
    }
}
