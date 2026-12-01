package de.teamlapen.werewolves.client.renderer.form;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.teamlapen.werewolves.api.client.render.WerewolfSkinAsset;
import de.teamlapen.werewolves.client.core.ModModelRender;
import de.teamlapen.werewolves.client.model.Werewolf4LModel;
import de.teamlapen.werewolves.client.renderer.entities.WerewolfRenderState;
import de.teamlapen.werewolves.client.renderer.entities.layer.WerewolfItemInMouthLayer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Renders the four-legged beast form, e.g. of the werewolf alpha
 */
public class Beast4LFormRenderer extends WerewolfFormRenderer {

    /**
     * The model is rendered bigger. The size of the form ({@link de.teamlapen.werewolves.api.entities.werewolf.WerewolfSize#BEAST_4L}) matches this scale
     */
    private static final float SCALE = 1.2F;

    public Beast4LFormRenderer(EntityRendererProvider.Context context, WerewolfSkinAsset skin, WerewolfSkinAsset eyes) {
        super(context, new Werewolf4LModel(context.bakeLayer(ModModelRender.WEREWOLF_4L)), 1F, skin);
        this.addFaceOverlay(eyes);
        this.addLayer(new WerewolfItemInMouthLayer(this));
    }

    @Override
    public boolean renderHand(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AbstractClientPlayer player, HumanoidArm arm) {
        // the four-legged form has no hands in first person, but the player arm should not be rendered either
        return true;
    }

    @Override
    protected void scale(WerewolfRenderState state, PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    protected void setupSwimRotations(WerewolfRenderState state, PoseStack poseStack) {
        float f3 = state.isInWater ? -10.0F - state.xRot : -10.0F;
        float f4 = Mth.lerp(state.swimAmount, 0.0F, f3);
        poseStack.mulPose(Axis.XP.rotationDegrees(f4));
    }
}
