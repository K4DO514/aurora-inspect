package dev.aurora.inspect;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Items;

/** Nyatet mob yang terakhir dipukul netherite sword, lalu mendeteksi kalau mob itu mati. */
public final class KillTracker {
    private static LivingEntity target;
    private static int age;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            // hanya sisi client (player milik client ini) dan hanya pakai netherite sword
            if (player == Minecraft.getInstance().player
                    && entity instanceof LivingEntity living
                    && player.getMainHandItem().is(Items.NETHERITE_SWORD)) {
                target = living;
                age = 0;
            }
            return InteractionResult.PASS;
        });
    }

    public static void tick(Minecraft c) {
        if (target == null) return;
        if (c.player == null || c.level == null || ++age > 100 || target.isRemoved() && !target.isDeadOrDying()) {
            target = null;
            return;
        }
        if (target.isDeadOrDying()) {
            if (AuroraFx.AFTER_KILL) {
                AfterKillEffect.start(c, target.getX(), target.getY(), target.getZ(), tierOf(target));
            }
            target = null;
        }
    }

    /**
     * Tentuin seberapa epic efeknya. Atur sendiri batas darahnya di sini:
     *  - bukan monster (sapi, ayam, pemain, dll)  -> NONE (nggak ada efek)
     *  - monster darah <= 20 (zombie, skeleton)    -> SMALL
     *  - monster darah 21..149 (enderman, ravager) -> MID
     *  - darah >= 150 (wither, dragon, warden)     -> BOSS (ATOMIC)
     */
    private static AfterKillEffect.Tier tierOf(LivingEntity e) {
        if (e.getType().getCategory() != MobCategory.MONSTER) return AfterKillEffect.Tier.NONE;
        float hp = e.getMaxHealth();
        if (hp >= 150f) return AfterKillEffect.Tier.BOSS;
        if (hp > 20f) return AfterKillEffect.Tier.MID;
        return AfterKillEffect.Tier.SMALL;
    }

    private KillTracker() { }
}
