package de.teamlapen.werewolves.client.renderer.entities.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.client.renderer.state.WerewolfFormRenderData;
import de.teamlapen.werewolves.client.renderer.state.WerewolvesRenderStates;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.jetbrains.annotations.NotNull;

/**
 * Draws form renderers that do not replace the player model on top of the player, e.g. the ears and claws of the human form
 */
public class WerewolfFormOverlayLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    public WerewolfFormOverlayLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(@NotNull PoseStack poseStack, @NotNull SubmitNodeCollector submitNodeCollector, int lightCoords, @NotNull AvatarRenderState state, float yRot, float xRot) {
        WerewolfFormRenderData<?> data = state.getRenderData(WerewolvesRenderStates.WEREWOLF_PLAYER);
        if (data != null && !data.replacesModel()) {
            data.submitOverlay(state, poseStack, submitNodeCollector, lightCoords);
        }
    }
}
