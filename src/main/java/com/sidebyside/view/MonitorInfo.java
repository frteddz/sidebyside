package com.sidebyside.view;

public record MonitorInfo(int index, int x, int y, int width, int height, int refreshRate) {
    public String label() {
        return this.width + "x" + this.height + " @" + this.refreshRate;
    }
}
