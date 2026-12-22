package com.ivomens.mcheli.mixin.compat;

import com.ivomens.mcheli.combat.projectile.ProjectileSync;
import com.ivomens.mcheli.compat.VersionedEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The server's tracker of an entity as {@link ProjectileSync} needs it: a projectile that clients fly themselves
 * takes its position, motion and rotation as sent when its spawn packet is made (the rest of the tracker's
 * projectile handling is {@code mixin.MixinServerEntity}, the same on every version).
 * <p>
 * This is the 1.20.1 half (docs/PORT_1_20_1.md §5.2). Two things differ from 1.21.1:
 * <ul>
 *   <li>the fields of what was sent last: 1.21.1's {@code lastSentMovement}, {@code lastSentYRot} and
 *   {@code lastSentXRot} are {@code ap} (Mojang's 1.20.1 names leave it unnamed), {@code yRotp} and
 *   {@code xRotp};</li>
 *   <li>1.20.1's {@code sendPairingData} asks for the spawn packet with {@code Entity.getAddEntityPacket()},
 *   without the tracker that 1.21.1 passes. The mod's entities get it here, through
 *   {@link VersionedEntity#addEntityPacket}, so their spawn packets are made as on 1.21.1; other entities
 *   keep vanilla's call.</li>
 * </ul>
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
    private Vec3 ap;
    @Shadow
    private int yRotp;
    @Shadow
    private int xRotp;

    @Override
    public void mcheli$takeCurrentAsSent() {
        this.positionCodec.setBase(this.entity.trackingPosition());
        this.ap = this.entity.getDeltaMovement();
        this.yRotp = Mth.floor(this.entity.getYRot() * 256.0F / 360.0F);
        this.xRotp = Mth.floor(this.entity.getXRot() * 256.0F / 360.0F);
    }

    @WrapOperation(method = "sendPairingData",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;getAddEntityPacket()Lnet/minecraft/network/protocol/Packet;"))
    private Packet<ClientGamePacketListener> mcheli$spawnPacketWithTracker(Entity entity,
            Operation<Packet<ClientGamePacketListener>> op) {
        if (entity instanceof VersionedEntity versioned) {
            return versioned.addEntityPacket((ServerEntity) (Object) this);
        }
        return op.call(entity);
    }
}
