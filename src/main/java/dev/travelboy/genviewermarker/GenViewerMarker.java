package dev.travelboy.genviewermarker;

import net.minecraftforge.fml.common.Mod;

/**
 * GenViewer Marker: shows where you are on TFC GenViewer's in-game world viewer.
 * Client only. All the work is done by {@link dev.travelboy.genviewermarker.mixin.PreviewPaneMixin}
 * (a client-only mixin), so on a server this class does nothing.
 */
@Mod(GenViewerMarker.MOD_ID)
public final class GenViewerMarker {
    public static final String MOD_ID = "genviewermarker";
}
