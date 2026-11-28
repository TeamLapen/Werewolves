package de.teamlapen.werewolves.api.entities.werewolf;

import net.minecraft.core.Holder;

import javax.annotation.Nullable;

public interface IWerewolfDataholder {

    Holder<WerewolfForm> getForm();

    default int getSkinType() {
        return this.getSkinType(this.getForm());
    }

    default int getEyeType() {
        return this.getEyeType(this.getForm());
    }

    default boolean hasGlowingEyes() {
        return hasGlowingEyes(this.getForm());
    }

    int getSkinType(@Nullable Holder<WerewolfForm> form);

    int getEyeType(@Nullable Holder<WerewolfForm> form);

    void setSkinType(@Nullable Holder<WerewolfForm> form, int skinType);

    void setEyeType(@Nullable Holder<WerewolfForm> form, int eyeType);

    boolean hasGlowingEyes(Holder<WerewolfForm> form);
}
