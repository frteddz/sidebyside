package com.sidebyside.view;

import java.util.ArrayList;
import java.util.List;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.PointerBuffer;

public final class Monitors {
    private static List<MonitorInfo> cached = List.of();

    private Monitors() {
    }

    public static List<MonitorInfo> all() {
        return cached;
    }

    public static void refresh() {
        List<MonitorInfo> found = new ArrayList<>();
        try {
            PointerBuffer monitors = GLFW.glfwGetMonitors();
            if (monitors == null) {
                cached = List.of();
                return;
            }
            for (int i = 0; i < monitors.capacity(); i++) {
                long handle = monitors.get(i);
                GLFWVidMode mode = GLFW.glfwGetVideoMode(handle);
                if (mode == null) {
                    continue;
                }
                int[] x = new int[1];
                int[] y = new int[1];
                GLFW.glfwGetMonitorPos(handle, x, y);
                found.add(new MonitorInfo(i, x[0], y[0], mode.width(), mode.height(), mode.refreshRate()));
            }
        } catch (Exception ignored) {
            return;
        }
        if (!found.isEmpty()) {
            cached = List.copyOf(found);
        }
    }

    public static int count() {
        return cached.size();
    }

    public static MonitorInfo primary() {
        if (cached.isEmpty()) {
            return new MonitorInfo(0, 0, 0, 0, 0, 0);
        }
        return cached.get(0);
    }
}
