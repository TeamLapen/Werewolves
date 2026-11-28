package de.teamlapen.werewolves.api.entities.werewolf;

import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearance;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearances;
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

    /**
     * Returns the value of an appearance option for the given form. Renderers use this to display the appearance.
     * <p>
     * The default implementation maps the {@link WerewolfAppearances} to {@link #getSkinType(Holder)}, {@link #getEyeType(Holder)} and {@link #hasGlowingEyes(Holder)}
     * and returns the default value for any other option.
     */
    @SuppressWarnings("unchecked")
    default <T> T getAppearance(@Nullable Holder<WerewolfForm> form, WerewolfAppearance<T> appearance) {
        Object value;
        if (appearance == WerewolfAppearances.SKIN) {
            value = getSkinType(form);
        } else if (appearance == WerewolfAppearances.EYES) {
            value = getEyeType(form);
        } else if (appearance == WerewolfAppearances.GLOWING_EYES) {
            value = form != null && hasGlowingEyes(form);
        } else {
            return appearance.defaultValue();
        }
        return (T) value;
    }
}
