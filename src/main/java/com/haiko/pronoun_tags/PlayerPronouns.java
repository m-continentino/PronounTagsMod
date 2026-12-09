
package com.haiko.pronoun_tags;

import net.minecraft.server.MinecraftServer;

import java.util.UUID;

public class PlayerPronouns {

    public static void setPronouns(
            MinecraftServer server,
            UUID playerId,
            String pronoun1,
            String pronoun2
    ) {
        PronounSavedData.get(server).setPronouns(
                playerId, pronoun1, pronoun2
        );
    }

    public static String[] getPronouns(
            MinecraftServer server,
            UUID playerId
    ) {
        return PronounSavedData.get(server).getPronouns(playerId);
    }

    public static boolean clearPronouns(
            MinecraftServer server,
            UUID playerId
    ) {
        return PronounSavedData.get(server).clearPronouns(playerId);
    }

    public static boolean getVisibility(MinecraftServer server) {
        return PronounSavedData.get(server).getVisibility();
    }

    public static void setVisibility(
            MinecraftServer server,
            boolean visible
    ) {
        PronounSavedData.get(server).setVisibility(visible);
    }
}
