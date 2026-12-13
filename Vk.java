package me.tvscreen.mod;

import org.lwjgl.glfw.GLFW;

/** GLFW-клавиша -> виртуальный код клавиши Windows (VK_*). 0 — не поддерживается. */
final class Vk {
    private Vk() {}

    static int fromGlfw(int k) {
        if (k >= GLFW.GLFW_KEY_A && k <= GLFW.GLFW_KEY_Z) return k;      // A-Z: коды совпадают
        if (k >= GLFW.GLFW_KEY_0 && k <= GLFW.GLFW_KEY_9) return k;      // 0-9: совпадают
        if (k >= GLFW.GLFW_KEY_F1 && k <= GLFW.GLFW_KEY_F12) return 0x70 + (k - GLFW.GLFW_KEY_F1);
        if (k >= GLFW.GLFW_KEY_KP_0 && k <= GLFW.GLFW_KEY_KP_9) return 0x60 + (k - GLFW.GLFW_KEY_KP_0);
        switch (k) {
            case GLFW.GLFW_KEY_LEFT: return 0x25;
            case GLFW.GLFW_KEY_UP: return 0x26;
            case GLFW.GLFW_KEY_RIGHT: return 0x27;
            case GLFW.GLFW_KEY_DOWN: return 0x28;
            case GLFW.GLFW_KEY_SPACE: return 0x20;
            case GLFW.GLFW_KEY_ENTER:
            case GLFW.GLFW_KEY_KP_ENTER: return 0x0D;
            case GLFW.GLFW_KEY_TAB: return 0x09;
            case GLFW.GLFW_KEY_BACKSPACE: return 0x08;
            case GLFW.GLFW_KEY_DELETE: return 0x2E;
            case GLFW.GLFW_KEY_INSERT: return 0x2D;
            case GLFW.GLFW_KEY_HOME: return 0x24;
            case GLFW.GLFW_KEY_END: return 0x23;
            case GLFW.GLFW_KEY_PAGE_UP: return 0x21;
            case GLFW.GLFW_KEY_PAGE_DOWN: return 0x22;
            case GLFW.GLFW_KEY_LEFT_SHIFT:
            case GLFW.GLFW_KEY_RIGHT_SHIFT: return 0x10;
            case GLFW.GLFW_KEY_LEFT_CONTROL:
            case GLFW.GLFW_KEY_RIGHT_CONTROL: return 0x11;
            case GLFW.GLFW_KEY_LEFT_ALT:
            case GLFW.GLFW_KEY_RIGHT_ALT: return 0x12;
            case GLFW.GLFW_KEY_COMMA: return 0xBC;
            case GLFW.GLFW_KEY_PERIOD: return 0xBE;
            case GLFW.GLFW_KEY_SLASH: return 0xBF;
            case GLFW.GLFW_KEY_SEMICOLON: return 0xBA;
            case GLFW.GLFW_KEY_APOSTROPHE: return 0xDE;
            case GLFW.GLFW_KEY_MINUS: return 0xBD;
            case GLFW.GLFW_KEY_EQUAL: return 0xBB;
            case GLFW.GLFW_KEY_LEFT_BRACKET: return 0xDB;
            case GLFW.GLFW_KEY_RIGHT_BRACKET: return 0xDD;
            case GLFW.GLFW_KEY_BACKSLASH: return 0xDC;
            default: return 0;
        }
    }
}
