package cy.jdkdigital.utilitarian.util;

import cy.jdkdigital.utilitarian.Config;
import cy.jdkdigital.utilitarian.common.item.RestrainingOrder;
import cy.jdkdigital.utilitarian.integration.CuriosIntegration;
import cy.jdkdigital.utilitarian.module.NoSolicitingModule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiSection;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class Helper
{
    public static int locateNearbyNoSoliciting(ServerLevel level, BlockPos spawnPosition) {
        PoiManager poiManager = level.getPoiManager();
        Stream<PoiRecord> stream = poiManager.getInRange((poi) -> poi.is(NoSolicitingModule.NO_SOLICITING_POI_TAG), spawnPosition, Config.NO_SOLICITING_BANNER_CHUNK_RANGE.get() * 16, PoiManager.Occupancy.ANY);
        var posList = stream.map(PoiRecord::getPos).filter(blockPos -> level.getBlockState(blockPos).is(NoSolicitingModule.NO_SOLICITING_BANNER.get()) || level.getBlockState(blockPos).is(NoSolicitingModule.NO_SOLICITING_WALL_BANNER.get())).toList();
        if (!posList.isEmpty()) {
            return posList.size();
        }
        var range = Config.NO_SOLICITING_PLAYER_CHUNK_RANGE.get() * 16D;
        List<Player> players = level.getEntitiesOfClass(Player.class, (new AABB(new BlockPos(spawnPosition))).inflate(range, range, range)).stream().filter(player -> {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) { ItemStack itemStack = player.getInventory().getItem(i);
                if (RestrainingOrder.isEnabledRestrainingOrder(itemStack)) {
                    return true;
                }
            }
            if (ModList.get().isLoaded("curios")) {
                return CuriosIntegration.hasRestrainingOrder(player);
            }
            return false;
        }).toList();
        return players.size();
    }

    public static List<BlockPos> locateNearbySoliciting(ServerLevel level, BlockPos sourcePos) {
        if (!level.isLoaded(sourcePos)) return new ArrayList<>();
        PoiManager poiManager = level.getPoiManager();
        Stream<PoiRecord> stream = poiManager.getInRange((poi) -> poi.is(NoSolicitingModule.SOLICITING_POI_TAG), sourcePos, Config.SOLICITING_CARPET_CHUNK_RANGE.get() * 16, PoiManager.Occupancy.ANY);
        return stream.map(PoiRecord::getPos)
                .sorted(Comparator.comparingDouble((vec) -> vec.distSqr(sourcePos))).toList();
    }

    public static boolean hasNearbySoundMuffler(ServerLevel level, BlockPos center, TagKey<PoiType> poiTag) {
        if (!level.isLoaded(center)) {
            return false;
        }
        return hasPoiInRange(level, center, Config.SOUND_MUFFLER_BLOCK_RANGE.get(), poi -> poi.is(poiTag));
    }

    public static boolean isInDisabledOutpost(ServerLevel level, BlockPos pos) {
        Optional<HolderSet.Named<Structure>> outposts = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(NoSolicitingModule.RAIDER_OUTPOSTS);
        if (outposts.isEmpty()) {
            return false;
        }
        StructureManager structureManager = level.structureManager();
        for (Holder<Structure> outpost : outposts.get()) {
            StructureStart start = structureManager.getStructureAt(pos, outpost.value());
            if (start.isValid() && hasPoiInBox(level, start.getBoundingBox(), poi -> poi.is(NoSolicitingModule.NO_RAIDER_POI.getKey()))) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasPoiInRange(ServerLevel level, BlockPos center, int radius, Predicate<Holder<PoiType>> predicate) {
        long radiusSqr = (long) radius * radius;
        BoundingBox cube = new BoundingBox(
                center.getX() - radius, center.getY() - radius, center.getZ() - radius,
                center.getX() + radius, center.getY() + radius, center.getZ() + radius);
        return anyPoiIn(level, cube, predicate, pos -> pos.distSqr(center) <= radiusSqr);
    }

    public static boolean hasPoiInBox(ServerLevel level, BoundingBox box, Predicate<Holder<PoiType>> predicate) {
        return anyPoiIn(level, box, predicate, box::isInside);
    }

    private static boolean anyPoiIn(ServerLevel level, BoundingBox box, Predicate<Holder<PoiType>> predicate, Predicate<BlockPos> where) {
        PoiManager poiManager = level.getPoiManager();
        int minX = SectionPos.blockToSectionCoord(box.minX());
        int maxX = SectionPos.blockToSectionCoord(box.maxX());
        int minY = Math.max(SectionPos.blockToSectionCoord(box.minY()), level.getMinSectionY());
        int maxY = Math.min(SectionPos.blockToSectionCoord(box.maxY()), level.getMaxSectionY());
        int minZ = SectionPos.blockToSectionCoord(box.minZ());
        int maxZ = SectionPos.blockToSectionCoord(box.maxZ());
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    Optional<PoiSection> section = poiManager.getOrLoad(SectionPos.asLong(x, y, z));
                    if (section.isPresent() && section.get().getRecords(predicate, PoiManager.Occupancy.ANY)
                            .anyMatch(record -> where.test(record.getPos()))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
