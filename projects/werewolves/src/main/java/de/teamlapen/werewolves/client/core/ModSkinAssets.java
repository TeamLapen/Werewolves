package de.teamlapen.werewolves.client.core;

import de.teamlapen.werewolves.api.WIdentifier;
import de.teamlapen.werewolves.api.client.render.WerewolfSkinAsset;
import de.teamlapen.werewolves.api.client.render.WerewolfSkinAssets;
import de.teamlapen.werewolves.api.event.RegisterWerewolfSkinAssetsEvent;
import de.teamlapen.werewolves.util.AlphanumericComparator;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Holds the registered {@link WerewolfSkinAsset}s and reloads their textures with the resources.
 */
public class ModSkinAssets implements ResourceManagerReloadListener {

    private static final Map<Identifier, WerewolfSkinAsset> ASSETS = new LinkedHashMap<>();

    public static WerewolfSkinAsset BEAST;
    public static WerewolfSkinAsset SURVIVALIST;
    public static WerewolfSkinAsset HUMAN;
    public static WerewolfSkinAsset EYES;

    /**
     * Registers the skin assets of all mods and the reload listener that loads their textures
     */
    public static void registerReloadListener(AddClientReloadListenersEvent event) {
        if (ASSETS.isEmpty()) {
            RegisterWerewolfSkinAssetsEvent registerEvent = new RegisterWerewolfSkinAssetsEvent(ASSETS);
            BEAST = registerEvent.register(WerewolfSkinAssets.BEAST);
            SURVIVALIST = registerEvent.register(WerewolfSkinAssets.SURVIVALIST);
            HUMAN = registerEvent.register(WerewolfSkinAssets.HUMAN);
            EYES = registerEvent.register(WerewolfSkinAssets.EYES);
            ModLoader.postEvent(registerEvent);
        }
        event.addListener(WIdentifier.mod("skin_assets"), new ModSkinAssets());
    }

    @Nullable
    public static WerewolfSkinAsset get(Identifier id) {
        return ASSETS.get(id);
    }

    public static WerewolfSkinAsset getOrThrow(Identifier id) {
        return Objects.requireNonNull(ASSETS.get(id), () -> "Unknown werewolf skin asset " + id);
    }

    public static Map<Identifier, WerewolfSkinAsset> getAll() {
        return Collections.unmodifiableMap(ASSETS);
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        AlphanumericComparator comparator = new AlphanumericComparator();
        for (WerewolfSkinAsset asset : ASSETS.values()) {
            String namespace = asset.getId().getNamespace();
            asset.setTextures(resourceManager.listResources(asset.getTextureFolder(), id -> id.getPath().endsWith(".png")).keySet().stream()
                    .filter(id -> namespace.equals(id.getNamespace()))
                    .sorted(comparator)
                    .toList());
        }
    }
}
