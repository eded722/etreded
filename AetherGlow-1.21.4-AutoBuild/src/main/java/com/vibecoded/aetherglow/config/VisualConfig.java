package com.vibecoded.aetherglow.config;

public class VisualConfig {
    public static boolean hudEnabled = true;
    public static boolean worldVisualsEnabled = true;
    public static int themeIndex = 0;

    private static final String[] THEME_NAMES = {
            "Cyber Neon (Magenta/Cyan)",
            "Sunset Synthwave (Orange/Purple)",
            "Toxic Matrix (Emerald/Lime)",
            "Arctic Ice (Sky/White)"
    };

    private static final int[][] THEME_COLORS = {
            {0xFF00F5D4, 0xFFFF007F},
            {0xFFFF6B35, 0xFF9B5DE5},
            {0xFF00FF87, 0xFF60EFFF},
            {0xFF48CAE4, 0xFFCAF0F8}
    };

    public static void nextTheme() {
        themeIndex = (themeIndex + 1) % THEME_NAMES.length;
    }

    public static String getThemeName() {
        return THEME_NAMES[themeIndex];
    }

    public static int getPrimaryColor() {
        return THEME_COLORS[themeIndex][0];
    }

    public static int getSecondaryColor() {
        return THEME_COLORS[themeIndex][1];
    }

    public static int getAnimatedGradientColor(float offsetSeconds, float speed) {
        double time = (System.currentTimeMillis() / 1000.0) * speed + offsetSeconds;
        float blend = (float) ((Math.sin(time * Math.PI) + 1.0) * 0.5);
        return interpolateColor(getPrimaryColor(), getSecondaryColor(), blend);
    }

    public static int interpolateColor(int c1, int c2, float ratio) {
        int a1 = (c1 >> 24) & 0xFF;
        int r1 = (c1 >> 16) & 0xFF;
        int g1 = (c1 >> 8) & 0xFF;
        int b1 = c1 & 0xFF;

        int a2 = (c2 >> 24) & 0xFF;
        int r2 = (c2 >> 16) & 0xFF;
        int g2 = (c2 >> 8) & 0xFF;
        int b2 = c2 & 0xFF;

        int a = (int) (a1 + (a2 - a1) * ratio);
        int r = (int) (r1 + (r2 - r1) * ratio);
        int g = (int) (g1 + (g2 - g1) * ratio);
        int b = (int) (b1 + (b2 - b1) * ratio);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }
}
