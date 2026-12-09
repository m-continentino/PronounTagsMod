package com.haiko.pronoun_tags;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = PronounTags.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PronounCommands {
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        LiteralArgumentBuilder<CommandSourceStack> pronounsCommand = Commands.literal(
                "pronouns").then
                (Commands.literal("set").then(Commands.argument
                        ("pronoun1", StringArgumentType.word()).executes
                        (context ->
                                {
                                    String pronoun1 = StringArgumentType.getString(context, "pronoun1");
                                    String canonicalPronoun = PronounLibrary.getCanonicalPronoun(pronoun1);

                                    if (canonicalPronoun == null) {
                                        context.getSource().sendFailure(Component.translatable("commands.pronoun_tags.invalid", pronoun1));
                                        return 0;
                                    }

                                    PlayerPronouns.setPronouns(
                                            context.getSource().getServer(),
                                            context.getSource().getPlayerOrException().getUUID(),
                                            canonicalPronoun,
                                            null
                                    );

                                    ServerPlayer player = context.getSource().getPlayerOrException();

                                    PronounNetwork.CHANNEL.send(
                                            PacketDistributor.ALL.noArg(),
                                            new SyncPronounsPacket(
                                                    player.getUUID(),
                                                    canonicalPronoun,
                                                    null,
                                                    false
                                            )
                                    );

                                    Component display = PronounLibrary.getDisplayPronouns(
                                            canonicalPronoun, null
                                    );

                                    context.getSource().sendSuccess(
                                            () -> Component.translatable("commands.pronoun_tags.set.single", display).withStyle(ChatFormatting.GREEN),
                                            false
                                    );
                                    return 1;
                                }
                        ).then(Commands.argument("pronoun2", StringArgumentType.word()
                ).executes(context -> {
                    String pronoun1 = StringArgumentType.getString(context, "pronoun1");
                    String pronoun2 = StringArgumentType.getString(context, "pronoun2");

                    String canonicalPronoun1 =
                            PronounLibrary.getCanonicalPronoun(pronoun1);
                    String canonicalPronoun2 =
                            PronounLibrary.getCanonicalPronoun(pronoun2);

                    if (canonicalPronoun1 == null && canonicalPronoun2 == null) {
                        context.getSource().sendFailure(
                                Component.translatable(
                                        "commands.pronoun_tags.invalid2", pronoun1 + ", " + pronoun2
                                )
                        );
                        return 0;
                    } else if (canonicalPronoun1 == null) {
                        context.getSource().sendFailure(
                                Component.translatable(
                                        "commands.pronoun_tags.invalid", pronoun1
                                )
                        );
                        return 0;
                    }else if (canonicalPronoun2 == null) {
                        context.getSource().sendFailure(
                                Component.translatable(
                                        "commands.pronoun_tags.invalid", pronoun2
                                )
                        );
                        return 0;
                    }

                    PlayerPronouns.setPronouns(
                            context.getSource().getServer(),
                            context.getSource().getPlayerOrException().getUUID(),
                            canonicalPronoun1,
                            canonicalPronoun2
                    );

                    ServerPlayer player = context.getSource().getPlayerOrException();

                    PronounNetwork.CHANNEL.send(
                            PacketDistributor.ALL.noArg(),
                            new SyncPronounsPacket(
                                    player.getUUID(),
                                    canonicalPronoun1,
                                    canonicalPronoun2,
                                    false
                            )
                    );

                    Component display = PronounLibrary.getDisplayPronouns(
                            canonicalPronoun1, canonicalPronoun2
                    );

                    context.getSource().sendSuccess(
                            () -> Component.translatable("commands.pronoun_tags.set.multiple", display).withStyle(ChatFormatting.GREEN),
                            false
                    );

                    return 1;
                }))));

        LiteralArgumentBuilder<CommandSourceStack> getCommand =
                Commands.literal("get")
                        .executes(
                                context ->
                                {String[] pronouns = PlayerPronouns.getPronouns(
                                        context.getSource().getServer(),
                                        context.getSource().getPlayerOrException().getUUID()
                                );
                                if (pronouns == null) {
                                context.getSource().sendFailure(Component.literal("You haven't set your pronouns yet."));
                                return 0;
                                }

                                Component display = PronounLibrary.getDisplayPronouns(
                                            pronouns[0], pronouns[1]
                                );

                                context.getSource().sendSuccess(
                                            () -> Component.translatable(
                                                    "commands.pronoun_tags.get.result",
                                                    display
                                            ).withStyle(ChatFormatting.GREEN),
                                            false);
                                return 1;
                                });

        LiteralArgumentBuilder<CommandSourceStack> clearCommand =
                Commands.literal("clear").executes(context -> {
                    UUID playerId = context.getSource().getPlayerOrException().getUUID();
                    boolean cleared = PlayerPronouns.clearPronouns(
                            context.getSource().getServer(),
                            context.getSource().getPlayerOrException().getUUID()
                    );

                    if (cleared) {
                        ServerPlayer player = context.getSource().getPlayerOrException();

                        PronounNetwork.CHANNEL.send(
                                PacketDistributor.ALL.noArg(),
                                new SyncPronounsPacket(
                                        player.getUUID(),
                                        null,
                                        null,
                                        true
                                )
                        );
                    }

                    if (!cleared) {
                        context.getSource().sendFailure(Component.translatable(
                                "commands.pronoun_tags.clear.none"
                        ));
                    return 0;
                    }

                    context.getSource().sendSuccess(() -> Component.translatable("commands.pronoun_tags.clear.success").withStyle(ChatFormatting.GREEN),
                            false);
                    return 1;
                });

        LiteralArgumentBuilder<CommandSourceStack> visibilityCommand =
                Commands.literal("visibility")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("visible", com.mojang.brigadier.arguments.BoolArgumentType.bool())
                                .executes(context -> {
                                    boolean visible = com.mojang.brigadier.arguments.BoolArgumentType.getBool(
                                            context, "visible"
                                    );
                                    boolean visibility = PlayerPronouns.getVisibility(context.getSource().getServer());

                                    if (visibility == visible) {
                                        context.getSource().sendFailure(Component.translatable("commands.pronoun_tags.visibility.failed"));
                                        return 0;
                                    }

                                    PlayerPronouns.setVisibility(
                                            context.getSource().getServer(),
                                            visible
                                    );

                                    PronounNetwork.CHANNEL.send(
                                            PacketDistributor.ALL.noArg(),
                                            new SyncVisibilityPacket(visible)
                                    );

                                    String messageKey = visible
                                            ? "commands.pronoun_tags.visibility.enabled"
                                            : "commands.pronoun_tags.visibility.disabled";

                                    context.getSource().sendSuccess(
                                            () -> Component.translatable(messageKey)
                                                    .withStyle(ChatFormatting.GRAY),
                                            true
                                    );

                                    return 1;
                                }));

        pronounsCommand.then(visibilityCommand);
        pronounsCommand.then(getCommand);
        pronounsCommand.then(clearCommand);
        dispatcher.register(pronounsCommand);
    }
}