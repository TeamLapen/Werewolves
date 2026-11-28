package de.teamlapen.werewolves.client.renderer.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.client.renderer.entities.layer.WerewolfFaceOverlayLayer;
import de.teamlapen.werewolves.common.world.entities.minion.WerewolfMinionEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Holder;

public class WerewolfMinionRenderer extends BaseWerewolfRenderer<WerewolfMinionEntity> {

    public WerewolfMinionRenderer(EntityRendererProvider.Context context) {
        super(context, 0.3f);
    }

    @Override
    protected void scale(WerewolfRenderState state, PoseStack matrixStack) {
        float s = state.scale;
        matrixStack.scale(s, s, s);
    }

    public int getSkinTextureCount(Holder<WerewolfForm> form) {
        var skin = this.getWrapper(form).skin();
        return skin != null ? skin.getSkinCount() : 0;
    }

    public int getEyeTextureCount(Holder<WerewolfForm> form) {
        return this.getWrapper(form).layers().stream().filter(WerewolfFaceOverlayLayer.class::isInstance).map(WerewolfFaceOverlayLayer.class::cast).findFirst().map(layer -> layer.getEyes().getSkinCount()).orElse(0);
    }
}
