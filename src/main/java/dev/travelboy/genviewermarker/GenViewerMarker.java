package dev.travelboy.genviewermarker;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * GenViewer Marker: shows where you are on TFC GenViewer's in-game world viewer.
 * <p>
 * Client only ({@code dist = CLIENT}): on a dedicated server this class is never loaded and the mixin config only
 * has client mixins, so servers do not need the mod. The drawing is done by
 * {@link dev.travelboy.genviewermarker.mixin.PreviewPaneMixin} and {@link MarkerRenderer}; this class only registers
 * the client config and NeoForge's generated config screen (Mods list, Config button).
 */
@Mod(value = GenViewerMarker.MOD_ID, dist = Dist.CLIENT)
public final class GenViewerMarker {
    public static final String MOD_ID = "genviewermarker";

    public GenViewerMarker(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, MarkerConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
