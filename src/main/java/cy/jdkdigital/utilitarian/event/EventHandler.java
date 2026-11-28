package cy.jdkdigital.utilitarian.event;

import cy.jdkdigital.utilitarian.Config;
import cy.jdkdigital.utilitarian.Utilitarian;
import cy.jdkdigital.utilitarian.logger.ContainsMessageFilter;
import cy.jdkdigital.utilitarian.logger.EndsWithMessageFilter;
import cy.jdkdigital.utilitarian.logger.RegexMessageFilter;
import cy.jdkdigital.utilitarian.common.block.LapisLampBlock;
import cy.jdkdigital.utilitarian.common.block.SolicitingCarpet;
import cy.jdkdigital.utilitarian.common.spawnblocker.SpawnBlockerData;
import cy.jdkdigital.utilitarian.common.spawnblocker.SpawnBlockerEntities;
import cy.jdkdigital.utilitarian.common.spawnblocker.SpawnBlockerKind;
import cy.jdkdigital.utilitarian.logger.StartsWithMessageFilter;
import cy.jdkdigital.utilitarian.mixin.InvokerShulker;
import cy.jdkdigital.utilitarian.module.NoSolicitingModule;
import cy.jdkdigital.utilitarian.module.SnadModule;
import cy.jdkdigital.utilitarian.module.UtilityBlockModule;
import cy.jdkdigital.utilitarian.module.UtilityItemModule;
import cy.jdkdigital.utilitarian.network.SyncMufflerData;
import cy.jdkdigital.utilitarian.util.Helper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;

import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.Tags;

import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSpawnPhantomsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.village.VillageSiegeEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.logging.log4j.LogManager;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = Utilitarian.MODID)
public class EventHandler
{
    private static final int SPAWN_BLOCKER_SWEEP_INTERVAL = 20;

