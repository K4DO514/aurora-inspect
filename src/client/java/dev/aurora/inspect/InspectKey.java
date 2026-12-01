package dev.aurora.inspect;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/** Tombol inspect (default V, bisa diganti di Options > Controls). */
public final class InspectKey {
    public static KeyMapping key;

    public static void register() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("aurorainspect", "main"));
        key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.aurorainspect.inspect", InputConstants.Type.KEYBOARD, InputConstants.KEY_V, category));
    }
}
