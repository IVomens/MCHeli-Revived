package com.ivomens.mcheli.mixin.compat;

import com.ivomens.mcheli.combat.projectile.ProjectileSync;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * The server's tracker of an entity as {@link ProjectileSync} needs it: a projectile that clients fly themselves
 * takes its position, motion and rotation as sent when its spawn packet is made (the rest of the tracker's
 * projectile handling is {@code mixin.MixinServerEntity}, the same on every version).
 * <p>
 * This is the 1.21.1 half (docs/PORT_1_20_1.md §5.2). The fields of what was sent last are named differently on
 * 1.20.1, and 1.20.1 asks for the spawn packet without the tracker, which 1.21.1 hands to
 * {@code Entity.getAddEntityPacket(ServerEntity)} itself.
 */
@Mixin(ServerEntity.class)
public abstract class MixinServerEntityTracker implements ProjectileSync.Tracker {

    @Shadow
    @Final
    private Entity entity;
    @Shadow
    @Final
    private VecDeltaCodec positionCodec;
    @Shadow
    private Vec3 lastSentMovement;
    @Shadow
    private int lastSentYRot;
    @Shadow
    private int lastSentXRot;

    @Override
    public void mcheli$takeCurrentAsSent() {
        this.positionCodec.setBase(this.entity.trackingPosition());
        this.lastSentMovement = this.entity.getDeltaMovement();
        this.lastSentYRot = Mth.floor(this.entity.getYRot() * 256.0F / 360.0F);
        this.lastSentXRot = Mth.floor(this.entity.getXRot() * 256.0F / 360.0F);
    }
}
