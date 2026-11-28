package com.sidebyside.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.sidebyside.config.SideBySideConfig;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class Player2Keys {
    public static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(Identifier.fromNamespaceAndPath("sidebyside", "p2"));
    public static KeyMapping forward;
    public static KeyMapping back;
    public static KeyMapping left;
    public static KeyMapping right;
    public static KeyMapping jump;
    public static KeyMapping sneak;
    public static KeyMapping attack;
    public static KeyMapping use;
    public static KeyMapping lookUp;
    public static KeyMapping lookDown;
    public static KeyMapping lookLeft;
    public static KeyMapping lookRight;
    public static List<KeyMapping> all;
    private static boolean ready;

    private Player2Keys() {
    }

    public static void init() {
        if (ready) {
            return;
        }
        ready = true;
        forward = key("sidebyside.key.p2.forward", GLFW.GLFW_KEY_UP);
        back = key("sidebyside.key.p2.back", GLFW.GLFW_KEY_DOWN);
        left = key("sidebyside.key.p2.left", GLFW.GLFW_KEY_LEFT);
        right = key("sidebyside.key.p2.right", GLFW.GLFW_KEY_RIGHT);
        jump = key("sidebyside.key.p2.jump", GLFW.GLFW_KEY_KP_0);
        sneak = key("sidebyside.key.p2.sneak", GLFW.GLFW_KEY_KP_DECIMAL);
        attack = key("sidebyside.key.p2.attack", GLFW.GLFW_KEY_KP_1);
        use = key("sidebyside.key.p2.use", GLFW.GLFW_KEY_KP_ENTER);
        lookUp = key("sidebyside.key.p2.lookup", GLFW.GLFW_KEY_KP_8);
        lookDown = key("sidebyside.key.p2.lookdown", GLFW.GLFW_KEY_KP_2);
        lookLeft = key("sidebyside.key.p2.lookleft", GLFW.GLFW_KEY_KP_4);
        lookRight = key("sidebyside.key.p2.lookright", GLFW.GLFW_KEY_KP_6);
        all = List.of(forward, back, left, right, jump, sneak, attack, use, lookUp, lookDown, lookLeft, lookRight);
        load();
    }

    public static boolean down(long window, KeyMapping mapping) {
        InputConstants.Key key = InputConstants.getKey(mapping.saveString());
        if (key.getType() == InputConstants.Type.KEYSYM) {
            return GLFW.glfwGetKey(window, key.getValue()) == GLFW.GLFW_PRESS;
        }
        if (key.getType() == InputConstants.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS;
        }
        return false;
    }

    public static boolean conflict(KeyMapping mapping) {
        for (KeyMapping other : all) {
            if (other != mapping && other.same(mapping)) {
                return true;
            }
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.options != null) {
            for (KeyMapping other : minecraft.options.keyMappings) {
                if (other.same(mapping)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void save() {
        Map<String, String> map = new HashMap<>();
        for (KeyMapping mapping : all) {
            map.put(mapping.getName(), mapping.saveString());
        }
        SideBySideConfig.get().setP2Keys(map);
    }

    public static void resetDefaults() {
        for (KeyMapping mapping : all) {
            mapping.setKey(mapping.getDefaultKey());
        }
        KeyMapping.resetMapping();
        save();
    }

    private static KeyMapping key(String name, int code) {
        return new KeyMapping(name, InputConstants.Type.KEYSYM, code, CATEGORY);
    }

    private static void load() {
        Map<String, String> saved = SideBySideConfig.get().p2Keys();
        if (saved.isEmpty()) {
            return;
        }
        for (KeyMapping mapping : all) {
            String value = saved.get(mapping.getName());
            if (value == null || value.isEmpty()) {
                continue;
            }
            try {
                mapping.setKey(InputConstants.getKey(value));
            } catch (Exception ignored) {
            }
        }
        KeyMapping.resetMapping();
    }
}
