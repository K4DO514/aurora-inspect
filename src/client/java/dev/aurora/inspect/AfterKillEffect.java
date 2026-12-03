package dev.aurora.inspect;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;

/**
 * Efek setelah bunuh mob, 3 tingkat:
 *  SMALL = burst kecil | MID = pilar sedang | BOSS = "ATOMIC" (nyedot energi lalu ledakan raksasa).
 */
public final class AfterKillEffect {
    public enum Tier { NONE, SMALL, MID, BOSS }

    private static final int SMALL_LEN = 26, MID_LEN = 46, BOSS_LEN = 130;
    private static final int BOOM_AT = 46;                 // tick ledakan ATOMIC (fase charge = 0..46)
    private static final int COOLDOWN_SMALL = 20, COOLDOWN_MID = 30;   // jeda biar nggak spam

    private static final List<Instance> active = new ArrayList<>();
    private static int cooldown = 0;

    private static final class Instance {
        final double x, y, z;
        final Tier tier;
        int age;
        Instance(double x, double y, double z, Tier tier) { this.x = x; this.y = y; this.z = z; this.tier = tier; }
    }

    public static void start(Minecraft c, double x, double y, double z, Tier tier) {
        if (tier == Tier.NONE || active.size() >= 6) return;
        if (tier == Tier.SMALL && cooldown > 0) return;
        if (tier == Tier.MID && cooldown > 0) return;
        active.add(new Instance(x, y, z, tier));
        switch (tier) {
            case SMALL -> {
                cooldown = COOLDOWN_SMALL;
                AuroraFx.sound(c, "block.amethyst_block.chime", 0.7f, 1.7f);
            }
            case MID -> {
                cooldown = COOLDOWN_MID;
                AuroraFx.sound(c, "block.beacon.activate", 0.8f, 1.8f);
                AuroraFx.sound(c, "block.amethyst_block.resonate", 0.9f, 1.0f);
            }
            case BOSS -> {
                AuroraFx.sound(c, "block.beacon.activate", 1.5f, 0.5f);
                AuroraFx.sound(c, "entity.warden.sonic_charge", 2.0f, 0.7f);
                AuroraFx.sound(c, "block.amethyst_block.resonate", 2.0f, 0.5f);
            }
            default -> { }
        }
    }

    public static void tick(Minecraft c) {
        if (cooldown > 0) cooldown--;
        if (c.level == null) { active.clear(); return; }
        for (Iterator<Instance> it = active.iterator(); it.hasNext();) {
            Instance e = it.next();
            switch (e.tier) {
                case SMALL -> runSmall(c, e);
                case MID -> runMid(c, e);
                case BOSS -> runBoss(c, e);
                default -> { }
            }
            int len = e.tier == Tier.SMALL ? SMALL_LEN : e.tier == Tier.MID ? MID_LEN : BOSS_LEN;
            if (++e.age >= len) it.remove();
        }
        BossFx.tick(c);   // goyang layar + kilatan (jalan tiap tick)
    }

    // ------------------------------------------------------------------ SMALL
    private static void runSmall(Minecraft c, Instance e) {
        int t = e.age;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        if (t % 2 == 0 && t <= 18) {
            double grow = Math.min(1.0, t / 8.0);
            ring(c, e, 1.1 * grow, 20, t * 0.2, 0.05, AuroraFx.TEAL, AuroraFx.WHITE, 1.0f);
            ring(c, e, 0.55 * grow, 10, -t * 0.3, 0.05, AuroraFx.VIOLET, AuroraFx.WHITE, 0.9f);
        }
        if (t <= 20) {
            for (int i = 0; i < 2; i++) {
                double a = r.nextDouble(0, Math.PI * 2), rr = r.nextDouble(0.2, 1.2);
                AuroraFx.particle(c, ParticleTypes.END_ROD, e.x + rr * Math.cos(a), e.y + 0.1,
                        e.z + rr * Math.sin(a), 0, r.nextDouble(0.1, 0.25), 0);
            }
        }
    }

