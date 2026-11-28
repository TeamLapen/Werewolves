package de.teamlapen.werewolves.api.entities.werewolf;

import de.teamlapen.werewolves.api.WIdentifier;
import de.teamlapen.werewolves.api.WerewolvesRegistries;
import net.minecraft.tags.TagKey;

/**
 * Tags of {@link WerewolfForm}s
 */
public class WerewolfFormTags {

    /**
     * Forms in which the werewolf keeps a human like body. These forms use the player model and can e.g. wear armor
     */
    public static final TagKey<WerewolfForm> HUMAN_LIKE = create("human_like");
    /**
     * Forms in which the werewolf is transformed and has the werewolf abilities
     */
    public static final TagKey<WerewolfForm> TRANSFORMED = create("transformed");

    private static TagKey<WerewolfForm> create(String name) {
        return TagKey.create(WerewolvesRegistries.Keys.WEREWOLF_FORM, WIdentifier.mod(name));
    }
}
