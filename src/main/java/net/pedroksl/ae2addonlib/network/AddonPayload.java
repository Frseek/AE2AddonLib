package net.pedroksl.ae2addonlib.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Wrapper that lets an {@link AddonPacket} travel through the NeoForge 1.20.4 payload system.
 * @param id The payload id assigned to the packet class by {@link NetworkHandler}.
 * @param packet The wrapped packet.
 */
public record AddonPayload(ResourceLocation id, AddonPacket packet) implements CustomPacketPayload {
    @Override
    public void write(FriendlyByteBuf buffer) {
        packet.write(buffer);
    }
}
