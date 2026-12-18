package com.example.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class ClickGui extends Screen {
    private static final String[] TABS = {"Бой", "Движение", "Игрок", "Визуалы", "Утилиты"};
    private static final int W = 520, H = 340, SIDE = 120, CW = 250;
    private static boolean keyWasDown = false;

    private int tab = 0;
    private boolean wasDown = false;

    public static void register() {
        Aura.init();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            long window = GLFW.glfwGetCurrentContext();
            boolean down = window != 0L
                    && GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (down && !keyWasDown && mc.screen == null && mc.player != null) {
                mc.setScreen(new ClickGui());
            }
            keyWasDown = down;
        });
    }

    public ClickGui() {
        super(Component.literal("Kuki client"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void rowBg(GuiGraphics g, int mx, int my, int x, int y) {
        boolean h = in(mx, my, x, y, CW, 24);
        g.fill(x, y, x + CW, y + 24, h ? 0xFF14141A : 0xFF0E0E13);
    }

    private boolean toggle(GuiGraphics g, int mx, int my, boolean click, int x, int y, String name, boolean on) {
        rowBg(g, mx, my, x, y);
        g.drawString(this.font, name, x + 10, y + 8, 0xFFFFFFFF, true);
        int tx = x + CW - 38, ty = y + 5;
        g.fill(tx, ty, tx + 28, ty + 14, on ? 0xFF4C8CFF : 0xFF202028);
        int kx = on ? tx + 15 : tx + 1;
        g.fill(kx, ty + 1, kx + 12, ty + 13, 0xFFF0F0F5);
        return click && in(mx, my, x, y, CW, 24);
    }

    private boolean choice(GuiGraphics g, int mx, int my, boolean click, int x, int y, String name, String value) {
        rowBg(g, mx, my, x, y);
        g.drawString(this.font, name, x + 10, y + 8, 0xFFFFFFFF, true);
        g.drawString(this.font, value, x + CW - 10 - this.font.width(value), y + 8, 0xFF4C8CFF, true);
        return click && in(mx, my, x, y, CW, 24);
    }

    private int stepper(GuiGraphics g, int mx, int my, boolean click, int x, int y, String name, String value) {
        rowBg(g, mx, my, x, y);
        g.drawString(this.font, name, x + 10, y + 8, 0xFFFFFFFF, true);
        int minusX = x + CW - 84, plusX = x + CW - 22;
        g.fill(minusX, y + 3, minusX + 18, y + 21, 0xFF1C1C22);
        g.fill(plusX, y + 3, plusX + 18, y + 21, 0xFF1C1C22);
        g.drawString(this.font, "-", minusX + 7, y + 8, 0xFFFFFFFF, true);
        g.drawString(this.font, "+", plusX + 6, y + 8, 0xFFFFFFFF, true);
        g.drawString(this.font, value, x + CW - 62 + (40 - this.font.width(value)) / 2, y + 8, 0xFFFFFFFF, true);
        if (click && in(mx, my, minusX, y + 3, 18, 18)) return -1;
        if (click && in(mx, my, plusX, y + 3, 18, 18)) return 1;
        return 0;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        Minecraft mc = Minecraft.getInstance();
        int x0 = (this.width - W) / 2;
        int y0 = (this.height - H) / 2;

        boolean down = mc.mouseHandler.isLeftPressed();
        boolean click = down && !wasDown;
        wasDown = down;

        g.fill(0, 0, this.width, this.height, 0x99000000);
        g.fill(x0 - 1, y0 - 1, x0 + W + 1, y0 + H + 1, 0xFF22222A);
        g.fill(x0, y0, x0 + W, y0 + H, 0xFF09090D);
        g.fill(x0, y0, x0 + SIDE, y0 + H, 0xFF0B0B0F);
        g.fill(x0 + SIDE, y0, x0 + SIDE + 1, y0 + H, 0xFF1C1C22);

        String title = "Kuki client";
        g.drawString(this.font, title, x0 + (SIDE - this.font.width(title)) / 2, y0 + 12, 0xFFFFFFFF, true);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y0 + 40 + i * 24;
            boolean hover = in(mx, my, x0 + 8, ty, SIDE - 16, 20);
            if (i == tab) g.fill(x0 + 8, ty, x0 + SIDE - 8, ty + 20, 0xFF1C1C22);
            else if (hover) g.fill(x0 + 8, ty, x0 + SIDE - 8, ty + 20, 0xFF121217);
            g.drawString(this.font, TABS[i], x0 + 18, ty + 6, i == tab ? 0xFFFFFFFF : 0xFFB5B5C0, true);
            if (click && hover) tab = i;
        }

        g.drawString(this.font, TABS[tab], x0 + SIDE + 14, y0 + 14, 0xFFFFFFFF, true);
        g.fill(x0 + SIDE + 1, y0 + 34, x0 + W, y0 + 35, 0xFF1A1A20);

        int x = x0 + SIDE + 14, y = y0 + 46;

        if (tab == 0) {
            if (toggle(g, mx, my, click, x, y, "Aura", Aura.enabled)) Aura.enabled = !Aura.enabled;
            y += 28;
            if (toggle(g, mx, my, click, x, y, "Ротация", Aura.rotate)) Aura.rotate = !Aura.rotate;
            y += 28;
            if (choice(g, mx, my, click, x, y, "Режим ротации", Aura.rotationName())) Aura.nextRotation();
            y += 28;
            if (choice(g, mx, my, click, x, y, "Спринт", Aura.sprintName())) Aura.nextSprint();
            y += 28;
            if (toggle(g, mx, my, click, x, y, "Только криты", Aura.onlyCrits)) Aura.onlyCrits = !Aura.onlyCrits;
            y += 28;
            int s = stepper(g, mx, my, click, x, y, "Скорость", String.valueOf((int) Aura.speed));
            if (s != 0) Aura.speed = Math.max(5f, Math.min(90f, Aura.speed + s * 5f));
            y += 28;
            int r = stepper(g, mx, my, click, x, y, "Дистанция", String.format("%.1f", Aura.range));
            if (r != 0) Aura.range = Math.max(1.0, Math.min(6.0, Math.round((Aura.range + r * 0.1) * 10.0) / 10.0));
        }
    }
}
