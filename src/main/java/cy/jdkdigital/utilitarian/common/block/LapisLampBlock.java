package cy.jdkdigital.utilitarian.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;


public class LapisLampBlock extends RedstoneLampBlock
{
    boolean isInverted = false;

    public LapisLampBlock(Properties properties, boolean isInverted) {
        super(properties);
        this.isInverted = isInverted;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (isLit(state)) {
            level.getLightEngine().checkBlock(pos);
        }
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        if (!(level instanceof ServerLevel)) {
            return isLit(state) ? 15 : 0;
        }
        return 0;
    }


    private boolean isLit(BlockState state) {
        return (state.getValue(BlockStateProperties.LIT) && !isInverted) || (!state.getValue(BlockStateProperties.LIT) && isInverted);
    }
}
