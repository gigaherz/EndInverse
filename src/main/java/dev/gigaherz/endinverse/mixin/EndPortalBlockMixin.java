package dev.gigaherz.endinverse.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.gigaherz.endinverse.EndInverseMod;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EndPortalBlock.class)
public class EndPortalBlockMixin
{
    @WrapOperation(method="getPortalDestination(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/portal/TeleportTransition;",
            at=@At(value = "FIELD", opcode = Opcodes.GETSTATIC, target = "Lnet/minecraft/server/level/ServerLevel;END_SPAWN_POINT:Lnet/minecraft/core/BlockPos;"))
    public BlockPos endinverse$getPortalDestination$swapDestination(
            Operation<BlockPos> original,
            @Local(argsOnly = true, name = "currentLevel") ServerLevel currentLevel,
            @Local(argsOnly = true, name = "entity") Entity entity,
            @Local(argsOnly = true, name = "portalEntryPos") BlockPos portalEntryPos,
            @Local(name = "newDimension") ResourceKey<Level> newDimension)
    {
        return EndInverseMod.generateTargetPos(currentLevel, entity, portalEntryPos, newDimension);
    }
}
