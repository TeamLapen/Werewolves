package de.teamlapen.werewolves.api.event;

import de.teamlapen.werewolves.api.client.render.WerewolfSkinAsset;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;

import java.util.Map;

/**
 * Fired once on the mod event bus on the client to register {@link WerewolfSkinAsset}s.
 * <p>
 * Registered assets can be retrieved in {@link RegisterWerewolfFormRenderersEvent#getSkinAsset(Identifier)} to create renderers using them.
 */
public class RegisterWerewolfSkinAssetsEvent extends Event implements IModBusEvent {

    private final Map<Identifier, WerewolfSkinAsset> assets;

    @ApiStatus.Internal
    public RegisterWerewolfSkinAssetsEvent(Map<Identifier, WerewolfSkinAsset> assets) {
        this.assets = assets;
    }

    /**
     * Registers a skin asset. The textures are loaded from {@code assets/<namespace>/textures/entity/werewolf/<path>/}
     *
     * @return the registered asset
     * @throws IllegalArgumentException if an asset with this id is already registered
     */
    public WerewolfSkinAsset register(Identifier id) {
        WerewolfSkinAsset asset = new WerewolfSkinAsset(id);
        if (this.assets.putIfAbsent(id, asset) != null) {
            throw new IllegalArgumentException("Duplicate werewolf skin asset " + id);
        }
        return asset;
    }
}
