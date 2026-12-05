package dev.travelboy.genviewermarker.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.travelboy.genviewermarker.MarkerRenderer;
import io.github.notenoughmail.tfcgenviewer.api.ColorTooltips;
import io.github.notenoughmail.tfcgenviewer.api.scale.IScale;
import io.github.notenoughmail.tfcgenviewer.client.screen.ViewWorldScreen;
import io.github.notenoughmail.tfcgenviewer.client.widget.PreviewPane;
import io.github.notenoughmail.tfcgenviewer.impl.preview.Image;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * Hooks {@link MarkerRenderer} into GenViewer's preview pane, the widget that shows the map image.
 * <p>
 * GenViewer has no API for drawing on the map, so this mixin keeps what the renderer needs: which blocks the current
 * image covers ({@code updateImage} gives the top left block, the scale and the size; {@code alterState} means the
 * image is gone because a new one is being drawn or it failed) and draws after the pane itself in
 * {@code renderWidget}. The hover tooltip GenViewer queues there is deferred, so it still draws on top.
 * <p>
 * The in-game viewer ({@link ViewWorldScreen}) always previews the level the player was in when it
 * opened, so the pane remembers that dimension when it is created and draws only while the player
 * is still there. The world-creation preview is made with no level loaded, so it never gets a marker.
 * <p>
 * {@code remap = false}: NeoForge 1.21.1 runs with Mojang's names, so neither GenViewer's nor vanilla's method names
 * need a refmap. (The 1.20.1 Forge branch does need one, for {@code renderWidget}.)
 */
@Mixin(value = PreviewPane.class, remap = false)
public abstract class PreviewPaneMixin {
    @Unique private ResourceKey<Level> genviewermarker$dimension;
    @Unique private boolean genviewermarker$shown;
    @Unique private int genviewermarker$x0;
    @Unique private int genviewermarker$z0;
    @Unique private int genviewermarker$sizeInBlocks;

    @Inject(method = "<init>(IILjava/util/function/Supplier;ZLio/github/notenoughmail/tfcgenviewer/impl/util/CoordSetter;Lio/github/notenoughmail/tfcgenviewer/impl/util/CoordSetter;)V",
            at = @At("TAIL"))
    private void genviewermarker$rememberDimension(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        genviewermarker$dimension = mc.level != null ? mc.level.dimension() : null;
    }

    @Inject(method = "updateImage", at = @At("TAIL"))
    private void genviewermarker$imageShown(Image image, ColorTooltips colorTooltips, IScale<?> scale, int x0, int z0, CallbackInfo ci) {
        genviewermarker$x0 = x0;
        genviewermarker$z0 = z0;
        genviewermarker$sizeInBlocks = image.size() * scale.blocksPerPixel();
        genviewermarker$shown = true;
    }

    @Inject(method = "alterState", at = @At("HEAD"))
    private void genviewermarker$imageGone(boolean error, CallbackInfo ci) {
        genviewermarker$shown = false;
    }

    @Inject(method = "renderWidget", at = @At("TAIL"))
    private void genviewermarker$drawMarker(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!genviewermarker$shown || genviewermarker$dimension == null || genviewermarker$sizeInBlocks <= 0) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !(mc.screen instanceof ViewWorldScreen<?, ?, ?, ?, ?, ?>)
            || mc.level.dimension() != genviewermarker$dimension) {
            return;
        }
        AbstractWidget self = (AbstractWidget) (Object) this;
        MarkerRenderer.draw(graphics, mc, mc.player, partialTick, new MarkerRenderer.MapArea(self.getX(), self.getY(),
            self.getWidth(), genviewermarker$x0, genviewermarker$z0, genviewermarker$sizeInBlocks));
    }
}
