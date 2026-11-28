package de.teamlapen.werewolves.api.event;

import de.teamlapen.werewolves.api.client.render.IWerewolfFormRenderer;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;

import java.util.Map;
import java.util.Objects;

/**
 * Fired on the mod event bus on the client whenever the werewolf player renderers are (re)created.
 * <p>
 * Register a {@link IWerewolfFormRenderer} for a {@link WerewolfForm} to render players in that form with it instead of the player model.
 * Registering a renderer for a form that already has one replaces it, so this can be used to override the default Werewolves renderers.
 * Forms without renderer are rendered as normal players.
 */
public class RegisterWerewolfFormRenderersEvent extends Event implements IModBusEvent {

    private final Map<ResourceKey<WerewolfForm>, IWerewolfFormRenderer.Factory> factories;
    private final EntityRendererProvider.Context context;

    @ApiStatus.Internal
    public RegisterWerewolfFormRenderersEvent(Map<ResourceKey<WerewolfForm>, IWerewolfFormRenderer.Factory> factories, EntityRendererProvider.Context context) {
        this.factories = factories;
        this.context = context;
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

    public EntityRendererProvider.Context getContext() {
        return this.context;
    }
}
