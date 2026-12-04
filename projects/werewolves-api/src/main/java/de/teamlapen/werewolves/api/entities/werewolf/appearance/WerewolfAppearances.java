package de.teamlapen.werewolves.api.entities.werewolf.appearance;

import de.teamlapen.werewolves.api.WIdentifier;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Appearance options provided by Werewolves. The data component types are registered by Werewolves.
 */
public class WerewolfAppearances {

    public static final WerewolfAppearance.Choice SKIN = new WerewolfAppearance.Choice(component("werewolf_skin"), 0, "text.werewolves.appearance.skin");
    public static final WerewolfAppearance.Choice EYES = new WerewolfAppearance.Choice(component("werewolf_eyes"), 0, "text.werewolves.appearance.eye");
    public static final WerewolfAppearance.Toggle GLOWING_EYES = new WerewolfAppearance.Toggle(component("glowing_eyes"), false, "gui.werewolves.appearance.glowing_eyes");

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T> Holder<DataComponentType<T>> component(String name) {
        return (Holder) DeferredHolder.create(Registries.DATA_COMPONENT_TYPE, WIdentifier.mod(name));
    }
}
