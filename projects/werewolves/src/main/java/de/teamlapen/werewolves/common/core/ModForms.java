package de.teamlapen.werewolves.common.core;

import de.teamlapen.werewolves.api.WerewolvesRegistries;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfSize;
import de.teamlapen.werewolves.util.REFERENCE;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

import java.util.Map;

/**
 * Registers the werewolf forms. Use {@link de.teamlapen.werewolves.api.entities.werewolf.WerewolfForms} to reference them.
 */
public class ModForms {
    public static final DeferredRegister<WerewolfForm> FORMS = DeferredRegister.create(WerewolvesRegistries.Keys.WEREWOLF_FORM, REFERENCE.MODID);

    public static final DeferredHolder<WerewolfForm, WerewolfForm> NONE = register("none", null, true, false, 0, 0F, true, 0);
    public static final DeferredHolder<WerewolfForm, WerewolfForm> HUMAN = register("human", null, true, true, 3, 0.05F, true, 0.16f);
    public static final DeferredHolder<WerewolfForm, WerewolfForm> BEAST = register("beast", WerewolfSize.BEAST, false, true, 11, 0.2F, true, 0.32f);
    public static final DeferredHolder<WerewolfForm, WerewolfForm> BEAST4L = register("beast4l", WerewolfSize.BEAST, false, true, 11, 0.3F, false, 0.32f);
    public static final DeferredHolder<WerewolfForm, WerewolfForm> SURVIVALIST = register("survivalist", WerewolfSize.SURVIVAL, false, true, 11, 0.4F, false, 0.8f);

    private static DeferredHolder<WerewolfForm, WerewolfForm> register(String name, @Nullable Map<Pose, EntityDimensions> sizeMap, boolean humanLike, boolean transformed, int skinTypes, float damageReduction, boolean hasArms, float leapModifier) {
        return FORMS.register(name, () -> new WerewolfForm(sizeMap, humanLike, transformed, skinTypes, damageReduction, hasArms, leapModifier));
    }

    static void register(IEventBus bus) {
        FORMS.register(bus);
    }
}
