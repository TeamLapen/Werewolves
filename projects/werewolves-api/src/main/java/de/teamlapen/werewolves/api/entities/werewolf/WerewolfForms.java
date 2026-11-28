package de.teamlapen.werewolves.api.entities.werewolf;

import de.teamlapen.werewolves.api.WIdentifier;
import de.teamlapen.werewolves.api.WerewolvesRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Holders for the werewolf forms registered by Werewolves.
 * <p>
 * Compare forms with {@code form.is(WerewolfForms.BEAST.getKey())}
 */
public class WerewolfForms {

    public static final DeferredHolder<WerewolfForm, WerewolfForm> NONE = create("none");
    public static final DeferredHolder<WerewolfForm, WerewolfForm> HUMAN = create("human");
    public static final DeferredHolder<WerewolfForm, WerewolfForm> BEAST = create("beast");
    public static final DeferredHolder<WerewolfForm, WerewolfForm> BEAST4L = create("beast4l");
    public static final DeferredHolder<WerewolfForm, WerewolfForm> SURVIVALIST = create("survivalist");

    private static DeferredHolder<WerewolfForm, WerewolfForm> create(String name) {
        return DeferredHolder.create(WerewolvesRegistries.Keys.WEREWOLF_FORM, WIdentifier.mod(name));
    }
}
