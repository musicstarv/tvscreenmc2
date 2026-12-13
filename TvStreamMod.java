package me.tvscreen.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Локальная версия: ничего не отправляется на сервер, плагин не нужен.
 * K — выбрать окно и запустить, J — управлять игрой, U — размер картинки.
 */
public final class TvStreamMod implements ClientModInitializer {
    static final Streamer STREAMER = new Streamer();

    @Override
    public void onInitializeClient() {
        KeyBinding picker = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.tvstream.picker", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.tvstream"));
        KeyBinding control = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.tvstream.control", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.tvstream"));
        KeyBinding size = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.tvstream.size", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_U, "category.tvstream"));

        HudRenderCallback.EVENT.register(Display::render);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (picker.wasPressed()) {
                Picker.open();
            }
            while (control.wasPressed()) {
                if (STREAMER.isRunning()) {
                    client.setScreen(new TvScreen());
                } else {
                    toast(client, "TvStream: сначала запусти трансляцию (клавиша K)");
                }
            }
            while (size.wasPressed()) {
                toast(client, "TvStream: размер картинки " + Display.cycleSize() + "%");
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> stopAll());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> stopAll());
    }

    private static void stopAll() {
        STREAMER.stop();
        Display.clear();
        Picker.closeWindow();
    }

    private static void toast(MinecraftClient client, String msg) {
        if (client.player != null) {
            client.player.sendMessage(Text.literal(msg), true);
        }
    }
}
