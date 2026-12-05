package dev.travelboy.genviewermarker;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/**
 * GenViewer Marker: shows where you are on TFC GenViewer's in-game world viewer.
 * Client only. All the work is done by {@link dev.travelboy.genviewermarker.mixin.PreviewPaneMixin}.
 */
@Mod(value = GenViewerMarker.MOD_ID, dist = Dist.CLIENT)
public final class GenViewerMarker {
    public static final String MOD_ID = "genviewermarker";
}
