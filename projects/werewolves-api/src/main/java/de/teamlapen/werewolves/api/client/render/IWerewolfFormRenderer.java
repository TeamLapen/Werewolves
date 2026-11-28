package de.teamlapen.werewolves.api.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearance;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearances;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Renders a player in a werewolf form instead of the default player model.
 * <p>
 * Renderers are registered per form in {@link de.teamlapen.werewolves.api.event.RegisterWerewolfFormRenderersEvent}
 *
 * @param <S> the render state used by this renderer
 */
public interface IWerewolfFormRenderer<S extends LivingEntityRenderState> {

    /**
     * Creates and fills a new render state for the given player. Called during render state extraction
     */
    S extractFormRenderState(AbstractClientPlayer player, float partialTick);

    /**
     * Submits the player in this form for rendering. The player model is not rendered afterward.
     */
    void submitForm(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera);

    /**
     * Renders the first person arm of the player in this form
     *
     * @return whether the arm was rendered and the vanilla arm rendering should be skipped
     */
    boolean renderHand(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AbstractClientPlayer player, HumanoidArm arm);

    /**
     * @return the skin asset used by this renderer. Defines the skins that can be selected for the form
     */
    WerewolfSkinAsset getSkinAsset();

    /**
     * @return the number of variants this renderer can display for the given choice option, e.g. the number of skins for {@link WerewolfAppearances#SKIN}.
     * Return 0 for options that are not supported by this renderer, they are then not shown in the appearance screen.
     */
    default int getChoiceCount(WerewolfAppearance.Choice choice) {
        return choice == WerewolfAppearances.SKIN ? getSkinAsset().getSkinCount() : 0;
    }

    @FunctionalInterface
    interface Factory {
        IWerewolfFormRenderer<?> create(EntityRendererProvider.Context context);
    }
}
