package com.github.tacowasa_059.usefulchatmod.mixin;

import com.github.tacowasa_059.usefulchatmod.ChatConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Inject(method = "renderComponentHoverEffect", at = @At("HEAD"), cancellable = true)
    private void usefulchatmod$hover(Font font, Style style, int x, int y, CallbackInfo ci) {
        if (!ChatConfig.INSTANCE.enableCopy || !(Minecraft.getInstance().screen instanceof ChatScreen) || style == null) return;
        ClickEvent click = style.getClickEvent();
        HoverEvent hover = style.getHoverEvent();
        if (click == null || click.getAction() != ClickEvent.Action.COPY_TO_CLIPBOARD || hover == null || hover.getAction() != HoverEvent.Action.SHOW_TEXT) return;
        String key = Screen.hasShiftDown() ? "usefulchatmod.click.copy" : Screen.hasAltDown() ? "usefulchatmod.click.google" : Screen.hasControlDown() ? "usefulchatmod.click.twitter" : "usefulchatmod.click.insert";
        ((GuiGraphics) (Object) this).renderTooltip(font, Component.translatable(key), x, y);
        ci.cancel();
    }
}
