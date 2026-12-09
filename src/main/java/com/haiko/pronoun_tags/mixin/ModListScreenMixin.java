package com.haiko.pronoun_tags.mixin;

import net.minecraft.client.resources.language.I18n;
import net.minecraftforge.client.gui.ModListScreen;
import net.minecraftforge.forgespi.language.IModInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ModListScreen.class)
public class ModListScreenMixin {

    @Redirect(
            method = "updateCache",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/forgespi/language/IModInfo;getDescription()Ljava/lang/String;",
                    remap = false
            ),
            remap = false
    )
    private String pronounTags$translateDescription(IModInfo modInfo) {
        if (modInfo.getModId().equals("pronoun_tags")) {
            return I18n.get("mod.pronoun_tags.description");
        }

        return modInfo.getDescription();
    }
}