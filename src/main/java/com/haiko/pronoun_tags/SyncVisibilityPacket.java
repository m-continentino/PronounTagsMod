package com.haiko.pronoun_tags;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncVisibilityPacket {

    private final boolean visible;

    public SyncVisibilityPacket(boolean visible) {
        this.visible = visible;
    }

    public static void encode(
            SyncVisibilityPacket packet,
            FriendlyByteBuf buffer
    ) {
        buffer.writeBoolean(packet.visible);
    }

    public static SyncVisibilityPacket decode(FriendlyByteBuf buffer) {
        return new SyncVisibilityPacket(buffer.readBoolean());
    }

    public static void handle(
            SyncVisibilityPacket packet,
            Supplier<NetworkEvent.Context> supplier
    ) {
        NetworkEvent.Context context = supplier.get();

        context.enqueueWork(() ->
                ClientPronounData.setVisibility(packet.visible)
        );

        context.setPacketHandled(true);
    }
}