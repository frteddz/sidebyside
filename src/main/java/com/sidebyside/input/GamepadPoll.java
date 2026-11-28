package com.sidebyside.input;

import com.sidebyside.player.PlayerInput;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import org.lwjgl.glfw.GLFW;

public final class GamepadPoll {
    private static final float DEADZONE = 0.2F;
    private static final float LOOK_SPEED = 3.0F;

    private GamepadPoll() {
    }

    public static PlayerInput poll(int pad) {
        if (!GLFW.glfwJoystickPresent(pad)) {
            return PlayerInput.EMPTY;
        }
        FloatBuffer axes = GLFW.glfwGetJoystickAxes(pad);
        ByteBuffer buttons = GLFW.glfwGetJoystickButtons(pad);
        if (axes == null || buttons == null || axes.remaining() < 4) {
            return PlayerInput.EMPTY;
        }
        float strafe = applyDeadzone(axes.get(0));
        float forward = applyDeadzone(-axes.get(1));
        float lookX = applyDeadzone(axes.get(2)) * LOOK_SPEED;
        float lookY = applyDeadzone(-axes.get(3)) * LOOK_SPEED;
        return new PlayerInput(
            forward,
            strafe,
            lookX,
            lookY,
            pressed(buttons, 0),
            pressed(buttons, 4),
            pressed(buttons, 2),
            pressed(buttons, 1),
            0
        );
    }

    public static int padCount() {
        int count = 0;
        for (int pad = 0; pad < 16; pad++) {
            if (GLFW.glfwJoystickPresent(pad)) {
                count++;
            }
        }
        return count;
    }

    private static float applyDeadzone(float value) {
        if (Math.abs(value) < DEADZONE) {
            return 0.0F;
        }
        return (value - Math.signum(value) * DEADZONE) / (1.0F - DEADZONE);
    }

    private static boolean pressed(ByteBuffer buttons, int index) {
        return index < buttons.remaining() && buttons.get(index) == 1;
    }
}
