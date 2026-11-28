package de.teamlapen.werewolves.common.world.entities.player.werewolf.properties;

import com.mojang.serialization.Codec;
import de.teamlapen.sync.PropertyParentSync;
import de.teamlapen.sync.PropertySync;
import de.teamlapen.werewolves.api.WIdentifier;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearance;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Appearance of the werewolf player per form. Each form stores the values of its {@link WerewolfForm#getAppearances() appearance options} as data components.
 */
public class Customization extends PropertyParentSync {

    private static final Codec<Map<Holder<WerewolfForm>, DataComponentMap>> CODEC = Codec.unboundedMap(WerewolfForm.CODEC, DataComponentMap.CODEC);

    private final Map<Holder<WerewolfForm>, DataComponentMap> appearances = new HashMap<>();

    public Customization(PropertySync parent) {
        super(parent);
    }

    @Override
    protected void registerProperties() {
        registerProperty(WIdentifier.mod("appearance")).map(CODEC).provider(() -> this.appearances).commonLoader(this::updateAppearances).register();
    }

    private boolean updateAppearances(Map<Holder<WerewolfForm>, DataComponentMap> newAppearances) {
        if (this.appearances.equals(newAppearances)) return false;
        this.appearances.clear();
        this.appearances.putAll(newAppearances);
        return true;
    }

    /**
     * @return the stored value of the option for the form or the default value of the option
     */
    public <T> T get(Holder<WerewolfForm> form, WerewolfAppearance<T> appearance) {
        DataComponentMap map = this.appearances.get(form);
        T value = map != null ? map.get(appearance.type()) : null;
        return value != null ? value : appearance.defaultValue();
    }

    /**
     * Stores the value of the option for the form
     *
     * @return whether the value was stored. Values are only stored for options supported by the form and valid values
     */
    public <T> boolean set(Holder<WerewolfForm> form, WerewolfAppearance<T> appearance, T value) {
        if (!form.value().hasAppearance(appearance) || !appearance.isValid(value)) {
            return false;
        }
        DataComponentMap old = this.appearances.getOrDefault(form, DataComponentMap.EMPTY);
        this.appearances.put(form, DataComponentMap.builder().addAll(old).set(appearance.type(), value).build());
        return true;
    }

    /**
     * Applies all values of the patch that belong to an appearance option of the form. Other entries are ignored.
     */
    public void apply(Holder<WerewolfForm> form, DataComponentPatch patch) {
        for (Map.Entry<DataComponentType<?>, Optional<?>> entry : patch.entrySet()) {
            entry.getValue().ifPresent(value -> {
                for (WerewolfAppearance<?> appearance : form.value().getAppearances()) {
                    if (appearance.type() == entry.getKey()) {
                        setUnchecked(form, appearance, value);
                    }
                }
            });
        }
    }

    @SuppressWarnings("unchecked")
    private <T> void setUnchecked(Holder<WerewolfForm> form, WerewolfAppearance<T> appearance, Object value) {
        set(form, appearance, (T) value);
    }
}
