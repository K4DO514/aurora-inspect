package dev.aurora.inspect;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Pengaturan dan alat bantu bersama untuk semua efek aurora. */
public final class AuroraFx {
    // ---- saklar efek (ubah jadi false buat mematikan) ----
    public static final boolean TRAIL = true;        // jejak aurora pas nebas
    public static final boolean AFTER_KILL = true;   // lingkaran sihir + pilar cahaya pas bunuh mob
    public static final boolean SOUND = true;

    // ---- palet warna aurora (0xRRGGBB) ----
    public static final int TEAL = 0x37DCC3;
    public static final int VIOLET = 0x9B69F0;
    public static final int PINK = 0xD94FD8;
    public static final int CYAN = 0x7FD8E6;
    public static final int WHITE = 0xF4FFFF;

    /** Partikel debu berwarna yang pelan-pelan berubah dari warna 'from' ke 'to'. */
    public static ParticleOptions dust(int from, int to, float scale) {
        return new DustColorTransitionOptions(from, to, scale);
    }

    /** Munculkan partikel di dunia client. */
    public static void particle(Minecraft c, ParticleOptions p, double x, double y, double z,
                                double vx, double vy, double vz) {
        if (c.level != null) c.level.addParticle(p, x, y, z, vx, vy, vz);
    }

    /** Suara pakai ID teks (salah ketik = cuma nggak bunyi, nggak crash). */
    public static void sound(Minecraft c, String id, float volume, float pitch) {
        if (!SOUND || c.player == null) return;
        c.player.playSound(SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace(id)), volume, pitch);
    }

    private AuroraFx() { }
}
