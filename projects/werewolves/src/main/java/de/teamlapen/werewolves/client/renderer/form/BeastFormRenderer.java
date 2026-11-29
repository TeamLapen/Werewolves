package de.teamlapen.werewolves.client.renderer.form;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.teamlapen.werewolves.api.client.render.WerewolfSkinAsset;
import de.teamlapen.werewolves.client.core.ModModelRender;
import de.teamlapen.werewolves.client.model.WerewolfBeastModel;
import de.teamlapen.werewolves.client.renderer.entities.WerewolfRenderState;
import de.teamlapen.werewolves.client.renderer.entities.layer.BeastItemInHandLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.util.Mth;

/**
 * Renders the beast form
 */
public class BeastFormRenderer extends WerewolfFormRenderer {

    public BeastFormRenderer(EntityRendererProvider.Context context, WerewolfSkinAsset skin, WerewolfSkinAsset eyes) {
        super(context, new WerewolfBeastModel(context.bakeLayer(ModModelRender.WEREWOLF_BEAST)), 1F, skin);
        this.addFaceOverlay(eyes);
        this.addLayer(new BeastItemInHandLayer(this));
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
    }

    @Override
    protected void setupSwimRotations(WerewolfRenderState state, PoseStack poseStack) {
        float f3 = state.isInWater ? -70.0F - state.xRot : -70.0F;
        float f4 = Mth.lerp(state.swimAmount, 0.0F, f3);
        poseStack.mulPose(Axis.XP.rotationDegrees(f4));
        if (state.isVisuallySwimming) {
            poseStack.translate(0.0F, -1.0F, 0.3F);
        }
    }
}
