package de.teamlapen.werewolves.client.renderer.state;

import de.teamlapen.werewolves.api.WIdentifier;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.client.WerewolvesModClient;
import de.teamlapen.werewolves.client.core.ModFormRenderers;
import de.teamlapen.werewolves.client.gui.WerewolfPlayerAppearanceScreen;
import de.teamlapen.werewolves.common.world.entities.player.werewolf.WerewolfPlayer;
import de.teamlapen.werewolves.util.Helper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.Holder;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;


/**
 * Additional render data attached to vanilla render states
 */
public class WerewolvesRenderStates {

    /**
     * Extracted form render data of a werewolf player. If the form renderer replaces the model, the player is rendered as werewolf instead,
     * otherwise the form renderer is drawn as overlay on the player model.
     */
    public static final ContextKey<WerewolfFormRenderData<?>> WEREWOLF_PLAYER = create("werewolf_player");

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
        if (Minecraft.getInstance().screen instanceof WerewolfPlayerAppearanceScreen screen && screen.isRenderForm() && screen.getActiveForm() != null) {
            return screen.getActiveForm();
        }
        return WerewolfPlayer.get(player).getForm();
    }

    private static void extractWerewolfPlayer(Avatar avatar, AvatarRenderState state) {
        state.setRenderData(WEREWOLF_PLAYER, null);
        if (!(avatar instanceof AbstractClientPlayer player) || !Helper.isWerewolf(player)) return;
        ModFormRenderers renderers = WerewolvesModClient.services().formRenderers();
        if (renderers != null) {
            state.setRenderData(WEREWOLF_PLAYER, renderers.extract(player, WerewolfPlayer.get(player), getRenderForm(player), state.partialTick));
        }
    }
}
