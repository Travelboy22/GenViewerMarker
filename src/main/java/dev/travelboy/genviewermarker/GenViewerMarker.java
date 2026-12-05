package dev.travelboy.genviewermarker;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

/**
 * GenViewer Marker: shows where you are on TFC GenViewer's in-game world viewer.
 * <p>
 * Client only in effect: the drawing is done by {@link dev.travelboy.genviewermarker.mixin.PreviewPaneMixin} (a
 * client-only mixin) and {@link MarkerRenderer}, so on a dedicated server nothing of this mod runs apart from this
 * constructor, which only registers the client config (Forge ignores client configs on a server).
 */
@Mod(GenViewerMarker.MOD_ID)
public final class GenViewerMarker {
    public static final String MOD_ID = "genviewermarker";

    public GenViewerMarker() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, MarkerConfig.SPEC);
    }
}
