package de.teamlapen.werewolves.common.core;

import de.teamlapen.faction.Services;
import de.teamlapen.faction.common.world.entities.customization.CustomizationData;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearances;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class ModRegistryManager extends Services {

    public static void setupRegistries(IEventBus bus) {
        ModForms.register(bus);
        ModBlocks.register(bus);
        ModItems.register(bus);
        ModAttributes.register(bus);
        ModContainer.register(bus);
        ModEffects.register(bus);
        ModEntities.register(bus);
        ModRecipes.register(bus);
        ModSounds.register(bus);
        ModBlockEntities.register(bus);
        ModVillage.register(bus);
        ModCommands.register(bus);
        ModActions.register(bus);
        ModSkills.register(bus);
        ModMinionTasks.register(bus);
        ModWorld.register(bus);
        ModAttachments.register(bus);
        ModAdvancements.register(bus);
        ModParticles.register(bus);
        ModConsumer.register(bus);
        ModMenus.register(bus);
        ModDataComponents.register(bus);
        ModFactions.register(bus);
    }

    @Override
    public void registerModBus(IEventBus bus) {
        bus.addListener(ModRegistries::registerRegistries);
        bus.addListener(this::setup);
        setupRegistries(bus);
        bus.addListener(ModBlockEntities::registerTileExtensions);
    }

    @Override
    public void registerGameBus(IEventBus bus) {
        bus.addListener(ModCommands::registerCommands);
    }

    /**
     * Allows the appearance options to be sent in minion customizations
     */
    private static void registerCustomizationOptions() {
        CustomizationData.register(WerewolfAppearances.SKIN);
        CustomizationData.register(WerewolfAppearances.EYES);
        CustomizationData.register(WerewolfAppearances.GLOWING_EYES);
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModBlocks::registerFlammables);
        event.enqueueWork(ModRegistryManager::registerCustomizationOptions);
    }
}