    // -------------------------------------------------------------------- MID
    private static void runMid(Minecraft c, Instance e) {
        int t = e.age;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        double spin = t * 0.12;
        if (t % 2 == 0 && t <= 36) {
            double grow = Math.min(1.0, t / 8.0);
            ring(c, e, 1.5 * grow, 30, spin, 0.05, AuroraFx.TEAL, AuroraFx.WHITE, 1.1f);
            ring(c, e, 0.7 * grow, 16, -spin * 1.5, 0.05, AuroraFx.VIOLET, AuroraFx.WHITE, 1.0f);
            star(c, e, 1.25 * grow, spin, 0.06);
        }
        if (t >= 6 && t <= 34) {
            double top = Math.min(9.0, (t - 6) * 1.6);
            double w = Math.max(0.03, t > 26 ? 0.1 * (34 - t) / 8.0 : 0.1);
            for (double h = 0; h < top; h += 0.6) {
                AuroraFx.particle(c, AuroraFx.dust(AuroraFx.WHITE, AuroraFx.CYAN, 1.5f),
                        e.x + jitter(r, w), e.y + h, e.z + jitter(r, w), 0, 0, 0);
            }
        }
        if (t >= 10 && t <= 38 && t % 2 == 0) {
            ring(c, e, 1.2, 18, -t * 0.15, 3.5, AuroraFx.VIOLET, AuroraFx.WHITE, 1.1f);
        }
        if (t <= 36) {
            for (int i = 0; i < 3; i++) {
                double a = r.nextDouble(0, Math.PI * 2), rr = r.nextDouble(0.3, 1.8);
                AuroraFx.particle(c, ParticleTypes.END_ROD, e.x + rr * Math.cos(a), e.y + 0.1,
                        e.z + rr * Math.sin(a), 0, r.nextDouble(0.15, 0.3), 0);
            }
        }
    }

