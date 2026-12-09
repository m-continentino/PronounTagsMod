package com.haiko.pronoun_tags;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(
        modid = PronounTags.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public class PronounSyncEvents {

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer joiningPlayer)) {
            return;
        }

        MinecraftServer server = joiningPlayer.getServer();

        if (server == null) {
            return;
        }

        PronounSavedData data = PronounSavedData.get(server);

        PronounNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> joiningPlayer),
                new SyncVisibilityPacket(data.getVisibility())
        );

        for (ServerPlayer onlinePlayer : server.getPlayerList().getPlayers()) {
            String[] pronouns = data.getPronouns(onlinePlayer.getUUID());

            if (pronouns != null) {
                PronounNetwork.CHANNEL.send(
                        PacketDistributor.PLAYER.with(() -> joiningPlayer),
                        new SyncPronounsPacket(
                                onlinePlayer.getUUID(),
                                pronouns[0],
                                pronouns[1],
                                false
                        )
                );
            }
        }

        String[] joiningPronouns = data.getPronouns(joiningPlayer.getUUID());

        if (joiningPronouns != null) {
            PronounNetwork.CHANNEL.send(
                    PacketDistributor.ALL.noArg(),
                    new SyncPronounsPacket(
                            joiningPlayer.getUUID(),
                            joiningPronouns[0],
                            joiningPronouns[1],
                            false
                    )
            );
        }
    }
}