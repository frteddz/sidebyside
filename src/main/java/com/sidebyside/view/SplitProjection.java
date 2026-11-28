package com.sidebyside.view;

import org.joml.Matrix4f;

public final class SplitProjection {
    private SplitProjection() {
    }

    public static Matrix4f forHalf(float fovDegrees, float aspect, float near, float far) {
        return new Matrix4f().perspective(fovDegrees * (float) (Math.PI / 180.0), aspect, near, far);
    }
}
