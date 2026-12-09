package com.haiko.pronoun_tags;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.swing.*;
import java.awt.*;
import net.minecraft.network.chat.Component;

@Mod.EventBusSubscriber (modid = PronounTags.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class PronounClientCommands {

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        LiteralArgumentBuilder<CommandSourceStack> pronounsCommand =
                Commands.literal("pronouns");

        LiteralArgumentBuilder<CommandSourceStack> tabVisibility =
                Commands.literal("tabvisibility")
                .then(Commands.argument("visible", BoolArgumentType.bool())
                        .executes(context -> {
                            boolean visible = BoolArgumentType.getBool(context, "visible");
                            boolean visibility = ClientPronounData.getTabVisibility();

                            if (visibility == visible){
                                context.getSource().sendFailure(Component.translatable("commands.pronoun_tags.visibility.failed"));
                                return 0;
                            }

                            ClientPronounData.setTabVisibility(visible);

                            String message
                                    = visible ? "commands.pronoun_tags.tabvisibility.enabled"
                                    : "commands.pronoun_tags.tabvisibility.disabled";

                            context.getSource().sendSuccess(
                                    () -> Component.translatable(message).withStyle(ChatFormatting.GRAY),
                                    true
                            );

                            return 1;
                        }));

        pronounsCommand.then(tabVisibility);
        dispatcher.register(pronounsCommand);
    }
}
