package de.teamlapen.werewolves.api;

import com.google.common.base.Suppliers;
import de.teamlapen.faction.api.FactionRegistries;
import de.teamlapen.faction.api.factions.IFaction;
import de.teamlapen.faction.api.factions.IFactionEntity;
import de.teamlapen.faction.api.registries.factions.DeferredFaction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.Objects;
import java.util.function.Supplier;

class APIUtil {
    @SuppressWarnings("unchecked")
    static <Z extends IFactionEntity, L extends IFaction<Z>> DeferredFaction<Z, L> factionHolder(Identifier key) {
        return DeferredFaction.createFaction((ResourceKey<L>) ResourceKey.create(FactionRegistries.Keys.FACTION, key));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static <T> Supplier<Registry<T>> supplyRegistry(ResourceKey<Registry<T>> key) {
        return Suppliers.memoize(() -> Objects.requireNonNull((Registry<T>) BuiltInRegistries.REGISTRY.getValue((ResourceKey) key), () -> "Registry " + key + " is not registered"));
    }

    static <T> ResourceKey<Registry<T>> registryKey(String name) {
        return ResourceKey.createRegistryKey(WIdentifier.mod(name));
    }
}
