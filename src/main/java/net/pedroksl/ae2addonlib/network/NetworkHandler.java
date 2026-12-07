package net.pedroksl.ae2addonlib.network;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

import com.mojang.logging.LogUtils;

import org.slf4j.Logger;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent;
import net.neoforged.neoforge.network.handling.PlayPayloadContext;

import appeng.core.AppEng;
import appeng.core.sync.network.TargetPoint;

/**
 * Handles the registration of network packets. Provides helper functions to make the registration process easier.
 * The recommended way to use this class is to extend it with a static class and implement {@link #init()}
 * to add calls to register the mod's packets.
 * <p>
 * NeoForge 1.20.4 port: packets are wrapped in {@link AddonPayload} and registered through
 * {@link RegisterPayloadHandlerEvent}. The addon must add {@code eventBus.addListener(handler::register)}
 * to its mod constructor.
 */
public abstract class NetworkHandler {
    private static final Logger LOG = LogUtils.getLogger();

    private record Entry(
            Class<? extends AddonPacket> clazz, ResourceLocation id, Function<FriendlyByteBuf, AddonPacket> factory) {}

    private final String modId;
    private final List<Entry> entries = new ArrayList<>();
    private final Map<Class<? extends AddonPacket>, ResourceLocation> idMap = new HashMap<>();
    private boolean initialized = false;

    private final Consumer<AddonPacket> clientHandler =
            FMLEnvironment.dist == Dist.CLIENT ? ClientHooks.handler() : pkt -> {};

    /**
     * Constructs the handler saving the modId for future use.
     * @param modId The MOD_ID of the extender mod.
     */
    public NetworkHandler(String modId) {
        this.modId = modId;
    }

    /**
     * Holder for client only code, so the dedicated server never loads Minecraft's client classes.
     */
    private static final class ClientHooks {
        @OnlyIn(Dist.CLIENT)
        static Consumer<AddonPacket> handler() {
            return packet -> {
                try {
                    packet.clientPacketData(Minecraft.getInstance().player);
                } catch (final IllegalArgumentException e) {
                    LOG.error("Failed handling packet", e);
                }
            };
        }
    }

    /**
     * Entry point for addon packet registration. Override this and call the register methods inside.
     * Usage example: {@link LibNetworkHandler#init()}.
     * Called automatically the first time packets are needed, see {@link #register(RegisterPayloadHandlerEvent)}.
     * It is also safe to still call it from the common setup listener, as seen in: {@link net.pedroksl.ae2addonlib.AE2AddonLib#commonSetup(FMLCommonSetupEvent)}.
     */
    public abstract void init();

    /**
     * Calls {@link #init()} once.
     */
    public void ensureInit() {
        if (!initialized) {
            initialized = true;
            init();
        }
    }

    /**
     * Method to register a packet.
     * @param clazz The class of the packet.
     * @param factory The constructor of the packet.
     */
    protected void registerPacket(Class<? extends AddonPacket> clazz, Function<FriendlyByteBuf, AddonPacket> factory) {
        var id = new ResourceLocation(modId, "packet_" + entries.size());
        entries.add(new Entry(clazz, id, factory));
        idMap.put(clazz, id);
    }

    /**
     * Mod bus listener that registers every packet with NeoForge.
     * @param event The payload registration event.
     */
    public void register(final RegisterPayloadHandlerEvent event) {
        ensureInit();
        var registrar = event.registrar(modId);
        for (var entry : entries) {
            registrar.play(
                    entry.id(),
                    buf -> new AddonPayload(entry.id(), entry.factory().apply(buf)),
                    handler -> handler.client(this::handleClient).server(this::handleServer));
        }
    }

    private void handleServer(AddonPayload payload, PlayPayloadContext ctx) {
        ctx.workHandler().submitAsync(() -> {
            try {
                ctx.player().ifPresent(player -> {
                    if (player instanceof ServerPlayer serverPlayer) {
                        payload.packet().serverPacketData(serverPlayer);
                    }
                });
            } catch (final IllegalArgumentException e) {
                LOG.warn(String.valueOf(e));
            }
        });
    }

    private void handleClient(AddonPayload payload, PlayPayloadContext ctx) {
        ctx.workHandler().submitAsync(() -> this.clientHandler.accept(payload.packet()));
    }

    private AddonPayload wrap(AddonPacket message) {
        var id = idMap.get(message.getClass());
        if (id == null) {
            LOG.error("Unregistered packet with of class {}", message.getClass().getName());
            throw new IllegalArgumentException("Unregistered packet " + message.getClass().getName());
        }
        return new AddonPayload(id, message);
    }

    /**
     * Sends a client packet to all players.
     * @param message The packet to send.
     */
    public void sendToAll(AddonPacket message) {
        var server = AppEng.instance().getCurrentServer();
        if (server != null) {
            try {
                server.getPlayerList().broadcastAll(new ClientboundCustomPayloadPacket(wrap(message)));
            } catch (Exception e) {
                // Already handled
            }
        }
    }

    /**
     * Sends a client packet to a players.
     * @param message The packet to send.
     * @param player The player to send the packet.
     */
    public void sendTo(AddonPacket message, ServerPlayer player) {
        try {
            player.connection.send(new ClientboundCustomPayloadPacket(wrap(message)));
        } catch (Exception e) {
            // Already handled
        }
    }

    /**
     * Sends a client packet to all players in an area.
     * @param message The packet to send.
     * @param point The taget point of the packet.
     */
    public void sendToAllAround(AddonPacket message, TargetPoint point) {
        var server = AppEng.instance().getCurrentServer();
        if (server != null) {
            try {
                var pkt = new ClientboundCustomPayloadPacket(wrap(message));
                server.getPlayerList()
                        .broadcast(point.excluded, point.x, point.y, point.z, point.r2, point.level.dimension(), pkt);
            } catch (Exception e) {
                // Already handled
            }
        }
    }

    /**
     * Sends a packet to the server.
     * @param message The packet to send.
     */
    public void sendToServer(AddonPacket message) {
        assert Minecraft.getInstance().getConnection() != null;
        try {
            Minecraft.getInstance().getConnection().send(new ServerboundCustomPayloadPacket(wrap(message)));
        } catch (Exception e) {
            // Already handled
        }
    }
}
