package de.teamlapen.werewolves.mixin.modcompat.epicfight;

import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.entities.player.werewolf.WerewolfPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.api.event.EpicFightEventHooks;

/**
 * Epic Fight's own Werewolves compat disables combat mode and its player renderer in Beast form because it had no model
 * for it. {@code modcompat.epicfight} now provides one, so the same listeners are registered here minus the Beast form.
 * Its hook API cannot undo a cancel, hence replacing the registration instead of adding a listener.
 */
@Pseudo
@Mixin(targets = "yesman.epicfight.compat.werewolves.WerewolvesCompat", remap = false)
public class EpicFightWerewolvesCompatMixin {

    @Inject(method = "onGameEventBus", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void werewolves$allowBeastMode(IEventBus bus, CallbackInfo ci) {
        EpicFightEventHooks.Player.TICK_EPICFIGHT_MODE.registerEvent(event -> {
            if (werewolves$blocked(event.getPlayerPatch().getOriginal())) {
                event.cancel();
            }
        });
        ci.cancel();
    }

    @Inject(method = "onGameEventBusClient", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void werewolves$allowBeastRender(IEventBus bus, CallbackInfo ci) {
        EpicFightClientEventHooks.Render.VALIDATE_PLAYER_MODEL_TO_RENDER.registerEvent(event -> {
            if (werewolves$blocked(event.getPlayerPatch().getOriginal())) {
                event.setShouldRender(false);
            }
        });
        ci.cancel();
    }

    /** Only the Beast form has a rig; every other non-human-like form stays blocked, as Epic Fight does for Survivalist. */
    private static boolean werewolves$blocked(Player player) {
        WerewolfForm form = WerewolfPlayer.get(player).getForm();
        return !form.isHumanLike() && form != WerewolfForm.BEAST;
    }
}