    @SubscribeEvent
    static void onTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().is(Items.WIND_CHARGE)) {
            event.getToolTip().add(Component.translatable(Utilitarian.MODID + ".wind_charge.tooltip").withStyle(ChatFormatting.AQUA));
        }
        if (event.getItemStack().is(UtilityBlockModule.SOUND_MUFFLER_ITEM)) {
            event.getToolTip().add(Component.translatable(Utilitarian.MODID + ".sound_muffler.tooltip", Config.SOUND_MUFFLER_BLOCK_RANGE.get()).withStyle(ChatFormatting.AQUA));
        }
        if (event.getItemStack().is(NoSolicitingModule.NO_RAIDER_BLOCK_ITEM)) {
            event.getToolTip().add(Component.translatable(Utilitarian.MODID + ".no_raider.description").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
        }
        if (event.getItemStack().is(SnadModule.GRRASS_BLOCK_ITEM)) {
            event.getToolTip().add(Component.translatable(Utilitarian.MODID + ".grrass.description").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
        }
        if (event.getItemStack().is(SnadModule.CURSED_GRRASS_BLOCK_ITEM)) {
            event.getToolTip().add(Component.translatable(Utilitarian.MODID + ".cursed_grrass.description").withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
        }
        if (event.getItemStack().is(SnadModule.DRIT_BLOCK_ITEM)) {
            event.getToolTip().add(Component.translatable(Utilitarian.MODID + ".drit.description").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
        }
        if (event.getItemStack().is(UtilityBlockModule.REDSTONE_CLOCK_BLOCK_ITEM)) {
            event.getToolTip().add(Component.translatable("item." + Utilitarian.MODID + ".redstone_clock.description").withStyle(ChatFormatting.GOLD));
        }
        if (event.getItemStack().getItem() instanceof BlockItem blockItem) {
            if (blockItem.getBlock() instanceof LapisLampBlock) {
                event.getToolTip().add(Component.translatable("block." + Utilitarian.MODID + ".lapis_lamp.tooltip").withStyle(ChatFormatting.ITALIC, ChatFormatting.LIGHT_PURPLE));
                event.getToolTip().add(Component.translatable("block." + Utilitarian.MODID + ".lapis_lamp.tooltip2").withStyle(ChatFormatting.GREEN));
            }
            if (blockItem.getBlock() instanceof SolicitingCarpet) {
                event.getToolTip().add(Component.translatable(Utilitarian.MODID + ".soliciting_carpet.tooltip").withStyle(ChatFormatting.GOLD));
                if (blockItem.getBlock().defaultBlockState().is(NoSolicitingModule.TRAPPED_SOLICITING_CARPETS)) {
                    event.getToolTip().add(Component.translatable(Utilitarian.MODID + ".soliciting_carpet.tooltip_trapped").withStyle(ChatFormatting.DARK_RED));
                }
            }
        }
        if (event.getItemStack().is(UtilityBlockModule.THICC_TORCH_ITEM)) {
            event.getToolTip().add(Component.translatable(Utilitarian.MODID + ".thicc_torch.tooltip", Config.THICC_TORCH_RADIUS.get()).withStyle(ChatFormatting.AQUA));
        }
        if (event.getItemStack().is(UtilityBlockModule.CRITTER_CURFEW_ITEM)) {
            event.getToolTip().add(Component.translatable(Utilitarian.MODID + ".critter_curfew.tooltip", Config.CRITTER_CURFEW_RADIUS.get()).withStyle(ChatFormatting.AQUA));
        }
    }

    @SubscribeEvent
    public static void onSpawnPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (!Config.SPAWN_BLOCKER_ENABLED.get()) {
            return;
        }
        MobSpawnEvent.PositionCheck.Result current = event.getResult();
        if (current == MobSpawnEvent.PositionCheck.Result.FAIL) {
            return;
        }
        if (current == MobSpawnEvent.PositionCheck.Result.SUCCEED && !Config.SPAWN_BLOCKER_AGGRESSIVE_CHECKS.get()) {
            return;
        }
        if (Config.SPAWN_BLOCKER_ONLY_NATURAL_SPAWNS.get() && !isNaturalSpawn(event.getSpawnType())) {
            return;
        }
        SpawnBlockerData data = SpawnBlockerData.get(event.getLevel().getLevel());
        if (data != null && data.blocksSpawn(event.getEntity().getType(), Mth.floor(event.getX()), Mth.floor(event.getY()), Mth.floor(event.getZ()))) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    @SubscribeEvent
    public static void onSpawnPhantoms(PlayerSpawnPhantomsEvent event) {
        if (!Config.SPAWN_BLOCKER_ENABLED.get() || !Config.THICC_TORCH_BLOCKS_PHANTOMS.get()) {
            return;
        }
        if (event.getEntity().level() instanceof ServerLevel level) {
            SpawnBlockerData data = SpawnBlockerData.get(level);
            BlockPos pos = event.getEntity().blockPosition();
            if (data != null && data.isInRange(SpawnBlockerKind.THICC_TORCH, pos.getX(), pos.getY(), pos.getZ())
                    && SpawnBlockerEntities.isBlocked(SpawnBlockerKind.THICC_TORCH, EntityType.PHANTOM)) {
                event.setResult(PlayerSpawnPhantomsEvent.Result.DENY);
            }
        }
    }

    @SubscribeEvent
    public static void onVillageSiege(VillageSiegeEvent event) {
        if (!Config.SPAWN_BLOCKER_ENABLED.get() || !Config.THICC_TORCH_BLOCKS_VILLAGE_SIEGES.get()) {
            return;
        }
        if (event.getLevel() instanceof ServerLevel level) {
            SpawnBlockerData data = SpawnBlockerData.get(level);
            Vec3 attempt = event.getAttemptedSpawnPos();
            if (data != null && data.isInRange(SpawnBlockerKind.THICC_TORCH, Mth.floor(attempt.x), Mth.floor(attempt.y), Mth.floor(attempt.z))
                    && SpawnBlockerEntities.isBlocked(SpawnBlockerKind.THICC_TORCH, EntityType.ZOMBIE)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void sweepSpawnBlockers(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level && level.getGameTime() % SPAWN_BLOCKER_SWEEP_INTERVAL == 0 && Config.SPAWN_BLOCKER_ENABLED.get()) {
            SpawnBlockerData data = SpawnBlockerData.get(level);
            if (data != null) {
                data.sweep(level);
            }
        }
    }

    private static boolean isNaturalSpawn(EntitySpawnReason reason) {
        return reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION;
    }

    @SubscribeEvent
    static void onEntitySpawn(EntityJoinLevelEvent event) {
        if (Config.NO_SOLICITING_ENABLED.get()) {
            if (!event.loadedFromDisk() && event.getLevel() instanceof ServerLevel serverLevel && event.getEntity() instanceof LivingEntity entity) {
                if (entity.getType().builtInRegistryHolder().is(NoSolicitingModule.TRADER_BLACKLIST)) {
                    if (serverLevel.getServer().isSameThread()) {
                        if (isTraderTurnedAway(serverLevel, entity)) {
                            event.setCanceled(true);
                        }
                    } else {
                        serverLevel.getServer().execute(() -> {
                            if (isTraderTurnedAway(serverLevel, entity)) {
                                entity.discard();
                            }
                        });
                    }
                }
            }
        }
        if (Config.WIND_CHARGE_AIR_SUPPLY_ENABLED.get() && !event.getLevel().isClientSide()) {
            if (event.getEntity() instanceof WindCharge windCharge) {
                if (windCharge.getOwner() instanceof Player player && player.getAirSupply() < player.getMaxAirSupply()) {
                    player.setAirSupply(Math.min(player.getMaxAirSupply(), player.getAirSupply() + Config.WIND_CHARGE_AIR_AMOUNT.get()));
                }
            }
        }
        if (Config.CURSED_EARTH_ENABLED.get() && event.getLevel() instanceof ServerLevel serverLevel && event.getEntity() instanceof LightningBolt lightningBolt) {
            Vec3 vec3 = lightningBolt.position();
            var hitPosition = BlockPos.containing(vec3.x, vec3.y - 1.0E-6, vec3.z);
            var hitState = serverLevel.getBlockState(hitPosition);
            if (hitState.is(Blocks.LIGHTNING_ROD)) {
                hitState = serverLevel.getBlockState(hitPosition.below());
            }

            if (hitState.is(SnadModule.GRRASS_BLOCK)) {
                BlockPos.betweenClosedStream(new AABB(hitPosition).inflate(2)).forEach(pos -> {
                    if (serverLevel.getBlockState(pos).is(SnadModule.GRRASS_BLOCK)) {
                        int weight = Math.max(0, 15  - (int)pos.distSqr(hitPosition));
                        if (serverLevel.getRandom().nextInt(15) < weight) {
                            serverLevel.setBlockAndUpdate(pos, SnadModule.CURSED_GRRASS_BLOCK.get().defaultBlockState());
                        }
                    }
                });
            }
        }
    }

    @SubscribeEvent
    public static void onOutpostSpawnPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (!Config.NO_RAIDER_ENABLED.get()
                || event.getSpawnType() != EntitySpawnReason.NATURAL
                || event.getResult() != MobSpawnEvent.PositionCheck.Result.DEFAULT
                || !event.getEntity().typeHolder().is(NoSolicitingModule.RAIDER_BLACKLIST)) {
            return;
        }
        if (Helper.isInDisabledOutpost(event.getLevel().getLevel(), BlockPos.containing(event.getX(), event.getY(), event.getZ()))) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    private static boolean isTraderTurnedAway(ServerLevel level, LivingEntity entity) {
        var nearbySoliciting = Helper.locateNearbySoliciting(level, entity.blockPosition());
        if (!nearbySoliciting.isEmpty()) {
            var pos = nearbySoliciting.getFirst();
            entity.setPos(pos.getBottomCenter());
            if (level.getBlockState(pos).is(NoSolicitingModule.TRAPPED_SOLICITING_CARPETS)) {
                entity.kill(level);
            }
            return false;
        }
        return Helper.locateNearbyNoSoliciting(level, entity.blockPosition()) > 0;
    }

    public static final LongSet CLIENT_MUFFLERS = new LongOpenHashSet();

    @SubscribeEvent
    static void onSoundAtPosition(PlayLevelSoundEvent.AtPosition event) {
        if (event.getLevel() instanceof ServerLevel level && level.getServer().isSameThread()) {
            event.setCanceled(Helper.hasNearbySoundMuffler(level, BlockPos.containing(event.getPosition()), UtilityBlockModule.SOUND_MUFFLER_POI_TAG));
        }
    }

    @SubscribeEvent
    static void onSoundAtEntity(PlayLevelSoundEvent.AtEntity event) {
        if (event.getLevel() instanceof ServerLevel level && level.getServer().isSameThread()) {
            if (Helper.hasNearbySoundMuffler(level, event.getEntity().blockPosition(), UtilityBlockModule.SOUND_MUFFLER_POI_TAG)) {
                event.setCanceled(true);
            }
        }
    }

    public static boolean isMuffledOnClient(Level level, BlockPos position) {
        if (CLIENT_MUFFLERS.isEmpty()) {
            return false;
        }
        long range = Config.SOUND_MUFFLER_BLOCK_RANGE.get();
        long rangeSqr = range * range;
        LongIterator iterator = CLIENT_MUFFLERS.iterator();
        while (iterator.hasNext()) {
            BlockPos mufflerPos = BlockPos.of(iterator.nextLong());
            if (mufflerPos.distSqr(position) > rangeSqr) {
                continue;
            }
            BlockState state = level.getBlockState(mufflerPos);
            if (!state.is(UtilityBlockModule.MUFFLERS)) {
                iterator.remove();
            } else if (state.is(UtilityBlockModule.SOUND_MUFFLER)) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void canSleep(CanPlayerSleepEvent canPlayerSleepEvent) {
        if (Config.BETTER_SLEEP_ENABLED.get()) {
            if (canPlayerSleepEvent.getVanillaProblem() != null) {
                if (canPlayerSleepEvent.getVanillaProblem().equals(Player.BedSleepingProblem.TOO_FAR_AWAY)) {
                    canPlayerSleepEvent.setProblem(null);
                } else if (canPlayerSleepEvent.getVanillaProblem().equals(Player.BedSleepingProblem.NOT_SAFE)) {
                    canPlayerSleepEvent.setProblem(null);
                }
            }
        }
    }

    @SubscribeEvent
    public static void blockToolModified(BlockEvent.BlockToolModificationEvent event) {
        if (Config.HOE_PLANTING_ENABLED.get()) {
            if (!event.isSimulated() && event.getItemAbility().equals(ItemAbilities.HOE_TILL) && event.getLevel() instanceof ServerLevel level) {
                if (event.getPlayer() != null && level.getBlockState(event.getPos().above()).canBeReplaced()) {
                    ItemStack seedStack = ItemStack.EMPTY;
                    if (event.getPlayer().getOffhandItem().is(Tags.Items.SEEDS)) {
                        seedStack = event.getPlayer().getOffhandItem();
                        event.getPlayer().swing(InteractionHand.OFF_HAND);
                    } else {
                        for (int i = 0; i <= 9; i++) {
                            var slotItem = event.getPlayer().getInventory().getItem(i);
                            if (!slotItem.isEmpty() && slotItem.is(Tags.Items.SEEDS)) {
                                seedStack = slotItem;
                                event.getPlayer().swing(InteractionHand.MAIN_HAND);
                                break;
                            }
                        }
                    }
                    if (!seedStack.isEmpty() && !seedStack.is(Utilitarian.BLACKLISTED_SEEDS) && seedStack.getItem() instanceof BlockItem blockItem) {
                        final ItemStack usedSeedStack = seedStack;
                        
                        level.getServer().execute(() -> {
                            if (!usedSeedStack.isEmpty() && level.getBlockState(event.getPos()).getBlock() instanceof FarmlandBlock) {
                                var hitResult = new BlockHitResult(Vec3.ZERO, Direction.UP, event.getPos(), false);
                                blockItem.place(new BlockPlaceContext(level, event.getPlayer(), event.getContext().getHand(), usedSeedStack, hitResult));
                            }
                        });
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onSystemMessage(ClientChatReceivedEvent.System event) {
        if (Config.NO_STARTUP_MESSAGES_ENABLED.get()) {
            Config.NO_STARTUP_MESSAGES_MESSAGE_STRINGS.get().forEach(s -> {
                if (event.getMessage().getString().contains(s)) {
                    event.setCanceled(true);
                }
            });
        }
    }

    @SubscribeEvent
    public static void onLoad(FMLLoadCompleteEvent event) {
        if (Config.ENABLE_LOG_SUPPRESSOR.get()) {
            var rootLogger = LogManager.getRootLogger();
            if (rootLogger instanceof org.apache.logging.log4j.core.Logger logger) {
                logger.addFilter(new ContainsMessageFilter());
                logger.addFilter(new StartsWithMessageFilter());
                logger.addFilter(new EndsWithMessageFilter());
                logger.addFilter(new RegexMessageFilter());
            }
        }
    }

    @SubscribeEvent
    public static void onTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (Config.NO_TRAMPLE_ENABLED.get()) {
            if (!event.getEntity().getType().builtInRegistryHolder().is(Utilitarian.TRAMPLING_ENTITIES)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onBoneMeal(BonemealEvent event) {
        if (Config.FLOWER_DUPLICATION_ENABLED.get()) {
            if (event.getState().is(BlockTags.SMALL_FLOWERS)) {
                if (!event.getLevel().isClientSide()) {
                    if (event.getPlayer() != null) {
                        event.getPlayer().gameEvent(GameEvent.ITEM_INTERACT_FINISH);
                    }
                    event.getLevel().levelEvent(2011, event.getPos(), 15);
                    Block.popResource(event.getLevel(), event.getPos(), event.getState().getBlock().getCloneItemStack(event.getLevel(), event.getPos(), event.getState(), false, event.getPlayer()));
                    event.getStack().shrink(1);
                }
                event.setSuccessful(true);
            }
        }
    }

    @SubscribeEvent
    public static void chunkWatch(ChunkWatchEvent.Sent event) {
        List<String> mufflers = event.getChunk().getExistingDataOrNull(Utilitarian.MUFFLER_BLOCK_LIST);
        if (mufflers != null && !mufflers.isEmpty()) {
            PacketDistributor.sendToPlayer(event.getPlayer(), new SyncMufflerData(mufflers, event.getPos().getWorldPosition()));
        }
    }

    @SubscribeEvent
    public static void onEntityDamaged(LivingDamageEvent.Post event) {
        if (event.getEntity().level() instanceof ServerLevel && event.getEntity() instanceof Villager villager && event.getSource().is(DamageTypes.FALLING_ANVIL)) {
            if (!villager.getVillagerData().profession().is(VillagerProfession.NITWIT)) {
                villager.setVillagerData(villager.getVillagerData().withProfession(villager.level().registryAccess(), VillagerProfession.NITWIT));
                villager.releasePoi(MemoryModuleType.JOB_SITE);
            }
        }
    }

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.EntityInteract event) {
        if (event.getItemStack().is(Utilitarian.NITWIT_CONVERT) && event.getTarget() instanceof Villager villager && villager.getVillagerData().profession().is(VillagerProfession.NITWIT)) {
            villager.setVillagerData(villager.getVillagerData().withProfession(villager.level().registryAccess(), VillagerProfession.NONE));
        }

        if (!event.getLevel().isClientSide() && event.getItemStack().is(Items.BUCKET) && event.getTarget() instanceof Slime slime && slime.getSize() == 1) {
            event.getItemStack().shrink(1);
            event.getEntity().addItem(UtilityItemModule.SLIME_BUCKET.get().getDefaultInstance());
            event.getTarget().discard();
        }

        if (Config.SHULKER_DYEING_ENABLED.get() && event.getItemStack().getItem() instanceof DyeItem && event.getTarget() instanceof Shulker shulker) {
            DyeColor color = event.getItemStack().get(net.minecraft.core.component.DataComponents.DYE);
            DyeColor current = shulker.getColor();
            DyeColor effective = current != null ? current : DyeColor.PURPLE;
            if (color != null && effective != color) {
                if (!event.getLevel().isClientSide()) {
                    ((InvokerShulker) (Object) shulker).utilitarian$setVariant(Optional.of(color));
                    if (!event.getEntity().getAbilities().instabuild) {
                        event.getItemStack().shrink(1);
                    }
                    shulker.level().playSound(null, shulker.blockPosition(), SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
                }
                event.getEntity().swing(event.getHand());
                event.setCanceled(true);
            }
        }
    }
}
