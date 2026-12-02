package dev.aurora.inspect.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.aurora.inspect.InspectAnimation;
import dev.aurora.inspect.InspectState;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Menempelkan gerakan inspect ke pedang di first person.
 * Pakai WrapMethod (bukan inject HEAD/RETURN) supaya tetap aman kalau mod lain
 * (shader/Iris, Punchy, dll) membatalkan atau mengganti render tangan di dalam method ini.
 */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class HeldItemMixin {

    @WrapMethod(method = "submitArmWithItem")
    private void aurora$wrap(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState,
                             float partialTick, float pitch, InteractionHand hand, float swing,
                             ItemStack item, float equip, PoseStack pose, SubmitNodeCollector collector,
                             int light, Operation<Void> original) {
        float t = InspectState.time(partialTick);
        if (t < 0 || hand != InteractionHand.MAIN_HAND || !item.is(Items.NETHERITE_SWORD)) {
            original.call(playerState, handsState, partialTick, pitch, hand, swing, item, equip, pose, collector, light);
            return;
        }

        float[] a = InspectAnimation.sample(t);
        float side = 1f;   // tangan kanan. Kalau tangan utama kiri, ubah jadi -1.
        // titik putar: kira-kira tengah bilah pada posisi biasa
        float px = 0.68f * side, py = -0.22f, pz = -0.80f;

        pose.pushPose();
        try {
            pose.mulPose(new Matrix4f()
                    .translate(px + a[0] * side, py + a[1], pz + a[2])
                    .rotateZ((float) Math.toRadians(a[5] * side))
                    .rotateY((float) Math.toRadians(a[4] * side))
                    .rotateX((float) Math.toRadians(a[3]))
                    .scale(a[6])
                    .translate(-px, -py, -pz));
            original.call(playerState, handsState, partialTick, pitch, hand, swing, item, equip, pose, collector, light);
        } finally {
            pose.popPose();   // selalu dipasangin, walau method asli dibatalkan mod lain
        }
    }
}
