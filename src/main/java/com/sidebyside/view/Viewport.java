package com.sidebyside.view;

import com.sidebyside.config.SideBySideConfig;

public record Viewport(int x, int y, int width, int height) {
    public static Viewport first(int fullWidth, int fullHeight) {
        if (SideBySideConfig.get().layout() == SplitLayout.VERTICAL) {
            return new Viewport(0, fullHeight / 2, fullWidth, fullHeight - fullHeight / 2);
        }
        return new Viewport(0, 0, fullWidth / 2, fullHeight);
    }

    public static Viewport second(int fullWidth, int fullHeight) {
        if (SideBySideConfig.get().layout() == SplitLayout.VERTICAL) {
            return new Viewport(0, 0, fullWidth, fullHeight / 2);
        }
        int half = fullWidth / 2;
        return new Viewport(half, 0, fullWidth - half, fullHeight);
    }

    public float aspect() {
        return (float) width / (float) height;
    }
}
