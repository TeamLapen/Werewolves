package de.teamlapen.werewolves.common.server.command.arguments;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import de.teamlapen.werewolves.api.WerewolvesRegistries;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfFormTags;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.core.Holder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import javax.annotation.Nonnull;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Argument for a {@link WerewolfForm}. Accepts full identifiers and, for werewolves forms, the path only.
 * <p>
 * The allowed forms are described by a predicate, so the argument can be created before the form registry is populated.
 */
@SuppressWarnings("ClassCanBeRecord")
public class WerewolfFormArgument implements ArgumentType<Holder<WerewolfForm>> {

    private static final DynamicCommandExceptionType FORM_NOT_FOUND = new DynamicCommandExceptionType((id) -> {
        return Component.translatable("command.werewolves.argument.form.notfound", id);
    });
    private static final DynamicCommandExceptionType FORM_NOT_SUPPORTED = new DynamicCommandExceptionType((id) -> {
        return Component.translatable("command.werewolves.argument.form.not_supported", id);
    });

    @SuppressWarnings("unchecked")
    public static Holder<WerewolfForm> getForm(CommandContext<CommandSourceStack> context, String id) {
        return (Holder<WerewolfForm>) context.getArgument(id, Holder.class);
    }

    public static WerewolfFormArgument allForms() {
        return new WerewolfFormArgument(form -> true);
    }

    public static WerewolfFormArgument transformedForms() {
        return new WerewolfFormArgument(form -> form.is(WerewolfFormTags.TRANSFORMED));
    }

    public static WerewolfFormArgument nonHumanForms() {
        return new WerewolfFormArgument(form -> !form.is(WerewolfFormTags.HUMAN_LIKE));
    }

    @SafeVarargs
    public static WerewolfFormArgument formArgument(Holder<WerewolfForm>... allowedForms) {
        Set<ResourceKey<WerewolfForm>> keys = Arrays.stream(allowedForms).map(Holder::getKey).filter(Objects::nonNull).collect(Collectors.toSet());
        return new WerewolfFormArgument(form -> keys.contains(form.getKey()));
    }

    @Nonnull
    private final Predicate<Holder<WerewolfForm>> allowedForms;

    public WerewolfFormArgument(@Nonnull Predicate<Holder<WerewolfForm>> allowedForms) {
        this.allowedForms = allowedForms;
    }

    /**
     * @return all registered forms that are allowed by this argument
     */
    @Nonnull
    public List<Holder<WerewolfForm>> getAllowedForms() {
        return WerewolvesRegistries.WEREWOLF_FORM.get().listElements().<Holder<WerewolfForm>>map(h -> h).filter(this.allowedForms).toList();
    }

    private Stream<Identifier> allowedIds() {
        return getAllowedForms().stream().map(Holder::getKey).filter(Objects::nonNull).map(ResourceKey::identifier);
    }

    @Override
    public Holder<WerewolfForm> parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        while (reader.canRead() && Identifier.isAllowedInIdentifier(reader.peek())) {
            reader.skip();
        }
        String raw = reader.getString().substring(start, reader.getCursor());
        Identifier id = WerewolfForm.parseId(raw);
        Optional<Holder.Reference<WerewolfForm>> form = id == null ? Optional.empty() : WerewolvesRegistries.WEREWOLF_FORM.get().get(id);
        if (form.isEmpty()) {
            reader.setCursor(start);
            throw FORM_NOT_FOUND.createWithContext(reader, raw);
        } else if (!this.allowedForms.test(form.get())) {
            reader.setCursor(start);
            throw FORM_NOT_SUPPORTED.createWithContext(reader, raw);
        }
        return form.get();
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggestResource(allowedIds(), builder);
    }

    @Override
    public Collection<String> getExamples() {
        return allowedIds().map(Identifier::toString).collect(Collectors.toList());
    }

    public static class Info implements ArgumentTypeInfo<WerewolfFormArgument, Info.Template> {
        @Override
        public void serializeToNetwork(@Nonnull Template template, @Nonnull FriendlyByteBuf buffer) {
            Collection<Identifier> forms = template.allowedForms;
            buffer.writeVarInt(forms.size());
            forms.forEach(buffer::writeIdentifier);
        }

        @Nonnull
        @Override
        public Template deserializeFromNetwork(@Nonnull FriendlyByteBuf buffer) {
            Set<Identifier> forms = new HashSet<>();
            int amount = buffer.readVarInt();
            for (int i = 0; i < amount; i++) {
                forms.add(buffer.readIdentifier());
            }
            return new Template(forms);
        }

        @Override
        public void serializeToJson(@Nonnull Template template, @Nonnull JsonObject json) {
            JsonArray forms = new JsonArray();
            template.allowedForms.forEach(form -> forms.add(form.toString()));
            json.add("allowed_forms", forms);
        }

        @Nonnull
        @Override
        public Template unpack(@Nonnull WerewolfFormArgument argument) {
            return new Template(argument.allowedIds().collect(Collectors.toSet()));
        }

        public class Template implements ArgumentTypeInfo.Template<WerewolfFormArgument> {

            final Set<Identifier> allowedForms;

            public Template(Set<Identifier> allowedForms) {
                this.allowedForms = allowedForms;
            }

            @Nonnull
            @Override
            public WerewolfFormArgument instantiate(@Nonnull CommandBuildContext context) {
                return new WerewolfFormArgument(form -> form.getKey() != null && allowedForms.contains(form.getKey().identifier()));
            }

            @Nonnull
            @Override
            public ArgumentTypeInfo<WerewolfFormArgument, ?> type() {
                return Info.this;
            }
        }
    }
}
