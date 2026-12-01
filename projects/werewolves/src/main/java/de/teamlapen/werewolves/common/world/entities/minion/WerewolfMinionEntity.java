package de.teamlapen.werewolves.common.world.entities.minion;

import de.teamlapen.faction.api.factions.IFaction;
import de.teamlapen.faction.api.factions.IFactionEntity;
import de.teamlapen.faction.api.factions.IFactionPredicate;
import de.teamlapen.faction.api.world.entities.ICustomizationOption;
import de.teamlapen.faction.common.factions.minions.MinionData;
import de.teamlapen.faction.common.factions.minions.MinionEntity;
import de.teamlapen.werewolves.WerewolvesMod;
import de.teamlapen.werewolves.api.entities.werewolf.IWerewolf;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearance;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearances;
import de.teamlapen.werewolves.common.core.ModFactions;
import de.teamlapen.werewolves.common.tags.ModFactionsTags;
import de.teamlapen.werewolves.common.world.entities.werewolf.BasicWerewolfEntity;
import de.teamlapen.werewolves.common.world.items.WerewolfMinionUpgradeItem;
import de.teamlapen.werewolves.util.Helper;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

public class WerewolfMinionEntity extends MinionEntity implements IWerewolf {

    public static AttributeSupplier.Builder getAttributeBuilder() {
        return BasicWerewolfEntity.getAttributeBuilder();
    }

    /**
     * The form the dimensions were last calculated for
     */
    @Nullable
    private Holder<WerewolfForm> dimensionsForm;

    public WerewolfMinionEntity(EntityType<? extends MinionEntity> type, Level world) {
        super(type, world, IFactionPredicate.defaultTargets(ModFactions.WEREWOLF).targetFaction(ModFactionsTags.WEREWOLF_MINION_TARGETS).build().or(e -> !(e instanceof IFactionEntity) && (e instanceof Enemy) && !(e instanceof Creeper)));
    }

    @Override
    public void tick() {
        // the form is part of the minion data, which can change through several ways (checkout, sync, customization)
        Holder<WerewolfForm> form = getForm();
        if (!form.equals(this.dimensionsForm)) {
            this.dimensionsForm = form;
            refreshDimensions();
        }
        super.tick();
    }

    /**
     * Uses the size of the current form. Like {@link MinionEntity}, the size is scaled by the minion scale here and again in {@link net.minecraft.world.entity.LivingEntity#getDimensions(Pose)},
     * which matches the rendered scale of the minion
     */
    @Override
    protected @NotNull EntityDimensions getDefaultDimensions(@NotNull Pose pose) {
        return getForm().value().getSize(pose).map(size -> size.scale(getScale())).orElseGet(() -> super.getDefaultDimensions(pose));
    }

    @Override
    public MinionData createData() {
        return new MinionData(ModFactions.WEREWOLF_MINION.get());
    }

    @Override
    public void openAppearanceScreen(Runnable back) {
        WerewolvesMod.proxy.displayWerewolfMinionAppearanceScreen(this, back);
    }

    @Override
    public void openStatsScreen(Runnable back) {
        WerewolvesMod.proxy.displayWerewolfStatsScreen(this, back);
    }

    @Override
    protected boolean canConsume(ItemStack stack, Consumable consumable) {
        if (!super.canConsume(stack, consumable)) return false;
        @Nullable
        FoodProperties foodProperties = stack.get(DataComponents.FOOD);
        if (foodProperties == null || !Helper.isMeat(this, stack)) return false;
        boolean fullHealth = this.getHealth() == this.getMaxHealth();
        return !fullHealth || foodProperties == null;
    }

    @Override
    public void eat(Level world, ItemStack stack, FoodProperties properties) {
        if (Helper.isRawMeat(this, stack)) {
            float healAmount = properties.nutrition() / 2f;
            this.heal(healAmount);
        }
        super.eat(world, stack, properties);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide() && isLord(player) && minionData != null) {
            ItemStack heldItem = player.getItemInHand(hand);
            if (heldItem.getItem() instanceof WerewolfMinionUpgradeItem && IFaction.is(((WerewolfMinionUpgradeItem) heldItem.getItem()).getFaction(), this.getFaction())) {
                if (this.minionData.getLevel() + 1 >= ((WerewolfMinionUpgradeItem) heldItem.getItem()).getMinLevel() && this.minionData.getLevel() + 1 <= ((WerewolfMinionUpgradeItem) heldItem.getItem()).getMaxLevel()) {
                    if (this.minionData.setLevel(this.minionData.getLevel() + 1) && !player.getAbilities().instabuild) heldItem.shrink(1);
                    if (!player.getAbilities().instabuild) heldItem.shrink(1);
                    player.sendOverlayMessage(Component.translatable("text.werewolves.werewolf_minion.equipment_upgrade"));
                    sync();
                } else {
                    player.sendOverlayMessage(Component.translatable("text.werewolves.werewolf_minion.equipment_wrong"));

                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, false));
    }

    @Override
    public Holder<WerewolfForm> getForm() {
        // the minion data is not available during construction, e.g. when the dimensions are calculated
        return this.minionData != null ? WerewolfMinionAppearances.FORM_TYPE.currentValue(this, this.minionData) : WerewolfMinionAppearances.FORM_TYPE.currentValue(this, Optional.empty());
    }

    @Override
    public <T> T getAppearance(@Nullable Holder<WerewolfForm> form, WerewolfAppearance<T> appearance) {
        return this.minionData != null ? this.minionData.getOrDefault(appearance.type(), appearance.defaultValue()) : appearance.defaultValue();
    }

    @Override
    public <T> boolean apply(ICustomizationOption<T> option, T value) {
        if (option instanceof WerewolfAppearance<T> appearance) {
            if (this.minionData == null || !getForm().value().hasAppearance(appearance) || !appearance.isValid(value)) {
                return false;
            }
            return !Objects.equals(this.minionData.set(appearance.type(), value), value);
        }
        return super.apply(option, value);
    }

    @Override
    public int getSkinType(@Nullable Holder<WerewolfForm> form) {
        return getAppearance(form, WerewolfAppearances.SKIN);
    }

    @Override
    public int getEyeType(@Nullable Holder<WerewolfForm> form) {
        return getAppearance(form, WerewolfAppearances.EYES);
    }

    @Override
    public void setSkinType(@Nullable Holder<WerewolfForm> form, int skinType) {
        WerewolfMinionAppearances.SKIN_TYPE.setValue(this, minionData, skinType);
    }

    @Override
    public void setEyeType(@Nullable Holder<WerewolfForm> form, int eyeType) {
        WerewolfMinionAppearances.EYE_TYPE.setValue(this, minionData, eyeType);
    }

    @Override
    public boolean hasGlowingEyes(Holder<WerewolfForm> form) {
        return getAppearance(form, WerewolfAppearances.GLOWING_EYES);
    }
}
