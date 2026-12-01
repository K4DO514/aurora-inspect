package dev.aurora.inspect.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.aurora.inspect.InspectAnimation;
import dev.aurora.inspect.InspectState;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Menempelkan gerakan inspect ke pedang di first person. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class HeldItemMixin {
    @Unique private boolean aurora$pushed;

    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void aurora$begin(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState,
                              float partialTick, float pitch, InteractionHand hand, float swing,
                              ItemStack item, float equip, PoseStack pose, SubmitNodeCollector collector,
                              int light, CallbackInfo ci) {
        aurora$pushed = false;
        float t = InspectState.time(partialTick);
        if (t < 0 || hand != InteractionHand.MAIN_HAND || !item.is(Items.NETHERITE_SWORD)) return;

        float[] a = InspectAnimation.sample(t);
        // Anggap tangan kanan; kalau tangan utama kiri, ubah side jadi -1.
        float side = 1f;
        float px = 0.56f * side, py = -0.40f, pz = -0.72f;   // titik putar di sekitar pedang

        pose.pushPose();
        aurora$pushed = true;
        pose.translate(px + a[0] * side, py + a[1], pz + a[2]);
               pose.mulPose(new org.joml.Matrix4f()
                .rotateZ((float) Math.toRadians(a[5] * side))
                .rotateY((float) Math.toRadians(a[4] * side))
                .rotateX((float) Math.toRadians(a[3])));
        pose.translate(-px, -py, -pz);
    }

    @Inject(method = "submitArmWithItem", at = @At("RETURN"))
    private void aurora$end(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState,
                            float partialTick, float pitch, InteractionHand hand, float swing,
                            ItemStack item, float equip, PoseStack pose, SubmitNodeCollector collector,
                            int light, CallbackInfo ci) {
        if (aurora$pushed) {
            pose.popPose();
            aurora$pushed = false;
        }
    }
}
