package dev.travelboy.genviewermarker.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.notenoughmail.tfcgenviewer.screen.ViewWorldScreen;
import com.notenoughmail.tfcgenviewer.util.custom.PreviewPane;
import com.notenoughmail.tfcgenviewer.util.preview.PreviewInfo;

import dev.travelboy.genviewermarker.PlayerMarker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * Adds the player's marker to GenViewer's preview pane.
 * <p>
 * The in-game viewer ({@link ViewWorldScreen}) always previews the level the player was in when it
 * opened, so the pane remembers that dimension when it is created and draws only while the player
 * is still there. The world-creation preview is made with no level loaded, so it never gets a marker.
 */
@Mixin(PreviewPane.class)
public abstract class PreviewPaneMixin {
    /** GenViewer's grid scale: one preview pixel is one 128-block grid cell (as in PreviewPane's hover coordinates). */
    @Unique private static final int GENVIEWERMARKER$BLOCKS_PER_GRID = 128;

    @Unique private ResourceKey<Level> genviewermarker$dimension;
    @Unique private PreviewInfo genviewermarker$info = PreviewInfo.EMPTY;

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void genviewermarker$rememberDimension(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        genviewermarker$dimension = mc.level != null ? mc.level.dimension() : null;
    }

    @Inject(method = "setInfo", at = @At("TAIL"), remap = false)
    private void genviewermarker$imageShown(PreviewInfo info, CallbackInfo ci) {
        genviewermarker$info = info;
    }

    @Inject(method = "renderWidget", at = @At("TAIL"))
    private void genviewermarker$drawMarker(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        PreviewInfo info = genviewermarker$info;
        if (!info.preview() || info.previewSizeGrids() <= 0 || genviewermarker$dimension == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !(mc.screen instanceof ViewWorldScreen)
            || mc.level.dimension() != genviewermarker$dimension) {
            return;
        }
        AbstractWidget self = (AbstractWidget) (Object) this;
        PlayerMarker.draw(graphics, mc.font, mc.player, partialTick, self.getX(), self.getY(), self.getWidth(),
            info.x0(), info.y0(), info.previewSizeGrids() * GENVIEWERMARKER$BLOCKS_PER_GRID);
    }
}
