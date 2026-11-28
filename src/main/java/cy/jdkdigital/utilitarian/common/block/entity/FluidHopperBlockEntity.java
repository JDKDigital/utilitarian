package cy.jdkdigital.utilitarian.common.block.entity;

import cy.jdkdigital.utilitarian.Config;
import cy.jdkdigital.utilitarian.module.UtilityBlockModule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class FluidHopperBlockEntity extends BlockEntity
{
    int tick = 0;
    public final FluidStacksResourceHandler internalTank = new FluidStacksResourceHandler(1, FluidType.BUCKET_VOLUME) {
        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            setChanged();
        }
    };

    public FluidHopperBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(UtilityBlockModule.FLUID_HOPPER_BLOCK_ENTITY.get(), pPos, pBlockState);
    }

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, FluidHopperBlockEntity blockEntity) {
        if (blockState.getValue(BlockStateProperties.ENABLED) && ++blockEntity.tick >= Config.FLUID_HOPPER_TICK_RATE.get()) {
            blockEntity.tick = 0;
            BlockPos above = blockPos.above();
            var hasInserted = false;
            var hasSpaceForBucket = blockEntity.internalTank.getAmountAsInt(0) == 0;

            // Drain a waterlogged block above
            var blockStateAbove = level.getBlockState(above);
            if (hasSpaceForBucket && blockStateAbove.hasProperty(BlockStateProperties.WATERLOGGED) && blockStateAbove.getValue(BlockStateProperties.WATERLOGGED) && blockEntity.fillBucket(Fluids.WATER)) {
                level.setBlockAndUpdate(above, blockStateAbove.setValue(BlockStateProperties.WATERLOGGED, false));
                hasInserted = true;
            }

            // Pick up a fluid source block above
            if (!hasInserted) {
                var fluidStateAbove = level.getFluidState(above);
                if (hasSpaceForBucket && !fluidStateAbove.isEmpty() && fluidStateAbove.isSource() && blockEntity.fillBucket(fluidStateAbove.getType())) {
                    level.setBlockAndUpdate(above, Blocks.AIR.defaultBlockState());
                    hasInserted = true;
                }
            }

            // Pull from a fluid handler above; the tank only accepts the fluid it already holds
            if (!hasInserted) {
                ResourceHandler<FluidResource> handlerAbove = level.getCapability(Capabilities.Fluid.BLOCK, above, Direction.DOWN);
                if (handlerAbove != null) {
                    ResourceHandlerUtil.move(handlerAbove, blockEntity.internalTank, fluid -> true, FluidType.BUCKET_VOLUME, null);
                    hasInserted = true;
                }
            }

            // Empty a full cauldron above
            if (!hasInserted && hasSpaceForBucket && blockStateAbove.is(BlockTags.CAULDRONS)) {
                var cauldronFluid = blockStateAbove.is(Blocks.WATER_CAULDRON) ? Fluids.WATER : blockStateAbove.is(Blocks.LAVA_CAULDRON) ? Fluids.LAVA : Fluids.EMPTY;
                if (!cauldronFluid.isSame(Fluids.EMPTY) && blockEntity.fillBucket(cauldronFluid)) {
                    level.setBlockAndUpdate(above, Blocks.CAULDRON.defaultBlockState());
                }
            }

            // Push into the fluid handler the hopper faces
            Direction direction = blockState.getValue(HopperBlock.FACING);
            ResourceHandler<FluidResource> facingHandler = level.getCapability(Capabilities.Fluid.BLOCK, blockPos.relative(direction), direction.getOpposite());
            ResourceHandlerUtil.move(blockEntity.internalTank, facingHandler, fluid -> true, FluidType.BUCKET_VOLUME, null);
        }
    }

    /**
     * Inserts exactly one bucket of the fluid into the tank, or nothing when it does not all fit.
     */
    private boolean fillBucket(Fluid fluid) {
        try (Transaction transaction = Transaction.openRoot()) {
            if (internalTank.insert(FluidResource.of(fluid), FluidType.BUCKET_VOLUME, transaction) == FluidType.BUCKET_VOLUME) {
                transaction.commit();
                return true;
            }
        }
        return false;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        internalTank.serialize(output.child("tank"));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.child("tank").ifPresent(internalTank::deserialize);
    }
}
