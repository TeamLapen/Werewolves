package de.teamlapen.werewolves.client.renderer.form;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.api.client.render.IWerewolfFormRenderer;
import de.teamlapen.werewolves.api.client.render.WerewolfSkinAsset;
import de.teamlapen.werewolves.api.entities.werewolf.IWerewolfDataholder;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearances;
import de.teamlapen.werewolves.client.core.ModModelRender;
import de.teamlapen.werewolves.client.model.WerewolfEarsModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelType;

/**
 * Renders the human form: werewolf ears and claws on top of the player model
 */
public class HumanFormRenderer implements IWerewolfFormRenderer<HumanFormRenderer.State> {

    private final WerewolfSkinAsset skin;
    private final WerewolfEarsModel<AvatarRenderState> model;
    private final WerewolfEarsModel<AvatarRenderState> slimModel;

    public HumanFormRenderer(EntityRendererProvider.Context context, WerewolfSkinAsset skin) {
        this.skin = skin;
        this.model = new WerewolfEarsModel<>(context.bakeLayer(ModModelRender.EARS_CLAWS));
        this.slimModel = new WerewolfEarsModel<>(context.bakeLayer(ModModelRender.EARS_CLAWS_SLIM));
    }

    @Override
    public State extractFormRenderState(LivingEntity entity, IWerewolfDataholder werewolf, Holder<WerewolfForm> form, float partialTick) {
        State state = new State();
        state.texture = this.skin.getTexture(werewolf.getAppearance(form, WerewolfAppearances.SKIN));
        return state;
    }

    @Override
    public boolean replacesModel() {
        return false;
    }

    @Override
    public void submitForm(State state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
    }

    @Override
    public void submitOverlay(State state, AvatarRenderState playerState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords) {
        if (playerState.isInvisible || this.skin.getSkinCount() == 0) return;
        WerewolfEarsModel<AvatarRenderState> model = playerState.skin.model() == PlayerModelType.SLIM ? this.slimModel : this.model;
        submitNodeCollector.order(1).submitModel(model, playerState, poseStack, RenderTypes.entityCutout(state.texture), lightCoords, LivingEntityRenderer.getOverlayCoords(playerState, 0.0F), -1, null, playerState.outlineColor, null);
    }

    @Override
    public WerewolfSkinAsset getSkinAsset() {
        return this.skin;
    }

    public static class State extends LivingEntityRenderState {
        public Identifier texture = MissingTextureAtlasSprite.getLocation();
    }
}
