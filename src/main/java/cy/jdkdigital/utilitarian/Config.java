package cy.jdkdigital.utilitarian;

import cy.jdkdigital.utilitarian.common.spawnblocker.SpawnBlockerEntities;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

@EventBusSubscriber(modid = Utilitarian.MODID)
public class Config
{

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event)
    {
        if (event.getConfig().getType() == ModConfig.Type.SERVER && SERVER_SPEC.isLoaded()) {
            SpawnBlockerEntities.applyConfigOverrides();
        }
    }

    private static final ModConfigSpec.Builder CLIENT_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue POTION_EFFECT_TRANSPARENCY = CLIENT_BUILDER
            .comment("Potions effect stink lines transparency in first person").defineInRange("potionEffectTransparency", 0.2d, 0d, 1d);

    public static final ModConfigSpec.BooleanValue COLORFUL_HEARTS_ENABLED = CLIENT_BUILDER
            .comment("Recolor hearts instead of stacking them on extra rows when max health exceeds 20.").define("colorfulHeartsEnabled", true);
    public static final ModConfigSpec.BooleanValue OVERLOADED_ARMOR_BAR_ENABLED = CLIENT_BUILDER
            .comment("Recolor the armor bar to indicate tiers instead of stacking it on extra rows when armor exceeds 20.").define("overloadedArmorBarEnabled", true);
    public static final ModConfigSpec.BooleanValue TAB_LIST_HEARTS_ENABLED = CLIENT_BUILDER
            .comment("Recolor hearts in the multiplayer player list (tab list) instead of letting them shrink/overflow when player health exceeds 20.").define("tabListHeartsEnabled", true);

    static ModConfigSpec CLIENT_SPEC = CLIENT_BUILDER.build();

    private static final ModConfigSpec.Builder COMMON_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue NO_STARTUP_MESSAGES_ENABLED = COMMON_BUILDER
            .comment("Enable No Startup Messages module").define("noStartupMessagesEnabled", true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> NO_STARTUP_MESSAGES_MESSAGE_STRINGS = COMMON_BUILDER
            .comment("A list of word sequences that if contained in a message will be stopped.")
            .defineListAllowEmpty("noStartupMessagesMessages", List.of("This game is using an alpha build of Ender IO"), String::new, o -> true);

    public static final ModConfigSpec.BooleanValue DISABLE_RECIPE_ADVANCEMENTS = COMMON_BUILDER
            .comment("Disable recipe advancements").define("disableRecipeAdvancements", true);

    public static final ModConfigSpec.BooleanValue DING_DONG_ENABLED = COMMON_BUILDER
            .comment("Enable startup ding sound").define("enableDingDongStartupSound", true);
    public static final ModConfigSpec.ConfigValue<String> DING_DONG_SOUND = COMMON_BUILDER
            .comment("Name of sound to play. Default is entity.experience_orb.pickup").define("dingDongSound", "entity.experience_orb.pickup");

    public static final ModConfigSpec.BooleanValue ENABLE_LOG_SUPPRESSOR = COMMON_BUILDER
            .comment("Enable log supressor").define("logSuppressorEnabled", false);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> LOG_SUPPRESSOR_MESSAGES_STARTS_WITH_STRINGS = COMMON_BUILDER
            .comment("A list of word sequences that if a log message starts with will be stopped.")
            .defineListAllowEmpty("logSuppressorStartsWithMessages", List.of(), String::new, o -> true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> LOG_SUPPRESSOR_MESSAGES_ENDS_WITH_STRINGS = COMMON_BUILDER
            .comment("A list of word sequences that if a log message ends with will be stopped.")
            .defineListAllowEmpty("logSuppressorEndsWithMessages", List.of(), String::new, o -> true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> LOG_SUPPRESSOR_MESSAGES_CONTAINS_STRINGS = COMMON_BUILDER
            .comment("A list of word sequences that if contained in a log message will be stopped.")
            .defineListAllowEmpty("logSuppressorContainsMessages", List.of(), String::new, o -> true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> LOG_SUPPRESSOR_MESSAGES_REGEX_STRINGS = COMMON_BUILDER
            .comment("A list of regex that if a log message matches it will be stopped. Don't use this if you don't know what you're doing.")
            .defineListAllowEmpty("logSuppressorRegexMessages", List.of(), String::new, o -> true);

    static ModConfigSpec COMMON_SPEC = COMMON_BUILDER.build();


    private static final ModConfigSpec.Builder SERVER_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue NO_SOLICITING_ENABLED = SERVER_BUILDER
            .comment("Enable No Soliciting module").define("noSolicitingEnabled", true);
    public static final ModConfigSpec.IntValue NO_SOLICITING_BANNER_CHUNK_RANGE = SERVER_BUILDER
            .comment("Range in chunks for no soliciting banner.")
            .defineInRange("noSolicitingChunkRangeBanner", 6, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue NO_SOLICITING_PLAYER_CHUNK_RANGE = SERVER_BUILDER
            .comment("Range in chunks for players holding a restraining order.")
            .defineInRange("noSolicitingChunkRangePlayer", 6, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue SOLICITING_CARPET_CHUNK_RANGE = SERVER_BUILDER
            .comment("Range in chunks for players holding a restraining order.")
            .defineInRange("noSolicitingChunkRangeCarpet", 6, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.BooleanValue NO_RAIDER_ENABLED = SERVER_BUILDER
            .comment("Enable No Raider module").define("noRaiderEnabled", true);

    public static final ModConfigSpec.IntValue SOUND_MUFFLER_BLOCK_RANGE = SERVER_BUILDER
            .comment("Block range for muffling sounds with the sound muffler.")
            .defineInRange("soundMufflerBlockRange", 8, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue MAGNET_RANGE = SERVER_BUILDER
            .comment("How many blocks below a magnet it reaches, both to lift a block and to catch falling and rising blocks.")
            .defineInRange("magnetRange", 9, 1, 256);

    public static final ModConfigSpec.BooleanValue HOE_PLANTING_ENABLED = SERVER_BUILDER
            .comment("Enable Hoe planting module").define("hoePlantingEnabled", true);

    public static final ModConfigSpec.IntValue SNAD_ADDITIONAL_HEIGHT = SERVER_BUILDER
            .comment("Additional height for sugar cane and cactus when growing on snad").defineInRange("additionalGrowthHeight", 3, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue SNAD_GROWTH_MULTIPLIER = SERVER_BUILDER
            .comment("How many extra growth ticks to apply when on snad").defineInRange("additionalGrowthTicks", 5, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue SNAD_DRIT_DAMAGE = SERVER_BUILDER
            .comment("Damage done by drit when you step on it").defineInRange("dritDamage", 2.0, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue FLUID_HOPPER_TICK_RATE = SERVER_BUILDER
            .comment("Tick rate for the fluid hopper. Lower number is faster ticking.").defineInRange("fluidHopperTickRate", 10, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue REDSTONE_CLOCK_MIN_FREQUENCY = SERVER_BUILDER
            .comment("Minimum tick rate for the redstone clock. Set this higher if you're worried about performance.").defineInRange("minimumRedstoneClockTick", 5, 1, 24);

    public static final ModConfigSpec.BooleanValue BETTER_SLEEP_ENABLED = SERVER_BUILDER
            .comment("Get rid of the \"too far away\" and \"there are monsters nearby\" errors when trying to sleep.").define("betterSleepEnabled", true);

    public static final ModConfigSpec.BooleanValue NO_TRAMPLE_ENABLED = SERVER_BUILDER
            .comment("Enable No Trampling module").define("noTramplingEnabled", true);

    public static final ModConfigSpec.BooleanValue FLOWER_DUPLICATION_ENABLED = SERVER_BUILDER
            .comment("Enable Flower Duplication. Duplicate small flowers when bonemealed just like tall flowers").define("flowerDuplicationEnabled", true);

    public static final ModConfigSpec.BooleanValue DESPAWN_WHEN_HOLDING_ITEMS_ENABLED = SERVER_BUILDER
            .comment("Enable to let mobs despawn despite them holding items").define("despawnWhenHoldingItems", true);

    public static final ModConfigSpec.BooleanValue WIND_CHARGE_AIR_SUPPLY_ENABLED = SERVER_BUILDER
            .comment("When true using a wind charge will replenish some of the players air supply").define("windChargeAirSupplyEnabled", true);
    public static final ModConfigSpec.IntValue WIND_CHARGE_AIR_AMOUNT = SERVER_BUILDER
            .comment("How much air should a charge refill. Full air supply for a player is 300.").defineInRange("windChargeAirAmount", 100, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.BooleanValue CURSED_EARTH_ENABLED = SERVER_BUILDER
            .comment("Enable Cursed Earth module").define("cursedEarthEnabled", true);

    public static final ModConfigSpec.BooleanValue SHULKER_DYEING_ENABLED = SERVER_BUILDER
            .comment("Allow using a dye on a shulker to change its color variant.").define("shulkerDyeingEnabled", true);

    public static final ModConfigSpec.BooleanValue FAST_LEAF_DECAY_ENABLED = SERVER_BUILDER
            .comment("Speed up leaf decay when a nearby log is broken.").define("fastLeafDecayEnabled", true);
    public static final ModConfigSpec.IntValue FAST_LEAF_DECAY_RADIUS = SERVER_BUILDER
            .comment("Radius around a broken log to schedule leaf decay ticks. Vanilla leaves decay at distance 7 from a log, so 6 covers all of them.")
            .defineInRange("fastLeafDecayRadius", 6, 1, 16);
    public static final ModConfigSpec.IntValue FAST_LEAF_DECAY_MAX_DELAY = SERVER_BUILDER
            .comment("Maximum random delay (in ticks) for each scheduled leaf decay. Each leaf picks a delay between 1 and this value so decay looks staggered. 20 ticks = 1 second.")
            .defineInRange("fastLeafDecayMaxDelay", 40, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.BooleanValue SPAWN_BLOCKER_ENABLED = SERVER_BUILDER
            .comment("Enable the Thicc Torch and Critter Curfew spawn blocking module.").define("spawnBlockerEnabled", true);
    public static final ModConfigSpec.IntValue THICC_TORCH_RADIUS = SERVER_BUILDER
            .comment("How far a Thicc Torch keeps hostile mobs away, in blocks. The distance is measured on each axis on its own, so the protected area is a cube: a radius of 64 covers a 129x129x129 box with the torch in the middle.")
            .defineInRange("thiccTorchRadius", 64, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue CRITTER_CURFEW_RADIUS = SERVER_BUILDER
            .comment("How far a Critter Curfew keeps non hostile mobs away, in blocks. Measured the same way as the Thicc Torch radius.")
            .defineInRange("critterCurfewRadius", 64, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.BooleanValue SPAWN_BLOCKER_ONLY_NATURAL_SPAWNS = SERVER_BUILDER
            .comment("Only stop mobs that appear on their own. Leave this on and mob spawners, spawn eggs, breeding and commands keep working inside the radius. Turn it off to stop mob spawners as well.")
            .define("spawnBlockerOnlyNaturalSpawns", true);
    public static final ModConfigSpec.BooleanValue THICC_TORCH_BLOCKS_PHANTOMS = SERVER_BUILDER
            .comment("Let the Thicc Torch stop the phantoms that come for players who have not slept. Phantoms do not go through the normal spawn check, so they need their own switch.")
            .define("thiccTorchBlocksPhantoms", true);
    public static final ModConfigSpec.BooleanValue THICC_TORCH_BLOCKS_VILLAGE_SIEGES = SERVER_BUILDER
            .comment("Let the Thicc Torch stop zombie sieges that would start inside its radius.")
            .define("thiccTorchBlocksVillageSieges", true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> THICC_TORCH_ENTITY_OVERRIDES = SERVER_BUILDER
            .comment("Changes to the list of mobs the Thicc Torch stops. Out of the box it stops every hostile mob, including hostile mobs added by other mods.",
                    "Write one entity id per entry, with a + in front to also stop that mob or a - in front to let it spawn again.",
                    "For example \"+minecraft:bat\" makes the torch stop bats as well, and \"-minecraft:creeper\" lets creepers spawn inside it again.",
                    "Entries that are not a valid entity id are written to the log and ignored.")
            .defineListAllowEmpty("thiccTorchEntityOverrides", List.of(), String::new, o -> true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CRITTER_CURFEW_ENTITY_OVERRIDES = SERVER_BUILDER
            .comment("Changes to the list of mobs the Critter Curfew stops. Out of the box it stops every mob that is not hostile: animals, bats, squid and the like, including ones added by other mods.",
                    "Same syntax as the Thicc Torch list: \"+minecraft:zombie\" also stops zombies, \"-minecraft:cow\" lets cows spawn again.",
                    "Entries that are not a valid entity id are written to the log and ignored.")
            .defineListAllowEmpty("critterCurfewEntityOverrides", List.of(), String::new, o -> true);
    public static final ModConfigSpec.BooleanValue SPAWN_BLOCKER_AGGRESSIVE_CHECKS = SERVER_BUILDER
            .comment("Also stop spawns that another mod has gone out of its way to allow. Only turn this on in a pack where something else forces mobs to spawn inside the radius anyway.")
            .define("spawnBlockerAggressiveChecks", false);

    static ModConfigSpec SERVER_SPEC = SERVER_BUILDER.build();
}
