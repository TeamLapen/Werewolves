package de.teamlapen.werewolves.client.renderer.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.api.client.render.IWerewolfFormRenderer;
import de.teamlapen.werewolves.api.client.render.WerewolfSkinAsset;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearance;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearances;
import de.teamlapen.werewolves.client.model.WerewolfBaseModel;
import de.teamlapen.werewolves.client.renderer.entities.layer.WerewolfFaceOverlayLayer;
import de.teamlapen.werewolves.common.world.entities.player.werewolf.WerewolfPlayer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.Nullable;

/**
 * Renders a player in a non human like werewolf form
 */
public abstract class WerewolfPlayerRenderer extends LivingEntityRenderer<AbstractClientPlayer, WerewolfRenderState, WerewolfBaseModel> implements IWerewolfFormRenderer<WerewolfRenderState> {

    private final Holder<WerewolfForm> form;
    private final WerewolfSkinAsset skin;
    @Nullable
    private WerewolfSkinAsset eyes;

    public WerewolfPlayerRenderer(EntityRendererProvider.Context context, WerewolfBaseModel model, float shadowRadius, Holder<WerewolfForm> form, WerewolfSkinAsset skin) {
        super(context, model, shadowRadius);
        this.form = form;
        this.skin = skin;
    }

    public Holder<WerewolfForm> getForm() {
        return this.form;
    }

    @Override
    public WerewolfRenderState extractFormRenderState(AbstractClientPlayer player, float partialTick) {
        return createRenderState(player, partialTick);
    }

    @Override
    public void submitForm(WerewolfRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        submit(state, poseStack, submitNodeCollector, camera);
    }

    @Override
    public WerewolfRenderState createRenderState() {
        return new WerewolfRenderState();
    }

    @Override
    public void extractRenderState(AbstractClientPlayer player, WerewolfRenderState state, float partialTicks) {
        super.extractRenderState(player, state, partialTicks);
        WerewolfRenderState.extract(player, WerewolfPlayer.get(player), this.form, state, partialTicks, this.itemModelResolver);
        state.texture = getTexture(state.skinType);
    }

    protected Identifier getTexture(int skinType) {
        return this.skin.getTexture(skinType);
    }

    @Override
    public WerewolfSkinAsset getSkinAsset() {
        return this.skin;
    }

    /**
     * Adds the {@link WerewolfFaceOverlayLayer} with the given eye textures. Only renderers whose model fits the eye textures should add it.
     * Enables the {@link WerewolfAppearances#EYES} option for this renderer.
     */
    protected void addFaceOverlay(WerewolfSkinAsset eyes) {
        this.eyes = eyes;
        this.addLayer(new WerewolfFaceOverlayLayer(this, eyes));
    }

    @Override
    public int getChoiceCount(WerewolfAppearance.Choice choice) {
        if (choice == WerewolfAppearances.SKIN) {
            return this.skin.getSkinCount();
        } else if (choice == WerewolfAppearances.EYES) {
            return this.eyes != null ? this.eyes.getSkinCount() : 0;
        }
        return 0;
    }

    @Override
    public Identifier getTextureLocation(WerewolfRenderState state) {
        return state.texture;
    }

    @Override
    public boolean renderHand(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AbstractClientPlayer player, HumanoidArm arm) {
        ModelPart armPart = arm == HumanoidArm.RIGHT ? this.model.getRightArmModel() : this.model.getLeftArmModel();
        if (armPart == null) return false;
        this.model.resetPose();
        armPart.xRot = 0.0F;
        Identifier texture = getTexture(WerewolfPlayer.get(player).getAppearance(this.form, WerewolfAppearances.SKIN));
        submitNodeCollector.submitModelPart(armPart, poseStack, RenderTypes.entitySolid(texture), lightCoords, OverlayTexture.NO_OVERLAY, null);
        return true;
    }

    @Override
    protected void setupRotations(WerewolfRenderState state, PoseStack poseStack, float bodyRot, float entityScale) {
        super.setupRotations(state, poseStack, bodyRot, entityScale);
        if (!state.isFallFlying && state.swimAmount > 0) {
            setupSwimRotations(state, poseStack);
        }
    }

    protected abstract void setupSwimRotations(WerewolfRenderState state, PoseStack poseStack);

}
