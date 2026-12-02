package dev.aurora.inspect;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Timer animasi. Batal kalau nyerang, pakai item, atau ganti item. */
public final class InspectState {
    private static int ticks = -1;   // -1 = tidak aktif

    public static void tick(Minecraft client) {
        boolean pressed = false;
        while (InspectKey.key.consumeClick()) pressed = true;

        if (client.player == null) { ticks = -1; return; }
        ItemStack held = client.player.getMainHandItem();
        boolean allowed = held.is(Items.NETHERITE_SWORD)
                && !client.options.keyAttack.isDown()
                && !client.player.isUsingItem();

        if (!allowed) { ticks = -1; return; }
        if (pressed && ticks < 0) {
            ticks = 0;
            InspectEffects.onTick(client, ticks);
        } else if (ticks >= 0) {
            if (++ticks >= InspectAnimation.LENGTH_TICKS) ticks = -1;
            else InspectEffects.onTick(client, ticks);
        }
    }

    /** Waktu animasi dalam tick (halus antar frame), atau -1 kalau mati. */
    public static float time(float partialTick) {
        return ticks < 0 ? -1f : Math.min(ticks + partialTick, InspectAnimation.LENGTH_TICKS);
    }
}