    // ------------------------------------------------------------------- BOSS
    /** "I... am... ATOMIC." Fase 1 (0..46): charge. Fase 2 (46+): ledakan. */
    private static void runBoss(Minecraft c, Instance e) {
        int t = e.age;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        final double cy = e.y + 3.0;                       // titik pusat energi
        BossFx.update(c, e.x, e.y, e.z, t, BOOM_AT);       // layar goyang, flash, teks

        // ---------- FASE 1: CHARGE ----------
        if (t < BOOM_AT) {
            double grow = Math.min(1.0, t / 14.0);
            double spin = t * 0.1;
            if (t % 2 == 0) {                              // lingkaran sihir raksasa
                ring(c, e, 4.5 * grow, 64, spin, 0.06, AuroraFx.VIOLET, AuroraFx.WHITE, 1.4f);
                ring(c, e, 3.4 * grow, 48, -spin * 1.3, 0.06, AuroraFx.PINK, AuroraFx.VIOLET, 1.2f);
                ring(c, e, 1.8 * grow, 28, spin * 1.8, 0.06, AuroraFx.CYAN, AuroraFx.WHITE, 1.1f);
                star(c, e, 3.9 * grow, spin, 0.07);
            }
            // orb energi di tengah yang makin gede
            double orb = 0.25 + t * 0.03;
            for (int i = 0; i < 18; i++) {
                double[] p = sphere(r, orb);
                AuroraFx.particle(c, AuroraFx.dust(AuroraFx.WHITE, AuroraFx.VIOLET, 1.8f),
                        e.x + p[0], cy + p[1], e.z + p[2], 0, 0, 0);
            }
            // energi tersedot masuk ke orb
            for (int i = 0; i < 6; i++) {
                double[] p = sphere(r, 7.0);
                double sx = e.x + p[0], sy = cy + p[1], sz = e.z + p[2];
                double sp = 0.12;
                AuroraFx.particle(c, ParticleTypes.END_ROD, sx, sy, sz, -p[0] / 7.0 * sp * 2.2, -p[1] / 7.0 * sp * 2.2,
                        -p[2] / 7.0 * sp * 2.2);
            }
            if (t == 30) AuroraFx.sound(c, "entity.warden.sonic_charge", 2.0f, 1.0f);
            if (t == 40) AuroraFx.sound(c, "block.beacon.deactivate", 2.0f, 0.5f);
        }

        // ---------- FASE 2: BOOM ----------
        if (t == BOOM_AT) {
            AuroraFx.sound(c, "entity.generic.explode", 4.0f, 0.6f);
            AuroraFx.sound(c, "entity.generic.explode", 4.0f, 0.4f);
            AuroraFx.sound(c, "entity.dragon_fireball.explode", 3.0f, 0.5f);
            AuroraFx.sound(c, "entity.warden.sonic_boom", 3.0f, 0.6f);
            AuroraFx.sound(c, "entity.lightning_bolt.thunder", 4.0f, 0.5f);
            for (int i = 0; i < 4; i++) {                  // ledakan vanilla biar ada kilat & asap
                AuroraFx.particle(c, ParticleTypes.EXPLOSION_EMITTER, e.x + jitter(r, 1.5), cy + jitter(r, 1.0),
                        e.z + jitter(r, 1.5), 0, 0, 0);
            }
            for (int i = 0; i < 160; i++) {                // semburan putih menyilaukan
                double[] p = sphere(r, 1.0);
                double s = r.nextDouble(0.4, 1.4);
                AuroraFx.particle(c, ParticleTypes.END_ROD, e.x, cy, e.z, p[0] * s, p[1] * s, p[2] * s);
            }
        }
        if (t > BOOM_AT) {
            int b = t - BOOM_AT;                           // waktu sejak ledakan

            // bola ledakan melebar (cangkang)
            if (b <= 16) {
                double rad = 1.0 + b * 1.0;
                for (int i = 0; i < 110; i++) {
                    double[] p = sphere(r, rad);
                    AuroraFx.particle(c, AuroraFx.dust(AuroraFx.WHITE, AuroraFx.PINK, 2.6f),
                            e.x + p[0], cy + p[1], e.z + p[2], 0, 0, 0);
                }
                for (int i = 0; i < 50; i++) {             // lapisan dalam ungu
                    double[] p = sphere(r, rad * 0.8);
                    AuroraFx.particle(c, AuroraFx.dust(AuroraFx.VIOLET, AuroraFx.TEAL, 2.2f),
                            e.x + p[0], cy + p[1], e.z + p[2], 0, 0, 0);
                }
            }
            // gelombang kejut di tanah
            if (b <= 20) {
                double rad = 1.0 + b * 1.15;
                ring(c, e, rad, 90, b * 0.2, 0.1, AuroraFx.WHITE, AuroraFx.CYAN, 2.2f);
                ring(c, e, rad * 0.8, 70, -b * 0.2, 0.15, AuroraFx.VIOLET, AuroraFx.WHITE, 1.8f);
                for (int i = 0; i < 12; i++) {
                    double a = r.nextDouble(0, Math.PI * 2);
                    AuroraFx.particle(c, ParticleTypes.END_ROD, e.x + rad * Math.cos(a), e.y + 0.2,
                            e.z + rad * Math.sin(a), 0, r.nextDouble(0.1, 0.4), 0);
                }
            }
            // pilar cahaya raksasa
            if (b <= 44) {
                double top = Math.min(40.0, b * 6.0);
                double w = Math.max(0.05, 1.1 * (1.0 - b / 44.0));
                for (double h = 0; h < top; h += 0.8) {
                    double ww = w * (0.8 + 0.2 * Math.sin(h * 0.4 + b * 0.5));
                    AuroraFx.particle(c, AuroraFx.dust(AuroraFx.WHITE, AuroraFx.VIOLET, 2.6f),
                            e.x + jitter(r, ww), e.y + h, e.z + jitter(r, ww), 0, 0, 0);
                }
                for (int i = 0; i < 4; i++) {
                    AuroraFx.particle(c, ParticleTypes.END_ROD, e.x + jitter(r, w), e.y + 0.2,
                            e.z + jitter(r, w), 0, 0.8, 0);
                }
            }
            // cincin jamur ekspansi di atas pilar
            if (b >= 6 && b <= 32 && b % 2 == 0) {
                double rad = 1.0 + (b - 6) * 0.3;
                ring(c, e, rad, 48, b * 0.1, 13.0 + (b - 6) * 0.12, AuroraFx.PINK, AuroraFx.WHITE, 2.0f);
            }
            // cincin rune bertingkat di sepanjang pilar
            for (int i = 0; i < 4; i++) {
                int st = 6 + i * 4;
                if (b >= st && b <= 52 && b % 2 == 0) {
                    double dir = (i % 2 == 0) ? 1 : -1;
                    double rr = 3.0 - i * 0.55;
                    ring(c, e, rr, 36, dir * b * 0.18, 4.0 + i * 4.0, AuroraFx.VIOLET, AuroraFx.WHITE, 1.4f);
                }
            }
            // lingkaran di tanah tetap menyala lalu memudar
            if (b <= 40 && b % 2 == 0) {
                double spin = t * 0.1;
                ring(c, e, 4.5, 64, spin, 0.06, AuroraFx.VIOLET, AuroraFx.WHITE, 1.4f);
                star(c, e, 3.9, spin, 0.07);
            }
            // puing cahaya naik
            if (b <= 60) {
                for (int i = 0; i < 6; i++) {
                    double a = r.nextDouble(0, Math.PI * 2), rr = r.nextDouble(0.5, 6.0);
                    AuroraFx.particle(c, ParticleTypes.END_ROD, e.x + rr * Math.cos(a), e.y + 0.1,
                            e.z + rr * Math.sin(a), 0, r.nextDouble(0.2, 0.6), 0);
                }
            }
        }
    }

