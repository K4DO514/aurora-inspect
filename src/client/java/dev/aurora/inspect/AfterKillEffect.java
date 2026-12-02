package dev.aurora.inspect;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;

/**
 * Efek setelah bunuh mob: lingkaran sihir bintang-lima di tanah, pilar cahaya naik ke langit,
 * cincin rune bertingkat, dan pusaran aurora. Semua angka bisa disetel di sini.
 */
public final class AfterKillEffect {
    private static final int DURATION = 70;        // tick (20 tick = 1 detik)
    private static final double RING_R = 1.8;      // radius lingkaran di tanah
    private static final double BEAM_H = 18.0;     // tinggi pilar
    private static final double[] STACK_Y = { 3.5, 7.0, 10.5 };   // tinggi cincin bertingkat
    private static final double[] STACK_R = { 1.7, 1.3, 0.95 };   // radius cincin bertingkat

    private static final List<Instance> active = new ArrayList<>();

    private static final class Instance {
        final double x, y, z;
        int age;
        Instance(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
    }

    public static void start(Minecraft c, double x, double y, double z) {
        active.add(new Instance(x, y, z));
        AuroraFx.sound(c, "block.beacon.activate", 1.0f, 1.6f);
        AuroraFx.sound(c, "block.amethyst_block.resonate", 1.0f, 0.9f);
        AuroraFx.sound(c, "item.trident.thunder", 0.4f, 1.9f);
    }

    public static void tick(Minecraft c) {
        if (c.level == null) { active.clear(); return; }
        for (Iterator<Instance> it = active.iterator(); it.hasNext();) {
            Instance e = it.next();
            run(c, e);
            if (++e.age >= DURATION) it.remove();
        }
    }

    private static void run(Minecraft c, Instance e) {
        int t = e.age;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        double spin = t * 0.12;
        boolean draw = t % 2 == 0 && t <= 60;

        // --- lingkaran sihir di tanah ---
        if (draw) {
            ring(c, e, RING_R, 36, spin, 0.05, AuroraFx.TEAL, AuroraFx.WHITE, 1.1f);
            ring(c, e, 0.75, 18, -spin * 1.5, 0.05, AuroraFx.VIOLET, AuroraFx.WHITE, 1.0f);
            for (int k = 0; k < 5; k++) {                       // bintang lima sudut
                double a1 = spin + Math.PI / 2 + k * 2 * Math.PI / 5;
                double a2 = spin + Math.PI / 2 + ((k + 2) % 5) * 2 * Math.PI / 5;
                for (int s = 0; s < 9; s++) {
                    double f = s / 9.0, rr = 1.45;
                    double px = e.x + rr * (Math.cos(a1) * (1 - f) + Math.cos(a2) * f);
                    double pz = e.z + rr * (Math.sin(a1) * (1 - f) + Math.sin(a2) * f);
                    AuroraFx.particle(c, AuroraFx.dust(AuroraFx.WHITE, AuroraFx.CYAN, 1.0f), px, e.y + 0.06, pz, 0, 0, 0);
                }
            }
            for (int k = 0; k < 8; k++) {                       // ujung bintang luar
                double a = -spin * 0.6 + k * Math.PI / 4;
                for (int s = 0; s < 4; s++) {
                    double rr = RING_R + 0.15 + s * 0.17;
                    AuroraFx.particle(c, AuroraFx.dust(AuroraFx.CYAN, AuroraFx.TEAL, 1.0f),
                            e.x + rr * Math.cos(a), e.y + 0.06, e.z + rr * Math.sin(a), 0, 0, 0);
                }
            }
        }

        // --- pilar cahaya ---
        if (t >= 8 && t <= 56) {
            double top = Math.min(BEAM_H, (t - 8) * 2.6);
                      double w = Math.max(0.02, t > 46 ? 0.12 * (56 - t) / 10.0 : 0.12);
            for (double h = 0; h < top; h += 0.6) {
                AuroraFx.particle(c, AuroraFx.dust(AuroraFx.WHITE, AuroraFx.CYAN, 1.7f),
                        e.x + r.nextDouble(-w, w), e.y + h, e.z + r.nextDouble(-w, w), 0, 0, 0);
            }
            for (int i = 0; i < 3; i++)
                AuroraFx.particle(c, ParticleTypes.END_ROD, e.x + r.nextDouble(-0.1, 0.1), e.y + 0.1,
                        e.z + r.nextDouble(-0.1, 0.1), 0, 0.5, 0);
        }

        // --- cincin rune bertingkat (muncul satu-satu) ---
        for (int i = 0; i < STACK_Y.length; i++) {
            int start = 14 + i * 6;
            if (t >= start && t <= 62 && t % 2 == 0) {
                double dir = (i % 2 == 0) ? 1 : -1;
                ring(c, e, STACK_R[i], 22, dir * t * 0.15, STACK_Y[i], AuroraFx.VIOLET, AuroraFx.WHITE, 1.1f);
                double a = dir * t * 0.15;
                AuroraFx.particle(c, ParticleTypes.ENCHANT, e.x + STACK_R[i] * Math.cos(a), e.y + STACK_Y[i],
                        e.z + STACK_R[i] * Math.sin(a), 0, 0.05, 0);
            }
        }

        // --- pusaran aurora yang naik mengelilingi pilar ---
        if (t >= 10 && t <= 58) {
            for (int s = 0; s < 2; s++) {
                double h = (t * 0.5) % 16.0;
                double a = h * 0.9 + s * Math.PI + t * 0.1, rr = 0.7 + 0.02 * h;
                AuroraFx.particle(c, AuroraFx.dust(AuroraFx.TEAL, AuroraFx.VIOLET, 1.3f),
                        e.x + rr * Math.cos(a), e.y + h, e.z + rr * Math.sin(a), 0, 0, 0);
            }
        }

        // --- percikan naik dari lingkaran ---
        if (t <= 64) {
            for (int i = 0; i < 4; i++) {
                double a = r.nextDouble(0, Math.PI * 2), rr = r.nextDouble(0.3, 2.2);
                AuroraFx.particle(c, ParticleTypes.END_ROD, e.x + rr * Math.cos(a), e.y + 0.1,
                        e.z + rr * Math.sin(a), 0, r.nextDouble(0.15, 0.35), 0);
            }
        }
    }

    /** Gambar cincin partikel datar (sejajar tanah) di ketinggian dy. */
    private static void ring(Minecraft c, Instance e, double radius, int points, double rot, double dy,
                             int from, int to, float scale) {
        for (int k = 0; k < points; k++) {
            double a = rot + k * 2 * Math.PI / points;
            AuroraFx.particle(c, AuroraFx.dust(from, to, scale),
                    e.x + radius * Math.cos(a), e.y + dy, e.z + radius * Math.sin(a), 0, 0, 0);
        }
    }

    private AfterKillEffect() { }
}
