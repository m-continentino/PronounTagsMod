package com.haiko.pronoun_tags;
import net.minecraft.network.chat.Component;
import java.util.Locale;
import java.util.Map;

public class PronounLibrary {
    private static final Map<String, String> ALIASES = Map.ofEntries(
            Map.entry("he", "he"),
            Map.entry("him", "he"),
            Map.entry("ele", "he"),
            Map.entry("dele", "he"),
            Map.entry("she", "she"),
            Map.entry("her", "she"),
            Map.entry("ela", "she"),
            Map.entry("dela", "she"),
            Map.entry("they", "they"),
            Map.entry("them", "they"),
            Map.entry("elu", "they"),
            Map.entry("delu", "they"),
            Map.entry("any", "any"),
            Map.entry("qualquer", "any")
    );

    public static String getCanonicalPronoun(String input) {
        return ALIASES.get(input.toLowerCase());
    }




    public static Component getDisplayPronouns(String pronoun1, String pronoun2) {
        if ("any".equals(pronoun1) || "any".equals(pronoun2)) {
            return Component.translatable("pronoun_tags.pronoun.any");
        }

        String firstKey = "pronoun_tags.pronoun." + pronoun1;

        String secondPronoun = pronoun2;

        if (secondPronoun == null) {
            secondPronoun = switch (pronoun1) {
                case "he" -> "him";
                case "she" -> "her";
                case "they" -> "them";
                default -> pronoun1;
            };
        } else {
            secondPronoun = switch (secondPronoun) {
                case "he" -> "him";
                case "she" -> "her";
                case "they" -> "them";
                default -> secondPronoun;
            };
        }

        String secondKey = "pronoun_tags.form." + secondPronoun;

        return Component.translatable(
                "pronoun_tags.pronoun.combination",
                Component.translatable(firstKey),
                Component.translatable(secondKey)
        );
    }
}