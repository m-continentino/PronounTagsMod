package com.haiko.pronoun_tags;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ClientPronounData {

    private static boolean tabVisibility = true;

    private static final Map<UUID, String[]> PRONOUNS =
            new HashMap<>();

    private static boolean visibility = true;

    public static void setPronouns(
            UUID playerId,
            String first,
            String second
    ) {
        PRONOUNS.put(playerId, new String[]{first, second});
    }

    public static void clearPronouns(UUID playerId) {
        PRONOUNS.remove(playerId);
    }

    public static String[] getPronouns(UUID playerId) {
        return PRONOUNS.get(playerId);
    }

    public static boolean getVisibility() {
        return visibility;
    }

    public static void setVisibility(boolean visible) {
        visibility = visible;
    }

    public static boolean getTabVisibility() {
        return tabVisibility;
    }

    public static void setTabVisibility(boolean visibility) {
        tabVisibility = visibility;
    }
}