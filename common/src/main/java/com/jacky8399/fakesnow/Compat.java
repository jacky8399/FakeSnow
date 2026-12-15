package com.jacky8399.fakesnow;

import org.bukkit.World;

/** Small helpers for API that doesn't exist on every supported server version. */
public final class Compat {
    private Compat() {
    }

    private static final boolean HAS_MIN_HEIGHT;
    static {
        boolean hasMinHeight;
        try {
            World.class.getMethod("getMinHeight");
            hasMinHeight = true;
        } catch (NoSuchMethodException e) {
            hasMinHeight = false; // 1.16
        }
        HAS_MIN_HEIGHT = hasMinHeight;
    }

    /** World#getMinHeight was added in 1.17, worlds always start at y=0 before that. */
    public static int getMinHeight(World world) {
        return HAS_MIN_HEIGHT ? world.getMinHeight() : 0;
    }
}
