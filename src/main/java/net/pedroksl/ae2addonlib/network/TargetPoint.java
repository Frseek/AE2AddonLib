package net.pedroksl.ae2addonlib.network;

import javax.annotation.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Describes an area around a point, used to send packets to nearby players.
 * Replaces AE2's own target point class, which is not available in AE2 for 1.20.4.
 */
public class TargetPoint {
    /**
     * A player that should not receive the packet.
     */
    @Nullable
    public final ServerPlayer excluded;

    /**
     * The x coordinate of the center.
     */
    public final double x;

    /**
     * The y coordinate of the center.
     */
    public final double y;

    /**
     * The z coordinate of the center.
     */
    public final double z;

    /**
     * The squared radius of the area.
     */
    public final double r2;

    /**
     * The level of the area.
     */
    public final ServerLevel level;

    /**
     * Constructs a target point.
     * @param excluded A player that should not receive the packet, or null.
     * @param x The x coordinate.
     * @param y The y coordinate.
     * @param z The z coordinate.
     * @param r2 The squared radius.
     * @param level The level.
     */
    public TargetPoint(@Nullable ServerPlayer excluded, double x, double y, double z, double r2, ServerLevel level) {
        this.excluded = excluded;
        this.x = x;
        this.y = y;
        this.z = z;
        this.r2 = r2;
        this.level = level;
    }

    /**
     * Constructs a target point without an excluded player.
     * @param x The x coordinate.
     * @param y The y coordinate.
     * @param z The z coordinate.
     * @param r2 The squared radius.
     * @param level The level.
     */
    public TargetPoint(double x, double y, double z, double r2, ServerLevel level) {
        this(null, x, y, z, r2, level);
    }
}
