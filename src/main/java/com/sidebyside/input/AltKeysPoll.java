package com.sidebyside.input;

import com.sidebyside.player.PlayerInput;
import org.lwjgl.glfw.GLFW;

public final class AltKeysPoll {
    private static final float LOOK_SPEED = 3.0F;

    private AltKeysPoll() {
    }

    public static PlayerInput poll(long window) {
        Player2Keys.init();
        float forward = 0.0F;
        float strafe = 0.0F;
        float lookX = 0.0F;
        float lookY = 0.0F;
        if (Player2Keys.down(window, Player2Keys.forward)) {
            forward += 1.0F;
        }
        if (Player2Keys.down(window, Player2Keys.back)) {
            forward -= 1.0F;
        }
        if (Player2Keys.down(window, Player2Keys.left)) {
            strafe -= 1.0F;
        }
        if (Player2Keys.down(window, Player2Keys.right)) {
            strafe += 1.0F;
        }
        if (Player2Keys.down(window, Player2Keys.lookUp)) {
            lookY += LOOK_SPEED;
        }
        if (Player2Keys.down(window, Player2Keys.lookDown)) {
            lookY -= LOOK_SPEED;
        }
        if (Player2Keys.down(window, Player2Keys.lookLeft)) {
            lookX -= LOOK_SPEED;
        }
        if (Player2Keys.down(window, Player2Keys.lookRight)) {
            lookX += LOOK_SPEED;
        }
        int slotCycle = 0;
        if (down(window, GLFW.GLFW_KEY_KP_ADD)) {
            slotCycle += 1;
        }
        if (down(window, GLFW.GLFW_KEY_KP_SUBTRACT)) {
            slotCycle -= 1;
        }
        return new PlayerInput(
            forward,
            strafe,
            lookX,
            lookY,
            Player2Keys.down(window, Player2Keys.jump),
            Player2Keys.down(window, Player2Keys.sneak),
            Player2Keys.down(window, Player2Keys.attack),
            Player2Keys.down(window, Player2Keys.use),
            slotCycle
        );
    }

    private static boolean down(long window, int key) {
        return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
    }
}
