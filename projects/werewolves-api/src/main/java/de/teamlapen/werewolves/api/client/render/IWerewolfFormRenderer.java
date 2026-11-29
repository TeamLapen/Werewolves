package de.teamlapen.werewolves.api.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.api.entities.werewolf.IWerewolfDataholder;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearance;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearances;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

/**
 * Renders a werewolf in a {@link WerewolfForm}. Used for werewolf players and werewolf entities like minions.
 * <p>
 * Renderers are registered per form in {@link de.teamlapen.werewolves.api.event.RegisterWerewolfFormRenderersEvent}.
 * <p>
 * A renderer either replaces the model of the entity ({@link #replacesModel()}) and is submitted with {@link #submitForm},
 * or it is an overlay that is drawn on top of the player model with {@link #submitOverlay}, like the ears and claws of the human form.
 * Overlay renderers are only used for players.
 *
 * @param <S> the render state used by this renderer
 */
public interface IWerewolfFormRenderer<S extends LivingEntityRenderState> {

    /**
     * Creates and fills a new render state. Called during render state extraction
     *
     * @param entity   the rendered entity
     * @param werewolf the werewolf data of the entity, which provides the appearance values
     * @param form     the form to render. May differ from the current form of the werewolf, e.g. in the appearance screen
     */
    S extractFormRenderState(LivingEntity entity, IWerewolfDataholder werewolf, Holder<WerewolfForm> form, float partialTick);

    /**
     * Submits the entity in this form for rendering. Only called for renderers that {@link #replacesModel() replace the model}
     */
    void submitForm(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera);

    /**
     * @return whether this renderer replaces the model of the entity. If {@code false} the player is rendered as usual and {@link #submitOverlay} is called from a layer of the player renderer
     */
    default boolean replacesModel() {
        return true;
    }

    /**
     * Submits the overlay on top of the player model. Only called for renderers that do not {@link #replacesModel() replace the model}
     *
     * @param playerState the render state of the player model the overlay is drawn on
     */
    default void submitOverlay(S state, AvatarRenderState playerState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords) {
    }

    /**
     * Renders the first person arm of the player in this form
     *
     * @return whether the arm was rendered and the vanilla arm rendering should be skipped
     */
    default boolean renderHand(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AbstractClientPlayer player, HumanoidArm arm) {
        return false;
    }

    /**
     * @return the skin asset used by this renderer. Defines the skins that can be selected for the form
     */
    WerewolfSkinAsset getSkinAsset();

    /**
     * @return the number of variants this renderer can display for the given choice option, e.g. the number of skins for {@link WerewolfAppearances#SKIN}.
     * Return 0 for options that are not supported by this renderer, they are then not shown in the appearance screens.
     */
    default int getChoiceCount(WerewolfAppearance.Choice choice) {
        return choice == WerewolfAppearances.SKIN ? getSkinAsset().getSkinCount() : 0;
    }

    @FunctionalInterface
    interface Factory {
        IWerewolfFormRenderer<?> create(EntityRendererProvider.Context context);
    }
}
