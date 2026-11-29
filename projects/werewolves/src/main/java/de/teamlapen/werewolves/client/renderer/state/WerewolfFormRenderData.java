package de.teamlapen.werewolves.client.renderer.state;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.api.client.render.IWerewolfFormRenderer;
import de.teamlapen.werewolves.api.entities.werewolf.IWerewolfDataholder;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;

/**
 * Extracted render state of a werewolf in a form together with the renderer that extracted it
 */
public record WerewolfFormRenderData<S extends LivingEntityRenderState>(IWerewolfFormRenderer<S> renderer, S state) {

    public static <S extends LivingEntityRenderState> WerewolfFormRenderData<S> extract(IWerewolfFormRenderer<S> renderer, LivingEntity entity, IWerewolfDataholder werewolf, Holder<WerewolfForm> form, float partialTick) {
        return new WerewolfFormRenderData<>(renderer, renderer.extractFormRenderState(entity, werewolf, form, partialTick));
    }

    public boolean replacesModel() {
        return this.renderer.replacesModel();
    }

    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        this.renderer.submitForm(this.state, poseStack, submitNodeCollector, camera);
    }

    public void submitOverlay(AvatarRenderState playerState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords) {
        this.renderer.submitOverlay(this.state, playerState, poseStack, submitNodeCollector, lightCoords);
    }
}
