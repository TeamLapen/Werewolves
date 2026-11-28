package de.teamlapen.werewolves.common.core;

import de.teamlapen.faction.api.FactionRegistries;
import de.teamlapen.werewolves.api.WIdentifier;
import de.teamlapen.werewolves.api.WerewolvesRegistries;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.common.world.features.WerewolvesBiomeFeatures;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

public class ModRegistries {

    public static final Registry<WerewolfForm> WEREWOLF_FORMS = new RegistryBuilder<>(WerewolvesRegistries.Keys.WEREWOLF_FORM).sync(true).defaultKey(WIdentifier.mod("none")).create();

    static void registerRegistries(NewRegistryEvent event) {
        event.register(WEREWOLF_FORMS);
    }

    public static final RegistrySetBuilder DATA_BUILDER = new RegistrySetBuilder()
            .add(Registries.BIOME, ModBiomes::createBiomes)
            .add(Registries.CONFIGURED_FEATURE, WerewolvesBiomeFeatures::createConfiguredFeatures)
            .add(Registries.PLACED_FEATURE, WerewolvesBiomeFeatures::createPlacedFeatures)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, WerewolvesBiomeFeatures::createBiomeModifier)
            .add(Registries.DAMAGE_TYPE, ModDamageTypes::createDamageTypes)
            .add(FactionRegistries.Keys.TASK, ModTasks::createTasks)
            .add(FactionRegistries.Keys.SKILL_SEGMENT, ModSkills.Segments::createSkillNodes)
            .add(FactionRegistries.Keys.SKILL_TREE, ModSkills.Trees::createSkillTrees)
            .add(FactionRegistries.Keys.REFINEMENT, ModRefinements::createRefinements)
            .add(FactionRegistries.Keys.REFINEMENT_SET, ModRefinementSets::createRefinementSets)
            .add(Registries.TRADE_SET, ModTrades::bootstrapTradeSets)
            .add(Registries.VILLAGER_TRADE, ModTrades::bootstrapTrades)
            ;

}
