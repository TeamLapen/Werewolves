package de.teamlapen.werewolves.api.entities.werewolf;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.common.extensions.IHolderExtension;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public record WerewolfFormRestriction(@Nullable Set<ResourceKey<WerewolfForm>> forms) {

    public static WerewolfFormRestriction ALL = new WerewolfFormRestriction();

    @SafeVarargs
    public WerewolfFormRestriction(Holder<WerewolfForm>... forms) {
        this(forms.length > 0 ? Arrays.stream(forms).map(x -> x.unwrapKey().orElseThrow()).collect(Collectors.toSet()) : null);
    }

    public boolean isAllowed(Holder<WerewolfForm> form) {
        return forms == null || forms.contains(form.getKey());
    }
}
