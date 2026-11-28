package de.teamlapen.werewolves.common.world.entities.player.werewolf.properties;

import com.mojang.serialization.Codec;
import de.teamlapen.faction.common.util.collections.CollectionUtil;
import de.teamlapen.sync.PropertyParentSync;
import de.teamlapen.sync.PropertySync;
import de.teamlapen.werewolves.api.WIdentifier;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import net.minecraft.core.Holder;

import java.util.HashMap;
import java.util.Map;

public class Customization extends PropertyParentSync {
    private final Map<Holder<WerewolfForm>, Integer> eyeTypes = new HashMap<>();
    private final Map<Holder<WerewolfForm>, Integer> skinTypes = new HashMap<>();
    private final Map<Holder<WerewolfForm>, Boolean> glowingEyes = new HashMap<>();

    private static final Codec<Map<Holder<WerewolfForm>, Integer>> INT_TYPE_CODEC = Codec.unboundedMap(WerewolfForm.CODEC, Codec.INT);
    private static final Codec<Map<Holder<WerewolfForm>, Boolean>> BOOL_TYPE_CODEC = Codec.unboundedMap(WerewolfForm.CODEC, Codec.BOOL);

    public Customization(PropertySync parent) {
        super(parent);
    }

    @Override
    protected void registerProperties() {
        registerProperty(WIdentifier.mod("eye_types")).map(INT_TYPE_CODEC).provider(() -> this.eyeTypes).commonLoader(x -> CollectionUtil.updateCollection(this.eyeTypes, x)).register();
        registerProperty(WIdentifier.mod("skin_type")).map(INT_TYPE_CODEC).provider(() -> this.skinTypes).commonLoader(x -> CollectionUtil.updateCollection(this.skinTypes, x)).register();
        registerProperty(WIdentifier.mod("glowing_eyes")).map(BOOL_TYPE_CODEC).provider(() -> this.glowingEyes).commonLoader(x -> CollectionUtil.updateCollection(this.glowingEyes, x)).register();
    }

    public int getEyeType(Holder<WerewolfForm> form) {
        return Math.max(0, this.eyeTypes.getOrDefault(form, 0));
    }

    public int getSkinType(Holder<WerewolfForm> form) {
        return Math.max(0, this.skinTypes.getOrDefault(form, 0));
    }

    public boolean hasGlowingEyes(Holder<WerewolfForm> form) {
        return this.glowingEyes.getOrDefault(form, false);
    }

    public void setEyeType(Holder<WerewolfForm> form, int eyeType){
        this.eyeTypes.put(form, eyeType);
    }

    public void setSkinType(Holder<WerewolfForm> form, int skinType){
        this.skinTypes.put(form, skinType);
    }

    public void setGlowingEyes(Holder<WerewolfForm> form, boolean glowingEyes){
        this.glowingEyes.put(form, glowingEyes);
    }
}
