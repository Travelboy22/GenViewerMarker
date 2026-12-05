package dev.travelboy.genviewermarker.dev;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.notenoughmail.tfcgenviewer.network.TFCGVChannel;
import com.notenoughmail.tfcgenviewer.network.packets.ViewerRequestPacket;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.Commands;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/**
 * Dev runs only (never in the mod jar): /gvmopen sends the same request as GenViewer's open-viewer key,
 * because the test bridge cannot hold a key down; /gvmpeek <dx> <dz> moves the player on this client only,
 * so the marker can be checked away from the map centre.
 */
@Mod("genviewermarker_dev")
public final class DevOpenViewer {
    public DevOpenViewer() {
        MinecraftForge.EVENT_BUS.addListener((RegisterClientCommandsEvent e) -> {
            e.getDispatcher().register(Commands.literal("gvmopen").executes(ctx -> {
                TFCGVChannel.send(PacketDistributor.SERVER.noArg(), ViewerRequestPacket.INSTANCE);
                return 1;
            }));
            e.getDispatcher().register(Commands.literal("gvmpeek").then(Commands.argument("dx", IntegerArgumentType.integer())
                .then(Commands.argument("dz", IntegerArgumentType.integer()).executes(ctx -> {
                    LocalPlayer p = Minecraft.getInstance().player;
                    double x = p.getX() + IntegerArgumentType.getInteger(ctx, "dx");
                    double z = p.getZ() + IntegerArgumentType.getInteger(ctx, "dz");
                    p.setPos(x, p.getY(), z);
                    p.xo = x;
                    p.zo = z;
                    return 1;
                }))));
        });
    }
}
