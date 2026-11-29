package de.teamlapen.werewolves.client.renderer.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.api.entities.werewolf.IWerewolf;
import de.teamlapen.werewolves.client.WerewolvesModClient;
import de.teamlapen.werewolves.client.core.ModFormRenderers;
import de.teamlapen.werewolves.client.renderer.state.WerewolfFormRenderData;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.function.UnaryOperator;

/**
 * Renders werewolf entities with the {@link de.teamlapen.werewolves.api.client.render.IWerewolfFormRenderer form renderer} of their current form.
 * Entities in forms without renderer or with an overlay renderer are not rendered.
 */
public class WerewolfEntityRenderer<T extends LivingEntity & IWerewolf> extends EntityRenderer<T, WerewolfEntityRenderer.State> {

    private final UnaryOperator<Float> scale;

    public WerewolfEntityRenderer(EntityRendererProvider.Context context) {
        this(context, UnaryOperator.identity());
    }

    /**
     * @param scale modifies the scale of the entity, e.g. to render bigger entities
     */
    public WerewolfEntityRenderer(EntityRendererProvider.Context context, UnaryOperator<Float> scale) {
        super(context);
        this.scale = scale;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.form = null;
        ModFormRenderers renderers = WerewolvesModClient.services().formRenderers();
        WerewolfFormRenderData<?> data = renderers != null ? renderers.extract(entity, entity, entity.getForm(), partialTicks) : null;
        if (data != null && data.replacesModel()) {
            float scale = data.state().scale;
            data.state().scale = this.scale.apply(scale);
            state.shadowScale = scale != 0 ? data.state().scale / scale : 1;
            state.form = data;
            copyRotation(data.state(), state);
        }
    }

    @Override
    protected float getShadowRadius(State state) {
        return state.form != null ? state.form.state().shadowRadius * state.shadowScale : 0;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        // the form renderer submits the name tag and leash as well
        if (state.form != null) {
            // the outer state may have been modified, e.g. by the inventory entity preview
            copyRotation(state, state.form.state());
            state.form.submit(poseStack, submitNodeCollector, camera);
        }
    }

    private static void copyRotation(LivingEntityRenderState from, LivingEntityRenderState to) {
        to.bodyRot = from.bodyRot;
        to.yRot = from.yRot;
        to.xRot = from.xRot;
        to.scale = from.scale;
        to.boundingBoxWidth = from.boundingBoxWidth;
        to.boundingBoxHeight = from.boundingBoxHeight;
    }

    /**
     * Mirrors the rotation and scale of the form state, so that code which modifies the state of living entities (like the inventory entity preview) also affects the form
     */
    public static class State extends LivingEntityRenderState {
        @Nullable
        public WerewolfFormRenderData<?> form;
        public float shadowScale = 1;
    }
}
