
package com.haiko.pronoun_tags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PronounSavedData extends SavedData {
    private static final String DATA_NAME = "pronoun_tags_data";
    private boolean visibility = true;
    private final Map<UUID, String[]> pronouns = new HashMap<>();

    public static PronounSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                PronounSavedData::load,
                PronounSavedData::new,
                DATA_NAME
        );
    }

    public PronounSavedData() {
    }

    public static PronounSavedData load(CompoundTag tag) {
        PronounSavedData data = new PronounSavedData();

        CompoundTag playersTag = tag.getCompound("Players");

        for (String key : playersTag.getAllKeys()) {
            CompoundTag playerTag = playersTag.getCompound(key);

            String first = playerTag.getString("First");
            String second = playerTag.contains("Second")
                    ? playerTag.getString("Second")
                    : null;

            data.pronouns.put(UUID.fromString(key), new String[]{first, second});
        }

        data.visibility = tag.contains("Visibility")
                ? tag.getBoolean("Visibility")
                : true;

        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag playersTag = new CompoundTag();

        for (Map.Entry<UUID, String[]> entry : pronouns.entrySet()) {
            CompoundTag playerTag = new CompoundTag();
            String[] values = entry.getValue();

            playerTag.putString("First", values[0]);

            if (values[1] != null) {
                playerTag.putString("Second", values[1]);
            }

            playersTag.put(entry.getKey().toString(), playerTag);
        }

        tag.put("Players", playersTag);
        tag.putBoolean("Visibility", visibility);
        return tag;
    }

    public void setPronouns(UUID playerId, String first, String second) {
        pronouns.put(playerId, new String[]{first, second});
        setDirty();
    }

    public String[] getPronouns(UUID playerId) {
        return pronouns.get(playerId);
    }

    public boolean clearPronouns(UUID playerId) {
        boolean removed = pronouns.remove(playerId) != null;

        if (removed) {
            setDirty();
        }

        return removed;
    }

    public boolean getVisibility() {
        return visibility;
    }

    public void setVisibility(boolean visible) {
        visibility = visible;
        setDirty();
    }
}
