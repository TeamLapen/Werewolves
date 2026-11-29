package de.teamlapen.werewolves.client.core;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.api.client.render.IWerewolfFormRenderer;
import de.teamlapen.werewolves.api.entities.werewolf.IWerewolfDataholder;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForms;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearance;
import de.teamlapen.werewolves.api.event.RegisterWerewolfFormRenderersEvent;
import de.teamlapen.werewolves.client.renderer.form.Beast4LFormRenderer;
import de.teamlapen.werewolves.client.renderer.form.BeastFormRenderer;
import de.teamlapen.werewolves.client.renderer.form.HumanFormRenderer;
import de.teamlapen.werewolves.client.renderer.form.SurvivalistFormRenderer;
import de.teamlapen.werewolves.client.renderer.state.WerewolfFormRenderData;
import de.teamlapen.werewolves.client.renderer.state.WerewolvesRenderStates;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.ModLoader;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Holds the {@link IWerewolfFormRenderer}s of all forms, which render werewolf players and werewolf entities.
 * <p>
 * Renderers are collected through {@link RegisterWerewolfFormRenderersEvent}, which allows other mods to add renderers for their forms or replace the default ones.
 */
public class ModFormRenderers {

    private final Map<ResourceKey<WerewolfForm>, IWerewolfFormRenderer<?>> renderers = new HashMap<>();

    public ModFormRenderers(EntityRendererProvider.Context context) {
        Map<ResourceKey<WerewolfForm>, IWerewolfFormRenderer.Factory> factories = new HashMap<>();
        factories.put(WerewolfForms.HUMAN.getKey(), ctx -> new HumanFormRenderer(ctx, ModSkinAssets.HUMAN));
        factories.put(WerewolfForms.BEAST.getKey(), ctx -> new BeastFormRenderer(ctx, ModSkinAssets.BEAST, ModSkinAssets.EYES));
        factories.put(WerewolfForms.BEAST4L.getKey(), ctx -> new Beast4LFormRenderer(ctx, ModSkinAssets.BEAST, ModSkinAssets.EYES));
        factories.put(WerewolfForms.SURVIVALIST.getKey(), ctx -> new SurvivalistFormRenderer(ctx, ModSkinAssets.SURVIVALIST, ModSkinAssets.EYES));
        ModLoader.postEvent(new RegisterWerewolfFormRenderersEvent(factories, context, ModSkinAssets::get));
        factories.forEach((form, factory) -> this.renderers.put(form, factory.create(context)));
    }

    @Nullable
    public IWerewolfFormRenderer<?> getRenderer(Holder<WerewolfForm> form) {
        ResourceKey<WerewolfForm> key = form.getKey();
        return key != null ? this.renderers.get(key) : null;
    }

    /**
     * @return the number of variants that can be displayed for the choice option in the given form, or 0 if the form has no renderer
     */
    public int getChoiceCount(Holder<WerewolfForm> form, WerewolfAppearance.Choice choice) {
        IWerewolfFormRenderer<?> renderer = getRenderer(form);
        return renderer != null ? renderer.getChoiceCount(choice) : 0;
    }

    /**
     * Extract the render state for the given entity and form
     *
     * @return the extracted data or null if the form has no renderer
     */
    @Nullable
    public WerewolfFormRenderData<?> extract(LivingEntity entity, IWerewolfDataholder werewolf, Holder<WerewolfForm> form, float partialTicks) {
        IWerewolfFormRenderer<?> renderer = getRenderer(form);
        return renderer != null ? WerewolfFormRenderData.extract(renderer, entity, werewolf, form, partialTicks) : null;
    }

    /**
     * @return whether the werewolf arm was rendered and the player arm rendering should be skipped
     */
    public boolean renderArm(AbstractClientPlayer player, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, HumanoidArm arm) {
        IWerewolfFormRenderer<?> renderer = getRenderer(WerewolvesRenderStates.getRenderForm(player));
        return renderer != null && renderer.replacesModel() && renderer.renderHand(poseStack, submitNodeCollector, lightCoords, player, arm);
    }
}
