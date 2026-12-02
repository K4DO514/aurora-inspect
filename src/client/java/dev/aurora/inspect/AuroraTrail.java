package dev.aurora.inspect;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Jejak aurora (toska ke ungu) di sepanjang ayunan netherite sword. */
public final class AuroraTrail {
    private static final int SWING_TICKS = 6;
    private static boolean wasDown;
    private static int step = -1;   // -1 = tidak aktif

    public static void tick(Minecraft c) {
        if (!AuroraFx.TRAIL || c.player == null || c.level == null) { step = -1; return; }

        boolean down = c.options.keyAttack.isDown();
        boolean holding = c.player.getMainHandItem().is(Items.NETHERITE_SWORD);
        if (down && !wasDown && holding) step = 0;
        wasDown = down;

        if (step < 0) return;
        Vec3 look = c.player.getLookAngle();
        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 up = right.cross(look).normalize();
        Vec3 eye = c.player.getEyePosition();

        // 4 titik per tick supaya jejaknya nyambung (tick ini sampai tick berikutnya)
        for (int k = 0; k < 4; k++) {
            double f = (step + k / 4.0) / SWING_TICKS;
            double r = 0.75 - 1.35 * f;                              // kanan ke kiri
            double u = 0.55 - 1.0 * f + 0.4 * Math.sin(Math.PI * f); // atas ke bawah, melengkung
            Vec3 p = eye.add(look.scale(1.1)).add(right.scale(r)).add(up.scale(u));
            AuroraFx.particle(c, AuroraFx.dust(AuroraFx.TEAL, AuroraFx.VIOLET, 1.3f),
                    p.x, p.y, p.z, 0, 0, 0);
            if (k % 2 == 0)
                AuroraFx.particle(c, ParticleTypes.END_ROD, p.x, p.y, p.z, 0, 0.01, 0);
        }
        if (++step >= SWING_TICKS) step = -1;
    }

    private AuroraTrail() { }
}
