package de.teamlapen.werewolves.api.items;

import de.teamlapen.werewolves.api.entities.player.IWerewolfPlayer;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import net.minecraft.core.Holder;

public interface IWerewolfArmor {

    boolean canWear(IWerewolfPlayer player, Holder<WerewolfForm> form);
}
