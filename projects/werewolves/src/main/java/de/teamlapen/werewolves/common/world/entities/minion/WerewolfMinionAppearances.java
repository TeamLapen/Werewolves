package de.teamlapen.werewolves.common.world.entities.minion;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import de.teamlapen.faction.api.world.entities.minion.MinionAppearance;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForms;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearances;
import de.teamlapen.werewolves.common.core.ModDataComponents;
import de.teamlapen.werewolves.common.server.command.arguments.WerewolfFormArgument;
import net.minecraft.core.Holder;

/**
 * Minion appearance options of {@link WerewolfMinionEntity}.
 * <p>
 * Kept separate from the entity class, because these are referenced during registration (see {@link de.teamlapen.werewolves.common.core.ModFactions})
 * and loading the entity class would initialize {@link de.teamlapen.faction.common.factions.minions.MinionEntity} before its entity data serializers are registered.
 */
public class WerewolfMinionAppearances {
    /**
     * Skin of the werewolf minion. Uses the werewolf skin component instead of the factionapi minion skin, see {@link WerewolfAppearances#SKIN}
     */
    public static final MinionAppearance<Integer> SKIN_TYPE = new MinionAppearance<>(ModDataComponents.WEREWOLF_SKIN, 0, "skin", IntegerArgumentType.integer(0));
    public static final MinionAppearance<Integer> EYE_TYPE = new MinionAppearance<>(ModDataComponents.MINION_EYES, 0, "eye", IntegerArgumentType.integer(0));
    public static final MinionAppearance<Holder<WerewolfForm>> FORM_TYPE = new MinionAppearance<>(ModDataComponents.WEREWOLF_FORM, WerewolfForms.BEAST, "form", WerewolfFormArgument.nonHumanForms());
    public static final MinionAppearance<Boolean> GLOWING_EYES_TYPE = new MinionAppearance<>(ModDataComponents.GLOWING_EYES, false, "glowingEyes", BoolArgumentType.bool());
}
