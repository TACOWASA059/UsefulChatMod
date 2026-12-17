package com.github.tacowasa_059.usefulchatmod.mixin;

import com.github.tacowasa_059.usefulchatmod.ChatConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Inject(method = "handleComponentClicked", at = @At("HEAD"), cancellable = true)
    private void usefulchatmod$click(Style style, CallbackInfoReturnable<Boolean> cir) {
        if (!ChatConfig.INSTANCE.enableCopy || !(Minecraft.getInstance().screen instanceof ChatScreen screen) || style == null) return;
        ClickEvent event = style.getClickEvent();
        if (event == null || event.getAction() != ClickEvent.Action.COPY_TO_CLIPBOARD) return;
        String value = event.getValue();
        String feedback;
        if (Screen.hasShiftDown()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(value);
            feedback = "usefulchatmod.action.copied";
        } else if (Screen.hasAltDown()) {
            Util.getPlatform().openUri("https://www.google.com/search?q=" + URLEncoder.encode(value, StandardCharsets.UTF_8));
            feedback = "usefulchatmod.action.google";
        } else if (Screen.hasControlDown()) {
            Util.getPlatform().openUri("https://twitter.com/search?q=" + URLEncoder.encode(value, StandardCharsets.UTF_8));
            feedback = "usefulchatmod.action.twitter";
        } else {
            ((ChatScreenAccessor) screen).usefulchatmod$input().insertText(value);
            feedback = "usefulchatmod.action.inserted";
        }
        Minecraft.getInstance().gui.setOverlayMessage(Component.translatable(feedback), false);
        cir.setReturnValue(true);
    }
}
