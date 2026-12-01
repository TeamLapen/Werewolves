package de.teamlapen.werewolves.common.core;

import de.teamlapen.werewolves.api.WerewolvesRegistries;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfSize;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearance;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearances;
import de.teamlapen.werewolves.util.REFERENCE;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * Registers the werewolf forms. Whether a form is human like or transformed is defined by the {@link de.teamlapen.werewolves.api.entities.werewolf.WerewolfFormTags}. Use {@link de.teamlapen.werewolves.api.entities.werewolf.WerewolfForms} to reference them.
 */
public class ModForms {
    public static final DeferredRegister<WerewolfForm> FORMS = DeferredRegister.create(WerewolvesRegistries.Keys.WEREWOLF_FORM, REFERENCE.MODID);

    public static final DeferredHolder<WerewolfForm, WerewolfForm> NONE = register("none", null, 0F, 0, List.of());
    public static final DeferredHolder<WerewolfForm, WerewolfForm> HUMAN = register("human", null, 0.05F, 0.16f, List.of(WerewolfAppearances.SKIN));
    public static final DeferredHolder<WerewolfForm, WerewolfForm> BEAST = register("beast", WerewolfSize.BEAST, 0.2F, 0.32f, List.of(WerewolfAppearances.SKIN, WerewolfAppearances.EYES, WerewolfAppearances.GLOWING_EYES));
    public static final DeferredHolder<WerewolfForm, WerewolfForm> BEAST4L = register("beast4l", WerewolfSize.BEAST_4L, 0.3F, 0.32f, List.of(WerewolfAppearances.SKIN, WerewolfAppearances.EYES, WerewolfAppearances.GLOWING_EYES));
    public static final DeferredHolder<WerewolfForm, WerewolfForm> SURVIVALIST = register("survivalist", WerewolfSize.SURVIVAL, 0.4F, 0.8f, List.of(WerewolfAppearances.SKIN, WerewolfAppearances.EYES, WerewolfAppearances.GLOWING_EYES));

    private static DeferredHolder<WerewolfForm, WerewolfForm> register(String name, @Nullable Map<Pose, EntityDimensions> sizeMap, float damageReduction, float leapModifier, List<WerewolfAppearance<?>> appearances) {
        return FORMS.register(name, () -> new WerewolfForm(sizeMap, damageReduction, leapModifier, appearances));
    }

    static void register(IEventBus bus) {
        FORMS.register(bus);
    }
}
