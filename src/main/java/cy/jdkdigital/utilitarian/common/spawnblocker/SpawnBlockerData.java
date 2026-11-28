package cy.jdkdigital.utilitarian.common.spawnblocker;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import cy.jdkdigital.utilitarian.Utilitarian;
import cy.jdkdigital.utilitarian.common.block.SpawnBlockerBlock;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SpawnBlockerData extends SavedData
{
    private static final long[] NO_POSITIONS = new long[0];

    public static final Codec<SpawnBlockerData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockPos.CODEC.listOf().optionalFieldOf("thicc_torches", List.of()).forGetter(data -> data.listPositions(SpawnBlockerKind.THICC_TORCH)),
            BlockPos.CODEC.listOf().optionalFieldOf("critter_curfews", List.of()).forGetter(data -> data.listPositions(SpawnBlockerKind.CRITTER_CURFEW))
    ).apply(instance, SpawnBlockerData::new));

    public static final SavedDataType<SpawnBlockerData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Utilitarian.MODID, "spawn_blockers"), SpawnBlockerData::new, CODEC);

    private final LongOpenHashSet[] positions = new LongOpenHashSet[SpawnBlockerKind.VALUES.length];

    private final long[][] snapshots = new long[SpawnBlockerKind.VALUES.length][];

    private final BlockPos.MutableBlockPos sweepCursor = new BlockPos.MutableBlockPos();

    public SpawnBlockerData() {
        for (SpawnBlockerKind kind : SpawnBlockerKind.VALUES) {
            this.positions[kind.ordinal()] = new LongOpenHashSet();
            this.snapshots[kind.ordinal()] = NO_POSITIONS;
        }
    }

    private SpawnBlockerData(List<BlockPos> thiccTorches, List<BlockPos> critterCurfews) {
        this();
        load(SpawnBlockerKind.THICC_TORCH, thiccTorches);
        load(SpawnBlockerKind.CRITTER_CURFEW, critterCurfews);
    }

    public static @Nullable SpawnBlockerData get(ServerLevel level) {
        return level.getDataStorage().get(TYPE);
    }

    public static SpawnBlockerData getOrCreate(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public void add(SpawnBlockerKind kind, BlockPos pos) {
        if (this.positions[kind.ordinal()].add(pos.asLong())) {
            refreshSnapshot(kind);
            this.setDirty();
        }
    }

    public void remove(SpawnBlockerKind kind, BlockPos pos) {
        if (this.positions[kind.ordinal()].remove(pos.asLong())) {
            refreshSnapshot(kind);
            this.setDirty();
        }
    }

    public boolean blocksSpawn(EntityType<?> entityType, int x, int y, int z) {
        for (SpawnBlockerKind kind : SpawnBlockerKind.VALUES) {
            if (isInRange(kind, x, y, z) && SpawnBlockerEntities.isBlocked(kind, entityType)) {
                return true;
            }
        }
        return false;
    }

    public boolean isInRange(SpawnBlockerKind kind, int x, int y, int z) {
        long[] snapshot = this.snapshots[kind.ordinal()];
        if (snapshot.length == 0) {
            return false;
        }
        int radius = kind.radius();
        for (long packed : snapshot) {
            if (Math.abs(BlockPos.getX(packed) - x) <= radius
                    && Math.abs(BlockPos.getY(packed) - y) <= radius
                    && Math.abs(BlockPos.getZ(packed) - z) <= radius) {
                return true;
            }
        }
        return false;
    }

    public void sweep(ServerLevel level) {
        for (SpawnBlockerKind kind : SpawnBlockerKind.VALUES) {
            boolean removedAny = false;
            for (long packed : this.snapshots[kind.ordinal()]) {
                this.sweepCursor.set(packed);
                if (!level.isLoaded(this.sweepCursor)) {
                    continue;
                }
                if (level.getBlockState(this.sweepCursor).getBlock() instanceof SpawnBlockerBlock blocker && blocker.getKind() == kind) {
                    continue;
                }
                this.positions[kind.ordinal()].remove(packed);
                removedAny = true;
            }
            if (removedAny) {
                refreshSnapshot(kind);
                this.setDirty();
            }
        }
    }

    private void load(SpawnBlockerKind kind, List<BlockPos> stored) {
        LongOpenHashSet set = this.positions[kind.ordinal()];
        for (BlockPos pos : stored) {
            set.add(pos.asLong());
        }
        refreshSnapshot(kind);
    }

    private void refreshSnapshot(SpawnBlockerKind kind) {
        LongOpenHashSet set = this.positions[kind.ordinal()];
        this.snapshots[kind.ordinal()] = set.isEmpty() ? NO_POSITIONS : set.toLongArray();
    }

    private List<BlockPos> listPositions(SpawnBlockerKind kind) {
        long[] snapshot = this.snapshots[kind.ordinal()];
        List<BlockPos> list = new ArrayList<>(snapshot.length);
        for (long packed : snapshot) {
            list.add(BlockPos.of(packed));
        }
        return list;
    }
}
