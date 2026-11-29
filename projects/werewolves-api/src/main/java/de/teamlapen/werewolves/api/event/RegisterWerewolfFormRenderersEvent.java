package de.teamlapen.werewolves.api.event;

import de.teamlapen.werewolves.api.client.render.IWerewolfFormRenderer;
import de.teamlapen.werewolves.api.client.render.WerewolfSkinAsset;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * Fired on the mod event bus on the client whenever the werewolf form renderers are (re)created.
 * <p>
 * Register a {@link IWerewolfFormRenderer} for a {@link WerewolfForm} to render werewolf players and werewolf entities in that form with it.
 * Registering a renderer for a form that already has one replaces it, so this can be used to override the default Werewolves renderers.
 * Players in forms without renderer are rendered as normal players, werewolf entities are not rendered.
 */
public class RegisterWerewolfFormRenderersEvent extends Event implements IModBusEvent {

    private final Map<ResourceKey<WerewolfForm>, IWerewolfFormRenderer.Factory> factories;
    private final EntityRendererProvider.Context context;
    private final Function<Identifier, @Nullable WerewolfSkinAsset> skinAssets;

    @ApiStatus.Internal
    public RegisterWerewolfFormRenderersEvent(Map<ResourceKey<WerewolfForm>, IWerewolfFormRenderer.Factory> factories, EntityRendererProvider.Context context, Function<Identifier, @Nullable WerewolfSkinAsset> skinAssets) {
        this.factories = factories;
        this.context = context;
        this.skinAssets = skinAssets;
    }

    /**
     * Registers the renderer for the given form, replacing any previously registered renderer
     */
    public void register(ResourceKey<WerewolfForm> form, IWerewolfFormRenderer.Factory factory) {
        this.factories.put(form, factory);
    }

    /**
     * Registers the renderer for the given form, replacing any previously registered renderer
     */
    public void register(Holder<WerewolfForm> form, IWerewolfFormRenderer.Factory factory) {
        register(Objects.requireNonNull(form.getKey(), "Form holder must have a key"), factory);
    }

    /**
     * @return the skin asset registered with the given id in {@link RegisterWerewolfSkinAssetsEvent}
     * @throws IllegalArgumentException if no asset with this id is registered
     */
    public WerewolfSkinAsset getSkinAsset(Identifier id) {
        WerewolfSkinAsset asset = this.skinAssets.apply(id);
        if (asset == null) {
            throw new IllegalArgumentException("Unknown werewolf skin asset " + id);
        }
        return asset;
    }

    public EntityRendererProvider.Context getContext() {
        return this.context;
    }
}
