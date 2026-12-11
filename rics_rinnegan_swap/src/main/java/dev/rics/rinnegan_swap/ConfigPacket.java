package dev.rics.rinnegan_swap;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * The settings, sent by an operator's client to the world (to change them) and by the world to every client
 * (so the config screen shows the values in use). Sent on join and on every Save only.
 */
record ConfigPacket(int maxDistance, int maxCost, int minCost, int cooldownSeconds) implements CustomPacketPayload {
    static final Type<ConfigPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath("rics_rinnegan_swap", "config"));
    static final StreamCodec<RegistryFriendlyByteBuf, ConfigPacket> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeVarInt(p.maxDistance);
        buf.writeVarInt(p.maxCost);
        buf.writeVarInt(p.minCost);
        buf.writeVarInt(p.cooldownSeconds);
    }, buf -> new ConfigPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

    static ConfigPacket current() {
        return new ConfigPacket(RinneganSwapConfig.maxDistance(), RinneganSwapConfig.maxCost(),
            RinneganSwapConfig.minCost(), RinneganSwapConfig.cooldownSeconds());
    }

    boolean valid() {
        return RinneganSwapConfig.valid(maxDistance, maxCost, minCost, cooldownSeconds);
    }

    @Override
    public Type<ConfigPacket> type() { return TYPE; }
}
