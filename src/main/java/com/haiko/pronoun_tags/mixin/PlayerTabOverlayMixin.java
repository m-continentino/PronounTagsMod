package com.haiko.pronoun_tags.mixin;

import com.haiko.pronoun_tags.ClientPronounData;
import com.haiko.pronoun_tags.PronounLibrary;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlayMixin {
    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
    private void pronounTags$appendPronouns (PlayerInfo playerInfo, CallbackInfoReturnable<Component> cir) {
        if (!ClientPronounData.getTabVisibility()){
            return;
        }

        String[] pronouns = ClientPronounData.getPronouns(
            playerInfo.getProfile().getId()
        );

        if (pronouns == null || pronouns.length < 2){
            return;
        }

        Component originalName = cir.getReturnValue();

        Component pronounText = PronounLibrary.getDisplayPronouns(pronouns[0], pronouns[1]);

        TextColor originalColor = originalName.getStyle().getColor();

        Style suffixStyle = Style.EMPTY;

        if (originalColor != null) {
            suffixStyle = suffixStyle.withColor(originalColor);
        }

        MutableComponent newName = originalName.copy();

        MutableComponent separator = Component.literal(" - ").setStyle(suffixStyle);

        MutableComponent pronounSuffix = pronounText.copy().setStyle(suffixStyle);

        newName.append(separator);
        newName.append(pronounSuffix);

        cir.setReturnValue(newName);
    }
}
