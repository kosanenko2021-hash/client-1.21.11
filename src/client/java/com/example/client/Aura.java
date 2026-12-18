package com.example.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

public class Aura {
    public static final int SNAP = 0;
    public static final int NEURO = 1;
    public static final String[] ROTATION_NAMES = {"Snap", "Neuro"};
    public static final String[] SPRINT_NAMES = {"Legit", "Fast"};

    public static boolean enabled = false;
    public static boolean rotate = true;
    public static int rotationMode = NEURO;
    public static int sprintMode = 0;
    public static float speed = 35f;
    public static boolean onlyCrits = false;
    public static double range = 3.0;

    private static final Random RNG = new Random();

    public static String rotationName() { return ROTATION_NAMES[rotationMode]; }
    public static void nextRotation() { rotationMode = (rotationMode + 1) % ROTATION_NAMES.length; }
    public static String sprintName() { return SPRINT_NAMES[sprintMode]; }
    public static void nextSprint() { sprintMode = (sprintMode + 1) % SPRINT_NAMES.length; }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(Aura::tick);
    }

    private static float snap(Minecraft mc, float delta) {
        double f = mc.options.sensitivity().get() * 0.6 + 0.2;
        float gcd = (float) (f * f * f * 8.0 * 0.15);
        if (gcd <= 0f) return delta;
        return Math.round(delta / gcd) * gcd;
    }

    private static void tick(Minecraft mc) {
        if (!enabled || mc.player == null || mc.level == null || mc.gameMode == null) return;

        LivingEntity best = null;
        double bestDist = range * range;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity le) || e == mc.player || !le.isAlive()) continue;
            double d = mc.player.distanceToSqr(le);
            if (d < bestDist && mc.player.hasLineOfSight(le)) {
                best = le;
                bestDist = d;
            }
        }
        if (best == null) return;

        float yawLeft = 0f, pitchLeft = 0f;
        if (rotate) {
            Vec3 eye = mc.player.getEyePosition();
            Vec3 t = best.getBoundingBox().getCenter();
            double dx = t.x - eye.x, dy = t.y - eye.y, dz = t.z - eye.z;
            float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            float targetPitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
            float yawDiff = Mth.wrapDegrees(targetYaw - mc.player.getYRot());
            float pitchDiff = targetPitch - mc.player.getXRot();

            if (rotationMode == NEURO) {
                float sy = yawDiff * 0.35f + (RNG.nextFloat() - 0.5f) * 1.6f;
                float sp = pitchDiff * 0.30f + (RNG.nextFloat() - 0.5f) * 1.0f;
                sy = snap(mc, Mth.clamp(sy, -speed, speed));
                sp = snap(mc, Mth.clamp(sp, -speed * 0.6f, speed * 0.6f));
                mc.player.setYRot(mc.player.getYRot() + sy);
                mc.player.setXRot(Mth.clamp(mc.player.getXRot() + sp, -90f, 90f));
                yawLeft = yawDiff - sy;
                pitchLeft = pitchDiff - sp;
            } else {
                mc.player.setYRot(targetYaw);
                mc.player.setXRot(Mth.clamp(targetPitch, -90f, 90f));
            }
        }

        if (rotate && (Math.abs(yawLeft) > 10f || Math.abs(pitchLeft) > 10f)) return;
        if (mc.player.getAttackStrengthScale(0.5f) < 0.95f) return;
        if (onlyCrits && (mc.player.onGround() || mc.player.fallDistance <= 0)) return;

        boolean wasSprinting = mc.player.isSprinting();
        if (sprintMode == 0 && wasSprinting) mc.player.setSprinting(false);

        mc.gameMode.attack(mc.player, best);
        mc.player.swing(InteractionHand.MAIN_HAND);

        if (sprintMode == 1 && wasSprinting) mc.player.setSprinting(true);
    }
}
