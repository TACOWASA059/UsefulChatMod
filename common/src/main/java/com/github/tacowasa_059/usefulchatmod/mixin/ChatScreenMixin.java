package com.github.tacowasa_059.usefulchatmod.mixin;

import com.github.tacowasa_059.usefulchatmod.ChatConfig;
import com.github.tacowasa_059.usefulchatmod.ChatFeatures;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {
    @Unique private boolean usefulchatmod$showHelp;

    protected ChatScreenMixin() { super(net.minecraft.network.chat.Component.empty()); }

    @Inject(method = "init", at = @At("TAIL"))
    private void usefulchatmod$open(CallbackInfo ci) { ChatFeatures.openChat(); }

    @Inject(method = "render", at = @At("TAIL"))
    private void usefulchatmod$tabs(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!ChatConfig.INSTANCE.enableSwitchButton) return;
        String all = I18n.get("usefulchatmod.category.all");
        String at = I18n.get("usefulchatmod.category.at");
        int x = 2;
        int y = height - 38;
        int w1 = font.width(all) + 18;
        int w2 = font.width(at) + 18;
        graphics.fill(x, y, x + w1, y + 13, ChatFeatures.allChat ? 0xFF277D38 : 0xE0101010);
        graphics.fill(x + w1, y, x + w1 + w2, y + 13, ChatFeatures.allChat ? 0xE0101010 : 0xFF277D38);
        int selectedX = ChatFeatures.allChat ? x : x + w1;
        int selectedWidth = ChatFeatures.allChat ? w1 : w2;
        graphics.fill(selectedX, y + 11, selectedX + selectedWidth, y + 13, 0xFF71E88D);
        graphics.drawString(font, ">", selectedX + 5, y + 2, 0xFFFFFF);
        graphics.drawString(font, all, x + 14, y + 2, ChatFeatures.allChat ? 0xFFFFFF : 0xBBBBBB);
        graphics.drawString(font, at, x + w1 + 14, y + 2, ChatFeatures.allChat ? 0xBBBBBB : 0xFFFFFF);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void usefulchatmod$help(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        int x = width - 19;
        graphics.fill(x, 4, x + 15, 19, usefulchatmod$showHelp ? 0xE02D593A : 0xDD202020);
        if (usefulchatmod$showHelp) graphics.fill(x, 17, x + 15, 19, 0xFF71E88D);
        graphics.drawCenteredString(font, "?", x + 7, 7, 0xFFFFFF);
        if (usefulchatmod$showHelp) {
            List<Component> rows = List.of(
                    Component.translatable("usefulchatmod.help.title"),
                    Component.translatable(ChatFeatures.allChat ? "usefulchatmod.help.active.all" : "usefulchatmod.help.active.private"),
                    Component.translatable("usefulchatmod.help.click"),
                    Component.translatable("usefulchatmod.help.shift"),
                    Component.translatable("usefulchatmod.help.alt"),
                    Component.translatable("usefulchatmod.help.ctrl"),
                    Component.translatable("usefulchatmod.help.tabs"),
                    Component.translatable("usefulchatmod.help.f9")
            );
            int panelWidth = 170;
            for (Component row : rows) panelWidth = Math.max(panelWidth, font.width(row) + 16);
            panelWidth = Math.min(panelWidth, width - 8);
            int left = width - panelWidth - 4;
            int top = 23;
            int bottom = top + 10 + rows.size() * 13;
            graphics.fill(left, top, width - 4, bottom, 0xEC101010);
            graphics.fill(left, top, width - 4, top + 2, 0xFF71E88D);
            for (int i = 0; i < rows.size(); i++)
                graphics.drawString(font, rows.get(i), left + 8, top + 7 + i * 13, i < 2 ? 0x71E88D : 0xFFFFFF);
        }
        if (mouseX >= x && mouseX < x + 15 && mouseY >= 4 && mouseY < 19) {
            graphics.renderTooltip(font, Component.translatable(usefulchatmod$showHelp ? "usefulchatmod.help.close" : "usefulchatmod.help.open"), mouseX, mouseY);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void usefulchatmod$select(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button != 0) return;
        if (mouseX >= width - 19 && mouseX < width - 4 && mouseY >= 4 && mouseY < 19) {
            usefulchatmod$showHelp = !usefulchatmod$showHelp;
            cir.setReturnValue(true);
            return;
        }
        if (!ChatConfig.INSTANCE.enableSwitchButton) return;
        int y = height - 38;
        if (mouseY < y || mouseY > y + 13) return;
        int w1 = font.width(I18n.get("usefulchatmod.category.all")) + 18;
        int w2 = font.width(I18n.get("usefulchatmod.category.at")) + 18;
        if (mouseX >= 2 && mouseX < 2 + w1) {
            if (!ChatFeatures.allChat) {
                ChatFeatures.allChat = true;
                minecraft.gui.setOverlayMessage(Component.translatable("usefulchatmod.tab.all.selected"), false);
            }
            cir.setReturnValue(true);
        } else if (mouseX >= 2 + w1 && mouseX < 2 + w1 + w2) {
            if (ChatFeatures.allChat) {
                ChatFeatures.allChat = false;
                minecraft.gui.setOverlayMessage(Component.translatable("usefulchatmod.tab.private.selected"), false);
            }
            cir.setReturnValue(true);
        }
    }
}
