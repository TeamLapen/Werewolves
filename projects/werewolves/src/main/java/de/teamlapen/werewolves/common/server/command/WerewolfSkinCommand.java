package de.teamlapen.werewolves.common.server.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import de.teamlapen.faction.common.server.commands.BasicCommand;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForms;
import de.teamlapen.werewolves.common.world.entities.player.werewolf.WerewolfPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;

public class WerewolfSkinCommand extends BasicCommand {
    public static ArgumentBuilder<CommandSourceStack, ?> register() {
        return Commands.literal("skin")
                .then(Commands.literal("beast")
                        .then(Commands.argument("type", IntegerArgumentType.integer(0, WerewolfForms.BEAST.value().getSkinTypes() - 1))
                                .executes(context -> {
                                    return setSkin(context, context.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(context, "type"), WerewolfForms.BEAST);
                                })))
                .then(Commands.literal("survival")
                        .then(Commands.argument("type", IntegerArgumentType.integer(0, WerewolfForms.SURVIVALIST.value().getSkinTypes() - 1))
                                .executes(context -> {
                                    return setSkin(context, context.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(context, "type"), WerewolfForms.SURVIVALIST);
                                })))
                .then(Commands.literal("human")
                        .then(Commands.argument("type", IntegerArgumentType.integer(0, WerewolfForms.HUMAN.value().getSkinTypes() - 1))
                                .executes(context -> {
                                    return setSkin(context, context.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(context, "type"), WerewolfForms.HUMAN);
                                })));
    }

    @SuppressWarnings("SameReturnValue")
    private static int setSkin(CommandContext<CommandSourceStack> context, Player playerEntity, int type, Holder<WerewolfForm> form) {
        WerewolfPlayer.get(playerEntity).setSkinType(form, type);
        return 0;
    }
}
