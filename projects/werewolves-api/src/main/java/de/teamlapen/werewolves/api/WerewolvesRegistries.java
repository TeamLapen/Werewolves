package de.teamlapen.werewolves.api;

import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

import static de.teamlapen.werewolves.api.APIUtil.registryKey;
import static de.teamlapen.werewolves.api.APIUtil.supplyRegistry;

/**
 * Registry keys for all Werewolves registries and registry access for api usages
 */
@SuppressWarnings("unused")
public class WerewolvesRegistries {

    public static final Supplier<Registry<WerewolfForm>> WEREWOLF_FORM = supplyRegistry(Keys.WEREWOLF_FORM);

    public static class Keys {
        public static final ResourceKey<Registry<WerewolfForm>> WEREWOLF_FORM = registryKey("werewolf_form");
    }
}
