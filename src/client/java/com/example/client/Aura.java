package com.example.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ClickGui extends Screen {
    private static final String[] TABS = {"Бой", "Движение", "Игрок", "Визуалы", "Утилиты"};
    private static final int W = 520, H = 340, SIDE = 120;

    private int tab = 0;
    private boolean aboutOpen = true;
    private boolean wasDown = false;

    public ClickGui() {
        super(Text.literal("Kuki client"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int x0 = (this.width - W) / 2;
        int y0 = (this.height - H) / 2;

        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean click = down && !wasDown;
        wasDown = down;

        c.fill(0, 0, this.width, this.height, 0x99000000);
        c.fill(x0 - 1, y0 - 1, x0 + W + 1, y0 + H + 1, 0xFF22222A);
        c.fill(x0, y0, x0 + W, y0 + H, 0xFF09090D);
        c.fill(x0, y0, x0 + SIDE, y0 + H, 0xFF0B0B0F);
        c.fill(x0 + SIDE, y0, x0 + SIDE + 1, y0 + H, 0xFF1C1C22);

        String title = "Kuki client";
        c.drawText(textRenderer, title, x0 + (SIDE - textRenderer.getWidth(title)) / 2, y0 + 12, 0xFFFFFFFF, true);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y0 + 40 + i * 24;
            boolean hover = in(mx, my, x0 + 8, ty, SIDE - 16, 20);
            if (i == tab) c.fill(x0 + 8, ty, x0 + SIDE - 8, ty + 20, 0xFF1C1C22);
            else if (hover) c.fill(x0 + 8, ty, x0 + SIDE - 8, ty + 20, 0xFF121217);
            c.drawText(textRenderer, TABS[i], x0 + 18, ty + 6, i == tab ? 0xFFFFFFFF : 0xFFB5B5C0, true);
            if (click && hover) tab = i;
        }

        c.drawText(textRenderer, TABS[tab], x0 + SIDE + 14, y0 + 14, 0xFFFFFFFF, true);
        c.fill(x0 + SIDE + 1, y0 + 34, x0 + W, y0 + 35, 0xFF1A1A20);

        if (tab == 0) drawAura(c, mx, my, click, x0 + SIDE + 14, y0 + 48);
    }

    private void drawAura(DrawContext c, int mx, int my, boolean click, int x, int y) {
        int cw = 230, ch = 30;
        boolean hover = in(mx, my, x, y, cw, ch);
        c.fill(x - 1, y - 1, x + cw + 1, y + ch + 1, 0xFF22222A);
        c.fill(x, y, x + cw, y + ch, hover ? 0xFF14141A : 0xFF0E0E13);
        c.drawText(textRenderer, "Aura", x + 10, y + 11, 0xFFFFFFFF, true);

        int tx = x + cw - 40, ty = y + 8;
        c.fill(tx, ty, tx + 28, ty + 14, Aura.enabled ? 0xFF4C8CFF : 0xFF202028);
        int kx = Aura.enabled ? tx + 15 : tx + 1;
        c.fill(kx, ty + 1, kx + 12, ty + 13, 0xFFF0F0F5);

        if (click && in(mx, my, tx, ty, 28, 14)) Aura.enabled = !Aura.enabled;
        else if (click && hover) aboutOpen = !aboutOpen;

        if (aboutOpen) {
            int ry = y + ch + 4;
            boolean rh = in(mx, my, x, ry, cw, 24);
            c.fill(x, ry, x + cw, ry + 24, rh ? 0xFF14141A : 0xFF0E0E13);
            c.drawText(textRenderer, "Ротация: " + Aura.rotationName(), x + 10, ry + 8, 0xFFFFFFFF, true);
            if (click && rh) Aura.nextRotation();
        }
    }
}
