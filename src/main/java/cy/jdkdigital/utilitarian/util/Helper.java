package cy.jdkdigital.utilitarian.util;

import cy.jdkdigital.utilitarian.Config;
import cy.jdkdigital.utilitarian.common.item.RestrainingOrder;
import cy.jdkdigital.utilitarian.integration.CuriosIntegration;
import cy.jdkdigital.utilitarian.module.NoSolicitingModule;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

public class Helper
{
    @Unmodifiable
    public static List<BlockPos> locateNearbyPois(ServerLevel level, BlockPos sourcePos, Predicate<Holder<PoiType>> typePredicate, @Nullable Predicate<PoiRecord> recordPredicate, int distance, int limit) {
        if (!level.isLoaded(sourcePos)) {
            return ObjectLists.emptyList();
        }

        PoiManager poiManager = level.getPoiManager();
        Iterator<PoiRecord> iter = poiManager.getInRange(typePredicate, sourcePos, distance, PoiManager.Occupancy.ANY).iterator();

        if (limit == 1 && iter.hasNext()) {
            return ObjectLists.singleton(iter.next().getPos());
        }

        List<BlockPos> list = new ArrayList<>();
        while ((limit <= 0 || list.size() < limit) && iter.hasNext()) {
            var poi = iter.next();
            if (recordPredicate == null || recordPredicate.test(poi)) {
                list.add(poi.getPos());
            }
        }

        if (list.size() > 1) {
            list.sort(Comparator.comparingDouble(vec -> vec.distSqr(sourcePos)));
        }

        return Collections.unmodifiableList(list);
    }

    public static boolean hasNearbyNoSoliciting(ServerLevel level, BlockPos spawnPosition) {
        List<BlockPos> pois = locateNearbyPois(level, spawnPosition, (poi) -> poi.is(NoSolicitingModule.NO_SOLICITING_POI_TAG), (record) -> {
            var state = level.getBlockState(record.getPos());
            return state.is(NoSolicitingModule.NO_SOLICITING_BANNER.get()) || state.is(NoSolicitingModule.NO_SOLICITING_WALL_BANNER.get());
        }, Config.NO_SOLICITING_BANNER_CHUNK_RANGE.get() * 16, 1);

        if (!pois.isEmpty()) {
            return true;
        }

        var aabb = new AABB(spawnPosition).inflate(Config.NO_SOLICITING_PLAYER_CHUNK_RANGE.get() * 16D);
        for (Player player : level.players()) {
            if (!aabb.contains(player.position())) {
                continue;
            }

            for (ItemStack itemStack : player.getInventory().items) {
                if (itemStack.is(NoSolicitingModule.RESTRAINING_ORDER) && RestrainingOrder.isEnabledRestrainingOrder(itemStack)) {
                    return true;
                }
            }

            if (ModList.get().isLoaded("curios") && CuriosIntegration.hasRestrainingOrder(player)) {
                return true;
            }
        }

        return false;
    }

    @Unmodifiable
    public static List<BlockPos> locateNearbySoliciting(ServerLevel level, BlockPos sourcePos, int limit) {
        return locateNearbyPois(level, sourcePos, (poi) -> poi.is(NoSolicitingModule.SOLICITING_POI_TAG), null, Config.SOLICITING_CARPET_CHUNK_RANGE.get() * 16, limit);
    }

    @Unmodifiable
    public static List<BlockPos> locateNearbySoundMuffler(ServerLevel level, BlockPos sourcePos, TagKey<PoiType> poiTag, int limit) {
        return locateNearbyPois(level, sourcePos, (poi) -> poi.is(poiTag), null, Config.SOUND_MUFFLER_BLOCK_RANGE.get(), limit);
    }

    @Unmodifiable
    public static List<BlockPos> locateNearbyNoRaider(ServerLevel level, BlockPos sourcePos, int limit) {
        return locateNearbyPois(level, sourcePos, (poi) -> poi.is(NoSolicitingModule.NO_RAIDER_POI.getKey()), null, 200 * 16, limit);
    }

    public static boolean hasNearbySoundMuffler(ServerLevel level, BlockPos sourcePos, TagKey<PoiType> poiTag) {
        return !locateNearbySoundMuffler(level, sourcePos, poiTag, 1).isEmpty();
    }

    public static boolean hasNearbyNoRaider(ServerLevel level, BlockPos sourcePos) {
        return !locateNearbyNoRaider(level, sourcePos, 1).isEmpty();
    }
}
