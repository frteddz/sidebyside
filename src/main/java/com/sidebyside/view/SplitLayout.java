package com.sidebyside.view;

public enum SplitLayout {
    HORIZONTAL,
    VERTICAL;

    public SplitLayout next() {
        return this == HORIZONTAL ? VERTICAL : HORIZONTAL;
    }
}
