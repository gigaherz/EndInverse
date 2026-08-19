package dev.gigaherz.endinverse;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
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

import java.util.Objects;

@Mod(EndInverseMod.MODID)
public class EndInverseMod
{
    public static final String MODID = "endinverse";

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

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

    public static @NonNull BlockPos generateTargetPos(Entity entity, BlockPos portalEntryPos, ResourceKey<Level> newDimension)
    {
        int offset = 3000;
        float scale = 1.0f;

        var server = entity.level().getServer();
        if (server != null)
        {
            var newLevel = server.getLevel(newDimension);
            if (newLevel != null)
            {
                var dimType = newLevel.dimensionTypeRegistration();
                var dimTypeKey = dimType.getKey();
                if (dimTypeKey != null)
                {
                    var data = server.registryAccess().lookupOrThrow(Registries.DIMENSION_TYPE).getData(DIMENSION_SETTINGS, dimTypeKey);
                    if (data != null)
                    {
                        offset = data.offset();
                        scale = data.scale();
                    }
                }
            }
        }

        var dir = new Vec3(portalEntryPos.getX()+0.5f, 0, portalEntryPos.getZ()+0.5f).normalize();

        var targetPos = BlockPos.ZERO.offset(
                (int) (dir.x() * offset + portalEntryPos.getX() * scale),
                50,
                (int) (dir.z() * offset + portalEntryPos.getX() * scale)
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
}
