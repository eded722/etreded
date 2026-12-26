package com.vibecoded.aetherglow.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.vibecoded.aetherglow.config.VisualConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class WorldVisualRenderer {
    private static final List<JumpCircle> JUMP_CIRCLES = new ArrayList<>();
    private static boolean wasOnGround = true;

    private static class JumpCircle {
        final Vec3d pos;
        final long spawnTime;

        JumpCircle(Vec3d pos) {
            this.pos = pos;
            this.spawnTime = System.currentTimeMillis();
        }
    }

    public static void onClientTick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null) return;

        boolean onGround = player.isOnGround();
        if (wasOnGround && !onGround && player.getVelocity().y > 0.05) {
            JUMP_CIRCLES.add(new JumpCircle(player.getPos()));
        }
        wasOnGround = onGround;

        long now = System.currentTimeMillis();
        JUMP_CIRCLES.removeIf(c -> now - c.spawnTime > 1200L);
    }

    public static void render(WorldRenderContext context) {
        if (!VisualConfig.worldVisualsEnabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null) return;

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        Vec3d cameraPos = context.camera().getPos();
        float tickDelta = context.tickCounter().getTickDelta(true);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        renderJumpCircles(matrices, cameraPos);

        if (client.options.getPerspective() != Perspective.FIRST_PERSON) {
            renderChinaHat(matrices, player, cameraPos, tickDelta);
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void renderJumpCircles(MatrixStack matrices, Vec3d cameraPos) {
        if (JUMP_CIRCLES.isEmpty()) return;
        long now = System.currentTimeMillis();
        Tessellator tessellator = Tessellator.getInstance();

        for (JumpCircle circle : JUMP_CIRCLES) {
            float progress = (now - circle.spawnTime) / 1200.0f;
            if (progress > 1.0f) continue;

            float radius = 0.25f + progress * 1.45f;
            int alpha = (int) ((1.0f - progress) * 200);

            matrices.push();
            matrices.translate(
                    circle.pos.x - cameraPos.x,
                    circle.pos.y - cameraPos.y + 0.02,
                    circle.pos.z - cameraPos.z
            );
            Matrix4f matrix = matrices.peek().getPositionMatrix();

            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
            int segments = 48;
            for (int i = 0; i <= segments; i++) {
                float angle = (float) (i * Math.PI * 2.0 / segments);
                float cos = MathHelper.cos(angle);
                float sin = MathHelper.sin(angle);

                int color = VisualConfig.withAlpha(
                        VisualConfig.getAnimatedGradientColor((float) i / segments, 1.5f),
                        alpha
                );
                int innerColor = VisualConfig.withAlpha(color, 0);

                buffer.vertex(matrix, cos * (radius - 0.18f), 0f, sin * (radius - 0.18f)).color(innerColor);
                buffer.vertex(matrix, cos * radius, 0f, sin * radius).color(color);
            }
            BufferRenderer.drawWithGlobalProgram(buffer.end());
            matrices.pop();
        }
    }

    private static void renderChinaHat(MatrixStack matrices, PlayerEntity player, Vec3d cameraPos, float tickDelta) {
        double interpX = MathHelper.lerp(tickDelta, player.prevX, player.getX());
        double interpY = MathHelper.lerp(tickDelta, player.prevY, player.getY());
        double interpZ = MathHelper.lerp(tickDelta, player.prevZ, player.getZ());

        float heightOffset = player.getHeight() + (player.isSneaking() ? -0.15f : 0.04f);

        matrices.push();
        matrices.translate(
                interpX - cameraPos.x,
                interpY + heightOffset - cameraPos.y,
                interpZ - cameraPos.z
        );
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);

        int tipColor = VisualConfig.withAlpha(VisualConfig.getSecondaryColor(), 190);
        buffer.vertex(matrix, 0f, 0.32f, 0f).color(tipColor);

        int segments = 48;
        float radius = 0.58f;
        for (int i = 0; i <= segments; i++) {
            float angle = (float) (i * Math.PI * 2.0 / segments);
            float cos = MathHelper.cos(angle);
            float sin = MathHelper.sin(angle);
            int rimColor = VisualConfig.withAlpha(
                    VisualConfig.getAnimatedGradientColor((float) i / segments, 1.4f),
                    155
            );
            buffer.vertex(matrix, cos * radius, 0f, sin * radius).color(rimColor);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        matrices.pop();
    }
}
