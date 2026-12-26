package dev.gigaherz.endinverse.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.gigaherz.endinverse.EndInverseMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.EndPortalBlock;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EndPortalBlock.class)
public class EndPortalBlockMixin
{
    @WrapOperation(method="getPortalDestination(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/portal/DimensionTransition;",
            at=@At(value = "FIELD", opcode = Opcodes.GETSTATIC, target = "Lnet/minecraft/server/level/ServerLevel;END_SPAWN_POINT:Lnet/minecraft/core/BlockPos;"))
    public BlockPos endinverse$getPortalDestination$swapDestination(
            Operation<BlockPos> original,
            @Local(argsOnly = true, ordinal = 0) ServerLevel currentLevel,
            @Local(argsOnly = true, ordinal = 0) Entity entity,
            @Local(argsOnly = true, ordinal = 0) BlockPos portalEntryPos)
    {
        return EndInverseMod.generateTargetPos(currentLevel, entity, portalEntryPos);
    }
}
