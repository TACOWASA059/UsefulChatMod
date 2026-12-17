package com.github.tacowasa_059.usefulchatmod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ConfigScreen extends Screen {
    private static final List<String> COLORS = List.of("black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple", "gold", "gray", "dark_gray", "blue", "green", "aqua", "red", "light_purple", "yellow", "white");
    private static final List<String> FORMATS = List.of("HH:mm:ss", "yyyy/MM/dd HH:mm:ss", "MM/dd HH:mm:ss", "MM/dd HH:mm:ss.SSS", "HH:mm:ss.SSS");
    private final Screen parent;
    private final boolean previewMode;
    private int row;
    private int optionWidth;

    public ConfigScreen(Screen parent) {
        this(parent, false);
    }

    private ConfigScreen(Screen parent, boolean previewMode) {
        super(Component.translatable("usefulchatmod.configGui.title"));
        this.parent = parent;
        this.previewMode = previewMode;
    }

    @Override protected void init() {
        optionWidth = Math.min(280, width - 24);
        row = 0;
        if (!previewMode) {
            bool("DisplayTimestamp", () -> ChatConfig.INSTANCE.displayTimestamp, v -> ChatConfig.INSTANCE.displayTimestamp = v);
            cycle("Timestamp_Format", FORMATS, () -> ChatConfig.INSTANCE.timestampFormat, v -> ChatConfig.INSTANCE.timestampFormat = v);
            cycle("Timestamp_Color", COLORS, () -> ChatConfig.INSTANCE.timestampColor, v -> ChatConfig.INSTANCE.timestampColor = v);
            cycle("chatColor", COLORS, () -> ChatConfig.INSTANCE.chatColor, v -> ChatConfig.INSTANCE.chatColor = v);
            cycle("tellColor", COLORS, () -> ChatConfig.INSTANCE.tellColor, v -> ChatConfig.INSTANCE.tellColor = v);
            bool("copy_chat", () -> ChatConfig.INSTANCE.enableCopy, v -> ChatConfig.INSTANCE.enableCopy = v);
            bool("enablebutton", () -> ChatConfig.INSTANCE.enableSwitchButton, v -> ChatConfig.INSTANCE.enableSwitchButton = v);
            bool("debug_output", () -> ChatConfig.INSTANCE.debugOutput, v -> ChatConfig.INSTANCE.debugOutput = v);
        }
        addRenderableWidget(Button.builder(Component.translatable(previewMode ? "usefulchatmod.config.back" : "usefulchatmod.config.preview"),
                b -> minecraft.setScreen(new ConfigScreen(parent, !previewMode)))
                .bounds(width / 2 - 105, height - 28, 100, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("usefulchatmod.config.gui.done"), b -> onClose())
                .bounds(width / 2 + 5, height - 28, 100, 20).build());
    }

    private void bool(String key, Supplier<Boolean> get, Consumer<Boolean> set) {
        addOption(key, () -> Component.translatable(get.get() ? "usefulchatmod.config.on" : "usefulchatmod.config.off").getString(),
                () -> set.accept(!get.get()));
    }

    private void cycle(String key, List<String> values, Supplier<String> get, Consumer<String> set) {
        addOption(key, get, () -> set.accept(values.get((values.indexOf(get.get()) + 1 + values.size()) % values.size())));
    }

    private void addOption(String key, Supplier<String> value, Runnable change) {
        String label = "usefulchatmod.config." + key;
        int y = 30 + row++ * 21;
        addRenderableWidget(Button.builder(optionText(label, value.get()), b -> {
            change.run();
            b.setMessage(optionText(label, value.get()));
            ChatConfig.save();
        }).bounds((width - optionWidth) / 2, y, optionWidth, 20).build());
    }

    private Component optionText(String label, String value) {
        return Component.literal(Component.translatable(label).getString() + ": " + value);
    }

    @Override public void onClose() {
        ChatConfig.save();
        minecraft.setScreen(parent);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 10, 0xFFFFFF);
        if (previewMode) renderPreview(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (!previewMode) {
            drawColorSwatch(graphics, 2, ChatConfig.INSTANCE.timestampColor);
            drawColorSwatch(graphics, 3, ChatConfig.INSTANCE.chatColor);
            drawColorSwatch(graphics, 4, ChatConfig.INSTANCE.tellColor);
        }
    }

    private void drawColorSwatch(GuiGraphics graphics, int optionRow, String name) {
        int x = (width + optionWidth) / 2 - 21;
        int y = 32 + optionRow * 21;
        Integer rgb = ChatConfig.color(name).getColor();
        int color = 0xFF000000 | (rgb == null ? 0xFFFFFF : rgb);
        graphics.fill(x, y, x + 16, y + 16, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + 15, y + 15, 0xFF000000);
        graphics.fill(x + 3, y + 3, x + 13, y + 13, color);
    }

    private void renderPreview(GuiGraphics graphics) {
        int left = 12;
        int right = width - 12;
        graphics.fill(left, 34, right, height - 39, 0xC0101010);
        graphics.drawCenteredString(font, Component.translatable("usefulchatmod.preview.title"), width / 2, 42, 0xFFFFFF);
        graphics.drawString(font, Component.translatable("usefulchatmod.preview.chat"), left + 8, 62, 0xAAAAAA);
        drawWrapped(graphics, ChatFeatures.preview(Component.translatable("usefulchatmod.preview.player").getString(),
                Component.translatable("usefulchatmod.preview.chat.message"), false), left + 8, 77, right - left - 16);
        graphics.drawString(font, Component.translatable("usefulchatmod.preview.tell"), left + 8, 116, 0xAAAAAA);
        drawWrapped(graphics, ChatFeatures.preview(Component.translatable("usefulchatmod.preview.player").getString(),
                Component.translatable("usefulchatmod.preview.tell.message"), true), left + 8, 131, right - left - 16);
    }

    private void drawWrapped(GuiGraphics graphics, Component text, int x, int y, int maxWidth) {
        for (FormattedCharSequence line : font.split(text, Math.max(40, maxWidth))) {
            graphics.drawString(font, line, x, y, 0xFFFFFF);
            y += 10;
        }
    }
}
