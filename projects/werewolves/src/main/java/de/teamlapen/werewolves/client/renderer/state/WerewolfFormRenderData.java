package de.teamlapen.werewolves.client.renderer.state;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.api.client.render.IWerewolfFormRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

/**
 * Extracted render state of a player in a werewolf form together with the renderer that extracted it
 */
public record WerewolfFormRenderData<S extends LivingEntityRenderState>(IWerewolfFormRenderer<S> renderer, S state) {

    public static <S extends LivingEntityRenderState> WerewolfFormRenderData<S> extract(IWerewolfFormRenderer<S> renderer, AbstractClientPlayer player, float partialTick) {
        return new WerewolfFormRenderData<>(renderer, renderer.extractFormRenderState(player, partialTick));
    }

    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        this.renderer.submitForm(this.state, poseStack, submitNodeCollector, camera);
    }
}
