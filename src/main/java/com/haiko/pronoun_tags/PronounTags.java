package com.haiko.pronoun_tags;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(PronounTags.MODID)
public class PronounTags
{
    // Define mod id in a common place for everything to reference
    public static final String MODID = "pronoun_tags";
    public PronounTags(FMLJavaModLoadingContext context)
    {
        PronounNetwork.register();
    }
}
