package de.teamlapen.werewolves.client.renderer.state;

import de.teamlapen.werewolves.api.WIdentifier;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForms;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearances;
import de.teamlapen.werewolves.client.WerewolvesModClient;
import de.teamlapen.werewolves.client.core.ModSkinAssets;
import de.teamlapen.werewolves.client.gui.WerewolfPlayerAppearanceScreen;
import de.teamlapen.werewolves.common.world.entities.player.werewolf.WerewolfPlayer;
import de.teamlapen.werewolves.util.Helper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;


/**
 * Additional render data attached to vanilla render states
 */
public class WerewolvesRenderStates {

    /**
     * Fully extracted werewolf render state of a transformed (non human like) werewolf player. If present, the player is rendered as werewolf instead.
     */
    public static final ContextKey<WerewolfFormRenderData<?>> WEREWOLF_PLAYER = create("werewolf_player");
    /**
     * Texture for the ears and claws of the human form
     */
    public static final ContextKey<Identifier> HUMAN_FORM_TEXTURE = create("human_form_texture");

    private static <T> ContextKey<T> create(String id) {
        return new ContextKey<>(WIdentifier.mod(id));
    }

    public static void addRenderStateModifier(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState renderState) {
                extractWerewolfPlayer(avatar, renderState);
            }
        });
    }

    /**
     * @return The werewolf form that should be rendered for the given player. Respects the preview of the appearance screen
     */
    public static Holder<WerewolfForm> getRenderForm(AbstractClientPlayer player) {
        if (Minecraft.getInstance().screen instanceof WerewolfPlayerAppearanceScreen screen && screen.isRenderForm()) {
            return screen.getActiveForm();
        }
        return WerewolfPlayer.get(player).getForm();
    }

    private static void extractWerewolfPlayer(Avatar avatar, AvatarRenderState state) {
        state.setRenderData(WEREWOLF_PLAYER, null);
        state.setRenderData(HUMAN_FORM_TEXTURE, null);
        if (!(avatar instanceof AbstractClientPlayer player) || !Helper.isWerewolf(player)) return;
        Holder<WerewolfForm> form = getRenderForm(player);
        if (form.is(WerewolfForms.HUMAN.getKey())) {
            if (ModSkinAssets.HUMAN.getSkinCount() > 0) {
                state.setRenderData(HUMAN_FORM_TEXTURE, ModSkinAssets.HUMAN.getTexture(WerewolfPlayer.get(player).getAppearance(WerewolfForms.HUMAN, WerewolfAppearances.SKIN)));
            }
        } else if (WerewolvesModClient.services().playerRenderer() != null) {
            state.setRenderData(WEREWOLF_PLAYER, WerewolvesModClient.services().playerRenderer().extract(player, form, state.partialTick));
        }
    }
}
