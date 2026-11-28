package de.teamlapen.werewolves.api.entities.werewolf.appearance;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

/**
 * A customizable appearance option of a werewolf form, e.g. the skin or the eye type.
 * <p>
 * The value is stored as data component per form. Which options a form supports is defined by {@link de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm#getAppearances()}.
 * How a value is displayed is up to the renderer of the form. The kind of option ({@link Choice} or {@link Toggle}) defines how it is edited in the appearance screen.
 *
 * @param <T> the type of the value
 */
public abstract sealed class WerewolfAppearance<T> permits WerewolfAppearance.Choice, WerewolfAppearance.Toggle {

    private final Holder<DataComponentType<T>> type;
    private final T defaultValue;
    private final String translationKey;

    protected WerewolfAppearance(Holder<DataComponentType<T>> type, T defaultValue, String translationKey) {
        this.type = type;
        this.defaultValue = defaultValue;
        this.translationKey = translationKey;
    }

    public DataComponentType<T> type() {
        return this.type.value();
    }

    public Holder<DataComponentType<T>> typeHolder() {
        return this.type;
    }

    public T defaultValue() {
        return this.defaultValue;
    }

    public MutableComponent getName() {
        return Component.translatable(this.translationKey);
    }

    public Identifier id() {
        return this.type.unwrapKey().orElseThrow().identifier();
    }

    /**
     * @return whether the value can be stored for this option
     */
    public abstract boolean isValid(T value);

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" + this.type.getKey() + "}";
    }

    /**
     * Selects one of several variants, e.g. a skin. The number of available variants is defined by the renderer of the form ({@link de.teamlapen.werewolves.api.client.render.IWerewolfFormRenderer#getChoiceCount(Choice)}),
     * so any non-negative index is valid and should be wrapped by the renderer.
     */
    public static final class Choice extends WerewolfAppearance<Integer> {

        public Choice(Holder<DataComponentType<Integer>> type, int defaultValue, String translationKey) {
            super(type, defaultValue, translationKey);
        }

        @Override
        public boolean isValid(Integer value) {
            return value >= 0;
        }
    }

    /**
     * Switches a feature on or off, e.g. glowing eyes
     */
    public static final class Toggle extends WerewolfAppearance<Boolean> {

        public Toggle(Holder<DataComponentType<Boolean>> type, boolean defaultValue, String translationKey) {
            super(type, defaultValue, translationKey);
        }

        @Override
        public boolean isValid(Boolean value) {
            return true;
        }
    }
}
