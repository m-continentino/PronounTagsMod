package com.haiko.pronoun_tags;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class SyncPronounsPacket {

    private final UUID playerId;
    private final String first;
    private final String second;
    private final boolean clear;

    public SyncPronounsPacket(
            UUID playerId,
            String first,
            String second,
            boolean clear
    ) {
        this.playerId = playerId;
        this.first = first;
        this.second = second;
        this.clear = clear;
    }

    public static void encode(
            SyncPronounsPacket packet,
            FriendlyByteBuf buffer
    ) {
        buffer.writeUUID(packet.playerId);
        buffer.writeBoolean(packet.clear);

        if (!packet.clear) {
            buffer.writeUtf(packet.first);

            buffer.writeBoolean(packet.second != null);

            if (packet.second != null) {
                buffer.writeUtf(packet.second);
            }
        }
    }

    public static SyncPronounsPacket decode(FriendlyByteBuf buffer) {
        UUID playerId = buffer.readUUID();
        boolean clear = buffer.readBoolean();

        if (clear) {
            return new SyncPronounsPacket(playerId, null, null, true);
        }

        String first = buffer.readUtf();

        String second = buffer.readBoolean()
                ? buffer.readUtf()
                : null;

        return new SyncPronounsPacket(playerId, first, second, false);
    }

    public static void handle(
            SyncPronounsPacket packet,
            Supplier<NetworkEvent.Context> supplier
    ) {
        NetworkEvent.Context context = supplier.get();

        context.enqueueWork(() -> {
            if (packet.clear) {
                ClientPronounData.clearPronouns(packet.playerId);
            } else {
                ClientPronounData.setPronouns(
                        packet.playerId,
                        packet.first,
                        packet.second
                );
            }
        });

        context.setPacketHandled(true);
    }
}