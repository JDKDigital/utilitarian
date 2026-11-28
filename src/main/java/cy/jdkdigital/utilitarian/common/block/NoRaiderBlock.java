package cy.jdkdigital.utilitarian.common.block;

import net.minecraft.world.level.block.Block;

/**
 * Placed inside a pillager outpost, stops the outpost from spawning pillagers. The check lives in
 * the spawn position handler, which finds the block through its POI.
 */
public class NoRaiderBlock extends Block
{
    public NoRaiderBlock(Properties pProperties) {
        super(pProperties);
    }
}
