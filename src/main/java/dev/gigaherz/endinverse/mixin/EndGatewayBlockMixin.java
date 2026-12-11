package dev.gigaherz.endinverse.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.gigaherz.endinverse.EndInverseMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.EndGatewayBlock;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EndGatewayBlock.class)
public class EndGatewayBlockMixin
{
    @WrapOperation(method="getPortalDestination(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/portal/TeleportTransition;",
            at=@At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/TheEndGatewayBlockEntity;getPortalPosition(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/Vec3;"))
    public Vec3 endinverse$getPortalDestination$randomizeDestination(
            TheEndGatewayBlockEntity instance,
            ServerLevel currentLevel, BlockPos portalEntryPos,
            Operation<Vec3> original,
            @Local(argsOnly = true, name = "entity") Entity entity)
    {
        Vec3 targetPos = EndInverseMod.getRandomTarget(currentLevel, portalEntryPos);
        return targetPos != null ? targetPos : original.call(instance, currentLevel, portalEntryPos);
    }
}
