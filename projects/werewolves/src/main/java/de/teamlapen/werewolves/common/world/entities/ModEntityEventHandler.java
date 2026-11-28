package de.teamlapen.werewolves.common.world.entities;

import de.teamlapen.faction.api.factions.IFaction;
import de.teamlapen.faction.common.util.TotemHelper;
import de.teamlapen.werewolves.api.entities.werewolf.IVillagerTransformable;
import de.teamlapen.werewolves.api.entities.werewolf.TransformType;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfFormTags;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfTransformable;
import de.teamlapen.werewolves.api.items.ISilverItem;
import de.teamlapen.werewolves.common.config.ModConfig;
import de.teamlapen.werewolves.common.core.ModDamageTypes;
import de.teamlapen.werewolves.common.core.ModEffects;
import de.teamlapen.werewolves.common.core.ModFactions;
import de.teamlapen.werewolves.common.core.ModSkills;
import de.teamlapen.werewolves.common.network.ClientboundAttackTargetEventPacket;
import de.teamlapen.werewolves.common.tags.ModDamageTypeTags;
import de.teamlapen.werewolves.common.tags.ModItemTags;
import de.teamlapen.werewolves.common.world.effects.SilverEffect;
import de.teamlapen.werewolves.common.world.effects.WerewolfWeakeningEffect;
import de.teamlapen.werewolves.common.world.entities.player.werewolf.WerewolfPlayer;
import de.teamlapen.werewolves.misc.mixin.GoalSelectorAccessor;
import de.teamlapen.werewolves.misc.mixin.NearestAttackabletargetGoalAccessor;
import de.teamlapen.werewolves.misc.mixin.TargetingConditionsAccessor;
import de.teamlapen.werewolves.util.FormHelper;
import de.teamlapen.werewolves.util.Helper;
import it.unimi.dsi.fastutil.objects.Object2BooleanArrayMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Predicate;

public class ModEntityEventHandler {

    private final static Logger LOGGER = LogManager.getLogger();
    private static final TargetingConditions.Selector nonWerewolfCheck = (entity, level) -> !Helper.isWerewolf(entity);
    private static final Object2BooleanMap<String> entityAIReplacementWarnMap = new Object2BooleanArrayMap<>();
    private static final UUID ARMOR_REDUCTION = UUID.fromString("5b7612e9-1847-435c-b4eb-a455af4ce8c7");

    @SubscribeEvent
    public void onEntityAttacked(AttackEntityEvent event) {
        if (event.getTarget() instanceof LivingEntity && Helper.isWerewolf(event.getTarget())) {
            if (event.getEntity().getMainHandItem().is(ModItemTags.SILVER_TOOL)) {
                ((LivingEntity) event.getTarget()).addEffect(SilverEffect.createSilverEffect(((LivingEntity) event.getTarget()), ModConfig.balance().UTIL.silverItemEffectDuration.get(), 1));
            }
        }
        if (event.getTarget() instanceof WerewolfTransformable) {
            if (((WerewolfTransformable) event.getTarget()).canTransform()) {
                ((WerewolfTransformable) event.getTarget()).transformToWerewolf(TransformType.TIME_LIMITED);
            }
        }
        if (Helper.isWerewolf(event.getEntity()) && event.getTarget() instanceof LivingEntity target) {
            int sum = Arrays.stream(EquipmentSlot.values()).filter(EquipmentSlot::isArmor).map(target::getItemBySlot).mapToInt(stack -> stack.getItem() instanceof ISilverItem ? 1 : 0).sum();
            if (sum > 0) {
                event.getEntity().addEffect(SilverEffect.createSilverEffect(event.getEntity(), ModConfig.balance().UTIL.silverArmorAttackEffectDuration.get() * sum, 0));
            }
        }
    }

