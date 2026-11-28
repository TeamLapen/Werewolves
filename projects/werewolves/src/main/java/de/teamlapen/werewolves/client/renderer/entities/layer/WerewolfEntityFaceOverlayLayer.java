package de.teamlapen.werewolves.client.renderer.entities.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.api.client.render.WerewolfSkinAsset;
import de.teamlapen.werewolves.client.model.WerewolfBaseModel;
import de.teamlapen.werewolves.client.renderer.entities.WerewolfRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.jetbrains.annotations.NotNull;

/**
 * Renders the (always glowing) eyes of werewolf entities
 */
public class WerewolfEntityFaceOverlayLayer extends RenderLayer<WerewolfRenderState, WerewolfBaseModel> {

    private final WerewolfSkinAsset eyes;

    public WerewolfEntityFaceOverlayLayer(RenderLayerParent<WerewolfRenderState, WerewolfBaseModel> entityRendererIn, WerewolfSkinAsset eyes) {
        super(entityRendererIn);
        this.eyes = eyes;
    }

    @Override
    public void submit(@NotNull PoseStack poseStack, @NotNull SubmitNodeCollector submitNodeCollector, int lightCoords, @NotNull WerewolfRenderState state, float yRot, float xRot) {
        if (state.isInvisible || this.eyes.getSkinCount() == 0) return;
        submitNodeCollector.order(1).submitModel(this.getParentModel(), state, poseStack, RenderTypes.eyes(this.eyes.getTexture(state.eyeType)), lightCoords, LivingEntityRenderer.getOverlayCoords(state, 0), -1, null, state.outlineColor, null);
    }
}
