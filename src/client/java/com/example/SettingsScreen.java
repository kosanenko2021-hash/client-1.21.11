package com.example.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class SettingsScreen extends Screen {

    private static final int BG = 0xE60E1018;
    private static final int SIDEBAR = 0xF0151823;
    private static final int ROW = 0xFF1B1F2E;
    private static final int ACCENT = 0xFFB32D38;
    private static final int OFF = 0xFF3A3F55;
    private static final int TEXT = 0xFFE6E8F2;
    private static final int MUTED = 0xFF8D93AD;

    private static final String[] CATEGORIES = {"General", "Visuals", "HUD", "Performance"};
    private int selected = 0;

    private final List<Toggle> toggles = new ArrayList<>();
    private final List<Slider> sliders = new ArrayList<>();
    private Slider dragging = null;

    private int px, py, pw = 480, ph = 300;

    public SettingsScreen() {
        super(Text.literal("KUKI CLIENT"));
    }

    @Override
    protected void init() {
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        toggles.clear();
        sliders.clear();

        int x = px + 130, w = pw - 145;
        int y = py + 50;

        switch (selected) {
            case 0 -> {
                toggles.add(new Toggle("Show FPS", x, y, w, true));
                toggles.add(new Toggle("Auto save", x, y + 34, w, false));
                sliders.add(new Slider("Volume", x, y + 68, w, 0, 100, 60));
            }
            case 1 -> {
                toggles.add(new Toggle("Particles", x, y, w, true));
                toggles.add(new Toggle("Smooth lighting", x, y + 34, w, true));
                sliders.add(new Slider("Brightness", x, y + 68, w, 0, 100, 70));
                sliders.add(new Slider("UI scale", x, y + 102, w, 50, 150, 100));
            }
            case 2 -> {
                toggles.add(new Toggle("Coordinates", x, y, w, true));
                toggles.add(new Toggle("Armor status", x, y + 34, w, false));
                sliders.add(new Slider("HUD opacity", x, y + 68, w, 0, 100, 90));
            }
            default -> {
                toggles.add(new Toggle("VSync", x, y, w, true));
                sliders.add(new Slider("Max FPS", x, y + 34, w, 30, 260, 144));
            }
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);

        ctx.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, ACCENT);
        ctx.fill(px, py, px + pw, py + ph, BG);

        ctx.fill(px + 8, py + 8, px + 118, py + ph - 8, SIDEBAR);
        ctx.drawText(textRenderer, "KUKI CLIENT", px + 18, py + 16, ACCENT, false);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int cy = py + 36 + i * 26;
            boolean sel = i == selected;
            boolean hover = mouseX >= px + 12 && mouseX <= px + 114
                    && mouseY >= cy && mouseY <= cy + 22;
            if (sel) ctx.fill(px + 12, cy, px + 114, cy + 22, 0x40B32D38);
            else if (hover) ctx.fill(px + 12, cy, px + 114, cy + 22, 0x20FFFFFF);
            if (sel) ctx.fill(px + 12, cy, px + 15, cy + 22, ACCENT);
            ctx.drawText(textRenderer, CATEGORIES[i], px + 22, cy + 7, sel ? TEXT : MUTED, false);
        }

        ctx.drawText(textRenderer, CATEGORIES[selected], px + 130, py + 16, TEXT, false);
        ctx.fill(px + 130, py + 32, px + pw - 15, py + 33, 0x30FFFFFF);

        for (Toggle t : toggles) t.render(ctx);
        for (Slider s : sliders) s.render(ctx);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            for (int i = 0; i < CATEGORIES.length; i++) {
                int cy = py + 36 + i * 26;
                if (mx >= px + 12 && mx <= px + 114 && my >= cy && my <= cy + 22) {
                    selected = i;
                    init();
                    return true;
                }
            }
            for (Toggle t : toggles) if (t.hit(mx, my)) { t.value = !t.value; return true; }
            for (Slider s : sliders) if (s.hit(mx, my)) { dragging = s; s.setFromMouse(mx); return true; }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) { dragging.setFromMouse(mx); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean shouldPause() { return false; }

    private class Toggle {
        final String label; final int x, y, w; boolean value;
        Toggle(String label, int x, int y, int w, boolean value) {
            this.label = label; this.x = x; this.y = y; this.w = w; this.value = value;
        }
        boolean hit(double mx, double my) { return mx >= x && mx <= x + w && my >= y && my <= y + 28; }
        void render(DrawContext ctx) {
            ctx.fill(x, y, x + w, y + 28, ROW);
            ctx.drawText(textRenderer, label, x + 10, y + 10, TEXT, false);
            int sx = x + w - 40, sy = y + 8;
            ctx.fill(sx, sy, sx + 28, sy + 12, value ? ACCENT : OFF);
            int kx = value ? sx + 16 : sx;
            ctx.fill(kx, sy, kx + 12, sy + 12, 0xFFFFFFFF);
        }
    }

    private class Slider {
        final String label; final int x, y, w; final double min, max; double value;
        Slider(String label, int x, int y, int w, double min, double max, double value) {
            this.label = label; this.x = x; this.y = y; this.w = w;
            this.min = min; this.max = max; this.value = value;
        }
        boolean hit(double mx, double my) { return mx >= x && mx <= x + w && my >= y && my <= y + 28; }
        int trackX() { return x + w - 130; }
        void setFromMouse(double mx) {
            double t = Math.max(0, Math.min(1, (mx - trackX()) / 110.0));
            value = min + t * (max - min);
        }
        void render(DrawContext ctx) {
            ctx.fill(x, y, x + w, y + 28, ROW);
            ctx.drawText(textRenderer, label, x + 10, y + 10, TEXT, false);
            int tx = trackX(), ty = y + 13;
            double t = (value - min) / (max - min);
            int fill = (int) (110 * t);
            ctx.fill(tx, ty, tx + 110, ty + 3, OFF);
            ctx.fill(tx, ty, tx + fill, ty + 3, ACCENT);
            ctx.fill(tx + fill - 3, ty - 3, tx + fill + 3, ty + 6, 0xFFFFFFFF);
            ctx.drawText(textRenderer, String.valueOf((int) value), tx + 116, y + 10, MUTED, false);
        }
    }
}
