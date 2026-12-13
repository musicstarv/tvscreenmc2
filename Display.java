package me.tvscreen.mod;

import java.awt.image.BufferedImage;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/** Рисует последний кадр поверх игры (только на этом клиенте). */
final class Display {
    private static final Identifier ID = Identifier.of("tvstream", "screen");
    private static final double[] SIZES = {0.30, 0.50, 0.75, 1.00};

    private static volatile BufferedImage pending;
    private static volatile boolean cleared;
    private static NativeImageBackedTexture tex;
    private static int texW;
    private static int texH;
    private static int sizeIdx = 1;

    private Display() {}

    /** Вызывается из потока захвата. */
    static void submit(BufferedImage img) {
        pending = img;
    }

    static void clear() {
        pending = null;
        cleared = true;
    }

    static int cycleSize() {
        sizeIdx = (sizeIdx + 1) % SIZES.length;
        return (int) Math.round(SIZES[sizeIdx] * 100);
    }

    static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (cleared) { // трансляция остановлена — убрать текстуру
            cleared = false;
            if (tex != null) {
                mc.getTextureManager().destroyTexture(ID);
                tex = null;
            }
        }
        BufferedImage img = pending;
        if (img != null) {
            upload(mc, img);
        }
        if (tex == null || mc.options.hudHidden) {
            return;
        }
        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();
        double f = SIZES[sizeIdx];
        int w = (int) (sw * f);
        int h = (int) ((long) w * texH / texW);
        if (h > sh) {
            h = sh;
            w = (int) ((long) h * texW / texH);
        }
        int x = f >= 1.0 ? (sw - w) / 2 : sw - w - 4; // правый верхний угол, либо по центру
        int y = f >= 1.0 ? (sh - h) / 2 : 4;
        ctx.drawTexture(RenderLayer::getGuiTextured, ID, x, y, 0f, 0f, w, h, texW, texH, texW, texH);
    }

    private static void upload(MinecraftClient mc, BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        if (tex == null || w != texW || h != texH) {
            tex = new NativeImageBackedTexture(new NativeImage(w, h, false));
            texW = w;
            texH = h;
            mc.getTextureManager().registerTexture(ID, tex);
        }
        NativeImage ni = tex.getImage();
        if (ni == null) {
            return;
        }
        int[] px = img.getRGB(0, 0, w, h, null, 0, w);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                ni.setColorArgb(x, y, 0xFF000000 | px[y * w + x]);
            }
        }
        tex.upload();
    }
}
