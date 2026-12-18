package com.moon.client.render;

public final class BlurSupport {
    private BlurSupport() {
    }

    public static boolean enabled() {
        return Boolean.getBoolean("moon.zink.blur");
    }

    public static boolean skipOnZink() {
        return MoonClass_vi.isZink() && !enabled();
    }
}
