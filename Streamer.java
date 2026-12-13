package me.tvscreen.mod;

import com.sun.jna.Pointer;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** Захватывает выбранное окно и отдаёт кадры локально (никакой сети). */
final class Streamer {
    private volatile boolean running;
    private volatile Pointer target;
    private volatile int tw = 640;
    private volatile int th = 480;
    private volatile int fps = 15;
    private final Set<Integer> held = ConcurrentHashMap.newKeySet();
    private volatile Thread thread;

    boolean isRunning() {
        return running;
    }

    synchronized void start(Pointer hwnd, int w, int h, int f,
                            Consumer<BufferedImage> sink, Consumer<String> status, Runnable onEnd) {
        stop();
        this.target = hwnd;
        this.tw = w;
        this.th = h;
        this.fps = Math.max(1, f);
        this.running = true;
        Thread t = new Thread(() -> loop(Thread.currentThread(), sink, status, onEnd), "TvStream-capture");
        t.setDaemon(true);
        this.thread = t;
        t.start();
    }

    synchronized void stop() {
        running = false;
        Thread t = thread;
        if (t != null && t != Thread.currentThread()) {
            t.interrupt();
        }
    }

    /** vk — виртуальный код клавиши Windows. */
    void key(int vk, boolean down) {
        Pointer h = target;
        if (!running || h == null) {
            return;
        }
        if (down) {
            if (held.add(vk)) {
                Win.postKey(h, vk, true, false);
            }
        } else if (held.remove(vk)) {
            Win.postKey(h, vk, false, false);
        }
    }

    void releaseAll() {
        Pointer h = target;
        if (h != null) {
            for (Integer vk : held) {
                Win.postKey(h, vk, false, false);
            }
        }
        held.clear();
    }

    private void loop(Thread me, Consumer<BufferedImage> sink, Consumer<String> status, Runnable onEnd) {
        Robot robot = null;
        try {
            status.accept("Идёт трансляция");
            while (running && thread == me) {
                long t0 = System.currentTimeMillis();
                Pointer h = target;
                if (!Win.isWindow(h)) {
                    status.accept("Окно закрыто");
                    break;
                }
                BufferedImage img = Win.capture(h);
                if (img == null) {
                    Rectangle r = Win.rect(h);
                    if (r == null) {
                        Thread.sleep(200L);
                        continue;
                    }
                    if (robot == null) {
                        robot = new Robot();
                    }
                    img = robot.createScreenCapture(r);
                }
                sink.accept(scale(img, tw, th));
                for (Integer vk : held) {
                    Win.postKey(h, vk, true, true); // автоповтор зажатых клавиш
                }
                long sleep = 1000L / fps - (System.currentTimeMillis() - t0);
                if (sleep > 0) {
                    Thread.sleep(sleep);
                }
            }
        } catch (InterruptedException ignored) {
        } catch (Throwable e) {
            status.accept("Ошибка: " + e);
        } finally {
            if (thread == me) {
                running = false;
                releaseAll();
                onEnd.run();
            }
        }
    }

    static BufferedImage scale(BufferedImage src, int tw, int th) {
        double sc = Math.min(1.0, Math.min((double) tw / src.getWidth(), (double) th / src.getHeight()));
        int w = Math.max(1, (int) Math.round(src.getWidth() * sc));
        int h = Math.max(1, (int) Math.round(src.getHeight() * sc));
        BufferedImage cur = src;
        while (cur.getWidth() / 2 >= w && cur.getHeight() / 2 >= h) {
            cur = resize(cur, cur.getWidth() / 2, cur.getHeight() / 2);
        }
        if (cur.getWidth() != w || cur.getHeight() != h || cur.getType() != BufferedImage.TYPE_INT_RGB) {
            cur = resize(cur, w, h);
        }
        return cur;
    }

    private static BufferedImage resize(BufferedImage src, int w, int h) {
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = dst.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return dst;
    }
}
