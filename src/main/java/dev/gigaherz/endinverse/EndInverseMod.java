package dev.gigaherz.endinverse;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@Mod(EndInverseMod.MODID)
public class EndInverseMod
{
    public static final String MODID = "endinverse";

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<BlockPos>>
            PLAYER_END_SPAWN = ATTACHMENT_TYPES.register("player_end_spawn", () -> AttachmentType.builder(() -> new BlockPos(10000,50,0))
            .serialize(BlockPos.CODEC.fieldOf("pos"))
            .build());

    public static final DataMapType<DimensionType, EndInverseDimensionSettings> DIMENSION_SETTINGS = DataMapType.builder(
            Identifier.fromNamespaceAndPath(MODID, "dimension_settings"),
            Registries.DIMENSION_TYPE,
            EndInverseDimensionSettings.CODEC
    ).build();

    public EndInverseMod(IEventBus modEventBus)
    {
        ATTACHMENT_TYPES.register(modEventBus);
        modEventBus.addListener(this::registerDataMapType);
    }

    private void registerDataMapType(RegisterDataMapTypesEvent ev)
    {
        ev.register(DIMENSION_SETTINGS);
    }

    private static EndInverseDimensionSettings getData(ServerLevel currentLevel, ResourceKey<Level> newDimension)
    {
        var server = currentLevel.getServer();

        var newLevel = server.getLevel(newDimension);
        if (newLevel == null)
            return null;

        var dimType = newLevel.dimensionTypeRegistration();
        var dimTypeKey = dimType.key();
        if (dimTypeKey == null)
            return null;

        return server.registryAccess()
                .lookupOrThrow(Registries.DIMENSION_TYPE)
                .getData(DIMENSION_SETTINGS, dimTypeKey);
    }

    private static @NonNull BlockPos findPortalCenter(ServerLevel currentLevel, BlockPos portalEntryPos)
    {
        var searchPos = portalEntryPos;

        if (currentLevel.getBlockState(searchPos.east()).is(Blocks.END_PORTAL_FRAME))
        {
            searchPos = searchPos.west();
        }
        else if (currentLevel.getBlockState(searchPos.west()).is(Blocks.END_PORTAL_FRAME))
        {
            searchPos = searchPos.east();
        }

        if (currentLevel.getBlockState(searchPos.north()).is(Blocks.END_PORTAL_FRAME))
        {
            searchPos = searchPos.south();
        }
        else if (currentLevel.getBlockState(searchPos.south()).is(Blocks.END_PORTAL_FRAME))
        {
            searchPos = searchPos.north();
        }

        return searchPos;
    }

    public static @NonNull BlockPos generateTargetPos(ServerLevel currentLevel, Entity entity, BlockPos portalEntryPos, ResourceKey<Level> newDimension)
    {
        var data = getData(currentLevel, newDimension);
        var offset = data != null ? data.offset() : 3000;
        var scale = data != null ? data.scale() : 1.0f;

        var searchPos = findPortalCenter(currentLevel, portalEntryPos);
        var dir = new Vec3(searchPos.getX()+0.5f, 0, searchPos.getZ()+0.5f).normalize();

        var targetPos = BlockPos.ZERO.offset(
                (int) (dir.x() * offset + searchPos.getX() * scale),
                50,
                (int) (dir.z() * offset + searchPos.getX() * scale)
        );

        if (entity instanceof Player player)
        {
            player.setData(EndInverseMod.PLAYER_END_SPAWN, targetPos);
        }
        return targetPos;
    }

    public static @Nullable Vec3 getTargetPos(Entity entity)
    {
        Vec3 targetPos = null;

        if (entity instanceof ThrownEnderpearl pearl)
            entity= pearl.getOwner();

        if (entity instanceof Player player)
            targetPos = Vec3.atCenterOf(player.getData(EndInverseMod.PLAYER_END_SPAWN));

        return targetPos;
    }

    public static Vec3 getRandomTarget(ServerLevel serverLevel, BlockPos portalEntryPos)
    {
        var origin = new Vec3(portalEntryPos.getX()+0.5f, 0, portalEntryPos.getZ()+0.5f);
        var offset = origin.length();

        var random = serverLevel.getRandom();
        var distance = random.nextFloat() * (offset - 1000) + 1000;
        var angle = random.nextFloat() * Mth.TWO_PI;

        var targetPos = new BlockPos(
                (int) (Mth.cos(angle) * distance),
                portalEntryPos.getY(),
                (int) (Mth.sin(angle) * distance)
        );

        var adjustedPos = TheEndGatewayBlockEntity.findOrCreateValidTeleportPos(serverLevel, targetPos).above();

        if (serverLevel.getBlockState(adjustedPos.below()).isAir())
            serverLevel.setBlock(adjustedPos.below(), Blocks.END_STONE.defaultBlockState(), 3);

        return Vec3.atBottomCenterOf(adjustedPos);
    }
}
