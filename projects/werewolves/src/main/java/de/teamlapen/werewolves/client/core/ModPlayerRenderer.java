package de.teamlapen.werewolves.client.core;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.api.client.render.IWerewolfFormRenderer;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForms;
import de.teamlapen.werewolves.api.event.RegisterWerewolfFormRenderersEvent;
import de.teamlapen.werewolves.client.renderer.entities.player.WerewolfPlayerBeastRenderer;
import de.teamlapen.werewolves.client.renderer.entities.player.WerewolfPlayerSurvivalistRenderer;
import de.teamlapen.werewolves.client.renderer.state.WerewolfFormRenderData;
import de.teamlapen.werewolves.client.renderer.state.WerewolvesRenderStates;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.fml.ModLoader;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Handles rendering of players in werewolf forms that have a {@link IWerewolfFormRenderer} registered.
 * <p>
 * Renderers are collected through {@link RegisterWerewolfFormRenderersEvent}, which allows other mods to add renderers for their forms or replace the default ones.
 */
public class ModPlayerRenderer {

    private final Map<ResourceKey<WerewolfForm>, IWerewolfFormRenderer<?>> renderers = new HashMap<>();

    public ModPlayerRenderer(EntityRendererProvider.Context context) {
        Map<ResourceKey<WerewolfForm>, IWerewolfFormRenderer.Factory> factories = new HashMap<>();
        factories.put(WerewolfForms.BEAST.getKey(), WerewolfPlayerBeastRenderer::new);
        factories.put(WerewolfForms.SURVIVALIST.getKey(), WerewolfPlayerSurvivalistRenderer::new);
        ModLoader.postEvent(new RegisterWerewolfFormRenderersEvent(factories, context));
        factories.forEach((form, factory) -> this.renderers.put(form, factory.create(context)));
    }

    @Nullable
    public IWerewolfFormRenderer<?> getRenderer(Holder<WerewolfForm> form) {
        ResourceKey<WerewolfForm> key = form.getKey();
        return key != null ? this.renderers.get(key) : null;
    }

    /**
     * Extract the render state for the given player and form
     *
     * @return the extracted data or null if the form has no renderer
     */
    @Nullable
    public WerewolfFormRenderData<?> extract(AbstractClientPlayer player, Holder<WerewolfForm> form, float partialTicks) {
        IWerewolfFormRenderer<?> renderer = getRenderer(form);
        return renderer != null ? WerewolfFormRenderData.extract(renderer, player, partialTicks) : null;
    }

    /**
     * Submits the werewolf model for the extracted data
     */
    public void submit(WerewolfFormRenderData<?> data, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        data.submit(poseStack, submitNodeCollector, Minecraft.getInstance().gameRenderer.getGameRenderState().levelRenderState.cameraRenderState);
    }

    /**
     * @return whether the werewolf arm was rendered and the player arm rendering should be skipped
     */
    public boolean renderArm(AbstractClientPlayer player, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, HumanoidArm arm) {
        IWerewolfFormRenderer<?> renderer = getRenderer(WerewolvesRenderStates.getRenderForm(player));
        return renderer != null && renderer.renderHand(poseStack, submitNodeCollector, lightCoords, player, arm);
    }
}
