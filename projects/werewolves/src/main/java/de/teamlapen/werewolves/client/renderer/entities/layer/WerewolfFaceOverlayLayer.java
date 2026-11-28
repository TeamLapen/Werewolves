package de.teamlapen.werewolves.client.renderer.entities.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.api.client.render.WerewolfSkinAsset;
import de.teamlapen.werewolves.client.model.WerewolfBaseModel;
import de.teamlapen.werewolves.client.renderer.entities.WerewolfRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Renders the configurable eyes of werewolf players and minions. The eye type and glowing state are extracted for the rendered form into the {@link WerewolfRenderState}.
 * <p>
 * The eye textures have to match the model, so the layer is added by the renderers whose model fits the given eye asset.
 */
public class WerewolfFaceOverlayLayer extends RenderLayer<WerewolfRenderState, WerewolfBaseModel> {

    private final WerewolfSkinAsset eyes;

    public WerewolfFaceOverlayLayer(RenderLayerParent<WerewolfRenderState, WerewolfBaseModel> renderer, WerewolfSkinAsset eyes) {
        super(renderer);
        this.eyes = eyes;
    }

    public WerewolfSkinAsset getEyes() {
        return this.eyes;
    }

    @Override
    public void submit(@NotNull PoseStack poseStack, @NotNull SubmitNodeCollector submitNodeCollector, int lightCoords, @NotNull WerewolfRenderState state, float yRot, float xRot) {
        if (state.isInvisible || this.eyes.getSkinCount() == 0) return;
        Identifier texture = this.eyes.getTexture(state.eyeType);
        submitNodeCollector.order(1).submitModel(this.getParentModel(), state, poseStack, state.glowingEyes ? RenderTypes.eyes(texture) : RenderTypes.entityCutout(texture), lightCoords, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor, null);
    }
}
