package me.tvscreen.mod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Пока открыт этот экран, нажатия клавиш уходят в окно транслируемой игры, а не в Minecraft. */
final class TvScreen extends Screen {
    TvScreen() {
        super(Text.literal("TvStream"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // без затемнения и размытия — картинку должно быть видно
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer,
            Text.literal("Управление игрой — Esc чтобы вернуться в Minecraft"), width / 2, height - 16, 0xFFFFFF);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        int vk = Vk.fromGlfw(keyCode);
        if (vk > 0) {
            TvStreamMod.STREAMER.key(vk, true);
        }
        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        int vk = Vk.fromGlfw(keyCode);
        if (vk > 0) {
            TvStreamMod.STREAMER.key(vk, false);
        }
        return true;
    }

    @Override
    public void removed() {
        TvStreamMod.STREAMER.releaseAll();
    }
}
