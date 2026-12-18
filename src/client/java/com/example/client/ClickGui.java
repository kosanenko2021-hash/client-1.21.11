package com.example.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ClickGui extends Screen {
    private static final int W = 480;
    private static final int H = 300;
    private static final int SW = 110;

    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFFB4B7C6;

    private static int BG, SIDE, ROW, LINE, OFF, ACCENT, SEL, HOV;
    private static boolean orange = false;

    private static final Identifier AVATAR = Identifier.fromNamespaceAndPath("kuki", "textures/gui/avatar.png");

    private static final String[] MAIN = {"Бой", "Движение", "Игрок", "Визуалы", "Утилиты"};
    private static final String[] MISC = {"Избранное", "Друзья", "Конфиги", "Интерфейс", "Макросы"};
    private static final Map<String, List<Mod>> MODS = new LinkedHashMap<>();
    private static String current = "Бой";
    private static int scroll = 0;
    private static boolean wasDown = false;
    private int maxScroll = 0;
    private int mx = 0;
    private int my = 0;

    static void applyTheme() {
        if (orange) {
            BG = 0xC02A1608;
            SIDE = 0xC0201004;
            ROW = 0x90301A0A;
            LINE = 0xFF6A3E14;
            OFF = 0xFF4A2F18;
            ACCENT = 0xFFFF8A1F;
            SEL = 0xFF3A200C;
            HOV = 0xFF2E1A0A;
        } else {
            BG = 0xC0090A10;
            SIDE = 0xC0070810;
            ROW = 0x900F1018;
            LINE = 0xFF1D1E2A;
            OFF = 0xFF2A2B38;
            ACCENT = 0xFF4A7BFF;
            SEL = 0xFF181924;
            HOV = 0xFF15161F;
        }
    }

    static class Setting {
        String name;
        int kind;
        boolean b;
        String[] opts;
        int idx;
        double v, min, max, step;

        static Setting toggle(String n, boolean b) {
            Setting s = new Setting();
            s.name = n; s.kind = 0; s.b = b;
            return s;
        }

        static Setting mode(String n, int idx, String... opts) {
            Setting s = new Setting();
            s.name = n; s.kind = 1; s.idx = idx; s.opts = opts;
            return s;
        }

        static Setting num(String n, double v, double min, double max, double step) {
            Setting s = new Setting();
            s.name = n; s.kind = 2; s.v = v; s.min = min; s.max = max; s.step = step;
            return s;
        }

        String numText() {
            return step >= 1 ? String.valueOf((int) v) : String.format(Locale.ROOT, "%.1f", v);
        }
    }

    static class Mod {
        String name;
        boolean on, open;
        List<Setting> s = new ArrayList<>();

        Mod(String name) {
            this.name = name;
        }
    }

    static {
        applyTheme();
        for (String c : MAIN) MODS.put(c, new ArrayList<>());
        for (String c : MISC) MODS.put(c, new ArrayList<>());

        Mod aura = new Mod("Aura");
        aura.open = true;
        aura.s.add(Setting.toggle("Ротация", true));
        aura.s.add(Setting.mode("Режим ротации", 0, "Neuro", "Smooth", "Snap"));
        aura.s.add(Setting.mode("Спринт", 0, "Legit", "Rage"));
        aura.s.add(Setting.toggle("Только криты", false));
        aura.s.add(Setting.num("Скорость", 35, 1, 100, 1));
        aura.s.add(Setting.num("Дистанция", 3.0, 1.0, 6.0, 0.1));

        List<Mod> combat = MODS.get("Бой");
        combat.add(aura);
        for (String n : new String[]{"AntiBot", "AutoTotem", "CrystalAura", "AutoGApple", "Velocity"}) combat.add(new Mod(n));
        for (String n : new String[]{"Sprint", "Speed", "NoSlow", "Step"}) MODS.get("Движение").add(new Mod(n));
        for (String n : new String[]{"AutoRespawn", "AutoTool"}) MODS.get("Игрок").add(new Mod(n));
        for (String n : new String[]{"FullBright", "Chams", "NameTags", "Target ESP"}) MODS.get("Визуалы").add(new Mod(n));
        for (String n : new String[]{"FastPlace", "Timer"}) MODS.get("Утилиты").add(new Mod(n));
    }

    public static boolean isOn(String name) {
        for (List<Mod> l : MODS.values())
            for (Mod m : l)
                if (m.name.equals(name)) return m.on;
        return false;
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("kuki").executes(ctx -> {
                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> mc.setScreen(new ClickGui()));
                return 1;
            })));

        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (message.trim().equalsIgnoreCase(".kuki")) {
                orange = !orange;
                applyTheme();
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    mc.player.displayClientMessage(
                        Component.literal("Kuki client: тема " + (orange ? "оранжевая" : "тёмная")), false);
                }
                return false;
            }
            return true;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            boolean down = GLFW.glfwGetKey(mc.getWindow().handle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (down && !wasDown) {
                if (mc.screen == null) mc.setScreen(new ClickGui());
                else if (mc.screen instanceof ClickGui) mc.setScreen(null);
            }
            wasDown = down;
        });
    }

    public ClickGui() {
        super(Component.literal("Kuki client"));
    }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }

    private void hit(int x, int y, int w, int h, Runnable r) {
        Button b = Button.builder(Component.empty(), btn -> r.run()).bounds(x, y, w, h).build();
        b.setAlpha(0f);
        this.addRenderableWidget(b);
    }

    @Override
    protected void init() {
        int l = left(), t = top();

        int y = t + 38;
        for (String c : MAIN) {
            final String cc = c;
            hit(l + 8, y, SW - 16, 18, () -> { current = cc; scroll = 0; this.rebuildWidgets(); });
            y += 20;
        }
        y = t + 154;
        for (String c : MISC) {
            final String cc = c;
            hit(l + 8, y, SW - 16, 18, () -> { current = cc; scroll = 0; this.rebuildWidgets(); });
            y += 20;
        }

        hit(l + W - 24, t + 6, 18, 18, this::onClose);
        hit(l + W - 150, t + 6, 26, 18, () -> {
            boolean all = true;
            for (Mod m : MODS.get(current)) if (!m.on) all = false;
            for (Mod m : MODS.get(current)) m.on = !all;
        });

        walk(null);
    }

    private void sw(GuiGraphics g, int x, int y, boolean on) {
        box(g, x, y, 22, 10, on ? ACCENT : OFF);
        g.fill(x + (on ? 13 : 1), y + 1, x + (on ? 21 : 9), y + 9, WHITE);
    }

    private void box(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x + 2, y, x + w - 2, y + h, c);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, c);
        g.fill(x, y + 2, x + w, y + h - 2, c);
    }

    private void walk(GuiGraphics g) {
        boolean draw = g != null;
        int x = left() + SW + 14;
        int mw = W - SW - 28;
        int y = top() + 42 - scroll;
        int viewTop = top() + 36;
        int viewBot = top() + H - 4;
        int total = 0;

        for (Mod m : MODS.get(current)) {
            boolean vis = y >= viewTop && y + 24 <= viewBot;
            if (draw) {
                boolean hov = mx >= x && mx < x + mw && my >= y && my < y + 24;
                box(g, x, y, mw, 24, LINE);
                box(g, x + 1, y + 1, mw - 2, 22, hov ? HOV : ROW);
                g.drawString(this.font, Component.literal(m.name).withStyle(ChatFormatting.BOLD), x + 12, y + 8, WHITE);
                g.drawString(this.font, m.open ? "^" : "v", x + 20 + this.font.width(m.name) + 6, y + 8, GRAY);
                sw(g, x + mw - 30, y + 7, m.on);
            } else if (vis) {
                final Mod mm = m;
                hit(x, y, mw - 36, 24, () -> { mm.open = !mm.open; this.rebuildWidgets(); });
                hit(x + mw - 34, y, 34, 24, () -> mm.on = !mm.on);
            }
            y += 28;
            total += 28;

            if (m.open) {
                for (Setting s : m.s) {
                    boolean v2 = y >= viewTop && y + 20 <= viewBot;
                    if (draw) {
                        box(g, x, y, mw, 20, LINE);
                        box(g, x + 1, y + 1, mw - 2, 18, ROW);
                        g.drawString(this.font, s.name, x + 10, y + 6, WHITE);
                        if (s.kind == 0) {
                            sw(g, x + mw - 30, y + 5, s.b);
                        } else if (s.kind == 1) {
                            String o = s.opts[s.idx];
                            int cw = this.font.width(o) + 12;
                            box(g, x + mw - 8 - cw, y + 3, cw, 14, OFF);
                            g.drawString(this.font, o, x + mw - 8 - cw + 6, y + 6, WHITE);
                        } else {
                            g.drawString(this.font, "-", x + mw - 60, y + 6, WHITE);
                            String t = s.numText();
                            g.drawString(this.font, t, x + mw - 42 + (24 - this.font.width(t)) / 2, y + 6, WHITE);
                            g.drawString(this.font, "+", x + mw - 14, y + 6, WHITE);
                        }
                    } else if (v2) {
                        final Setting ss = s;
                        if (s.kind == 0) {
                            hit(x + mw - 34, y, 34, 20, () -> ss.b = !ss.b);
                        } else if (s.kind == 1) {
                            int cw = this.font.width(s.opts[s.idx]) + 12;
                            hit(x + mw - 8 - cw, y, cw, 20, () -> {
                                ss.idx = (ss.idx + 1) % ss.opts.length;
                                this.rebuildWidgets();
                            });
                        } else {
                            hit(x + mw - 66, y, 16, 20, () -> ss.v = Math.max(ss.min, Math.round((ss.v - ss.step) * 100.0) / 100.0));
                            hit(x + mw - 20, y, 16, 20, () -> ss.v = Math.min(ss.max, Math.round((ss.v + ss.step) * 100.0) / 100.0));
                        }
                    }
                    y += 22;
                    total += 22;
                }
                y += 4;
                total += 4;
            }
        }
        if (!draw) maxScroll = Math.max(0, total - (H - 50));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        int ns = (int) Math.max(0, Math.min(maxScroll, scroll - v * 20));
        if (ns != scroll) {
            scroll = ns;
            this.rebuildWidgets();
        }
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        this.mx = mouseX;
        this.my = mouseY;

        int l = left(), t = top();
        box(g, l, t, W, H, BG);
        box(g, l, t, SW, H, SIDE);
        g.fill(l + SW, t, l + SW + 1, t + H, LINE);

        g.drawString(this.font, Component.literal("Kuki client").withStyle(ChatFormatting.BOLD), l + 22, t + 10, WHITE);
        g.drawString(this.font, "Основное", l + 12, t + 26, GRAY);

        int y = t + 38;
        for (String c : MAIN) {
            boolean hv = mx >= l + 8 && mx < l + SW - 8 && my >= y && my < y + 18;
            if (c.equals(current)) box(g, l + 8, y, SW - 16, 18, SEL);
            else if (hv) box(g, l + 8, y, SW - 16, 18, HOV);
            g.drawString(this.font, c, l + 22, y + 5, WHITE);
            y += 20;
        }
        g.drawString(this.font, "Разное", l + 12, t + 142, GRAY);
        y = t + 154;
        for (String c : MISC) {
            boolean hv = mx >= l + 8 && mx < l + SW - 8 && my >= y && my < y + 18;
            if (c.equals(current)) box(g, l + 8, y, SW - 16, 18, SEL);
            else if (hv) box(g, l + 8, y, SW - 16, 18, HOV);
            g.drawString(this.font, c, l + 22, y + 5, WHITE);
            y += 20;
        }

        g.blit(RenderPipelines.GUI_TEXTURED, AVATAR, l + 10, t + H - 30, 0f, 0f, 20, 20, 20, 20);
        g.drawString(this.font, Component.literal("Kuki").withStyle(ChatFormatting.BOLD), l + 34, t + H - 26, WHITE);
        g.drawString(this.font, "1337", l + 34, t + H - 16, GRAY);

        g.drawString(this.font, Component.literal(current).withStyle(ChatFormatting.BOLD), l + SW + 14, t + 11, WHITE);
        String all = "Включить все";
        g.drawString(this.font, all, l + W - 156 - this.font.width(all), t + 11, GRAY);
        boolean allOn = !MODS.get(current).isEmpty();
        for (Mod m : MODS.get(current)) if (!m.on) allOn = false;
        sw(g, l + W - 148, t + 11, allOn);
        box(g, l + W - 120, t + 7, 92, 16, OFF);
        g.drawString(this.font, "Поиск модулей", l + W - 116, t + 11, GRAY);
        g.drawString(this.font, "x", l + W - 17, t + 11, WHITE);
        g.fill(l + SW + 1, t + 30, l + W, t + 31, LINE);

        g.enableScissor(l + SW + 1, t + 32, l + W, t + H - 2);
        walk(g);
        g.disableScissor();
    }
}
