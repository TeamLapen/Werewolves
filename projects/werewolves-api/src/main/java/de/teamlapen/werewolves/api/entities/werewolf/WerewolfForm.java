package de.teamlapen.werewolves.api.entities.werewolf;

import com.mojang.serialization.Codec;
import de.teamlapen.werewolves.api.WReference;
import de.teamlapen.werewolves.api.WerewolvesRegistries;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * A form a werewolf can take. Registered in {@link WerewolvesRegistries#WEREWOLF_FORM}.
 * <p>
 * Werewolves own forms can be accessed through {@link WerewolfForms}
 */
public class WerewolfForm {

    public static final Codec<Holder<WerewolfForm>> CODEC = Codec.lazyInitialized(() -> WerewolvesRegistries.WEREWOLF_FORM.get().holderByNameCodec());
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<WerewolfForm>> STREAM_CODEC = ByteBufCodecs.holderRegistry(WerewolvesRegistries.Keys.WEREWOLF_FORM);

    /**
     * Parses a form identifier. Identifiers without a namespace are treated as werewolves identifiers
     */
    public static @Nullable Identifier parseId(String id) {
        return Identifier.tryParse(id.indexOf(':') >= 0 ? id : WReference.MODID + ":" + id);
    }

    private final Map<Pose, EntityDimensions> sizeMap;
    private final boolean humanLike;
    private final boolean transformed;
    private final int skinTypes;
    private final float damageReduction;
    private final boolean hasArms;
    private final float leapModifier;
    private @Nullable String translationKey;

    public WerewolfForm(@Nullable Map<Pose, EntityDimensions> sizeMap, boolean humanLike, boolean transformed, int skinTypes, float damageReduction, boolean hasArms, float leapModifier) {
        this.sizeMap = sizeMap == null ? new HashMap<>() : sizeMap;
        this.humanLike = humanLike;
        this.transformed = transformed;
        this.skinTypes = skinTypes;
        this.damageReduction = damageReduction;
        this.hasArms = hasArms;
        this.leapModifier = leapModifier;
    }

    public boolean isHumanLike() {
        return humanLike;
    }

    public boolean isTransformed() {
        return transformed;
    }

    public boolean hasArms() {
        return hasArms;
    }

    /**
     * @return the percentage of damage that is reduced in this form
     */
    public float getDamageReduction() {
        return damageReduction;
    }

    public Optional<EntityDimensions> getSize(Pose pose) {
        return Optional.ofNullable(this.sizeMap.getOrDefault(pose, this.sizeMap.get(Pose.STANDING)));
    }

    public String getTranslationKey() {
        if (this.translationKey == null) {
            this.translationKey = Util.makeDescriptionId("form", WerewolvesRegistries.WEREWOLF_FORM.get().getKey(this));
        }
        return this.translationKey;
    }

    public Component getTextComponent() {
        return Component.translatable(getTranslationKey());
    }

    public int getSkinTypes() {
        return skinTypes;
    }

    public float getLeapModifier() {
        return leapModifier;
    }
}
