package com.vibecoded.aetherglow.render;

import com.vibecoded.aetherglow.AetherGlowClient;
import com.vibecoded.aetherglow.config.VisualConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class HudOverlayRenderer {
    private static LivingEntity lastTarget = null;
    private static long lastTargetTime = 0L;
    private static float animatedTargetHp = 0f;

    public static void onClientTick(MinecraftClient client) {
        if (client.player == null) return;
        HitResult hit = client.crosshairTarget;
        if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity living && living.isAlive()) {
            lastTarget = living;
            lastTargetTime = System.currentTimeMillis();
        }
    }

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        if (!VisualConfig.hudEnabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        TextRenderer textRenderer = client.textRenderer;
        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        renderWatermark(context, textRenderer, client);
        renderKeystrokes(context, textRenderer, client, screenHeight);
        renderTargetHud(context, textRenderer, screenWidth, screenHeight);
    }

    private static void renderWatermark(DrawContext context, TextRenderer tr, MinecraftClient client) {
        int fps = client.getCurrentFps();
        String coords = String.format("XYZ %.0f / %.0f / %.0f", client.player.getX(), client.player.getY(), client.player.getZ());
        String title = AetherGlowClient.MOD_NAME + " §7| §f" + fps + " FPS §7| §f" + coords;

        int width = tr.getWidth(title) + 14;
        int height = 18;
        int x = 8;
        int y = 8;

        context.fill(x, y, x + width, y + height, 0xAA0E0E14);

        int colorLeft = VisualConfig.getAnimatedGradientColor(0.0f, 1.2f);
        int colorRight = VisualConfig.getAnimatedGradientColor(0.5f, 1.2f);
        context.fillGradient(x, y, x + width, y + 2, colorLeft, colorRight);

        drawOutline(context, x, y, width, height, VisualConfig.withAlpha(colorLeft, 90));

        context.drawTextWithShadow(tr, title, x + 7, y + 5, colorLeft);
    }

    private static void renderKeystrokes(DrawContext context, TextRenderer tr, MinecraftClient client, int screenHeight) {
        int baseX = 8;
        int baseY = screenHeight - 68;
        int size = 18;
        int gap = 2;

        drawKeyBox(context, tr, "W", baseX + size + gap, baseY, size, size, client.options.forwardKey.isPressed(), 0.0f);
        drawKeyBox(context, tr, "A", baseX, baseY + size + gap, size, size, client.options.leftKey.isPressed(), 0.2f);
        drawKeyBox(context, tr, "S", baseX + size + gap, baseY + size + gap, size, size, client.options.backKey.isPressed(), 0.4f);
        drawKeyBox(context, tr, "D", baseX + (size + gap) * 2, baseY + size + gap, size, size, client.options.rightKey.isPressed(), 0.6f);

        int spaceWidth = size * 3 + gap * 2;
        drawKeyBox(context, tr, "SPACE", baseX, baseY + (size + gap) * 2, spaceWidth, 14, client.options.jumpKey.isPressed(), 0.8f);
    }

    private static void drawKeyBox(DrawContext context, TextRenderer tr, String label, int x, int y, int w, int h, boolean pressed, float phase) {
        int neon = VisualConfig.getAnimatedGradientColor(phase, 1.5f);
        int bgColor = pressed ? VisualConfig.withAlpha(neon, 140) : 0x99101018;
        int textColor = pressed ? 0xFFFFFFFF : 0xFFCCCCCC;

        context.fill(x, y, x + w, y + h, bgColor);
        drawOutline(context, x, y, w, h, pressed ? neon : 0x55FFFFFF);

        int textW = tr.getWidth(label);
        context.drawTextWithShadow(tr, label, x + (w - textW) / 2, y + (h - 8) / 2, textColor);
    }

    private static void renderTargetHud(DrawContext context, TextRenderer tr, int screenWidth, int screenHeight) {
        if (lastTarget == null || !lastTarget.isAlive() || (System.currentTimeMillis() - lastTargetTime > 3000L)) {
            return;
        }

        float hp = lastTarget.getHealth();
        float maxHp = Math.max(1f, lastTarget.getMaxHealth());
        animatedTargetHp += (hp - animatedTargetHp) * 0.18f;
        float ratio = Math.min(1.0f, Math.max(0.0f, animatedTargetHp / maxHp));

        int boxW = 135;
        int boxH = 34;
        int x = (screenWidth / 2) + 16;
        int y = (screenHeight / 2) + 12;

        int c1 = VisualConfig.getPrimaryColor();
        int c2 = VisualConfig.getSecondaryColor();

        context.fill(x, y, x + boxW, y + boxH, 0xBB101018);
        drawOutline(context, x, y, boxW, boxH, VisualConfig.withAlpha(c1, 140));

        String name = lastTarget.getName().getString();
        if (name.length() > 16) name = name.substring(0, 16) + "..";
        String hpText = String.format("%.1f HP", hp);

        context.drawTextWithShadow(tr, name, x + 6, y + 5, 0xFFFFFFFF);
        context.drawTextWithShadow(tr, hpText, x + boxW - tr.getWidth(hpText) - 6, y + 5, c1);

        int barX = x + 6;
        int barY = y + 19;
        int barW = boxW - 12;
        int barH = 8;
        context.fill(barX, barY, barX + barW, barY + barH, 0xFF22222E);

        int fillW = (int) (barW * ratio);
        if (fillW > 0) {
            context.fillGradient(barX, barY, barX + fillW, barY + barH, c1, c2);
        }
    }

    private static void drawOutline(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x, y, x + w, y + 1, color);
        context.fill(x, y + h - 1, x + w, y + h, color);
        context.fill(x, y, x + 1, y + h, color);
        context.fill(x + w - 1, y, x + w, y + h, color);
    }
}
