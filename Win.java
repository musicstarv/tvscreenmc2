package me.tvscreen.mod;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.win32.StdCallLibrary;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public final class Win {
    private static final int WM_KEYDOWN = 256;
    private static final int WM_KEYUP = 257;
    private static final int PW_RENDERFULLCONTENT = 2;

    private Win() {
    }

    public static boolean supported() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    public static List<WindowInfo> windows() {
        ArrayList<WindowInfo> out = new ArrayList<WindowInfo>();
        User32 u = User32.I;
        u.EnumWindows((hwnd, data) -> {
            if (!u.IsWindowVisible(hwnd) || u.IsIconic(hwnd)) {
                return true;
            }
            char[] buf = new char[256];
            int n = u.GetWindowTextW(hwnd, buf, buf.length);
            if (n <= 0) {
                return true;
            }
            Rect r = new Rect();
            if (!u.GetWindowRect(hwnd, r)) {
                return true;
            }
            int w = r.right - r.left;
            int h = r.bottom - r.top;
            if (w < 120 || h < 80) {
                return true;
            }
            out.add(new WindowInfo(hwnd, new String(buf, 0, n), w, h));
            return true;
        }, null);
        return out;
    }

    public static boolean isWindow(Pointer hwnd) {
        return User32.I.IsWindow(hwnd);
    }

    public static Rectangle rect(Pointer hwnd) {
        Rect r = new Rect();
        if (!User32.I.GetWindowRect(hwnd, r)) {
            return null;
        }
        int w = r.right - r.left;
        int h = r.bottom - r.top;
        return w > 0 && h > 0 ? new Rectangle(r.left, r.top, w, h) : null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static BufferedImage capture(Pointer hwnd) {
        Rectangle rc = Win.rect(hwnd);
        if (rc == null || rc.width > 8192 || rc.height > 8192) {
            return null;
        }
        int w = rc.width;
        int h = rc.height;
        User32 u = User32.I;
        Gdi32 g = Gdi32.I;
        Pointer screen = u.GetDC(null);
        Pointer mem = g.CreateCompatibleDC(screen);
        Pointer bmp = g.CreateCompatibleBitmap(screen, w, h);
        Pointer old = g.SelectObject(mem, bmp);
        BufferedImage img = null;
        try {
            boolean ok = u.PrintWindow(hwnd, mem, 2);
            g.SelectObject(mem, old);
            old = null;
            if (ok) {
                BitmapInfo bi = new BitmapInfo();
                bi.biSize = 40;
                bi.biWidth = w;
                bi.biHeight = -h;
                bi.biPlanes = 1;
                bi.biBitCount = (short)32;
                bi.biCompression = 0;
                int[] px = new int[w * h];
                int lines = g.GetDIBits(mem, bmp, 0, h, px, bi, 0);
                if (lines > 0) {
                    img = new BufferedImage(w, h, 1);
                    img.setRGB(0, 0, w, h, px, 0, w);
                }
            }
        }
        finally {
            if (old != null) {
                g.SelectObject(mem, old);
            }
            g.DeleteObject(bmp);
            g.DeleteDC(mem);
            u.ReleaseDC(null, screen);
        }
        return img;
    }

    public static void postKey(Pointer hwnd, int vk, boolean down, boolean repeat) {
        int sc = User32.I.MapVirtualKeyW(vk, 0);
        boolean ext = vk >= 33 && vk <= 40 || vk == 45 || vk == 46;
        long lp = 1L | (long)sc << 16 | (ext ? 0x1000000L : 0L);
        if (!down) {
            lp |= 0xC0000000L;
        } else if (repeat) {
            lp |= 0x40000000L;
        }
        User32.I.PostMessageW(hwnd, down ? 256 : 257, vk, lp);
    }

    public static interface User32
    extends StdCallLibrary {
        public static final User32 I = Native.load("user32", User32.class);

        public boolean EnumWindows(EnumProc var1, Pointer var2);

        public int GetWindowTextW(Pointer var1, char[] var2, int var3);

        public boolean IsWindowVisible(Pointer var1);

        public boolean IsIconic(Pointer var1);

        public boolean IsWindow(Pointer var1);

        public boolean GetWindowRect(Pointer var1, Rect var2);

        public boolean PostMessageW(Pointer var1, int var2, long var3, long var5);

        public int MapVirtualKeyW(int var1, int var2);

        public Pointer GetDC(Pointer var1);

        public int ReleaseDC(Pointer var1, Pointer var2);

        public boolean PrintWindow(Pointer var1, Pointer var2, int var3);
    }

    public static interface EnumProc
    extends StdCallLibrary.StdCallCallback {
        public boolean callback(Pointer var1, Pointer var2);
    }

    @Structure.FieldOrder(value={"left", "top", "right", "bottom"})
    public static class Rect
    extends Structure {
        public int left;
        public int top;
        public int right;
        public int bottom;
    }

    public static interface Gdi32
    extends StdCallLibrary {
        public static final Gdi32 I = Native.load("gdi32", Gdi32.class);

        public Pointer CreateCompatibleDC(Pointer var1);

        public Pointer CreateCompatibleBitmap(Pointer var1, int var2, int var3);

        public Pointer SelectObject(Pointer var1, Pointer var2);

        public boolean DeleteObject(Pointer var1);

        public boolean DeleteDC(Pointer var1);

        public int GetDIBits(Pointer var1, Pointer var2, int var3, int var4, int[] var5, BitmapInfo var6, int var7);
    }

    @Structure.FieldOrder(value={"biSize", "biWidth", "biHeight", "biPlanes", "biBitCount", "biCompression", "biSizeImage", "biXPelsPerMeter", "biYPelsPerMeter", "biClrUsed", "biClrImportant", "bmiColors"})
    public static class BitmapInfo
    extends Structure {
        public int biSize;
        public int biWidth;
        public int biHeight;
        public short biPlanes;
        public short biBitCount;
        public int biCompression;
        public int biSizeImage;
        public int biXPelsPerMeter;
        public int biYPelsPerMeter;
        public int biClrUsed;
        public int biClrImportant;
        public byte[] bmiColors = new byte[4];
    }

    public record WindowInfo(Pointer hwnd, String title, int width, int height) {
        @Override
        public String toString() {
            return this.title + "  (" + this.width + "x" + this.height + ")";
        }
    }
}

