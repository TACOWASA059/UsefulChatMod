package com.github.tacowasa_059.usefulchatmod;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ChatFeatures {
    public static final String MOD_ID = "usefulchatmod";
    public static boolean allChat = true;
    public static boolean bypass = false;
    public static SoundEvent notification;
    private static ChatComponent privateChat;

    public static ChatComponent privateChat() {
        if (privateChat == null) privateChat = new ChatComponent(Minecraft.getInstance());
        return privateChat;
    }

    public static void openChat() {
        allChat = true;
        privateChat().resetChatScroll();
    }

    public static Component process(Component original) {
        if (bypass) return original;
        if (ChatConfig.INSTANCE.debugOutput) System.out.println("[UsefulChatMod] " + original);
        if (!(original.getContents() instanceof TranslatableContents contents)) return original;
        String key = contents.getKey();
        boolean incoming = key.equals("commands.message.display.incoming");
        boolean outgoing = key.equals("commands.message.display.outgoing");
        boolean chat = key.equals("chat.type.text") || key.equals("chat.type.announcement");
        if (!incoming && !outgoing && !chat) return original;
        Object[] args = contents.getArgs();
        if (args.length < 2) return original;
        String name = args[0] instanceof Component component ? component.getString() : String.valueOf(args[0]);
        Component message = args[1] instanceof Component component ? component : Component.literal(String.valueOf(args[1]));
        MutableComponent result = formatMessage(name, message, chat, incoming, outgoing);
        if (incoming || outgoing) {
            bypass = true;
            try { privateChat().addMessage(result); } finally { bypass = false; }
            if (incoming && notification != null) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) mc.player.playNotifySound(notification, SoundSource.MASTER, 1.0F, 1.0F);
            }
        }
        return result;
    }

    public static Component preview(String name, Component message, boolean incoming) {
        return formatMessage(name, message, !incoming, incoming, false);
    }

    private static MutableComponent formatMessage(String name, Component message, boolean chat, boolean incoming, boolean outgoing) {
        MutableComponent result = Component.empty();
        if (ChatConfig.INSTANCE.displayTimestamp) {
            try {
                String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern(ChatConfig.INSTANCE.timestampFormat));
                result.append(Component.literal("[" + time + "]").withStyle(ChatConfig.color(ChatConfig.INSTANCE.timestampColor)));
            } catch (IllegalArgumentException ignored) { }
        }
        if (incoming) result.append(Component.literal("☑").withStyle(ChatFormatting.GOLD));
        String prefix = chat ? "<" + name + "> " : name + (incoming ? I18n.get("usefulchatmod.message.display.incoming") : ": ");
        result.append(Component.literal(prefix).withStyle(style -> style.withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/tell " + name + " "))));
        MutableComponent body = message.copy().withStyle(ChatConfig.color(incoming || outgoing ? ChatConfig.INSTANCE.tellColor : ChatConfig.INSTANCE.chatColor));
        if (ChatConfig.INSTANCE.enableCopy && body.getStyle().getClickEvent() == null) {
            String value = message.getString();
            body.withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, value))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(value))));
        }
        result.append(body);
        return result;
    }

    public static boolean showingPrivate() {
        return !allChat && Minecraft.getInstance().screen instanceof ChatScreen;
    }
}
