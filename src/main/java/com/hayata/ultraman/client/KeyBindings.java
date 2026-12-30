package com.hayata.ultraman.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static final String CATEGORY = "key.categories.hayata";

    public static final KeyMapping SPACIUM_BEAM = make("key.hayata.spacium_beam", GLFW.GLFW_KEY_R);
    public static final KeyMapping ULTRA_SLASH = make("key.hayata.ultra_slash", GLFW.GLFW_KEY_G);
    public static final KeyMapping YATSUZAKI_KOURIN = make("key.hayata.yatsuzaki_kourin", GLFW.GLFW_KEY_H);
    public static final KeyMapping ULTRA_CHOP = make("key.hayata.ultra_chop", GLFW.GLFW_KEY_C);
    public static final KeyMapping CATCH_RINGS = make("key.hayata.catch_rings", GLFW.GLFW_KEY_X);
    public static final KeyMapping ULTRA_BARRIER = make("key.hayata.ultra_barrier", GLFW.GLFW_KEY_B);
    public static final KeyMapping TELEPORT = make("key.hayata.teleport", GLFW.GLFW_KEY_V);
    public static final KeyMapping SIZE_CHANGE = make("key.hayata.size_change", GLFW.GLFW_KEY_N);

    public static final KeyMapping[] ALL_SKILLS = {
            SPACIUM_BEAM, ULTRA_SLASH, YATSUZAKI_KOURIN, ULTRA_CHOP,
            CATCH_RINGS, ULTRA_BARRIER, TELEPORT, SIZE_CHANGE
    };

    private static KeyMapping make(String name, int key) {
        return new KeyMapping(name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, key, CATEGORY);
    }
}
