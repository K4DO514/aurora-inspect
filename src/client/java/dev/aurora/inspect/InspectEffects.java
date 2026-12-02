package dev.aurora.inspect;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;

/** Suara dan partikel yang ngikutin animasi inspect. Ubah angka/ID di sini buat nyetel. */
public final class InspectEffects {
    public static final boolean SOUND = true;       // false = tanpa suara
    public static final boolean PARTICLES = true;   // false = tanpa partikel

    /** Dipanggil sekali tiap tick animasi (tick 0 sampai LENGTH_TICKS - 1). */
    public static void onTick(Minecraft client, int tick) {
        if (client.player == null || client.level == null) return;
        switch (tick) {
            case 0  -> sound(client, "entity.player.attack.sweep", 0.6f, 1.4f);
            case 20 -> {
                sound(client, "block.amethyst_block.chime", 1.0f, 1.3f);
                sound(client, "item.armor.equip_iron", 0.7f, 1.7f);
                burst(client, 16, 0.07f);
            }
            case 36 -> sound(client, "block.amethyst_block.chime", 0.6f, 1.8f);
            case 48 -> sound(client, "entity.player.attack.sweep", 0.9f, 0.9f);
            case 62 -> sound(client, "block.amethyst_block.chime", 0.7f, 2.0f);
            case 74 -> {
                sound(client, "item.armor.equip_netherite", 0.9f, 1.3f);
                sound(client, "entity.player.attack.crit", 0.5f, 1.5f);
                burst(client, 20, 0.10f);
            }
            default -> { }
        }
        if (tick >= 14 && tick <= 70) drift(client);
    }

    private static void sound(Minecraft client, String id, float volume, float pitch) {
        if (!SOUND) return;
        client.player.playSound(SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace(id)), volume, pitch);
    }

    private static Vec3 center(Minecraft client) {
        return client.player.getEyePosition().add(client.player.getLookAngle().scale(0.85));
    }

    private static void drift(Minecraft client) {
        if (!PARTICLES) return;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        Vec3 look = client.player.getLookAngle();
        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 up = right.cross(look).normalize();
        Vec3 c = center(client);
        for (int i = 0; i < 3; i++) {
            double a = r.nextDouble(-0.45, 0.45), b = r.nextDouble(-0.30, 0.30);
            Vec3 p = c.add(right.scale(a)).add(up.scale(b));
            client.level.addParticle(i == 0 ? ParticleTypes.ENCHANT : ParticleTypes.END_ROD,
                    p.x, p.y, p.z, 0.0, 0.01, 0.0);
        }
    }

    private static void burst(Minecraft client, int count, float speed) {
        if (!PARTICLES) return;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        Vec3 look = client.player.getLookAngle();
        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 up = right.cross(look).normalize();
        Vec3 c = center(client);
        for (int i = 0; i < count; i++) {
            double ang = r.nextDouble(0, Math.PI * 2), s = speed * r.nextDouble(0.5, 1.2);
            Vec3 v = right.scale(Math.cos(ang) * s).add(up.scale(Math.sin(ang) * s));
            client.level.addParticle(ParticleTypes.END_ROD, c.x, c.y, c.z, v.x, v.y, v.z);
        }
    }
}