    @SubscribeEvent
    public void onDisorientedTargetChange(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() != null && event.getEntity().hasEffect(ModEffects.DISORIENTATION)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onDisorientedDamage(LivingIncomingDamageEvent event) {
        if (!event.getSource().is(ModDamageTypeTags.KEEPS_DISORIENTATION) && event.getEntity().hasEffect(ModEffects.DISORIENTATION)) {
            event.getEntity().removeEffect(ModEffects.DISORIENTATION);
        }
    }

    @SubscribeEvent
    public void onTargetChange(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof ServerPlayer player && Helper.isWerewolf(player)) {
            if(WerewolfPlayer.get(player).getSkillHandler().isSkillEnabled(ModSkills.SIXTH_SENSE)) {
                player.connection.send(new ClientboundAttackTargetEventPacket(event.getEntity().getId()));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW) // lower priority so that vampirism does not override our ai changes
    public void onEntityJoinWorld(EntityJoinLevelEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (event.getEntity() instanceof Villager) {
            TotemHelper.getTotemNearPos(((ServerLevel) event.getLevel()), event.getEntity().blockPosition(), true).ifPresent(totem -> {
                if (IFaction.is(totem.getControllingFaction(), ModFactions.WEREWOLF)) {
                    if (((Villager) event.getEntity()).getRandom().nextInt(6) == 0) {
                        ((IVillagerTransformable) event.getEntity()).setWerewolfFaction(true);
                    }
                }
            });
        }
        if (ModConfig.balance().UTIL.skeletonIgnoreWerewolves.get()) {
            if (event.getEntity() instanceof Skeleton || event.getEntity() instanceof Stray) {
                //noinspection unchecked
                makeWerewolfFriendly("skeleton", (AbstractSkeleton) event.getEntity(), NearestAttackableTargetGoal.class, Player.class, 2, (entity, predicate) -> new NearestAttackableTargetGoal<>(entity, Player.class, 10, true, false, predicate), type -> type == EntityType.SKELETON || type == EntityType.STRAY);
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static <T extends Mob, S extends LivingEntity, Q extends NearestAttackableTargetGoal<S>> void makeWerewolfFriendly(String name, T entity, Class<Q> targetClass, Class<S> targetEntityClass, int attackPriority, BiFunction<T, TargetingConditions.Selector, Q> replacement, Predicate<EntityType<? extends T>> typeCheck) {
        try {
            Goal target = null;
            for (WrappedGoal t : ((GoalSelectorAccessor) entity.targetSelector).getAvailableGoals()) {
                Goal g = t.getGoal();
                if (targetClass.equals(g.getClass()) && t.getPriority() == attackPriority && targetEntityClass.equals(((NearestAttackabletargetGoalAccessor<?>) g).getTargetType())) {
                    target = g;
                    break;
                }
            }
            if (target != null) {

                entity.targetSelector.removeGoal(target);
                EntityType<? extends T> type = (EntityType<? extends T>) entity.getType();
                if (typeCheck.test(type)) {
                    TargetingConditions.Selector newPredicate = nonWerewolfCheck;
                    TargetingConditions.Selector oldSelector = ((TargetingConditionsAccessor) ((NearestAttackabletargetGoalAccessor<?>) target).getTargetConditions()).getSelector();
                    if (oldSelector != null) {
                        TargetingConditions.Selector first = newPredicate;
                        newPredicate = (living, level) -> first.test(living, level) && oldSelector.test(living, level);
                    }
                    entity.targetSelector.addGoal(attackPriority, replacement.apply(entity, newPredicate));
                }
            } else {
                if (entityAIReplacementWarnMap.getOrDefault(name, true)) {
                    LOGGER.warn("Could not replace {} attack target task for {}", name, entity.getType().getDescription());
                    entityAIReplacementWarnMap.put(name, false);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Could not replace {} attack target task for {}", name, entity.getType().getDescription(), e);
        }
    }

    @SubscribeEvent
    public void onWerewolfAttackedPre(LivingDamageEvent.Pre event) {
        if (checkWerewolfResistance(event)) {
            return;
        }
    }

    @SubscribeEvent
    public void onWerewolfAttackIncoming(LivingIncomingDamageEvent event) {
        if (event.getSource().is(ModDamageTypeTags.WEREWOLF_ARMOR_REDUCTION) && event.getSource().getEntity() instanceof Player player) {
            WerewolfPlayer werewolf = WerewolfPlayer.get(player);
            checkBite(event, player, werewolf);
        }
    }

    @SubscribeEvent
    public void onWerewolfWeakeningEffectApplied(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect() instanceof WerewolfWeakeningEffect && !Helper.isWerewolf(event.getEntity())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    private boolean checkWerewolfResistance(LivingDamageEvent.Pre event) {
        if (!event.getSource().is(DamageTypeTags.WITCH_RESISTANT_TO) && Helper.isWerewolf(event.getEntity())) {
            float damage = event.getNewDamage();
            float damageReduction = FormHelper.getForm(event.getEntity()).value().getDamageReduction();
            if (event.getEntity() instanceof Player player) {
                WerewolfPlayer werewolfPlayer = WerewolfPlayer.get(player);
                if (!werewolfPlayer.getForm().is(WerewolfFormTags.TRANSFORMED) && werewolfPlayer.getSkillHandler().isSkillEnabled(ModSkills.THICK_FUR)) {
                    damageReduction *= ModConfig.balance().SKILLS.thick_fur_multiplier.get().floatValue();
                }
            }
            if (event.getSource().getEntity() != null && Helper.isVampire(event.getSource().getEntity())) {
                damageReduction *= 0.3f;
            }
            event.setNewDamage(damage * (1 - damageReduction));
        }
        return false;
    }

    private void checkBite(LivingIncomingDamageEvent event, Player player, WerewolfPlayer werewolf) {
        float reductionModifier = werewolf.getLevel() / (float) werewolf.getMaxLevel();
        if (event.getSource().is(ModDamageTypes.BITE)) {
            reductionModifier *= 0.8f;
        } else {
            reductionModifier *= 0.3f;
        }

        float finalReductionModifier = reductionModifier;
        event.addReductionModifier(DamageContainer.Reduction.ARMOR, (type, reductionIn) -> reductionIn * (1- finalReductionModifier));
    }


}
