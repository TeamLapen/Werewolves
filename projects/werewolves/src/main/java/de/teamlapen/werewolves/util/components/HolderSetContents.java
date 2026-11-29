package de.teamlapen.werewolves.util.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ResolutionContext;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;

import java.util.Optional;

/**
 * Component contents that lazily turn a {@link HolderSet} into a list of translated entries.
 * Each holder is translated with {@code Util.makeDescriptionId(translationPrefix, holderId)}, so the holders are only resolved when the component is displayed.
 */
public record HolderSetContents<T>(ResourceKey<? extends Registry<T>> registry, HolderSet<T> holders, String translationPrefix) implements ComponentContents {

    private static final Codec<ResourceKey<? extends Registry<?>>> REGISTRY_KEY_CODEC = Identifier.CODEC.xmap(ResourceKey::createRegistryKey, ResourceKey::identifier);

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final MapCodec<HolderSetContents<?>> MAP_CODEC = REGISTRY_KEY_CODEC.<HolderSetContents<?>>dispatchMap("registry", HolderSetContents::registry, key -> (MapCodec<? extends HolderSetContents<?>>) codecFor((ResourceKey) key));

    private static <T> MapCodec<HolderSetContents<T>> codecFor(ResourceKey<? extends Registry<T>> registry) {
        return RecordCodecBuilder.mapCodec(inst -> inst.group(
                RegistryCodecs.homogeneousList(registry).fieldOf("values").forGetter(HolderSetContents::holders),
                Codec.STRING.fieldOf("prefix").forGetter(HolderSetContents::translationPrefix)
        ).apply(inst, (holders, prefix) -> new HolderSetContents<>(registry, holders, prefix)));
    }

    public static <T> MutableComponent create(ResourceKey<? extends Registry<T>> registry, HolderSet<T> holders, String translationPrefix) {
        return MutableComponent.create(new HolderSetContents<>(registry, holders, translationPrefix));
    }

    private MutableComponent build() {
        MutableComponent component = Component.empty();
        for (Holder<T> holder : this.holders) {
            holder.unwrapKey().ifPresent(key -> component.append("\n- ").append(Component.translatable(Util.makeDescriptionId(this.translationPrefix, key.identifier()))));
        }
        return component;
    }

    @Override
    public <A> Optional<A> visit(FormattedText.StyledContentConsumer<A> output, Style currentStyle) {
        return build().visit(output, currentStyle);
    }

    @Override
    public <A> Optional<A> visit(FormattedText.ContentConsumer<A> output) {
        return build().visit(output);
    }

    @Override
    public MutableComponent resolve(ResolutionContext context, int recursionDepth) {
        return build();
    }

    @Override
    public MapCodec<? extends ComponentContents> codec() {
        return MAP_CODEC;
    }
}
