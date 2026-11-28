package cy.jdkdigital.utilitarian.common.spawnblocker;

import cy.jdkdigital.utilitarian.Config;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public enum SpawnBlockerKind
{
    THICC_TORCH,
    CRITTER_CURFEW;

    public static final SpawnBlockerKind[] VALUES = values();

    public int radius() {
        return this == THICC_TORCH ? Config.THICC_TORCH_RADIUS.getAsInt() : Config.CRITTER_CURFEW_RADIUS.getAsInt();
    }

    public boolean coversByCategory(EntityType<?> entityType) {
        boolean monster = entityType.getCategory() == MobCategory.MONSTER;
        return this == THICC_TORCH ? monster : !monster;
    }
}
