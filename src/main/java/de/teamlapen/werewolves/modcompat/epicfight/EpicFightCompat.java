package de.teamlapen.werewolves.modcompat.epicfight;

import de.teamlapen.werewolves.client.render.WerewolfPlayerRenderer;
import de.teamlapen.werewolves.client.render.player.WerewolfPlayerBeastRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import yesman.epicfight.client.events.engine.RenderEngine;
import yesman.epicfight.client.gui.EntityUI;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.config.ClientConfig;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.gamerule.EpicFightGameRules;

/** Only ever referenced when Epic Fight is loaded. */
public class EpicFightCompat {

    private static final Logger LOGGER = LogManager.getLogger();
    /** Y offset EF applies to the player model drawn in the inventory screen. */
    private static final double GUI_Y_OFFSET = 0.1D;

    private static PatchedBeastRenderer renderer;
    private static boolean disabled;

    public static void register() {
        // HIGH: EF's own RenderLivingEvent.Pre listener runs at normal priority and does not receive cancelled events,
        // so cancelling first keeps its PPlayerRenderer (which casts to PlayerRenderer) away from the werewolf renderers.
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, EpicFightCompat::onRenderLiving);
    }

    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        if (renderer != null) {
            renderer.close();
        }
        renderer = new PatchedBeastRenderer(event.getContext());
        disabled = false;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void onRenderLiving(RenderLivingEvent.Pre event) {
        if (renderer == null || !(event.getRenderer() instanceof WerewolfPlayerRenderer<?, ?> werewolfRenderer) || !(event.getEntity() instanceof AbstractClientPlayer player)) {
            return;
        }
        AbstractClientPlayerPatch<AbstractClientPlayer> patch = EpicFightCapabilities.getEntityPatch(player, AbstractClientPlayerPatch.class);
        if (patch == null || !patch.overrideRender()) {
            return;
        }
        boolean beast = false;
        if (!disabled && werewolfRenderer instanceof WerewolfPlayerBeastRenderer) {
            try {
                renderer.bake(patch.getArmature());
                beast = true;
            } catch (RuntimeException e) {
                LOGGER.error("Could not bake the werewolf beast model for Epic Fight, falling back to Epic Fight's human model", e);
                disabled = true;
            }
        }
        // Every other werewolf form (and a failed bake) gets EF's normal player model, since EF's own player renderer cannot handle ours.
        Runnable draw = beast
                ? () -> renderer.render(player, patch, (WerewolfPlayerBeastRenderer) werewolfRenderer, event.getMultiBufferSource(), event.getPoseStack(), event.getPackedLight(), event.getPartialTick())
                : () -> RenderEngine.getInstance().renderEntityArmatureModel(player, patch, Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player), event.getMultiBufferSource(), event.getPoseStack(), event.getPackedLight(), event.getPartialTick());

        // Same special case as EF's RenderEngine for the player model drawn in the inventory (partial tick is 0 or 1 there).
        if ((event.getPartialTick() == 0F || event.getPartialTick() == 1F) && (Object) patch instanceof LocalPlayerPatch localPatch) {
            float originalYRot = localPatch.getModelYRot();
            localPatch.setModelYRotInGui(player.getYRot());
            event.getPoseStack().translate(0, GUI_Y_OFFSET, 0);
            boolean computeShader = ClientConfig.activateComputeShader;
            ClientConfig.activateComputeShader = false;
            draw.run();
            ClientConfig.activateComputeShader = computeShader;
            localPatch.disableModelYRotInGui(originalYRot);
        } else {
            draw.run();
            drawEntityUi(player, patch, event);
        }
        event.setCanceled(true);
    }

    /** EF's health bar / target indicator, which its own listener draws after the model and we would otherwise skip by cancelling. */
    private static void drawEntityUi(AbstractClientPlayer player, AbstractClientPlayerPatch<AbstractClientPlayer> patch, RenderLivingEvent.Pre<?, ?> event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || EpicFightGameRules.DISABLE_ENTITY_UI.getRuleValue(player.level())) {
            return;
        }
        EpicFightCapabilities.getUnparameterizedEntityPatch(minecraft.player, LocalPlayerPatch.class).ifPresent(localPatch -> {
            for (EntityUI ui : EntityUI.ENTITY_UI_LIST) {
                if (ui.shouldDraw(player, patch, localPatch, event.getPartialTick())) {
                    ui.draw(player, patch, localPatch, event.getPoseStack(), event.getMultiBufferSource(), event.getPartialTick());
                }
            }
        });
    }
}
