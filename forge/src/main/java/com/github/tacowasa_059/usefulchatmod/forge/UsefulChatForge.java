package com.github.tacowasa_059.usefulchatmod.forge;

import com.github.tacowasa_059.usefulchatmod.ChatConfig;
import com.github.tacowasa_059.usefulchatmod.ChatFeatures;
import com.github.tacowasa_059.usefulchatmod.ConfigScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.lwjgl.glfw.GLFW;

@Mod(ChatFeatures.MOD_ID)
public final class UsefulChatForge {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ChatFeatures.MOD_ID);
    private static final RegistryObject<SoundEvent> NOTIFICATION = SOUNDS.register("notification", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ChatFeatures.MOD_ID, "notification")));

    public UsefulChatForge() {
        SOUNDS.register(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus());
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new ConfigScreen(parent)));
    }

    @Mod.EventBusSubscriber(modid = ChatFeatures.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        public static KeyMapping key;
        @SubscribeEvent public static void registerKeys(RegisterKeyMappingsEvent event) {
            ChatConfig.load();
            key = new KeyMapping("key.usefulchatmod.setting", GLFW.GLFW_KEY_F9, "key.category.usefulchatmod");
            event.register(key);
            ChatFeatures.notification = NOTIFICATION.get();
        }
    }

    @Mod.EventBusSubscriber(modid = ChatFeatures.MOD_ID, value = Dist.CLIENT)
    public static final class ClientEvents {
        @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END || ModEvents.key == null) return;
            Minecraft mc = Minecraft.getInstance();
            while (ModEvents.key.consumeClick()) if (mc.screen == null) mc.setScreen(new ConfigScreen(null));
        }
    }
}