    // ---------------------------------------------------------------- helpers
    /** Cincin partikel datar (sejajar tanah) di ketinggian dy. */
    private static void ring(Minecraft c, Instance e, double radius, int points, double rot, double dy,
                             int from, int to, float scale) {
        for (int k = 0; k < points; k++) {
            double a = rot + k * 2 * Math.PI / points;
            AuroraFx.particle(c, AuroraFx.dust(from, to, scale),
                    e.x + radius * Math.cos(a), e.y + dy, e.z + radius * Math.sin(a), 0, 0, 0);
        }
    }

    /** Bintang lima sudut di tanah. */
    private static void star(Minecraft c, Instance e, double rr, double spin, double dy) {
        for (int k = 0; k < 5; k++) {
            double a1 = spin + Math.PI / 2 + k * 2 * Math.PI / 5;
            double a2 = spin + Math.PI / 2 + ((k + 2) % 5) * 2 * Math.PI / 5;
            int steps = Math.max(6, (int) (rr * 6));
            for (int s = 0; s < steps; s++) {
                double f = s / (double) steps;
                AuroraFx.particle(c, AuroraFx.dust(AuroraFx.WHITE, AuroraFx.CYAN, 1.1f),
                        e.x + rr * (Math.cos(a1) * (1 - f) + Math.cos(a2) * f), e.y + dy,
                        e.z + rr * (Math.sin(a1) * (1 - f) + Math.sin(a2) * f), 0, 0, 0);
            }
        }
    }

    /** Titik acak di permukaan bola berjari-jari rad. */
    private static double[] sphere(ThreadLocalRandom r, double rad) {
        double z = r.nextDouble() * 2 - 1, a = r.nextDouble() * Math.PI * 2, s = Math.sqrt(1 - z * z);
        return new double[] { rad * s * Math.cos(a), rad * z, rad * s * Math.sin(a) };
    }

    /** Acak -range..+range, aman walau range = 0 (nggak bakal crash). */
    private static double jitter(ThreadLocalRandom r, double range) {
        return (r.nextDouble() * 2 - 1) * range;
    }

    private AfterKillEffect() { }
}
