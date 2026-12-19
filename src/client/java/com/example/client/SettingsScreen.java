package com.example.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class SettingsScreen extends Screen {
    private static final String[] TABS = {"General", "Visuals", "HUD", "Sound", "Controls", "Profiles", "Themes"};
    private static final String[] THEMES = {"Dark gray", "Dark red", "Ice blue"};
    private static final int[] ACCENTS = {0xFF8A8A8A, 0xFFE02020, 0xFF6FB7FF};
    private static final int RED = 0xE02020;
    private static final Identifier AV1 = new Identifier("modmenu", "textures/gui/avatar1.png");
    private static final Identifier AV2 = new Identifier("modmenu", "textures/gui/avatar2.png");

    private static int tab = 1;
    private static int theme = 0;
    private static final boolean[] TOG = {true, true, false, true, true, true};
    private static final int[] VAL = {70, 100, 90, 90, 30, 80, 40};
    private static final int[] MIN = {0, 50, 0, 30, 0, 0, 0};
    private static final int[] MAX = {100, 150, 100, 110, 100, 100, 100};

    private static final class Hit {
        final int type, idx, x, y, w, h;
        Hit(int type, int idx, int x, int y, int w, int h) {
            this.type = type; this.idx = idx; this.x = x; this.y = y; this.w = w; this.h = h;
        }
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final List<Hit> hits = new ArrayList<>();
    private Hit dragging;
    private int px, py, pw, ph;

    public SettingsScreen() {
        super(Text.literal("KUKI CLIENT"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        this.renderBackground(ctx);
        hits.clear();
        pw = Math.min(480, this.width - 20);
        ph = Math.min(270, this.height - 20);
        px = (this.width - pw) / 2;
        py = (this.height - ph) / 2;
        int accent = ACCENTS[theme];

        for (int i = 4; i >= 1; i--) {
            int a = 0x60 / i;
            ctx.drawBorder(px - i, py - i, pw + 2 * i, ph + 2 * i, (a << 24) | RED);
        }
        ctx.fill(px, py, px + pw, py + ph, 0xCC101010);
        ctx.drawBorder(px, py, pw, ph, 0xFF000000 | RED);

        ctx.drawTexture(AV1, px + 8, py + 8, 12, 12, 0f, 0f, 128, 128, 128, 128);
        ctx.drawText(this.textRenderer, "KUKI CLIENT", px + 24, py + 10, 0xFFFFFFFF, false);

        for (int i = 0; i < TABS.length; i++) {
            int ty = py + 32 + i * 18;
            boolean sel = i == tab;
            if (sel) ctx.fill(px + 6, ty - 2, px + 96, ty + 12, 0x40FFFFFF);
            ctx.fill(px + 12, ty + 3, px + 16, ty + 7, sel ? accent : 0xFF606060);
            ctx.drawText(this.textRenderer, TABS[i], px + 22, ty, sel ? 0xFFFFFFFF : 0xFFAAAAAA, false);
            hits.add(new Hit(0, i, px + 6, ty - 2, 90, 14));
        }
        ctx.drawTexture(AV2, px + 8, py + ph - 28, 14, 14, 0f, 0f, 128, 128, 128, 128);
        ctx.drawText(this.textRenderer, "Player", px + 26, py + ph - 28, 0xFFFFFFFF, false);
        ctx.drawText(this.textRenderer, "Profile: default", px + 26, py + ph - 18, 0xFF888888, false);

        int c1 = px + 110, c2 = px + 300, cw = pw - 110 - 10 > 340 ? 170 : (pw - 130) / 2;
        if (cw < 100) cw = 100;
        c2 = c1 + cw + 20;

        if (tab == 1) {
            int y = py + 12;
            y = header(ctx, "Rendering", c1, y);
            y = toggle(ctx, "Particles", 0, c1, y, cw, mx, my);
            y = toggle(ctx, "Smooth lighting", 1, c1, y, cw, mx, my);
            y = toggle(ctx, "Clouds", 2, c1, y, cw, mx, my);
            y = slider(ctx, "Brightness", 0, c1, y, cw);
            y = slider(ctx, "UI scale", 1, c1, y, cw);
            y += 10;
            y = header(ctx, "Interface", c1, y);
            ctx.drawText(this.textRenderer, "Theme", c1, y, 0xFFDDDDDD, false);
            y += 12;
            ctx.fill(c1, y, c1 + cw, y + 12, 0x55FFFFFF);
            ctx.drawText(this.textRenderer, THEMES[theme], c1 + 4, y + 2, 0xFFFFFFFF, false);
            hits.add(new Hit(3, 0, c1, y, cw, 12));
            y += 16;
            y = toggle(ctx, "Show FPS", 3, c1, y, cw, mx, my);
            y = toggle(ctx, "Coordinates", 4, c1, y, cw, mx, my);
            slider(ctx, "HUD opacity", 2, c1, y, cw);

            y = py + 12;
            y = header(ctx, "Camera", c2, y);
            y = slider(ctx, "FOV", 3, c2, y, cw);
            y = slider(ctx, "Zoom", 4, c2, y, cw);
            y += 10;
            y = header(ctx, "Sound", c2, y);
            y = slider(ctx, "Master", 5, c2, y, cw);
            y = slider(ctx, "Music", 6, c2, y, cw);
            y = toggle(ctx, "UI sounds", 5, c2, y, cw, mx, my);
            y += 6;
            y = header(ctx, "Keybind", c2, y);
            ctx.drawText(this.textRenderer, "Open menu", c2, y, 0xFFDDDDDD, false);
            y += 12;
            ctx.fill(c2, y, c2 + cw, y + 12, 0x55FFFFFF);
            ctx.drawText(this.textRenderer, "Right Shift", c2 + 4, y + 2, 0xFFFFFFFF, false);
        } else {
            ctx.drawText(this.textRenderer, TABS[tab], c1, py + 12, 0xFF888888, false);
            ctx.drawText(this.textRenderer, "Nothing here yet", c1, py + 28, 0xFFAAAAAA, false);
        }
        super.render(ctx, mx, my, delta);
    }

    private int header(DrawContext ctx, String text, int x, int y) {
        ctx.drawText(this.textRenderer, text, x, y, 0xFFFFFFFF, false);
        return y + 14;
    }

    private int toggle(DrawContext ctx, String label, int idx, int x, int y, int w, int mx, int my) {
        ctx.drawText(this.textRenderer, label, x, y + 1, 0xFFDDDDDD, false);
        int tx = x + w - 20;
        boolean on = TOG[idx];
        ctx.fill(tx, y + 1, tx + 20, y + 9, on ? ACCENTS[theme] : 0xFF404040);
        int kx = on ? tx + 12 : tx;
        ctx.fill(kx, y + 1, kx + 8, y + 9, 0xFFFFFFFF);
        hits.add(new Hit(1, idx, x, y, w, 11));
        return y + 14;
    }

    private int slider(DrawContext ctx, String label, int idx, int x, int y, int w) {
        ctx.drawText(this.textRenderer, label, x, y, 0xFFDDDDDD, false);
        String v = String.valueOf(VAL[idx]);
        ctx.drawText(this.textRenderer, v, x + w - this.textRenderer.getWidth(v), y, 0xFFDDDDDD, false);
        int ty = y + 12;
        ctx.fill(x, ty, x + w, ty + 2, 0xFF404040);
        float f = (VAL[idx] - MIN[idx]) / (float) (MAX[idx] - MIN[idx]);
        int kx = x + Math.round(f * (w - 4));
        ctx.fill(x, ty, kx, ty + 2, ACCENTS[theme]);
        ctx.fill(kx, ty - 2, kx + 4, ty + 4, 0xFFFFFFFF);
        hits.add(new Hit(2, idx, x, y + 8, w, 12));
        return y + 24;
    }

    private void setSlider(Hit h, double mx) {
        double f = Math.max(0, Math.min(1, (mx - h.x) / (double) h.w));
        VAL[h.idx] = MIN[h.idx] + (int) Math.round(f * (MAX[h.idx] - MIN[h.idx]));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            for (Hit h : hits) {
                if (!h.in(mx, my)) continue;
                if (h.type == 0) tab = h.idx;
                else if (h.type == 1) TOG[h.idx] = !TOG[h.idx];
                else if (h.type == 2) { dragging = h; setSlider(h, mx); }
                else if (h.type == 3) theme = (theme + 1) % THEMES.length;
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) {
            setSlider(dragging, mx);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }
}
