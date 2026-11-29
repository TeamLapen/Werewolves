package de.teamlapen.werewolves.common.core;

import com.mojang.serialization.Codec;
import de.teamlapen.werewolves.api.WerewolvesRegistries;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import de.teamlapen.werewolves.util.REFERENCE;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Set;

public class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, REFERENCE.MODID);


    /**
     * Skin of werewolf player forms, see {@link de.teamlapen.werewolves.api.entities.werewolf.appearance.WerewolfAppearances#SKIN}
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> WEREWOLF_SKIN = DATA_COMPONENTS.registerComponentType("werewolf_skin", builder -> builder.networkSynchronized(ByteBufCodecs.VAR_INT).persistent(Codec.INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> MINION_EYES = DATA_COMPONENTS.registerComponentType("werewolf_eyes", builder -> builder.networkSynchronized(ByteBufCodecs.VAR_INT).persistent(Codec.INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Holder<WerewolfForm>>> WEREWOLF_FORM = DATA_COMPONENTS.registerComponentType("werewolf_type", builder -> builder.networkSynchronized(WerewolfForm.STREAM_CODEC).persistent(WerewolfForm.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> GLOWING_EYES = DATA_COMPONENTS.registerComponentType("glowing_eyes", builder -> builder.networkSynchronized(ByteBufCodecs.BOOL).persistent(Codec.BOOL));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<HolderSet<WerewolfForm>>> APPLYING_WEREWOLF_FORMS = DATA_COMPONENTS.registerComponentType("applying_werewolf_forms", builder -> builder.networkSynchronized(ByteBufCodecs.holderSet(WerewolvesRegistries.Keys.WEREWOLF_FORM)));

    static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }

}
