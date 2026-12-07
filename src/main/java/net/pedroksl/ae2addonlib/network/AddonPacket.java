package net.pedroksl.ae2addonlib.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Base packet class used by {@link NetworkHandler}. Addon packets should extend this and implement either {@link #serverPacketData},
 * {@link #clientPacketData} for server packets or client packets respectively, or both for bidirectional packets.
 */
public abstract class AddonPacket {

    /**
     * Handler for server packets. Should be overridden by server packets or bidirectional packets.
     * @param player The server player.
     */
    public void serverPacketData(ServerPlayer player) {
        throw new UnsupportedOperationException("This packet does not implement a server side handler.");
    }

    /**
     * Handler for client packets. Should be overridden by client packets or bidirectional packets.
     * @param player The local player.
     */
    public void clientPacketData(Player player) {
        throw new UnsupportedOperationException("This packet does not implement a client side handler.");
    }

    /**
     * Method called when serializing the packet into the stream.
     * @param stream The stream to write into.
     */
    protected abstract void write(FriendlyByteBuf stream);
}
