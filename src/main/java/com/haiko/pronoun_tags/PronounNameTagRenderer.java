
package com.haiko.pronoun_tags;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = PronounTags.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public class PronounNameTagRenderer {

    @SubscribeEvent
    public static void onRenderNameTag(RenderNameTagEvent event) {
        Player player = event.getEntity() instanceof Player p ? p : null;

        if (player == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.options.hideGui) {
            return;
        }

        if (player.isInvisible()) {
            return;
        }

        if (minecraft.screen != null
                && minecraft.player != null
                && player.getUUID().equals(minecraft.player.getUUID())) {
            return;
        }

        if (minecraft.player != null && minecraft.level != null) {
            Vec3 cameraPos = minecraft.gameRenderer.getMainCamera().getPosition();

            Vec3 playerPos = new Vec3(
                    player.getX(),
                    player.getEyeY(),
                    player.getZ()
            );

            BlockHitResult hit = minecraft.level.clip(new ClipContext(
                    cameraPos,
                    playerPos,
                    ClipContext.Block.VISUAL,
                    ClipContext.Fluid.NONE,
                    player
            ));

            if (hit.getType() == HitResult.Type.BLOCK
                    && minecraft.level.getBlockState(hit.getBlockPos()).canOcclude()) {
                return;
            }
        }

        if (minecraft.player != null
                && player.getUUID().equals(minecraft.player.getUUID())
                && !minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }

        boolean visible = ClientPronounData.getVisibility();

        if (!visible) {
            return;
        }

        String[] pronouns = ClientPronounData.getPronouns(player.getUUID());

        if (pronouns == null) {
            return;
        }

        // Recupera o componente do nome efetivamente renderizado.
        Component displayName = event.getContent();

        // Procura a primeira cor aplicada ao texto, incluindo estilos herdados.
        TextColor[] nameColor = {null};

        displayName.getVisualOrderText().accept((index, style, codePoint) -> {
            if (nameColor[0] == null && style.getColor() != null) {
                nameColor[0] = style.getColor();
            }

            return true;
        });

        // Cria o texto dos pronomes.
        Component pronounText = PronounLibrary.getDisplayPronouns(
                pronouns[0],
                pronouns[1]
        );

        // Copia a cor do Display Name para os pronomes.
        if (nameColor[0] != null) {
            pronounText = pronounText.copy()
                    .withStyle(style -> style.withColor(nameColor[0]));
        }

        Font font = minecraft.font;

        // Mantém a opacidade original do fundo.
        float backgroundOpacity = minecraft.options.getBackgroundOpacity(0.25F);

        int backgroundColor = (int) (backgroundOpacity * 255.0F) << 24;

        event.getPoseStack().pushPose();

        event.getPoseStack().translate(
                0.0D,
                player.getNameTagOffsetY() - 0.13D,
                0.0D
        );

        event.getPoseStack().mulPose(
                minecraft.getEntityRenderDispatcher().cameraOrientation()
        );

        event.getPoseStack().scale(
                -0.014f,
                -0.014F,
                0.014F
        );

        boolean crouching = player.isCrouching();

        // Primeira camada.
        font.drawInBatch(
                pronounText,
                -font.width(pronounText) / 2.0f,
                9.0f,
                0x20FFFFFF,
                false,
                event.getPoseStack().last().pose(),
                event.getMultiBufferSource(),
                crouching ? Font.DisplayMode.NORMAL : Font.DisplayMode.SEE_THROUGH,
                backgroundColor,
                event.getPackedLight()
        );

        // Segunda camada.
        font.drawInBatch(
                pronounText,
                -font.width(pronounText) / 2.0f,
                9.0f,
                crouching ? 0x25FFFFFF : 0xFFFFFFFF,
                false,
                event.getPoseStack().last().pose(),
                event.getMultiBufferSource(),
                Font.DisplayMode.NORMAL,
                0,
                event.getPackedLight()
        );

        event.getPoseStack().popPose();
    }
}
