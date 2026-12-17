package com.github.tacowasa_059.usefulchatmod.fabric;

import com.github.tacowasa_059.usefulchatmod.ChatConfig;
import com.github.tacowasa_059.usefulchatmod.ChatFeatures;
import com.github.tacowasa_059.usefulchatmod.ConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import org.lwjgl.glfw.GLFW;

public final class UsefulChatFabric implements ClientModInitializer, ModInitializer {
    @Override public void onInitialize() {
        ChatFeatures.notification = Registry.register(BuiltInRegistries.SOUND_EVENT,
                new ResourceLocation(ChatFeatures.MOD_ID, "notification"),
                SoundEvent.createVariableRangeEvent(new ResourceLocation(ChatFeatures.MOD_ID, "notification")));
    }

    @Override public void onInitializeClient() {
        ChatConfig.load();
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.usefulchatmod.setting", GLFW.GLFW_KEY_F9, "key.category.usefulchatmod"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) if (client.screen == null) client.setScreen(new ConfigScreen(null));
        });
    }
}
