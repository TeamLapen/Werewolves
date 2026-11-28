package de.teamlapen.werewolves.common.network;

import de.teamlapen.werewolves.api.WIdentifier;
import de.teamlapen.werewolves.api.entities.werewolf.WerewolfForm;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

/**
 * Sets the appearance of a form of the sending werewolf player. The patch contains the values of the {@link WerewolfForm#getAppearances() appearance options} of the form.
 */
public record ServerboundWerewolfAppearancePacket(int entityId, Holder<WerewolfForm> form, DataComponentPatch appearance) implements CustomPacketPayload {

    public static final Type<ServerboundWerewolfAppearancePacket> TYPE = new Type<>(WIdentifier.mod("werewolf_appearance"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundWerewolfAppearancePacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, ServerboundWerewolfAppearancePacket::entityId,
            WerewolfForm.STREAM_CODEC, ServerboundWerewolfAppearancePacket::form,
            DataComponentPatch.STREAM_CODEC, ServerboundWerewolfAppearancePacket::appearance,
            ServerboundWerewolfAppearancePacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
