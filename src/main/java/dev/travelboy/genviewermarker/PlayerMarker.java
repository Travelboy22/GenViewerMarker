package dev.travelboy.genviewermarker;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** Draws the player's arrow and coordinates on top of a GenViewer preview image. */
public final class PlayerMarker {
    private static final int FILL = 0xFFFFFFFF;
    private static final int OUTLINE = 0xFF000000;
    private static final int LABEL_BACKGROUND = 0xA0000000;

    // Arrow pointing up (north on the map), centred on the player: tip, left, notch, right (the GUI's winding)
    private static final float[] ARROW = {0, -6, -4.5f, 5, 0, 2, 4.5f, 5};
    private static final float[] OUTLINE_ARROW = {0, -8.5f, -6.3f, 6.6f, 0, 3.2f, 6.3f, 6.6f};

    private PlayerMarker() {}

    /**
     * @param left, top, size  where the preview image is drawn on screen (it is square)
     * @param x0, z0           the world block at the image's top left corner
     * @param sizeInBlocks     how many blocks the image spans, on each axis
     */
    public static void draw(GuiGraphics graphics, Font font, LocalPlayer player, float partialTick,
                            int left, int top, int size, int x0, int z0, int sizeInBlocks) {
        double px = Mth.lerp(partialTick, player.xo, player.getX());
        double pz = Mth.lerp(partialTick, player.zo, player.getZ());
        // The inverse of GenViewer's own mouse-to-block mapping (PreviewPane#getMousedXPos / getMousedZPos)
        float sx = (float) Mth.map(px, x0, x0 + sizeInBlocks, left, left + size);
        float sy = (float) Mth.map(pz, z0, z0 + sizeInBlocks, top, top + size);

        if (sx >= left && sx <= left + size && sy >= top && sy <= top + size) {
            graphics.enableScissor(left, top, left + size, top + size);
            graphics.pose().pushPose();
            graphics.pose().translate(sx, sy, 50);
            // Yaw 0 faces south (+z, down on the map) and grows clockwise; the arrow shape points north.
            graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(player.getViewYRot(partialTick) + 180));
            Matrix4f matrix = graphics.pose().last().pose();
            VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
            quad(buffer, matrix, OUTLINE_ARROW, OUTLINE);
            quad(buffer, matrix, ARROW, FILL);
            graphics.flush();
            graphics.pose().popPose();
            graphics.disableScissor();
        }

        if (Minecraft.getInstance().showOnlyReducedInfo()) {
            return; // the server hides coordinates (reducedDebugInfo); keep the arrow only
        }
        Component label = Component.translatable("genviewermarker.position",
            player.getBlockX(), player.getBlockY(), player.getBlockZ());
        int width = font.width(label);
        int lx = left + 4;
        int ly = top + 4;
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 50);
        graphics.fill(lx - 2, ly - 2, lx + width + 2, ly + font.lineHeight, LABEL_BACKGROUND);
        graphics.drawString(font, label, lx, ly, 0xFFFFFFFF, false);
        graphics.pose().popPose();
    }

    private static void quad(VertexConsumer buffer, Matrix4f matrix, float[] points, int argb) {
        for (int i = 0; i < 8; i += 2) {
            buffer.vertex(matrix, points[i], points[i + 1], 0).color(argb).endVertex();
        }
    }
}
