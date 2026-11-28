package cy.jdkdigital.utilitarian.common.spawnblocker;

import cy.jdkdigital.utilitarian.Config;
import cy.jdkdigital.utilitarian.Utilitarian;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.Set;

public class SpawnBlockerEntities
{
    private static volatile Set<EntityType<?>> thiccTorchBlocked = Set.of();
    private static volatile Set<EntityType<?>> critterCurfewBlocked = Set.of();

    public static void buildFromRegistry() {
        install(List.of(), List.of());
    }

    public static void applyConfigOverrides() {
        install(Config.THICC_TORCH_ENTITY_OVERRIDES.get(), Config.CRITTER_CURFEW_ENTITY_OVERRIDES.get());
    }

    public static boolean isBlocked(SpawnBlockerKind kind, EntityType<?> entityType) {
        return (kind == SpawnBlockerKind.THICC_TORCH ? thiccTorchBlocked : critterCurfewBlocked).contains(entityType);
    }

    private static void install(List<? extends String> thiccTorchOverrides, List<? extends String> critterCurfewOverrides) {
        Set<EntityType<?>> torch = new ReferenceOpenHashSet<>();
        Set<EntityType<?>> curfew = new ReferenceOpenHashSet<>();
        for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            if (SpawnBlockerKind.THICC_TORCH.coversByCategory(entityType)) {
                torch.add(entityType);
            } else {
                curfew.add(entityType);
            }
        }
        applyOverrides(SpawnBlockerKind.THICC_TORCH, torch, thiccTorchOverrides);
        applyOverrides(SpawnBlockerKind.CRITTER_CURFEW, curfew, critterCurfewOverrides);
        thiccTorchBlocked = torch;
        critterCurfewBlocked = curfew;
    }

    private static void applyOverrides(SpawnBlockerKind kind, Set<EntityType<?>> blocked, List<? extends String> overrides) {
        for (String entry : overrides) {
            if (entry == null || entry.length() < 2) {
                warn(kind, entry, "it must be a + or a - followed by an entity id");
                continue;
            }
            char prefix = entry.charAt(0);
            if (prefix != '+' && prefix != '-') {
                warn(kind, entry, "it must start with a + or a -");
                continue;
            }
            Identifier id = Identifier.tryParse(entry.substring(1).trim());
            if (id == null) {
                warn(kind, entry, "the entity id is malformed");
                continue;
            }
            if (!BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
                warn(kind, entry, "no entity is registered as " + id);
                continue;
            }
            EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getValue(id);
            if (entityType == null) {
                warn(kind, entry, "no entity is registered as " + id);
                continue;
            }
            if (prefix == '+') {
                blocked.add(entityType);
            } else {
                blocked.remove(entityType);
            }
        }
    }

    private static void warn(SpawnBlockerKind kind, String entry, String reason) {
        Utilitarian.LOGGER.warn("Skipping {} entity override '{}', {}", kind, entry, reason);
    }
}
