package com.github.tacowasa_059.usefulchatmod.mixin;

import com.github.tacowasa_059.usefulchatmod.ChatFeatures;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
    @ModifyVariable(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Component usefulchatmod$format(Component message) {
        return (Object) this == net.minecraft.client.Minecraft.getInstance().gui.getChat() ? ChatFeatures.process(message) : message;
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void usefulchatmod$render(GuiGraphics graphics, int tickCount, int mouseX, int mouseY, CallbackInfo ci) {
        if (!ChatFeatures.bypass && (Object) this != ChatFeatures.privateChat() && ChatFeatures.showingPrivate()) {
            ChatFeatures.bypass = true;
            try { ChatFeatures.privateChat().render(graphics, tickCount, mouseX, mouseY); } finally { ChatFeatures.bypass = false; }
            ci.cancel();
        }
    }

    @Inject(method = "getClickedComponentStyleAt", at = @At("HEAD"), cancellable = true)
    private void usefulchatmod$click(double x, double y, CallbackInfoReturnable<Style> cir) {
        if ((Object) this != ChatFeatures.privateChat() && ChatFeatures.showingPrivate())
            cir.setReturnValue(ChatFeatures.privateChat().getClickedComponentStyleAt(x, y));
    }

    @Inject(method = "scrollChat", at = @At("HEAD"), cancellable = true)
    private void usefulchatmod$scroll(int amount, CallbackInfo ci) {
        if ((Object) this != ChatFeatures.privateChat() && ChatFeatures.showingPrivate()) {
            ChatFeatures.privateChat().scrollChat(amount);
            ci.cancel();
        }
    }

    @Inject(method = "clearMessages", at = @At("HEAD"))
    private void usefulchatmod$clear(boolean clearSent, CallbackInfo ci) {
        if ((Object) this != ChatFeatures.privateChat()) ChatFeatures.privateChat().clearMessages(clearSent);
    }
}
