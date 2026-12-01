package de.teamlapen.werewolves.common.world.entities.player.werewolf.properties;


import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.common.world.entities.player.werewolf.DiggerTier;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class WerewolfSkillProperties {

    /**
     * The forms the player has unlocked. Maintained by {@link de.teamlapen.werewolves.common.world.entities.player.werewolf.skill.FormActionSkill} on server and client
     */
    private final Set<ResourceKey<WerewolfForm>> availableForms = new HashSet<>();

    public boolean night_vision;
    public boolean leap;
    public int biteTicks;
    public double transformationTime;
    private int diggingLevel = -1;
    public DiggerTier diggerTier;
    public float diggingSpeed = 1f;

    public void increaseDiggerLevel() {
        diggingLevel++;
        diggingSpeed += 2;
        updateDiggerTier();
    }

    public void decreaseDiggerLevel() {
        diggingLevel--;
        diggingSpeed -= 2;
        updateDiggerTier();
    }

    private void updateDiggerTier() {
        if (diggingLevel < 0) {
            diggerTier = null;
        } else {
            diggerTier = switch (diggingLevel) {
                case 0 -> DiggerTier.WOOD;
                case 1 -> DiggerTier.STONE;
                case 2 -> DiggerTier.IRON;
                default -> DiggerTier.DIAMOND;
            };
        }
    }

    public void addAvailableForm(Holder<WerewolfForm> form) {
        form.unwrapKey().ifPresent(this.availableForms::add);
    }

    public void removeAvailableForm(Holder<WerewolfForm> form) {
        form.unwrapKey().ifPresent(this.availableForms::remove);
    }

    /**
     * @return whether the player has unlocked the given form
     */
    public boolean isFormAvailable(Holder<WerewolfForm> form) {
        return form.unwrapKey().map(this.availableForms::contains).orElse(false);
    }

    public boolean hasAvailableForms() {
        return !this.availableForms.isEmpty();
    }

    public Set<ResourceKey<WerewolfForm>> getAvailableForms() {
        return Collections.unmodifiableSet(this.availableForms);
    }
}
