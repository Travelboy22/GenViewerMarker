package dev.travelboy.genviewermarker.dev;

import io.github.notenoughmail.tfcgenviewer.api.GenViewerAPI;
import io.github.notenoughmail.tfcgenviewer.impl.ImplAPI;
import io.github.notenoughmail.tfcgenviewer.impl.network.packet.ViewRequestPacket;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Dev runs only (never in the mod jar): /gvmopen sends the same request as GenViewer's open-viewer key,
 * because the test bridge cannot hold a key down.
 */
@Mod(value = "genviewermarker_dev", dist = Dist.CLIENT)
public final class DevOpenViewer {
    public DevOpenViewer() {
        NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent.class, e -> e.getDispatcher().register(
            Commands.literal("gvmopen").executes(ctx -> {
                PacketDistributor.sendToServer(new ViewRequestPacket(ImplAPI.GEN_IDS.keySet(), GenViewerAPI.VISUALIZER_REGISTRY.keySet()));
                return 1;
            })));
        // /gvmpeek <dx> <dz>: moves the player on this client only, so the marker can be checked away from the centre
        NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent.class, e -> e.getDispatcher().register(
            Commands.literal("gvmpeek").then(Commands.argument("dx", IntegerArgumentType.integer())
                .then(Commands.argument("dz", IntegerArgumentType.integer()).executes(ctx -> {
                    LocalPlayer p = Minecraft.getInstance().player;
                    double x = p.getX() + IntegerArgumentType.getInteger(ctx, "dx");
                    double z = p.getZ() + IntegerArgumentType.getInteger(ctx, "dz");
                    p.setPos(x, p.getY(), z);
                    p.xo = x; p.zo = z;
                    return 1;
                })))));
    }
}
