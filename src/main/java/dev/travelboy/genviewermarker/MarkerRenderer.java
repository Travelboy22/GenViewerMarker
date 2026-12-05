package dev.travelboy.genviewermarker;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Draws everything this mod adds on top of a GenViewer preview image: the world spawn, other players, your own
 * marker and the text label, in that order, so your marker is always on top.
 * <p>
 * Shapes are drawn as quads in {@link RenderType#gui()}, the same render type {@link GuiGraphics#fill} uses. That type
 * draws quads, so a triangle is a quad with its last corner repeated, and the corners go in the same (visually
 * anticlockwise) order as {@code fill}'s. Every shape gets an outline by drawing a larger copy in the outline colour
 * first.
 */
public final class MarkerRenderer {
    /** Arrow pointing up (north on the map), centred on the position: tip, left, notch, right. */
    private static final float[] ARROW = {0, -6, -4.5f, 5, 0, 2, 4.5f, 5};
    private static final float[] ARROW_OUTLINE = {0, -9.2f, -7.2f, 7.2f, 0, 4.0f, 7.2f, 7.2f};
    private static final float DOT_RADIUS = 4.5f;
    private static final float SPAWN_RADIUS = 4.5f;
    private static final float PLAYER_RADIUS = 2.5f;
    private static final float OUTLINE_WIDTH = 1.5f;
    /** How far inside the map's edge a pinned (off-map) arrow sits, in GUI pixels at scale 1. */
    private static final float PIN_MARGIN = 9;
    /** Draw above the map image (GenViewer blits it at z 0) and below tooltips. */
    private static final float Z = 50;

    private static final String[] COMPASS = {"south", "south_west", "west", "north_west", "north", "north_east", "east", "south_east"};

    /**
     * Where the preview image is on screen and which blocks it covers. The image is square: {@code size} GUI pixels
     * showing {@code sizeInBlocks} blocks on each axis, with block ({@code x0}, {@code z0}) at its top left corner.
     * The block to pixel mapping is the inverse of GenViewer's own hover-coordinate mapping.
     */
    public record MapArea(int left, int top, int size, int x0, int z0, int sizeInBlocks) {
        float screenX(double blockX) {
            return (float) Mth.map(blockX, x0, x0 + sizeInBlocks, left, left + size);
        }

        float screenY(double blockZ) {
            return (float) Mth.map(blockZ, z0, z0 + sizeInBlocks, top, top + size);
        }

        boolean contains(float sx, float sy) {
            return sx >= left && sx <= left + size && sy >= top && sy <= top + size;
        }
    }

    private MarkerRenderer() {}

    public static void draw(GuiGraphics graphics, Minecraft mc, LocalPlayer player, float partialTick, MapArea map) {
        float scale = MarkerConfig.SCALE.get().floatValue();
        int outline = MarkerConfig.color(MarkerConfig.OUTLINE_COLOR);

        graphics.enableScissor(map.left(), map.top(), map.left() + map.size(), map.top() + map.size());
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, Z);

        if (MarkerConfig.SHOW_SPAWN.get() && player.level().dimension() == Level.OVERWORLD) {
            BlockPos spawn = player.level().getSharedSpawnPos();
            float sx = map.screenX(spawn.getX() + 0.5);
            float sy = map.screenY(spawn.getZ() + 0.5);
            if (map.contains(sx, sy)) {
                diamond(graphics, sx, sy, SPAWN_RADIUS * scale, MarkerConfig.color(MarkerConfig.SPAWN_COLOR), outline);
            }
        }

        if (MarkerConfig.SHOW_OTHER_PLAYERS.get()) {
            drawOtherPlayers(graphics, mc.font, player, partialTick, map, scale, outline);
        }

        if (MarkerConfig.SHOW_MARKER.get()) {
            drawOwnMarker(graphics, player, partialTick, map, scale, outline);
        }

        graphics.pose().popPose();
        graphics.disableScissor();

        drawLabel(graphics, mc, player, map);
    }

    private static void drawOwnMarker(GuiGraphics graphics, LocalPlayer player, float partialTick, MapArea map, float scale, int outline) {
        int fill = MarkerConfig.color(MarkerConfig.FILL_COLOR);
        float sx = map.screenX(Mth.lerp(partialTick, player.xo, player.getX()));
        float sy = map.screenY(Mth.lerp(partialTick, player.zo, player.getZ()));

        if (map.contains(sx, sy)) {
            if (MarkerConfig.STYLE.get() == MarkerConfig.Style.DOT) {
                disc(graphics, sx, sy, DOT_RADIUS * scale, fill, outline);
            } else {
                // Yaw 0 faces south (+z, down on the map) and grows clockwise; the arrow shape points north,
                // so turning it by yaw + 180 makes it point the way the player faces.
                arrow(graphics, sx, sy, player.getViewYRot(partialTick) + 180, scale, fill, outline);
            }
        } else if (MarkerConfig.OFF_MAP.get() == MarkerConfig.OffMap.PIN_TO_EDGE) {
            // Walk from the map's centre towards the player and stop just inside the edge; the arrow then points
            // along that line, towards the player. Slightly faded, so it does not read as "you are here".
            float cx = map.left() + map.size() / 2f;
            float cy = map.top() + map.size() / 2f;
            float dx = sx - cx;
            float dy = sy - cy;
            float half = map.size() / 2f - PIN_MARGIN * scale;
            float t = half / Math.max(Math.abs(dx), Math.abs(dy));
            float angle = (float) Math.toDegrees(Math.atan2(dx, -dy));
            arrow(graphics, cx + dx * t, cy + dy * t, angle, scale, faded(fill), faded(outline));
        }
    }

    private static void drawOtherPlayers(GuiGraphics graphics, Font font, LocalPlayer self, float partialTick, MapArea map, float scale, int outline) {
        int color = MarkerConfig.color(MarkerConfig.OTHER_PLAYER_COLOR);
        boolean names = MarkerConfig.SHOW_OTHER_PLAYER_NAMES.get();
        for (Player other : self.level().players()) {
            if (other == self || other.isInvisibleTo(self)) {
                continue;
            }
            float sx = map.screenX(Mth.lerp(partialTick, other.xo, other.getX()));
            float sy = map.screenY(Mth.lerp(partialTick, other.zo, other.getZ()));
            if (!map.contains(sx, sy)) {
                continue;
            }
            disc(graphics, sx, sy, PLAYER_RADIUS * scale, color, outline);
            if (names) {
                graphics.drawString(font, other.getName(), Math.round(sx + PLAYER_RADIUS * scale + 2),
                    Math.round(sy - font.lineHeight / 2f), color, true);
            }
        }
    }

    /** The text label: coordinates and/or facing, one line each, in the configured corner. */
    private static void drawLabel(GuiGraphics graphics, Minecraft mc, LocalPlayer player, MapArea map) {
        List<Component> lines = new ArrayList<>(2);
        // Reduced debug info is the server's way of hiding coordinates (as on the F3 screen); respect it.
        if (MarkerConfig.SHOW_COORDINATES.get() && !mc.showOnlyReducedInfo()) {
            lines.add(MarkerConfig.SHOW_Y.get()
                ? Component.translatable("genviewermarker.position", player.getBlockX(), player.getBlockY(), player.getBlockZ())
                : Component.translatable("genviewermarker.position_xz", player.getBlockX(), player.getBlockZ()));
        }
        if (MarkerConfig.SHOW_FACING.get()) {
            // Eight compass points, 45 degrees each, starting at south (yaw 0) and turning clockwise.
            int index = Math.floorMod(Math.round(Mth.wrapDegrees(player.getYRot()) / 45f), 8);
            lines.add(Component.translatable("genviewermarker.facing",
                Component.translatable("genviewermarker.direction." + COMPASS[index])));
        }
        if (lines.isEmpty()) {
            return;
        }

        Font font = mc.font;
        int width = 0;
        for (Component line : lines) {
            width = Math.max(width, font.width(line));
        }
        int height = lines.size() * (font.lineHeight + 1) - 1;
        MarkerConfig.Corner corner = MarkerConfig.LABEL_CORNER.get();
        boolean right = corner == MarkerConfig.Corner.TOP_RIGHT || corner == MarkerConfig.Corner.BOTTOM_RIGHT;
        boolean bottom = corner == MarkerConfig.Corner.BOTTOM_LEFT || corner == MarkerConfig.Corner.BOTTOM_RIGHT;
        int x = right ? map.left() + map.size() - 4 - width : map.left() + 4;
        int y = bottom ? map.top() + map.size() - 4 - height : map.top() + 4;

        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, Z);
        int opacity = MarkerConfig.LABEL_BACKGROUND_OPACITY.get();
        if (opacity > 0) {
            graphics.fill(x - 2, y - 2, x + width + 2, y + height + 1, opacity << 24);
        }
        for (Component line : lines) {
            graphics.drawString(font, line, x, y, 0xFFFFFFFF, opacity == 0);
            y += font.lineHeight + 1;
        }
        graphics.pose().popPose();
    }

    // Shapes. Each takes its centre in GUI pixels and draws its outline first, then its fill.

    private static void arrow(GuiGraphics graphics, float x, float y, float degrees, float scale, int fill, int outline) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().mulPose(Axis.ZP.rotationDegrees(degrees));
        graphics.pose().scale(scale, scale, 1);
        Matrix4f matrix = graphics.pose().last().pose();
        VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        quad(buffer, matrix, ARROW_OUTLINE, outline);
        quad(buffer, matrix, ARROW, fill);
        graphics.flush();
        graphics.pose().popPose();
    }

    private static void diamond(GuiGraphics graphics, float x, float y, float radius, int fill, int outline) {
        Matrix4f matrix = graphics.pose().last().pose();
        VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        float o = radius + OUTLINE_WIDTH * 1.4f; // the outline is measured along the diagonal edges
        quad(buffer, matrix, new float[] {x, y - o, x - o, y, x, y + o, x + o, y}, outline);
        quad(buffer, matrix, new float[] {x, y - radius, x - radius, y, x, y + radius, x + radius, y}, fill);
        graphics.flush();
    }

    private static void disc(GuiGraphics graphics, float x, float y, float radius, int fill, int outline) {
        Matrix4f matrix = graphics.pose().last().pose();
        VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        fan(buffer, matrix, x, y, radius + OUTLINE_WIDTH, outline);
        fan(buffer, matrix, x, y, radius, fill);
        graphics.flush();
    }

    /** A 16-sided disc as a fan of triangles (quads with a repeated corner). */
    private static void fan(VertexConsumer buffer, Matrix4f matrix, float x, float y, float r, int argb) {
        int segments = 16;
        for (int i = 0; i < segments; i++) {
            double a0 = Math.PI * 2 * i / segments;
            double a1 = Math.PI * 2 * (i + 1) / segments;
            float x0 = x + (float) Math.cos(a0) * r, y0 = y + (float) Math.sin(a0) * r;
            float x1 = x + (float) Math.cos(a1) * r, y1 = y + (float) Math.sin(a1) * r;
            vertex(buffer, matrix, x, y, argb);
            vertex(buffer, matrix, x1, y1, argb);
            vertex(buffer, matrix, x0, y0, argb);
            vertex(buffer, matrix, x0, y0, argb);
        }
    }

    private static void quad(VertexConsumer buffer, Matrix4f matrix, float[] points, int argb) {
        for (int i = 0; i < 8; i += 2) {
            vertex(buffer, matrix, points[i], points[i + 1], argb);
        }
    }

    /** The one line that differs between 1.20.1 and 1.21.1 (1.21.1: addVertex(...).setColor(argb)). */
    private static void vertex(VertexConsumer buffer, Matrix4f matrix, float x, float y, int argb) {
        buffer.vertex(matrix, x, y, 0).color(argb).endVertex();
    }

    /** The colour at 70% of its opacity, for the pinned off-map arrow. */
    private static int faded(int argb) {
        int alpha = (argb >>> 24) * 7 / 10;
        return (alpha << 24) | (argb & 0xFFFFFF);
    }
}
