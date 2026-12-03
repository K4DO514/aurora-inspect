package dev.aurora.inspect;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/**
 * Bumbu sinematik buat ATOMIC: layar goyang, kilatan putih, dan teks "I... am... ATOMIC.".
 * Tiap bumbu bisa dimatiin lewat saklar di bawah.
 */
public final class BossFx {
    public static final boolean SHAKE = true;    // layar goyang
    public static final boolean FLASH = true;    // kilatan putih pas BOOM
    public static final boolean TITLE = false;   // teks di tengah layar (dimatiin: fungsi title di 26.3 beda nama)

    private static final double RANGE = 40.0;    // cuma kerasa kalau pemain dalam jarak segini
    private static final double SHAKE_CHARGE = 0.35;   // kekuatan getar pas charge (derajat)
    private static final double SHAKE_BOOM = 2.2;      // kekuatan getar pas BOOM (derajat)
    private static final int SHAKE_BOOM_TICKS = 35;    // berapa lama getaran BOOM mereda

    private static double lastYaw, lastPitch, amp;
    private static int flashLeft;

    /** Dipanggil tiap tick oleh efek boss yang lagi jalan. t = umur efek, boomAt = tick ledakan. */
    static void update(Minecraft c, double x, double y, double z, int t, int boomAt) {
        if (c.player == null) return;
        double dx = c.player.getX() - x, dy = c.player.getY() - y, dz = c.player.getZ() - z;
        double near = Math.max(0.0, 1.0 - Math.sqrt(dx * dx + dy * dy + dz * dz) / RANGE);
        if (near <= 0) return;

        if (SHAKE) {
            double a = t < boomAt
                    ? SHAKE_CHARGE * t / boomAt
                    : SHAKE_BOOM * Math.max(0.0, 1.0 - (t - boomAt) / (double) SHAKE_BOOM_TICKS);
            amp = Math.max(amp, a * near);
        }
        if (FLASH && t == boomAt) flashLeft = 7;

        if (TITLE) {
            if (t == 2) title(c, Component.literal("I...").withStyle(ChatFormatting.LIGHT_PURPLE), 0, 14, 4);
            if (t == 16) title(c, Component.literal("am...").withStyle(ChatFormatting.LIGHT_PURPLE), 0, 12, 4);
            if (t == 30) title(c, Component.literal("ATOMIC.").withStyle(ChatFormatting.BOLD, ChatFormatting.AQUA), 0, 30, 12);
        }
    }

    /** Dipanggil SEKALI tiap tick (dari AfterKillEffect.tick): terapin goyangan + kilatan. */
    static void tick(Minecraft c) {
        if (c.player == null) { lastYaw = lastPitch = amp = 0; flashLeft = 0; return; }
        ThreadLocalRandom r = ThreadLocalRandom.current();

        // goyang: tiap tick geser sudut pandang, lalu ngebatalin geseran tick sebelumnya (jadi nggak ngelantur)
        double ny = 0, np = 0;
        if (SHAKE && amp > 0) {
            ny = (r.nextDouble() * 2 - 1) * amp;
            np = (r.nextDouble() * 2 - 1) * amp * 0.7;
        }
        c.player.setYRot(c.player.getYRot() + (float) (ny - lastYaw));
        float pitch = c.player.getXRot() + (float) (np - lastPitch);
        c.player.setXRot(Math.max(-90f, Math.min(90f, pitch)));
        lastYaw = ny; lastPitch = np; amp = 0;

        // kilatan: kabut partikel putih gede tepat di depan kamera, makin lama makin tipis
        if (FLASH && flashLeft > 0) {
            Vec3 eye = c.player.getEyePosition();
            Vec3 look = c.player.getLookAngle();
            int n = 4 + flashLeft * 4;
            for (int i = 0; i < n; i++) {
                AuroraFx.particle(c, AuroraFx.dust(AuroraFx.WHITE, AuroraFx.WHITE, 4.0f),
                        eye.x + look.x * 0.7 + (r.nextDouble() - 0.5) * 0.8,
                        eye.y + look.y * 0.7 + (r.nextDouble() - 0.5) * 0.8,
                        eye.z + look.z * 0.7 + (r.nextDouble() - 0.5) * 0.8, 0, 0, 0);
            }
            flashLeft--;
        }
    }

    private static void title(Minecraft c, Component text, int fadeIn, int stay, int fadeOut) {
        // TODO: fungsi title Gui di 26.3 namanya beda (setTitle/setSubtitle/setTimes nggak ada). Dikosongin dulu.
    }

    private BossFx() { }
}
